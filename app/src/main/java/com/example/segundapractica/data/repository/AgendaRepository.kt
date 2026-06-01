package com.example.segundapractica.data.repository

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import com.example.segundapractica.config.RetrofitInstance
import com.example.segundapractica.data.local.AppDatabase
import com.example.segundapractica.data.local.NotaEntity
import com.example.segundapractica.data.local.TareaEntity
import com.example.segundapractica.data.modelos.Nota
import com.example.segundapractica.data.modelos.Tarea
import java.text.SimpleDateFormat
import java.util.*

class AgendaRepository(private val context: Context) {

    private val db = AppDatabase.getDatabase(context)
    private val tareaDao = db.tareaDao()
    private val notaDao = db.notaDao()
    private val api = RetrofitInstance.apiService

    fun isOnline(): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
        val network = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(network) ?: return false
        return caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    }

    private fun now() = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'", Locale.getDefault()).format(Date())
    private fun localId() = UUID.randomUUID().toString()

    // ==================== TAREAS ====================

    suspend fun getTareas(): List<Tarea> {
        if (isOnline()) {
            try {
                val resp = api.obtenerTareas()
                if (resp.isSuccessful) {
                    val serverTareas = resp.body() ?: emptyList()
                    val entities = serverTareas.map { it.toEntity(syncStatus = 0) }
                    tareaDao.clearSyncedTareas()
                    tareaDao.insertTareas(entities)
                }
            } catch (_: Exception) {}
        }
        return tareaDao.getAllTareas().map { it.toModel() }
    }

    suspend fun getTareasHoy(): List<Tarea> {
        val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val fechaHoy = sdf.format(Date())
        if (isOnline()) {
            try {
                val resp = api.obtenerTareasHoy()
                if (resp.isSuccessful) {
                    val serverTareas = resp.body() ?: emptyList()
                    serverTareas.forEach { tarea ->
                        tarea.id?.let { id ->
                            tareaDao.insertTarea(tarea.toEntity(syncStatus = 0))
                        }
                    }
                }
            } catch (_: Exception) {}
        }
        return tareaDao.getTareasByFecha(fechaHoy).map { it.toModel() }
    }

    suspend fun crearTarea(tarea: Tarea): Boolean {
        val id = localId()
        val ts = now()
        if (isOnline()) {
            try {
                val resp = api.crearTarea(tarea)
                if (resp.isSuccessful) {
                    val created = (resp.body() as? Map<*, *>)
                    // Re-fetch to get server ID
                    val allResp = api.obtenerTareas()
                    if (allResp.isSuccessful) {
                        val entities = (allResp.body() ?: emptyList()).map { it.toEntity(0) }
                        tareaDao.clearSyncedTareas()
                        tareaDao.insertTareas(entities)
                    }
                    return true
                }
            } catch (_: Exception) {}
        }
        // Offline: save locally with pending status
        tareaDao.insertTarea(
            TareaEntity(
                id = id,
                tituloTarea = tarea.tituloTarea,
                descripcionTarea = tarea.descripcionTarea,
                categoriaTarea = tarea.categoriaTarea,
                prioridadTarea = tarea.prioridadTarea,
                fechaActividad = tarea.fechaActividad,
                horaActividad = tarea.horaActividad,
                createdAt = ts,
                updatedAt = ts,
                syncStatus = 1
            )
        )
        return true
    }

    suspend fun actualizarTarea(id: String, tarea: Tarea): Boolean {
        val ts = now()
        if (isOnline()) {
            try {
                val resp = api.actualizarTarea(id, tarea)
                if (resp.isSuccessful) {
                    tareaDao.insertTarea(tarea.toEntity(syncStatus = 0).copy(id = id, updatedAt = ts))
                    return true
                }
            } catch (_: Exception) {}
        }
        // Offline
        val existing = tareaDao.getTareaById(id)
        tareaDao.insertTarea(
            TareaEntity(
                id = id,
                tituloTarea = tarea.tituloTarea,
                descripcionTarea = tarea.descripcionTarea,
                categoriaTarea = tarea.categoriaTarea,
                prioridadTarea = tarea.prioridadTarea,
                fechaActividad = tarea.fechaActividad,
                horaActividad = tarea.horaActividad,
                createdAt = existing?.createdAt ?: ts,
                updatedAt = ts,
                syncStatus = if (existing?.syncStatus == 1) 1 else 2
            )
        )
        return true
    }

    suspend fun eliminarTarea(id: String): Boolean {
        if (isOnline()) {
            try {
                val resp = api.eliminarTarea(id)
                if (resp.isSuccessful) {
                    tareaDao.deleteTareaById(id)
                    return true
                }
            } catch (_: Exception) {}
        }
        // Offline: mark for deletion
        val existing = tareaDao.getTareaById(id)
        if (existing != null) {
            if (existing.syncStatus == 1) {
                // Never synced, just delete locally
                tareaDao.deleteTareaById(id)
            } else {
                tareaDao.insertTarea(existing.copy(syncStatus = 3))
            }
        }
        return true
    }

    // ==================== NOTAS ====================

    suspend fun getNotas(): List<Nota> {
        if (isOnline()) {
            try {
                val resp = api.obtenerNotas()
                if (resp.isSuccessful) {
                    val serverNotas = resp.body() ?: emptyList()
                    val entities = serverNotas.map { it.toEntity(syncStatus = 0) }
                    notaDao.clearSyncedNotas()
                    notaDao.insertNotas(entities)
                }
            } catch (_: Exception) {}
        }
        return notaDao.getAllNotas().map { it.toModel() }
    }

    suspend fun crearNota(nota: Nota): Boolean {
        val id = localId()
        val ts = now()
        if (isOnline()) {
            try {
                val resp = api.crearNota(nota)
                if (resp.isSuccessful) {
                    val allResp = api.obtenerNotas()
                    if (allResp.isSuccessful) {
                        val entities = (allResp.body() ?: emptyList()).map { it.toEntity(0) }
                        notaDao.clearSyncedNotas()
                        notaDao.insertNotas(entities)
                    }
                    return true
                }
            } catch (_: Exception) {}
        }
        notaDao.insertNota(
            NotaEntity(
                id = id,
                tituloNota = nota.tituloNota,
                contenidoNota = nota.contenidoNota,
                categoriaNota = nota.categoriaNota,
                createdAt = ts,
                updatedAt = ts,
                syncStatus = 1
            )
        )
        return true
    }

    suspend fun actualizarNota(id: String, nota: Nota): Boolean {
        val ts = now()
        if (isOnline()) {
            try {
                val resp = api.actualizarNota(id, nota)
                if (resp.isSuccessful) {
                    notaDao.insertNota(nota.toEntity(syncStatus = 0).copy(id = id, updatedAt = ts))
                    return true
                }
            } catch (_: Exception) {}
        }
        val existing = notaDao.getNotaById(id)
        notaDao.insertNota(
            NotaEntity(
                id = id,
                tituloNota = nota.tituloNota,
                contenidoNota = nota.contenidoNota,
                categoriaNota = nota.categoriaNota,
                createdAt = existing?.createdAt ?: ts,
                updatedAt = ts,
                syncStatus = if (existing?.syncStatus == 1) 1 else 2
            )
        )
        return true
    }

    suspend fun eliminarNota(id: String): Boolean {
        if (isOnline()) {
            try {
                val resp = api.eliminarNota(id)
                if (resp.isSuccessful) {
                    notaDao.deleteNotaById(id)
                    return true
                }
            } catch (_: Exception) {}
        }
        val existing = notaDao.getNotaById(id)
        if (existing != null) {
            if (existing.syncStatus == 1) {
                notaDao.deleteNotaById(id)
            } else {
                notaDao.insertNota(existing.copy(syncStatus = 3))
            }
        }
        return true
    }

    // ==================== SYNC ====================

    suspend fun syncPending() {
        if (!isOnline()) return
        // Sync pending tareas
        tareaDao.getPendingSync().forEach { entity ->
            try {
                when (entity.syncStatus) {
                    1 -> { // pending create
                        val tarea = entity.toModel()
                        val resp = api.crearTarea(tarea)
                        if (resp.isSuccessful) tareaDao.insertTarea(entity.copy(syncStatus = 0))
                    }
                    2 -> { // pending update
                        val tarea = entity.toModel()
                        val resp = api.actualizarTarea(entity.id, tarea)
                        if (resp.isSuccessful) tareaDao.insertTarea(entity.copy(syncStatus = 0))
                    }
                    3 -> { // pending delete
                        val resp = api.eliminarTarea(entity.id)
                        if (resp.isSuccessful) tareaDao.deleteTareaById(entity.id)
                    }
                }
            } catch (_: Exception) {}
        }
        // Sync pending notas
        notaDao.getPendingSync().forEach { entity ->
            try {
                when (entity.syncStatus) {
                    1 -> {
                        val nota = entity.toModel()
                        val resp = api.crearNota(nota)
                        if (resp.isSuccessful) notaDao.insertNota(entity.copy(syncStatus = 0))
                    }
                    2 -> {
                        val nota = entity.toModel()
                        val resp = api.actualizarNota(entity.id, nota)
                        if (resp.isSuccessful) notaDao.insertNota(entity.copy(syncStatus = 0))
                    }
                    3 -> {
                        val resp = api.eliminarNota(entity.id)
                        if (resp.isSuccessful) notaDao.deleteNotaById(entity.id)
                    }
                }
            } catch (_: Exception) {}
        }
    }

    // ==================== MAPPERS ====================

    private fun Tarea.toEntity(syncStatus: Int): TareaEntity = TareaEntity(
        id = id ?: UUID.randomUUID().toString(),
        tituloTarea = tituloTarea,
        descripcionTarea = descripcionTarea,
        categoriaTarea = categoriaTarea,
        prioridadTarea = prioridadTarea,
        fechaActividad = fechaActividad,
        horaActividad = horaActividad,
        createdAt = createdAt ?: "",
        updatedAt = updatedAt ?: "",
        syncStatus = syncStatus
    )

    private fun TareaEntity.toModel(): Tarea = Tarea(
        id = id,
        tituloTarea = tituloTarea,
        descripcionTarea = descripcionTarea,
        categoriaTarea = categoriaTarea,
        prioridadTarea = prioridadTarea,
        fechaActividad = fechaActividad,
        horaActividad = horaActividad,
        createdAt = createdAt,
        updatedAt = updatedAt
    )

    private fun Nota.toEntity(syncStatus: Int): NotaEntity = NotaEntity(
        id = id ?: UUID.randomUUID().toString(),
        tituloNota = tituloNota,
        contenidoNota = contenidoNota,
        categoriaNota = categoriaNota,
        createdAt = createdAt ?: "",
        updatedAt = updatedAt ?: "",
        syncStatus = syncStatus
    )

    private fun NotaEntity.toModel(): Nota = Nota(
        id = id,
        tituloNota = tituloNota,
        contenidoNota = contenidoNota,
        categoriaNota = categoriaNota,
        createdAt = createdAt,
        updatedAt = updatedAt
    )
}
