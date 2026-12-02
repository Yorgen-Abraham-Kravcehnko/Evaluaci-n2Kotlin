package com.example.ev2rinconsur.data.remote.visitantes

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

/** Endpoints del microservicio de visitantes (IE 3.1.3: envío, recepción y actualización). */
interface VisitantesApi {

    @GET("api/visitantes")
    suspend fun listar(): List<VisitanteDto>

    @POST("api/visitantes")
    suspend fun crear(@Body visitante: VisitanteDto): VisitanteDto

    @PUT("api/visitantes/{id}")
    suspend fun actualizar(@Path("id") id: Long, @Body visitante: VisitanteDto): VisitanteDto

    @DELETE("api/visitantes/{id}")
    suspend fun eliminar(@Path("id") id: Long): Response<Unit>
}
