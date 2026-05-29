package com.example.segundapractica.data.modelos

import com.google.gson.annotations.SerializedName

data class Nota(
    @SerializedName("_id")
    val id: String? = null,

    @SerializedName("tituloNota")
    val tituloNota: String = "",

    @SerializedName("contenidoNota")
    val contenidoNota: String = "",

    @SerializedName("categoriaNota")
    val categoriaNota: String = "General",

    @SerializedName("createdAt")
    val createdAt: String? = null,

    @SerializedName("updatedAt")
    val updatedAt: String? = null
)
