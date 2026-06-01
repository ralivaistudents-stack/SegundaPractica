package com.example.segundapractica.data.local

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase

class TareaDao(private val db: SQLiteDatabase) {

    fun getAllTareas(): List<TareaEntity> {
        val list = mutableListOf<TareaEntity>()
        val cursor = db.query(
            "tareas", null,
            "syncStatus != 3", null, null, null, "createdAt DESC"
        )
        cursor.use {
            while (it.moveToNext()) {
                list.add(it.toEntity())
            }
        }
        return list
    }

    fun getTareasByFecha(fecha: String): List<TareaEntity> {
        val list = mutableListOf<TareaEntity>()
        val cursor = db.query(
            "tareas", null,
            "fechaActividad = ? AND syncStatus != 3",
            arrayOf(fecha), null, null, "horaActividad ASC"
        )
        cursor.use {
            while (it.moveToNext()) {
                list.add(it.toEntity())
            }
        }
        return list
    }

    fun getTareaById(id: String): TareaEntity? {
        val cursor = db.query(
            "tareas", null,
            "id = ?", arrayOf(id), null, null, null
        )
        return cursor.use {
            if (it.moveToFirst()) it.toEntity() else null
        }
    }

    fun insertTarea(t: TareaEntity) {
        val cv = ContentValues().apply {
            put("id", t.id)
            put("tituloTarea", t.tituloTarea)
            put("descripcionTarea", t.descripcionTarea)
            put("categoriaTarea", t.categoriaTarea)
            put("prioridadTarea", t.prioridadTarea)
            put("fechaActividad", t.fechaActividad)
            put("horaActividad", t.horaActividad)
            put("createdAt", t.createdAt)
            put("updatedAt", t.updatedAt)
            put("syncStatus", t.syncStatus)
        }
        db.insertWithOnConflict("tareas", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun insertTareas(list: List<TareaEntity>) = list.forEach { insertTarea(it) }

    fun deleteTareaById(id: String) {
        db.delete("tareas", "id = ?", arrayOf(id))
    }

    fun getPendingSync(): List<TareaEntity> {
        val list = mutableListOf<TareaEntity>()
        val cursor = db.query(
            "tareas", null,
            "syncStatus != 0", null, null, null, null
        )
        cursor.use {
            while (it.moveToNext()) {
                list.add(it.toEntity())
            }
        }
        return list
    }

    fun clearSyncedTareas() {
        db.delete("tareas", "syncStatus = 0", null)
    }

    private fun android.database.Cursor.toEntity() = TareaEntity(
        id = getString(getColumnIndexOrThrow("id")),
        tituloTarea = getString(getColumnIndexOrThrow("tituloTarea")),
        descripcionTarea = getString(getColumnIndexOrThrow("descripcionTarea")),
        categoriaTarea = getString(getColumnIndexOrThrow("categoriaTarea")),
        prioridadTarea = getString(getColumnIndexOrThrow("prioridadTarea")),
        fechaActividad = getString(getColumnIndexOrThrow("fechaActividad")),
        horaActividad = getString(getColumnIndexOrThrow("horaActividad")),
        createdAt = getString(getColumnIndexOrThrow("createdAt")),
        updatedAt = getString(getColumnIndexOrThrow("updatedAt")),
        syncStatus = getInt(getColumnIndexOrThrow("syncStatus"))
    )
}