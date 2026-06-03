package com.carlos.numiapp

object ConversorLetras {
    private val unidades = listOf("", "uno", "dos", "tres", "cuatro", "cinco", "seis", "siete", "ocho", "nueve")
    private val decenas = listOf("", "diez", "veinte", "treinta", "cuarenta", "cincuenta", "sesenta", "setenta", "ochenta", "noventa")
    private val especiales = listOf("diez", "once", "doce", "trece", "catorce", "quince", "dieciséis", "diecisiete", "dieciocho", "diecinueve")
    private val centenas = listOf("", "ciento", "doscientos", "trescientos", "cuatrocientos", "quinientos", "seiscientos", "setecientos", "ochocientos", "novecientos")

    fun traducir(n: Int): String {
        if (n == 0) return "cero"
        if (n == 100) return "cien"

        val miles = n / 1000
        val resto = n % 1000

        // 1. Lógica para los MILES
        val parteMiles = when {
            miles == 0 -> ""
            miles == 1 -> "mil "
            miles == 100 -> "cien mil "
            else -> {
                var t = traducirTresCifras(miles)
                // REGLA DE ORO: Si termina en "uno", cambiar por "un" para los miles
                if (t.endsWith("uno")) {
                    t = t.substring(0, t.length - 1)
                }
                "$t mil "
            }
        }

        // 2. Lógica para el RESTO (Unidades)
        val parteResto = if (resto == 100) "cien" else traducirTresCifras(resto)

        return (parteMiles + parteResto).trim()
    }

    private fun traducirTresCifras(n: Int): String {
        if (n == 0) return ""
        if (n == 100) return "cien"

        val c = n / 100
        val d = (n % 100) / 10
        val u = n % 10

        var res = centenas[c] + " "

        if (d == 1) {
            res += especiales[u]
        } else {
            if (d > 0) res += decenas[d]
            if (d > 1 && u > 0) res += " y "
            if (u > 0) res += unidades[u]
        }

        return res.trim()
    }
}