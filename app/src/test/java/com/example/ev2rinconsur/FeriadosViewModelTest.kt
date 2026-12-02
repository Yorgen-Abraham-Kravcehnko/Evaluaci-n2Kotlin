package com.example.ev2rinconsur

import com.example.ev2rinconsur.data.repository.Feriado
import com.example.ev2rinconsur.data.repository.FeriadosRepository
import com.example.ev2rinconsur.ui.viewmodel.FeriadosViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

@OptIn(ExperimentalCoroutinesApi::class)
class FeriadosViewModelTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: FeriadosRepository

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk()
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun initCargaFeriadosExitosamente() = runTest {
        val esperados = listOf(
            Feriado("2026-12-08", "Inmaculada Concepción"),
            Feriado("2026-12-25", "Navidad")
        )
        coEvery { repository.proximos() } returns Result.success(esperados)

        val vm = FeriadosViewModel(repository)
        advanceUntilIdle()

        val state = vm.uiState.value
        assertFalse(state.cargando)
        assertNull(state.error)
        assertEquals(esperados, state.feriados)
    }

    @Test
    fun initExponeErrorClaroCuandoFallaRed() = runTest {
        coEvery { repository.proximos() } returns Result.failure(IOException("Sin red"))

        val vm = FeriadosViewModel(repository)
        advanceUntilIdle()

        val state = vm.uiState.value
        assertFalse(state.cargando)
        assertTrue(state.feriados.isEmpty())
        assertNotNull(state.error)
    }

    @Test
    fun reintentarLimpiaErrorYCargaFeriados() = runTest {
        val esperados = listOf(Feriado("2026-12-25", "Navidad"))
        coEvery { repository.proximos() } returnsMany listOf(
            Result.failure(IOException("Sin red")),
            Result.success(esperados)
        )

        val vm = FeriadosViewModel(repository)
        advanceUntilIdle()
        assertNotNull(vm.uiState.value.error)

        vm.cargar()
        advanceUntilIdle()

        val state = vm.uiState.value
        assertFalse(state.cargando)
        assertNull(state.error)
        assertEquals(esperados, state.feriados)
    }

    @Test
    fun cargarMientrasEstaCargandoIgnoraLlamadaDuplicada() = runTest {
        coEvery { repository.proximos() } returns Result.success(emptyList())

        val vm = FeriadosViewModel(repository)
        assertTrue(vm.uiState.value.cargando)
        vm.cargar()
        advanceUntilIdle()

        coVerify(exactly = 1) { repository.proximos() }
    }
}
