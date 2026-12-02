package com.example.ev2rinconsur.data.remote.visitantes

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Instancia de Retrofit del backend propio, separada de la de la API externa.
 * 10.0.2.2 es el PC visto desde el emulador. En un teléfono físico se reemplaza
 * por la IP del PC en la red y se agrega en res/xml/network_security_config.xml.
 */
object BackendClient {

    const val BASE_URL = "http://10.0.2.2:8080/"

    private val http = OkHttpClient.Builder()
        .connectTimeout(5, TimeUnit.SECONDS)
        .readTimeout(10, TimeUnit.SECONDS)
        .build()

    val api: VisitantesApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(http)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(VisitantesApi::class.java)
    }
}
