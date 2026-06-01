package com.example.segundapractica.data.local

data class TareaEntity(
    val id: String,
    val tituloTarea: String,
    val descripcionTarea: String,
    val categoriaTarea: String,
    val prioridadTarea: String,
    val fechaActividad: String,
    val horaActividad: String,
    val createdAt: String,
    val updatedAt: String,
    val syncStatus: Int = 0
)