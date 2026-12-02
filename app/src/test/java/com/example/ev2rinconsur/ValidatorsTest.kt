package com.example.ev2rinconsur

import com.example.ev2rinconsur.domain.validation.normalizeRut
import com.example.ev2rinconsur.domain.validation.validateConfirm
import com.example.ev2rinconsur.domain.validation.validateNameLettersOnly
import com.example.ev2rinconsur.domain.validation.validateStrongPassword
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ValidatorsTest {

    @Test
    fun nombreValidoConTildesYEne() {
        assertNull(validateNameLettersOnly("Sebastián Núñez"))
    }

    @Test
    fun nombreVacioRechazado() {
        assertEquals("El nombre es obligatorio", validateNameLettersOnly("   "))
    }

    @Test
    fun nombreConNumerosRechazado() {
        assertEquals("Solo letras y espacios", validateNameLettersOnly("Juan123"))
    }

    @Test
    fun normalizeRutLimpiaPuntosYMayusculas() {
        assertEquals("10000013-K", normalizeRut(" 10.000.013-k "))
    }

    @Test
    fun claveFuerteValida() {
        assertNull(validateStrongPassword("Password123!"))
    }

    @Test
    fun claveVaciaRechazada() {
        assertEquals("La contraseña es obligatoria", validateStrongPassword(""))
    }

    @Test
    fun claveCortaRechazada() {
        assertEquals("Mínimo 8 caracteres", validateStrongPassword("Ab1!"))
    }

    @Test
    fun claveSinMayusculaRechazada() {
        assertEquals("Debe incluir una mayúscula", validateStrongPassword("password123!"))
    }

    @Test
    fun claveSinMinusculaRechazada() {
        assertEquals("Debe incluir una minúscula", validateStrongPassword("PASSWORD123!"))
    }

    @Test
    fun claveSinNumeroRechazada() {
        assertEquals("Debe incluir un número", validateStrongPassword("Password!"))
    }

    @Test
    fun claveSinSimboloRechazada() {
        assertEquals("Debe incluir un símbolo", validateStrongPassword("Password123"))
    }

    @Test
    fun claveConEspaciosRechazada() {
        assertEquals("No debe contener espacios", validateStrongPassword("Pass word1!"))
    }

    @Test
    fun confirmacionVaciaRechazada() {
        assertEquals("Confirma tu contraseña", validateConfirm("Password123!", ""))
    }

    @Test
    fun confirmacionDistintaRechazada() {
        assertEquals("Las contraseñas no coinciden", validateConfirm("Password123!", "Otra123!"))
    }

    @Test
    fun confirmacionCoincidenteValida() {
        assertNull(validateConfirm("Password123!", "Password123!"))
    }
}
