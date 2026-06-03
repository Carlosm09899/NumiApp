package com.carlos.numiapp

import org.junit.Test
import org.junit.Assert.*

class ExampleUnitTest {
    @Test
    fun armarNumero_desdeTresCifras() {
        val cifras = listOf(0, 0, 0, 1, 2, 3)

        assertEquals(123, armarNumeroDesdeCifras(cifras, modoSeisCifras = false))
    }

    @Test
    fun calcularRacha_conGraciaDeUnDia() {
        val hoy = 100L
        val diasConActividad = setOf(99L, 98L, 97L)

        assertEquals(3, calcularRachaConGracia(diasConActividad, hoy))
    }

    @Test
    fun calcularRacha_sinActividadDevuelveCero() {
        val hoy = 100L
        val diasConActividad = emptySet<Long>()

        assertEquals(0, calcularRachaConGracia(diasConActividad, hoy))
    }
}