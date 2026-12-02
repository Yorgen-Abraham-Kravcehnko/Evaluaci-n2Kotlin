package com.example.ev2rinconsur

import com.example.ev2rinconsur.data.local.registro.RegistroAccesoDao
import com.example.ev2rinconsur.data.local.registro.RegistroAccesoEntity
import com.example.ev2rinconsur.data.remote.visitantes.VisitanteDto
import com.example.ev2rinconsur.data.remote.visitantes.VisitantesApi
import com.example.ev2rinconsur.data.remote.visitantes.aDto
import com.example.ev2rinconsur.data.remote.visitantes.aEntidad
import com.example.ev2rinconsur.data.repository.RegistroRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.ResponseBody.Companion.toResponseBody
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import retrofit2.Response
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException

class RegistroRepositoryTest {

    private lateinit var dao: RegistroAccesoDao
    private lateinit var api: VisitantesApi
    private lateinit var repository: RegistroRepository

    private val registroEjemplo = RegistroAccesoEntity(
        id = 5L,
        acceso = "Acceso 1 (Puerta Norte Mall)",
        turno = "Turno Tarde (15:30 - 21:30)",
        compro = true,
        sexo = "Mujer",
        rangoEtario = "Adulto",
        fecha = "01-12-2026",
        hora = "17:15"
    )

    private val dtoEjemplo = VisitanteDto(
        id = 5L,
        acceso = "Acceso 1 (Puerta Norte Mall)",
        turno = "Turno Tarde (15:30 - 21:30)",
        compro = true,
        sexo = "Mujer",
        rangoEtario = "Adulto",
        fecha = "01-12-2026",
        hora = "17:15"
    )

    @Before
    fun setUp() {
        dao = mockk(relaxed = true)
        api = mockk()
        every { dao.getAll() } returns flowOf(listOf(registroEjemplo))
        repository = RegistroRepository(dao, api)
    }

    @Test
    fun registrosExponeElFlujoDelDao() = runTest {
        assertEquals(listOf(registroEjemplo), repository.registros.first())
    }

    @Test
    fun sincronizarReemplazaCopiaLocalConDatosDelBackend() = runTest {
        coEvery { api.listar() } returns listOf(dtoEjemplo)

        repository.sincronizar()

        coVerify(exactly = 1) { dao.deleteAll() }
        coVerify(exactly = 1) { dao.insertAll(listOf(registroEjemplo)) }
    }

    @Test
    fun sincronizarSiFallaBackendNoBorraRoom() = runTest {
        coEvery { api.listar() } throws IOException("Servidor caído")

        val fallo = runCatching { repository.sincronizar() }

        assertTrue(fallo.isFailure)
        coVerify(exactly = 0) { dao.deleteAll() }
        coVerify(exactly = 0) { dao.insertAll(any()) }
    }

    @Test
    fun agregarEnviaPostAlBackendYGuardaIdAsignadoEnRoom() = runTest {
        val dtoEnviado = slot<VisitanteDto>()
        coEvery { api.crear(capture(dtoEnviado)) } returns dtoEjemplo.copy(id = 42L)

        val id = repository.agregar(
            acceso = registroEjemplo.acceso,
            turno = registroEjemplo.turno,
            compro = registroEjemplo.compro,
            sexo = registroEjemplo.sexo,
            rangoEtario = registroEjemplo.rangoEtario,
            fecha = registroEjemplo.fecha,
            hora = registroEjemplo.hora
        )

        assertEquals(42L, id)
        assertNull(dtoEnviado.captured.id)
        coVerify(exactly = 1) { dao.insert(registroEjemplo.copy(id = 42L)) }
    }

    @Test
    fun agregarSiFallaBackendNoInsertaEnRoom() = runTest {
        coEvery { api.crear(any()) } throws IOException("Sin conexión")

        val fallo = runCatching {
            repository.agregar(
                acceso = registroEjemplo.acceso,
                turno = registroEjemplo.turno,
                compro = true,
                sexo = "Mujer",
                rangoEtario = "Adulto",
                fecha = "01-12-2026",
                hora = "17:15"
            )
        }

        assertTrue(fallo.isFailure)
        coVerify(exactly = 0) { dao.insert(any()) }
    }

