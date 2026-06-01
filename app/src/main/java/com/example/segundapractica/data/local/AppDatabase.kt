package com.example.segundapractica.data.local

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class AppDatabase private constructor(context: Context) :
    SQLiteOpenHelper(context, "agenda_livaiz_db", null, 1) {

    override fun onCreate(db: SQLiteDatabase) {
        db.execSQL("""
            CREATE TABLE IF NOT EXISTS tareas (
                id TEXT PRIMARY KEY,
                tituloTarea TEXT NOT NULL,
                descripcionTarea TEXT NOT NULL DEFAULT '',
                categoriaTarea TEXT NOT NULL DEFAULT 'Personal',
                prioridadTarea TEXT NOT NULL DEFAULT 'Media',
                fechaActividad TEXT NOT NULL DEFAULT '',
                horaActividad TEXT NOT NULL DEFAULT '',
                createdAt TEXT NOT NULL DEFAULT '',
                updatedAt TEXT NOT NULL DEFAULT '',
                syncStatus INTEGER NOT NULL DEFAULT 0
            )
        """.trimIndent())

        db.execSQL("""
            CREATE TABLE IF NOT EXISTS notas (
                id TEXT PRIMARY KEY,
                tituloNota TEXT NOT NULL,
                contenidoNota TEXT NOT NULL DEFAULT '',
                categoriaNota TEXT NOT NULL DEFAULT 'General',
                createdAt TEXT NOT NULL DEFAULT '',
                updatedAt TEXT NOT NULL DEFAULT '',
                syncStatus INTEGER NOT NULL DEFAULT 0
            )
        """.trimIndent())
    }

    override fun onUpgrade(db: SQLiteDatabase, oldVersion: Int, newVersion: Int) {
        db.execSQL("DROP TABLE IF EXISTS tareas")
        db.execSQL("DROP TABLE IF EXISTS notas")
        onCreate(db)
    }

    fun tareaDao() = TareaDao(writableDatabase)
    fun notaDao() = NotaDao(writableDatabase)

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: AppDatabase(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}