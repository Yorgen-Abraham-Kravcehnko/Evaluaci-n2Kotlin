package com.example.ev2rinconsur

import com.example.ev2rinconsur.data.local.registro.RegistroAccesoEntity
import com.example.ev2rinconsur.data.repository.RegistroRepository
import com.example.ev2rinconsur.ui.viewmodel.ConteoViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.Runs
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.io.IOException

/**
 * Pruebas de ConteoViewModel con el repositorio simulado.
 * Cubren el registro de visitantes y cómo reacciona el ViewModel cuando el backend falla.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ConteoViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repo: RegistroRepository = mockk()
    private val enBd = MutableStateFlow<List<RegistroAccesoEntity>>(emptyList())

    private val existente = RegistroAccesoEntity(
        id = 5L,
        acceso = "Acceso 2 (Conexión Hogar)",
        turno = "Turno Tarde (15:30 - 21:30)",
        compro = false,
        sexo = "Mujer",
        rangoEtario = "Adulto",
        fecha = "01-12-2026",
        hora = "16:10"
    )

    @Before
    fun preparar() {
        every { repo.registros } returns enBd
        coEvery { repo.sincronizar() } just Runs
    }

    /** Crea el ViewModel y suscribe `registros`, que solo se llena con alguien escuchando. */
    private fun TestScope.crearViewModel(): ConteoViewModel {
        val vm = ConteoViewModel(repo)
        backgroundScope.launch { vm.registros.collect {} }
        advanceUntilIdle()
        return vm
    }

    @Test
    fun alAbrirSincronizaConElBackend() = runTest(mainRule.dispatcher) {
        crearViewModel()

        coVerify(exactly = 1) { repo.sincronizar() }
    }

    @Test
    fun sinServidorMuestraAvisoYMantieneLaCopiaLocal() = runTest(mainRule.dispatcher) {
        enBd.value = listOf(existente)
        coEvery { repo.sincronizar() } throws IOException("sin red")

        val vm = crearViewModel()

        assertEquals(ConteoViewModel.MENSAJE_SIN_SERVIDOR, vm.uiState.value.errorServidor)
        assertEquals(listOf(existente), vm.registros.value)
        assertFalse(vm.uiState.value.sincronizando)
    }

    @Test
    fun registrarAccesoQuedaPendienteConLoSeleccionado() = runTest(mainRule.dispatcher) {
        val vm = crearViewModel()

        vm.onComproChange(true)
        vm.onSexoChange("Mujer")
        vm.onRangoEtarioChange("Adolescente")
        vm.registrarAcceso()

        val pendiente = vm.uiState.value.nuevosPendientes.single()
        assertTrue(pendiente.id < 0)
        assertTrue(pendiente.compro)
        assertEquals("Mujer", pendiente.sexo)
        assertEquals("Adolescente", pendiente.rangoEtario)
        assertTrue(vm.uiState.value.hayCambiosSinGuardar)
    }

    @Test
    fun guardarEnviaAlBackendYLimpiaPendientes() = runTest(mainRule.dispatcher) {
        coEvery { repo.agregar(any(), any(), any(), any(), any(), any(), any()) } returns 10L
        val vm = crearViewModel()

        vm.registrarAcceso()
        vm.guardarCambiosSesion()
        advanceUntilIdle()

        coVerify(exactly = 1) { repo.agregar(any(), any(), any(), any(), any(), any(), any()) }
        assertFalse(vm.uiState.value.hayCambiosSinGuardar)
        assertNull(vm.uiState.value.errorServidor)
    }

    @Test
    fun siElBackendFallaLosCambiosSiguenPendientes() = runTest(mainRule.dispatcher) {
        coEvery { repo.agregar(any(), any(), any(), any(), any(), any(), any()) } throws IOException("sin red")
        val vm = crearViewModel()

        vm.registrarAcceso()
        vm.guardarCambiosSesion()
        advanceUntilIdle()

        assertEquals(1, vm.uiState.value.nuevosPendientes.size)
        assertEquals(ConteoViewModel.MENSAJE_NO_GUARDADO, vm.uiState.value.errorServidor)
    }

    @Test
    fun corteAMitadDeGuardadoNoDuplicaAlReintentar() = runTest(mainRule.dispatcher) {
        var llamadas = 0
        coEvery { repo.agregar(any(), any(), any(), any(), any(), any(), any()) } answers {
            llamadas++
            if (llamadas == 2) throw IOException("se cortó") else 20L + llamadas
        }
        val vm = crearViewModel()

        vm.registrarAcceso()
        vm.registrarAcceso()
        vm.guardarCambiosSesion()
        advanceUntilIdle()

        // El primero llegó al servidor: solo el segundo queda para reintentar.
        assertEquals(1, vm.uiState.value.nuevosPendientes.size)

        vm.guardarCambiosSesion()
        advanceUntilIdle()

        assertEquals(3, llamadas)
        assertFalse(vm.uiState.value.hayCambiosSinGuardar)
    }

    @Test
    fun eliminarRegistroGuardadoLlamaAlBackend() = runTest(mainRule.dispatcher) {
        enBd.value = listOf(existente)
        coEvery { repo.eliminar(existente) } just Runs
        val vm = crearViewModel()

        vm.abrirModalEliminar(existente)
        vm.confirmarEliminacion()
        assertEquals(setOf(5L), vm.uiState.value.eliminadosPendientes)

        vm.guardarCambiosSesion()
        advanceUntilIdle()

        coVerify(exactly = 1) { repo.eliminar(existente) }
        assertTrue(vm.uiState.value.eliminadosPendientes.isEmpty())
    }

    @Test
    fun editarRegistroNuevoCambiaElPendienteSinIrAlBackend() = runTest(mainRule.dispatcher) {
        val vm = crearViewModel()
        vm.registrarAcceso()
        val temporal = vm.uiState.value.nuevosPendientes.single()

        vm.abrirModalEditar(temporal)
        vm.guardarEdicion(compro = true, sexo = "Otro", rangoEtario = "Tercera Edad")

        val editado = vm.uiState.value.nuevosPendientes.single()
        assertEquals("Otro", editado.sexo)
        assertEquals("Tercera Edad", editado.rangoEtario)
        assertNull(vm.uiState.value.registroEnEdicion)
        coVerify(exactly = 0) { repo.actualizar(any()) }
    }

    @Test
    fun finalizarTurnoSinServidorNoCierraElTurno() = runTest(mainRule.dispatcher) {
        coEvery { repo.agregar(any(), any(), any(), any(), any(), any(), any()) } throws IOException("sin red")
        val vm = crearViewModel()
        var cerrado = false

        vm.registrarAcceso()
        vm.mostrarResumenTurno(true)
        vm.confirmarFinalizarTurno { cerrado = true }
        advanceUntilIdle()

        assertFalse(cerrado)
        assertFalse(vm.uiState.value.mostrarResumenFinal)
        assertEquals(ConteoViewModel.MENSAJE_NO_GUARDADO, vm.uiState.value.errorServidor)
        assertEquals(1, vm.uiState.value.nuevosPendientes.size)
    }
}
