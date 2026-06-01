package com.example.segundapractica.api

import com.example.segundapractica.data.modelos.Nota
import com.example.segundapractica.data.modelos.Tarea
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {

    // ===== TAREAS =====
    @POST("api/crear-tarea")
    suspend fun crearTarea(@Body tarea: Tarea): Response<Any>

    @GET("api/obtener-tareas")
    suspend fun obtenerTareas(): Response<List<Tarea>>

    @GET("api/obtener-tareas-hoy")
    suspend fun obtenerTareasHoy(): Response<List<Tarea>>

    @GET("api/obtener-tarea/{id}")
    suspend fun obtenerTareaPorId(@Path("id") id: String): Response<Tarea>

    @PUT("api/actualizar-tarea/{id}")
    suspend fun actualizarTarea(@Path("id") id: String, @Body tarea: Tarea): Response<Any>

    @DELETE("api/eliminar-tarea/{id}")
    suspend fun eliminarTarea(@Path("id") id: String): Response<Any>

    // ===== NOTAS =====
    @POST("api/crear-nota")
    suspend fun crearNota(@Body nota: Nota): Response<Any>

    @GET("api/obtener-notas")
    suspend fun obtenerNotas(): Response<List<Nota>>

    @PUT("api/actualizar-nota/{id}")
    suspend fun actualizarNota(@Path("id") id: String, @Body nota: Nota): Response<Any>

    @DELETE("api/eliminar-nota/{id}")
    suspend fun eliminarNota(@Path("id") id: String): Response<Any>
}