    @Test
    fun actualizarEnviaPutYReflejaEnRoom() = runTest {
        val editado = registroEjemplo.copy(compro = false, sexo = "Hombre")
        val dtoResp = dtoEjemplo.copy(compro = false, sexo = "Hombre")
        coEvery { api.actualizar(5L, any()) } returns dtoResp

        repository.actualizar(editado)

        coVerify(exactly = 1) { api.actualizar(5L, editado.aDto()) }
        coVerify(exactly = 1) { dao.update(editado) }
    }

    @Test
    fun actualizarSiFallaBackendNoModificaRoom() = runTest {
        coEvery { api.actualizar(any(), any()) } throws IOException("Error red")

        val fallo = runCatching { repository.actualizar(registroEjemplo) }

        assertTrue(fallo.isFailure)
        coVerify(exactly = 0) { dao.update(any()) }
    }

    @Test
    fun eliminarCon204EliminaEnRoom() = runTest {
        coEvery { api.eliminar(5L) } returns Response.success<Unit>(204, null)

        repository.eliminar(registroEjemplo)

        coVerify(exactly = 1) { dao.delete(registroEjemplo) }
    }

    @Test
    fun eliminarCon404CuentaComoYaEliminadoYBorraEnRoom() = runTest {
        val body = "".toResponseBody("application/json".toMediaType())
        coEvery { api.eliminar(5L) } returns Response.error(404, body)

        repository.eliminar(registroEjemplo)

        coVerify(exactly = 1) { dao.delete(registroEjemplo) }
    }

    @Test
    fun eliminarConError500LanzaExcepcionYNoBorraRoom() = runTest {
        val body = "Error interno".toResponseBody("text/plain".toMediaType())
        coEvery { api.eliminar(5L) } returns Response.error(500, body)

        val fallo = runCatching { repository.eliminar(registroEjemplo) }

        assertTrue(fallo.isFailure)
        assertTrue(fallo.exceptionOrNull() is IllegalStateException)
        coVerify(exactly = 0) { dao.delete(any()) }
    }

    @Test
    fun mapeoDtoAEntidadUsaCeroCuandoIdEsNulo() {
        val sinId = dtoEjemplo.copy(id = null)
        val entidad = sinId.aEntidad()
        assertEquals(0L, entidad.id)
        assertEquals(sinId.acceso, entidad.acceso)
        assertNull(entidad.aDto().id)
    }

    @Test
    fun crudCompletoContraBackendSimuladoConMockWebServer() = runTest {
        val server = MockWebServer()
        server.start()
        try {
            val jsonVisitante = """
                {
                  "id": 99,
                  "acceso": "Acceso 1 (Puerta Norte Mall)",
                  "turno": "Turno Tarde (15:30 - 21:30)",
                  "compro": true,
                  "sexo": "Mujer",
                  "rangoEtario": "Adulto",
                  "fecha": "01-12-2026",
                  "hora": "17:15"
                }
            """.trimIndent()

            server.enqueue(MockResponse().setResponseCode(200).setBody("[$jsonVisitante]"))
            server.enqueue(MockResponse().setResponseCode(201).setBody(jsonVisitante))
            server.enqueue(MockResponse().setResponseCode(200).setBody(jsonVisitante))
            server.enqueue(MockResponse().setResponseCode(204))

            val retrofitApi = Retrofit.Builder()
                .baseUrl(server.url("/"))
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(VisitantesApi::class.java)

            val repo = RegistroRepository(dao, retrofitApi)

            repo.sincronizar()
            val idCreado = repo.agregar(
                registroEjemplo.acceso,
                registroEjemplo.turno,
                registroEjemplo.compro,
                registroEjemplo.sexo,
                registroEjemplo.rangoEtario,
                registroEjemplo.fecha,
                registroEjemplo.hora
            )
            repo.actualizar(registroEjemplo.copy(id = 99L))
            repo.eliminar(registroEjemplo.copy(id = 99L))

            assertEquals(99L, idCreado)

            val reqListar = server.takeRequest()
            val reqCrear = server.takeRequest()
            val reqActualizar = server.takeRequest()
            val reqEliminar = server.takeRequest()

            assertEquals("GET", reqListar.method)
            assertEquals("/api/visitantes", reqListar.path)
            assertEquals("POST", reqCrear.method)
            assertEquals("/api/visitantes", reqCrear.path)
            assertEquals("PUT", reqActualizar.method)
            assertEquals("/api/visitantes/99", reqActualizar.path)
            assertEquals("DELETE", reqEliminar.method)
            assertEquals("/api/visitantes/99", reqEliminar.path)
        } finally {
            server.shutdown()
        }
    }
}
