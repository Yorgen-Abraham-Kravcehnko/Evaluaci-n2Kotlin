package com.example.ev2rinconsur

import com.example.ev2rinconsur.data.datastore.SessionManager
import com.example.ev2rinconsur.data.local.user.UserEntity
import com.example.ev2rinconsur.data.repository.UserRepository
import com.example.ev2rinconsur.ui.viewmodel.AuthViewModel
import com.example.ev2rinconsur.ui.viewmodel.SessionStatus
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import io.mockk.Runs
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

/**
 * Pruebas de AuthViewModel con dependencias simuladas (MockK):
 * no hay base de datos ni DataStore reales, solo el comportamiento del ViewModel.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class AuthViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repository: UserRepository = mockk()
    private val session: SessionManager = mockk()

    private val usuario = UserEntity(
        id = 7L,
        name = "Camila Rojas",
        rut = "12345678-5",
        email = "camila.rojas@rinconsur.cl",
        rol = "Operador de Acceso",
        password = "hash"
    )

    @Before
    fun preparar() {
        coEvery { session.guardarSesion(any()) } just Runs
        coEvery { session.cerrarSesion() } just Runs
    }

    private fun crearViewModel(idGuardado: Long?): AuthViewModel {
        coEvery { session.obtenerUserId() } returns idGuardado
        return AuthViewModel(repository, session)
    }

    @Test
    fun sesionGuardadaConUsuarioExistenteQuedaLogueado() = runTest(mainRule.dispatcher) {
        coEvery { repository.getById(7L) } returns usuario

        val vm = crearViewModel(idGuardado = 7L)
        advanceUntilIdle()

        assertEquals(SessionStatus.LOGGED_IN, vm.session.value)
        assertEquals("Camila Rojas", vm.currentUser.value.name)
    }

    @Test
    fun sinSesionGuardadaQuedaDeslogueado() = runTest(mainRule.dispatcher) {
        val vm = crearViewModel(idGuardado = null)
        advanceUntilIdle()

        assertEquals(SessionStatus.LOGGED_OUT, vm.session.value)
        coVerify(exactly = 0) { session.cerrarSesion() }
    }

    @Test
    fun sesionDeUsuarioBorradoSeLimpia() = runTest(mainRule.dispatcher) {
        coEvery { repository.getById(99L) } returns null

        val vm = crearViewModel(idGuardado = 99L)
        advanceUntilIdle()

        assertEquals(SessionStatus.LOGGED_OUT, vm.session.value)
        coVerify(exactly = 1) { session.cerrarSesion() }
    }

    @Test
    fun correoSinDominioCorporativoBloqueaElLogin() = runTest(mainRule.dispatcher) {
        val vm = crearViewModel(idGuardado = null)
        advanceUntilIdle()

        vm.onLoginEmailChange("camila@gmail.com")
        vm.onLoginPassChange("Rincon#2026")

        assertNotNull(vm.login.value.emailError)
        assertFalse(vm.login.value.canSubmit)
    }

    @Test
    fun loginCorrectoGuardaSesionYMarcaExito() = runTest(mainRule.dispatcher) {
        coEvery { repository.login("camila.rojas@rinconsur.cl", "Rincon#2026") } returns Result.success(usuario)
        val vm = crearViewModel(idGuardado = null)
        advanceUntilIdle()

        vm.onLoginEmailChange("camila.rojas@rinconsur.cl")
        vm.onLoginPassChange("Rincon#2026")
        vm.submitLogin()
        advanceUntilIdle()

        assertTrue(vm.login.value.success)
        assertEquals(SessionStatus.LOGGED_IN, vm.session.value)
        coVerify(exactly = 1) { session.guardarSesion(7L) }
    }

    @Test
    fun loginIncorrectoMuestraErrorYNoGuardaSesion() = runTest(mainRule.dispatcher) {
        coEvery { repository.login(any(), any()) } returns
            Result.failure(IllegalArgumentException("Credenciales inválidas"))
        val vm = crearViewModel(idGuardado = null)
        advanceUntilIdle()

        vm.onLoginEmailChange("camila.rojas@rinconsur.cl")
        vm.onLoginPassChange("Equivocada#1")
        vm.submitLogin()
        advanceUntilIdle()

        assertFalse(vm.login.value.success)
        assertEquals("Credenciales inválidas", vm.login.value.errorMsg)
        coVerify(exactly = 0) { session.guardarSesion(any()) }
    }

    @Test
    fun contrasenasDistintasBloqueanElRegistro() = runTest(mainRule.dispatcher) {
        val vm = crearViewModel(idGuardado = null)
        advanceUntilIdle()

        vm.onNameChange("Camila Rojas")
        vm.onRutChange("12.345.678-5")
        vm.onRegisterEmailChange("camila.rojas@rinconsur.cl")
        vm.onRegisterPassChange("Rincon#2026")
        vm.onConfirmChange("Rincon#2025")

        assertEquals("Las contraseñas no coinciden", vm.register.value.confirmError)
        assertFalse(vm.register.value.canSubmit)
    }

    @Test
    fun registroConCorreoDuplicadoMuestraElError() = runTest(mainRule.dispatcher) {
        coEvery { repository.register(any(), any(), any(), any(), any()) } returns
            Result.failure(IllegalStateException("El correo ya está registrado"))
        val vm = crearViewModel(idGuardado = null)
        advanceUntilIdle()

        vm.onNameChange("Camila Rojas")
        vm.onRutChange("12.345.678-5")
        vm.onRegisterEmailChange("camila.rojas@rinconsur.cl")
        vm.onRegisterPassChange("Rincon#2026")
        vm.onConfirmChange("Rincon#2026")
        assertTrue(vm.register.value.canSubmit)

        vm.submitRegister()
        advanceUntilIdle()

        assertFalse(vm.register.value.success)
        assertEquals("El correo ya está registrado", vm.register.value.errorMsg)
    }

    @Test
    fun logoutCierraSesionYAvisa() = runTest(mainRule.dispatcher) {
        coEvery { repository.getById(7L) } returns usuario
        val vm = crearViewModel(idGuardado = 7L)
        advanceUntilIdle()
        var avisado = false

        vm.logout { avisado = true }
        advanceUntilIdle()

        assertEquals(SessionStatus.LOGGED_OUT, vm.session.value)
        assertTrue(avisado)
        assertNull(vm.login.value.errorMsg)
        coVerify(exactly = 1) { session.cerrarSesion() }
    }
}
