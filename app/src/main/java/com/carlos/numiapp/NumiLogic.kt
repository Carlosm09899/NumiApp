package com.carlos.numiapp

import java.util.Calendar

internal const val DAY_MILLIS = 86_400_000L

internal fun armarNumeroDesdeCifras(cifras: List<Int>, modoSeisCifras: Boolean): Int {
    val rango = if (modoSeisCifras) 0..5 else 3..5
    return rango.fold(0) { acc, i -> (acc * 10) + cifras[i] }
}

internal fun calcularRachaConGracia(diasConActividad: Set<Long>, hoyBucket: Long): Int {
    if (diasConActividad.isEmpty()) return 0

    val inicio = when {
        diasConActividad.contains(hoyBucket) -> hoyBucket
        diasConActividad.contains(hoyBucket - 1) -> hoyBucket - 1
        else -> return 0
    }

    var racha = 0
    var dia = inicio
    while (diasConActividad.contains(dia)) {
        racha++
        dia--
    }
    return racha
}

internal fun etiquetasUltimos7Dias(): List<String> {
    // Orden fijo: Domingo, Lunes, Martes, Miércoles, Jueves, Viernes, Sábado
    return listOf("Do", "Lu", "Ma", "Mi", "Ju", "Vi", "Sa")
}

internal fun inicioSemanaBucketActual(nowMillis: Long = System.currentTimeMillis()): Long {
    val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
    val diaSemana = cal.get(Calendar.DAY_OF_WEEK) // Domingo=1 ... Sábado=7
    val hoyBucket = nowMillis / DAY_MILLIS
    return hoyBucket - (diaSemana - Calendar.SUNDAY)
}

internal fun indiceDiaSemanaActual(nowMillis: Long = System.currentTimeMillis()): Int {
    val cal = Calendar.getInstance().apply { timeInMillis = nowMillis }
    return cal.get(Calendar.DAY_OF_WEEK) - 1 // Domingo=0 ... Sábado=6
}
