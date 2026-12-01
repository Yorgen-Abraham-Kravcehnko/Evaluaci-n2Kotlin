package com.example.ev2rinconsur.data.remote.feriados

import retrofit2.http.GET
import retrofit2.http.Path

/** API externa de feriados (IE 3.1.4). Es independiente del backend propio. */
interface FeriadosApi {

    @GET("api/v4/Holidays/{countryCode}/{year}")
    suspend fun feriadosDelAnio(
        @Path("countryCode") countryCode: String,
        @Path("year") year: Int
    ): List<FeriadoDto>
}
