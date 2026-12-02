package com.example.ev2rinconsur.data.remote.feriados

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Instancia de Retrofit exclusiva para la API externa.
 * Va separada de la del backend propio para no interferir con los microservicios (IE 3.1.4).
 */
object FeriadosClient {

    const val BASE_URL = "https://nagerholidays.com/"

    private val http = OkHttpClient.Builder()
        .connectTimeout(10, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    val api: FeriadosApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(http)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(FeriadosApi::class.java)
    }
}
