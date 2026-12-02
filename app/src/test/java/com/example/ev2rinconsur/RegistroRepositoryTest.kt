package com.example.ev2rinconsur

import com.example.ev2rinconsur.data.local.database.AppDatabase
import com.example.ev2rinconsur.data.local.registro.RegistroAccesoDao
import com.example.ev2rinconsur.data.local.registro.RegistroAccesoEntity
import com.example.ev2rinconsur.data.repository.RegistroRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class RegistroRepositoryTest {

    private lateinit var dao: RegistroAccesoDao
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

    @Before
    fun setUp() {
        dao = mockk(relaxed = true)
        every { dao.getAll() } returns flowOf(listOf(registroEjemplo))
        repository = RegistroRepository(dao)
    }

    @Test
    fun registrosExponeElFlujoDelDao() = runTest {
        val lista = repository.registros.first()
        assertEquals(listOf(registroEjemplo), lista)
    }

    @Test
    fun ensureSeedRegistrosInsertaCuandoEstaVacio() = runTest {
        coEvery { dao.count() } returns 0
        coEvery { dao.insert(any()) } returns 1L

        repository.ensureSeedRegistros()

        coVerify(exactly = AppDatabase.seedRegistrosList().size) { dao.insert(any()) }
    }

    @Test
    fun ensureSeedRegistrosNoInsertaSiYaHayDatos() = runTest {
        coEvery { dao.count() } returns 5

        repository.ensureSeedRegistros()

        coVerify(exactly = 0) { dao.insert(any()) }
    }

    @Test
    fun agregarConstruyeEntidadYRetornaId() = runTest {
        val capturado = slot<RegistroAccesoEntity>()
        coEvery { dao.insert(capture(capturado)) } returns 42L

        val id = repository.agregar(
            acceso = "Acceso 2 (Conexión Hogar)",
            turno = "Turno Mañana (08:30 - 15:30)",
            compro = false,
            sexo = "Hombre",
            rangoEtario = "Joven",
            fecha = "01-12-2026",
            hora = "10:30"
        )

        assertEquals(42L, id)
        assertEquals(0L, capturado.captured.id)
        assertEquals("Acceso 2 (Conexión Hogar)", capturado.captured.acceso)
        assertEquals(false, capturado.captured.compro)
        assertEquals("Hombre", capturado.captured.sexo)
    }

    @Test
    fun actualizarYEliminarDeleganAlDao() = runTest {
        repository.actualizar(registroEjemplo)
        repository.eliminar(registroEjemplo)

        coVerify(exactly = 1) { dao.update(registroEjemplo) }
        coVerify(exactly = 1) { dao.delete(registroEjemplo) }
    }
}
