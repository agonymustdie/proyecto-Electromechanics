package com.example.electromechanics.util

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RutValidatorTest {

    @Test
    fun rutValido() {
        assertTrue(RutValidator.validarRut("12.345.678-5"))
    }

    @Test
    fun rutInvalido() {
        assertFalse(RutValidator.validarRut("12.345.678-9"))
    }

    @Test
    fun rutVacio() {
        assertFalse(RutValidator.validarRut(""))
    }

    @Test
    fun rutSinPuntos() {
        assertTrue(RutValidator.validarRut("12345678-5"))
    }

    @Test
    fun rutSinGuion() {
        assertTrue(RutValidator.validarRut("123456785"))
    }

    @Test
    fun rutConEspacios() {
        assertTrue(RutValidator.validarRut(" 12.345.678-5 "))
    }

    @Test
    fun rutConLetraK() {
        assertTrue(RutValidator.validarRut("12.345.670-K"))
    }

    @Test
    fun rutConKMinuscula() {
        assertTrue(RutValidator.validarRut("12.345.670-k"))
    }

    @Test
    fun rutConDigitoCero() {
        assertTrue(RutValidator.validarRut("12.345.675-0"))
    }

    @Test
    fun rutConCaracteresInvalidos() {
        assertFalse(RutValidator.validarRut("abcdef"))
    }

    @Test
    fun rutConCuerpoCero() {
        assertFalse(RutValidator.validarRut("00-0"))
    }

    @Test
    fun rutDemasiadoLargo() {
        assertFalse(RutValidator.validarRut("123456789-5"))
    }
}