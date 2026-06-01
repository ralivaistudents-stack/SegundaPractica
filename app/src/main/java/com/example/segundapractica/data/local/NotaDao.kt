package com.example.segundapractica.data.local

import android.content.ContentValues
import android.database.sqlite.SQLiteDatabase

class NotaDao(private val db: SQLiteDatabase) {

    fun getAllNotas(): List<NotaEntity> {
        val list = mutableListOf<NotaEntity>()
        val cursor = db.query(
            "notas", null,
            "syncStatus != 3", null, null, null, "createdAt DESC"
        )
        cursor.use {
            while (it.moveToNext()) {
                list.add(it.toEntity())
            }
        }
        return list
    }

    fun getNotaById(id: String): NotaEntity? {
        val cursor = db.query(
            "notas", null,
            "id = ?", arrayOf(id), null, null, null
        )
        return cursor.use {
            if (it.moveToFirst()) it.toEntity() else null
        }
    }

    fun insertNota(n: NotaEntity) {
        val cv = ContentValues().apply {
            put("id", n.id)
            put("tituloNota", n.tituloNota)
            put("contenidoNota", n.contenidoNota)
            put("categoriaNota", n.categoriaNota)
            put("createdAt", n.createdAt)
            put("updatedAt", n.updatedAt)
            put("syncStatus", n.syncStatus)
        }
        db.insertWithOnConflict("notas", null, cv, SQLiteDatabase.CONFLICT_REPLACE)
    }

    fun insertNotas(list: List<NotaEntity>) = list.forEach { insertNota(it) }

    fun deleteNotaById(id: String) {
        db.delete("notas", "id = ?", arrayOf(id))
    }

    fun getPendingSync(): List<NotaEntity> {
        val list = mutableListOf<NotaEntity>()
        val cursor = db.query(
            "notas", null,
            "syncStatus != 0", null, null, null, null
        )
        cursor.use {
            while (it.moveToNext()) {
                list.add(it.toEntity())
            }
        }
        return list
    }

    fun clearSyncedNotas() {
        db.delete("notas", "syncStatus = 0", null)
    }

    private fun android.database.Cursor.toEntity() = NotaEntity(
        id = getString(getColumnIndexOrThrow("id")),
        tituloNota = getString(getColumnIndexOrThrow("tituloNota")),
        contenidoNota = getString(getColumnIndexOrThrow("contenidoNota")),
        categoriaNota = getString(getColumnIndexOrThrow("categoriaNota")),
        createdAt = getString(getColumnIndexOrThrow("createdAt")),
        updatedAt = getString(getColumnIndexOrThrow("updatedAt")),
        syncStatus = getInt(getColumnIndexOrThrow("syncStatus"))
    )
}