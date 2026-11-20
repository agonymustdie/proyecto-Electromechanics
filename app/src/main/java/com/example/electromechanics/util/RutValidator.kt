package com.example.electromechanics.util

object RutValidator {

    fun validarRut(rut: String): Boolean {
        val rutLimpio = rut
            .replace(".", "")
            .replace("-", "")
            .replace(" ", "")
            .uppercase()

        if (!rutLimpio.matches(Regex("^[0-9]{2,8}[0-9K]$"))) {
            return false
        }

        val cuerpo = rutLimpio.dropLast(1)
        val digitoVerificador = rutLimpio.last()

        if (cuerpo.toLong() == 0L) {
            return false
        }

        var suma = 0
        var multiplicador = 2

        for (digito in cuerpo.reversed()) {
            suma += digito.digitToInt() * multiplicador

            multiplicador++

            if (multiplicador > 7) {
                multiplicador = 2
            }
        }

        val resultado = 11 - (suma % 11)

        val digitoEsperado = when (resultado) {
            11 -> '0'
            10 -> 'K'
            else -> resultado.digitToChar()
        }

        return digitoVerificador == digitoEsperado
    }
}
