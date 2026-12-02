package com.example.ev2rinconsur

import com.example.ev2rinconsur.data.remote.feriados.FeriadoDto
import com.example.ev2rinconsur.data.remote.feriados.FeriadosApi
import com.example.ev2rinconsur.data.repository.Feriado
import com.example.ev2rinconsur.data.repository.FeriadosRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException

class FeriadosRepositoryTest {

    private lateinit var api: FeriadosApi

    @Before
    fun setUp() {
        api = mockk()
    }

    @Test
    fun proximosFiltraPasadosIncluyeHoyYOrdenaPorFecha() = runTest {
        coEvery { api.feriadosDelAnio("CL", 2026) } returns listOf(
            FeriadoDto(date = "2026-01-01", name = "Año Nuevo"),
            FeriadoDto(date = "2026-12-25", name = "Navidad"),
            FeriadoDto(date = "2026-12-01", name = "Hoy Feriado"),
            FeriadoDto(date = "2026-12-08", name = "Inmaculada Concepción"),
            FeriadoDto(date = "2026-12-31", name = "Fin de Año")
        )
        val repo = FeriadosRepository(api = api, hoy = { "2026-12-01" })

        val resultado = repo.proximos(limite = 3)

        assertTrue(resultado.isSuccess)
        assertEquals(
            listOf(
                Feriado("2026-12-01", "Hoy Feriado"),
                Feriado("2026-12-08", "Inmaculada Concepción"),
                Feriado("2026-12-25", "Navidad")
            ),
            resultado.getOrNull()
        )
        coVerify(exactly = 1) { api.feriadosDelAnio("CL", 2026) }
        coVerify(exactly = 0) { api.feriadosDelAnio("CL", 2027) }
    }

    @Test
    fun proximosCompletaConAnioSiguienteCuandoQuedanMenosDelLimite() = runTest {
        coEvery { api.feriadosDelAnio("CL", 2026) } returns listOf(
            FeriadoDto(date = "2026-12-25", name = "Navidad")
        )
        coEvery { api.feriadosDelAnio("CL", 2027) } returns listOf(
            FeriadoDto(date = "2027-01-01", name = "Año Nuevo"),
            FeriadoDto(date = "2027-03-26", name = "Viernes Santo"),
            FeriadoDto(date = "2027-05-01", name = "Día del Trabajo")
        )
        val repo = FeriadosRepository(api = api, hoy = { "2026-12-20" })

        val resultado = repo.proximos(limite = 3)

        assertTrue(resultado.isSuccess)
        assertEquals(
            listOf(
                Feriado("2026-12-25", "Navidad"),
                Feriado("2027-01-01", "Año Nuevo"),
                Feriado("2027-03-26", "Viernes Santo")
            ),
            resultado.getOrNull()
        )
        coVerify(exactly = 1) { api.feriadosDelAnio("CL", 2026) }
        coVerify(exactly = 1) { api.feriadosDelAnio("CL", 2027) }
    }

    @Test
    fun proximosDescartaDtosIncompletosYDuplicados() = runTest {
        coEvery { api.feriadosDelAnio("CL", 2026) } returns listOf(
            FeriadoDto(date = null, name = "Sin fecha"),
            FeriadoDto(date = "2026-12", name = "Fecha corta"),
            FeriadoDto(date = "2026-12-08", name = "   "),
            FeriadoDto(date = "2026-12-08", name = null),
            FeriadoDto(date = "2026-12-08T00:00:00Z", name = "  Inmaculada Concepción  "),
            FeriadoDto(date = "2026-12-08", name = "Inmaculada Concepción"),
            FeriadoDto(date = "2026-12-25", name = "Navidad")
        )
        coEvery { api.feriadosDelAnio("CL", 2027) } returns emptyList()
        val repo = FeriadosRepository(api = api, hoy = { "2026-12-01" })

        val resultado = repo.proximos(limite = 3)

        assertTrue(resultado.isSuccess)
        assertEquals(
            listOf(
                Feriado("2026-12-08", "Inmaculada Concepción"),
                Feriado("2026-12-25", "Navidad")
            ),
            resultado.getOrNull()
        )
    }

    @Test
    fun proximosFallaConLimiteCeroONegativo() = runTest {
        val repo = FeriadosRepository(api = api, hoy = { "2026-12-01" })

        assertTrue(repo.proximos(limite = 0).isFailure)
        assertTrue(repo.proximos(limite = -1).isFailure)
    }

    @Test
    fun proximosRetornaFailureCuandoApiFalla() = runTest {
        coEvery { api.feriadosDelAnio("CL", 2026) } throws IOException("Sin conexión")
        val repo = FeriadosRepository(api = api, hoy = { "2026-12-01" })

        val resultado = repo.proximos()

        assertTrue(resultado.isFailure)
        assertTrue(resultado.exceptionOrNull() is IOException)
    }

    @Test
    fun proximosDeserializaJsonConRetrofitYMockWebServer() = runTest {
        val server = MockWebServer()
        server.start()
        try {
            server.enqueue(
                MockResponse()
                    .setResponseCode(200)
                    .setBody(
                        """
                        [
                          {"date":"2026-12-08","name":"Immaculate Conception","countryCode":"CL","nationalHoliday":true},
                          {"date":"2026-12-25","name":"Christmas Day","countryCode":"CL","nationalHoliday":true}
                        ]
                        """.trimIndent()
                    )
            )
            val retrofitApi = Retrofit.Builder()
                .baseUrl(server.url("/"))
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(FeriadosApi::class.java)

            val repo = FeriadosRepository(api = retrofitApi, hoy = { "2026-12-01" })
            val resultado = repo.proximos(limite = 2)

            assertTrue(resultado.isSuccess)
            assertEquals(2, resultado.getOrNull()?.size)
            assertEquals("2026-12-08", resultado.getOrNull()?.first()?.fecha)
            assertEquals("/api/v4/Holidays/CL/2026", server.takeRequest().path)
        } finally {
            server.shutdown()
        }
    }
}
