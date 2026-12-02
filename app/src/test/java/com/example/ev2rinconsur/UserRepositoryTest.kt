package com.example.ev2rinconsur

import com.example.ev2rinconsur.data.local.database.AppDatabase
import com.example.ev2rinconsur.data.local.user.UserDao
import com.example.ev2rinconsur.data.local.user.UserEntity
import com.example.ev2rinconsur.data.repository.UserRepository
import com.example.ev2rinconsur.domain.validation.PasswordHasher
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

class UserRepositoryTest {

    private lateinit var userDao: UserDao
    private lateinit var repository: UserRepository

    @Before
    fun setUp() {
        userDao = mockk(relaxed = true)
        coEvery { userDao.count() } returns 2
        repository = UserRepository(userDao)
    }

    @Test
    fun loginExitosoNormalizaCorreoYVerificaHash() = runTest {
        val salt = PasswordHasher.generateSalt()
        val hash = PasswordHasher.hash("Password123!", salt)
        val usuario = UserEntity(
            id = 1L,
            name = "Sebastián Curi",
            rut = "19876543-0",
            email = "colaborador@rinconsur.cl",
            rol = "Operador de Acceso",
            password = hash,
            salt = salt
        )
        coEvery { userDao.getByEmail("colaborador@rinconsur.cl") } returns usuario

        val resultado = repository.login("  Colaborador@RinconSur.CL ", "Password123!")

        assertTrue(resultado.isSuccess)
        assertEquals(usuario, resultado.getOrNull())
    }

    @Test
    fun loginFallaConContrasenaIncorrecta() = runTest {
        val salt = PasswordHasher.generateSalt()
        val usuario = UserEntity(
            id = 1L,
            name = "Sebastián Curi",
            rut = "19876543-0",
            email = "colaborador@rinconsur.cl",
            rol = "Operador de Acceso",
            password = PasswordHasher.hash("Password123!", salt),
            salt = salt
        )
        coEvery { userDao.getByEmail("colaborador@rinconsur.cl") } returns usuario

        val resultado = repository.login("colaborador@rinconsur.cl", "Incorrecta1!")

        assertTrue(resultado.isFailure)
        assertEquals("Credenciales inválidas", resultado.exceptionOrNull()?.message)
    }

    @Test
    fun loginFallaCuandoUsuarioNoExiste() = runTest {
        coEvery { userDao.getByEmail("noexiste@rinconsur.cl") } returns null

        val resultado = repository.login("noexiste@rinconsur.cl", "Password123!")

        assertTrue(resultado.isFailure)
    }

    @Test
    fun loginSiTablaVaciaInsertaUsuariosSemillaHasheados() = runTest {
        coEvery { userDao.count() } returns 0
        coEvery { userDao.getByEmail(any()) } returns null
        coEvery { userDao.insert(any()) } returns 1L

        repository.login("x@rinconsur.cl", "Password123!")

        coVerify(exactly = AppDatabase.seedUsersList().size) { userDao.insert(any()) }
    }

    @Test
    fun registerExitosoNormalizaDatosYEncriptaClave() = runTest {
        val capturado = slot<UserEntity>()
        coEvery { userDao.getByEmail("nuevo@rinconsur.cl") } returns null
        coEvery { userDao.getByRut("12345678-5") } returns null
        coEvery { userDao.insert(capture(capturado)) } returns 10L

        val resultado = repository.register(
            name = "Ana Soto",
            rut = " 12.345.678-5 ",
            email = " Nuevo@RinconSur.CL ",
            rol = "Operador de Acceso",
            password = "Password123!"
        )

        assertTrue(resultado.isSuccess)
        assertEquals(10L, resultado.getOrNull())
        assertEquals("nuevo@rinconsur.cl", capturado.captured.email)
        assertEquals("12345678-5", capturado.captured.rut)
        assertNotEquals("Password123!", capturado.captured.password)
        assertTrue(PasswordHasher.verify("Password123!", capturado.captured.salt, capturado.captured.password))
    }

    @Test
    fun registerFallaSiCorreoYaExiste() = runTest {
        val existente = UserEntity(1L, "Ana", "12345678-5", "ana@rinconsur.cl", "Operador", "h", "s")
        coEvery { userDao.getByEmail("ana@rinconsur.cl") } returns existente

        val resultado = repository.register("Ana", "19876543-0", "ana@rinconsur.cl", "Operador", "Password123!")

        assertTrue(resultado.isFailure)
        assertEquals("El correo ya está registrado", resultado.exceptionOrNull()?.message)
        coVerify(exactly = 0) { userDao.insert(any()) }
    }

    @Test
    fun registerFallaSiRutYaExiste() = runTest {
        val existente = UserEntity(1L, "Ana", "12345678-5", "otra@rinconsur.cl", "Operador", "h", "s")
        coEvery { userDao.getByEmail("nueva@rinconsur.cl") } returns null
        coEvery { userDao.getByRut("12345678-5") } returns existente

        val resultado = repository.register("Ana", "12.345.678-5", "nueva@rinconsur.cl", "Operador", "Password123!")

        assertTrue(resultado.isFailure)
        assertEquals("El RUT ya está registrado", resultado.exceptionOrNull()?.message)
        coVerify(exactly = 0) { userDao.insert(any()) }
    }

    @Test
    fun getByIdYActualizarFotoDeleganAlDao() = runTest {
        coEvery { userDao.getById(99L) } returns null

        assertNull(repository.getById(99L))

        repository.actualizarFoto(1L, "/data/foto_1.jpg")
        coVerify(exactly = 1) { userDao.updateFoto(1L, "/data/foto_1.jpg") }
    }
}
