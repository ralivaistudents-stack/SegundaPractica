package com.example.segundapractica.data.local

data class NotaEntity(
    val id: String,
    val tituloNota: String,
    val contenidoNota: String,
    val categoriaNota: String,
    val createdAt: String,
    val updatedAt: String,
    val syncStatus: Int = 0
)