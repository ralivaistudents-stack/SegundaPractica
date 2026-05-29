package com.example.segundapractica.data.modelos

import com.google.gson.annotations.SerializedName

data class Tarea(
    @SerializedName("_id")
    val id: String? = null,

    @SerializedName("tituloTarea")
    val tituloTarea: String = "",

    @SerializedName("descripcionTarea")
    val descripcionTarea: String = "",

    @SerializedName("categoriaTarea")
    val categoriaTarea: String = "Personal",

    @SerializedName("prioridadTarea")
    val prioridadTarea: String = "Media",

    @SerializedName("fechaActividad")
    val fechaActividad: String = "",

    @SerializedName("horaActividad")
    val horaActividad: String = "",

    @SerializedName("createdAt")
    val createdAt: String? = null,

    @SerializedName("updatedAt")
    val updatedAt: String? = null
)
