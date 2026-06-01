package com.example.segundapractica.config

import com.example.segundapractica.api.ApiService
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitInstance {

    // ─────────────────────────────────────────────────────────
    // EMULADOR Android Studio  →  usa 10.0.2.2  (localhost del PC)
    // CELULAR FÍSICO           →  usa la IP local de tu PC
    //                              ej: "http://192.168.1.5:3000/"
    // PRODUCCIÓN (Render)      →  ej: "https://tu-app.onrender.com/"
    // ─────────────────────────────────────────────────────────
    private const val BASE_URL = "https://backend-ybmp.onrender.com/"

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    private val okHttpClient = OkHttpClient.Builder()
        .addInterceptor(loggingInterceptor)
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    val apiService: ApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ApiService::class.java)
    }
}
