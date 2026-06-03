package com.carlos.numiapp

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch



// Modelos integrados
data class LogroData(val titulo: String, val descripcion: String, val desbloqueado: Boolean, val icono: ImageVector)
data class ItemVenta(
    val nombre: String,
    val precio: Int,
    val icono: ImageVector,
    val color: Color,
    val descripcion: String = ""
)

class FabricaViewModel(private val dao: UserStatsDao) : ViewModel() {

    val statsActuales: StateFlow<UserStats?> = dao.getUserStats()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    // --- ESTADOS DE LA FÁBRICA ---
    var modoSeisCifras by mutableStateOf(false)
    val cifras = mutableStateListOf(0, 0, 0, 0, 0, 0) // [CM, DM, UM, C, D, U]

    // Evitar que el Easter Egg se dispare 100 veces por segundo
    private var lastEasterEggTriggered: String = ""

    fun cambiarCifra(i: Int) {
        cifras[i] = (cifras[i] + 1) % 10
        // Cada que cambia el número, checamos patrones
        verificarPatronesNumicos()
    }

    // --- LÓGICA DE RETOS ---
    var enReto by mutableStateOf(false)
    var retoSeleccionado by mutableStateOf("")
    var numeroObjetivo by mutableIntStateOf(0)
    var operacionTexto by mutableStateOf("")
    var instruccionReto by mutableStateOf("")
    var mensajeResultado by mutableStateOf("")
    var retoCompletado by mutableStateOf(false)

    // Animación y premios
    var mostrarAnimacionMonedas by mutableStateOf(false)
    var montoAnimacion by mutableIntStateOf(0)

    // Fix velocidad
    var tiempoRestante by mutableIntStateOf(0)
    private var temporizadorVelocidadJob: Job? = null

    val listaRetos = listOf("Sumas", "Restas", "Multiplicación", "División", "Series", "Conteo", "Mayor/Menor", "Escritura", "Auditivo", "Velocidad")

    // --- RECOMPENSAS AJUSTADAS (5, 50) ---
    fun recompensaEscuchar(texto: String, onHablar: (String) -> Unit) {
        onHablar(texto)
        actualizarProgresoUsuario(xpGanada = 2f, monedasGanadas = 5) // +5 Monedas por Escuchar
        dispararAnimacion(5)
    }

    fun seleccionarReto(nombre: String) {
        val tipo = nombre.uppercase()
        retoSeleccionado = tipo
        enReto = true
        mensajeResultado = ""
        retoCompletado = false
        temporizadorVelocidadJob?.cancel()
        tiempoRestante = 0

        val max = if (modoSeisCifras) 999999 else 999
        val min = if (modoSeisCifras) 100000 else 100

        when (tipo) {
            "SUMAS" -> {
                val a = (min / 2..max / 2).random()
                val b = (min / 2..max / 2).random()
                numeroObjetivo = a + b
                operacionTexto = "$a + $b"
                instruccionReto = "Haz la suma y arma el resultado "
            }
            "RESTAS" -> {
                val a = (min..max).random()
                val b = (1..a).random() // b nunca será mayor que a para evitar negativos
                numeroObjetivo = a - b
                operacionTexto = "$a - $b"
                instruccionReto = "Haz la resta y arma el resultado "
            }
            "MULTIPLICACIÓN" -> {
                // Ajustamos para que el resultado no se pase de 6 cifras
                val a = if (modoSeisCifras) (100..1000).random() else (2..50).random()
                val b = (2..9).random()
                numeroObjetivo = a * b
                operacionTexto = "$a x $b"
                instruccionReto = "Haz la multiplicación y arma el resultado ✖"
            }
            "DIVISIÓN" -> {
                // Generamos al revés para asegurar división exacta
                val divisor = (2..12).random()
                val cociente = if (modoSeisCifras) (10000..80000).random() else (10..80).random()
                val dividendo = cociente * divisor
                numeroObjetivo = cociente
                operacionTexto = "$dividendo ÷ $divisor"
                instruccionReto = "Haz la división y arma el resultado "
            }
            "SERIES" -> {
                val inicio = (1..50).random()
                val paso = (2..10).random()
                val n1 = inicio
                val n2 = inicio + paso
                val n3 = inicio + (paso * 2)
                numeroObjetivo = inicio + (paso * 3)
                operacionTexto = "$n1, $n2, $n3, ?"
                instruccionReto = "Sigue la secuencia y completa el que falta "
            }
            "CONTEO" -> {
                numeroObjetivo = (1..15).random()
                // Generamos puntos visuales (Easter egg visual)
                operacionTexto = "● ".repeat(numeroObjetivo)
                instruccionReto = "Cuenta los puntitos y pon el total "
            }
            "MAYOR/MENOR" -> {
                val a = (min..max).random()
                var b = (min..max).random()
                while (a == b) b = (min..max).random()

                val pedirMayor = listOf(true, false).random()
                numeroObjetivo = if (pedirMayor) maxOf(a, b) else minOf(a, b)
                operacionTexto = if (pedirMayor) "¿CUÁL ES MÁS GRANDE? $a o $b" else "¿CUÁL ES MÁS CHIQUITO? $a o $b"
                instruccionReto = if (pedirMayor) "Arma el número más grande " else "Arma el número más chiquito "
            }
            "ESCRITURA" -> {
                numeroObjetivo = (min..max).random()
                operacionTexto = "$numeroObjetivo" // Aquí sí se muestra el número
                instruccionReto = "Arma el número con los bloques "
            }
            "AUDITIVO" -> {
                numeroObjetivo = (min..max).random()
                operacionTexto = "🔊🔊🔊"
                instruccionReto = "Escucha con atención y ármalo "
            }
            "VELOCIDAD" -> {
                numeroObjetivo = (min..max).random()
                operacionTexto = "¡RÁPIDO! ➔ $numeroObjetivo"
                instruccionReto = "¡Tienes 10 segundos! "
                iniciarTemporizadorVelocidad()
            }
        }
    }

    fun verificarReto(onResultado: (Boolean) -> Unit) {
        val armado = numeroArmadoActual()
        val esCorrecto = armado == numeroObjetivo

        if (esCorrecto) {
            temporizadorVelocidadJob?.cancel()
            mensajeResultado = "¡EXCELENTE! +50 🪙"
            retoCompletado = true
            viewModelScope.launch {
                actualizarProgresoUsuario(xpGanada = 50f, monedasGanadas = 50)
                dao.registrarRetoCompletado(RetoEntity(fecha = System.currentTimeMillis(), tipo = retoSeleccionado))
                delay(1500)
                enReto = false
            }
            dispararAnimacion(50)
        } else {
            mensajeResultado = if (retoSeleccionado == "VELOCIDAD" && tiempoRestante <= 0) {
                "¡TIEMPO AGOTADO! ⏰"
            } else {
                "¡UPS! INTÉNTALO DE NUEVO ❌"
            }
            retoCompletado = false
        }

        // --- AQUÍ SE MANDA LA SEÑAL DEL SONIDO ---
        onResultado(esCorrecto)
    }

    private fun numeroArmadoActual(): Int {
        return armarNumeroDesdeCifras(cifras, modoSeisCifras)
    }

    fun cancelarReto() {
        temporizadorVelocidadJob?.cancel()
        tiempoRestante = 0
        enReto = false
    }

    fun obtenerNumeroObjetivoEnPalabras(): String = if (numeroObjetivo == 0) "cero" else convertir(numeroObjetivo).trim()

    private fun iniciarTemporizadorVelocidad() {
        temporizadorVelocidadJob?.cancel()
        tiempoRestante = 10
        temporizadorVelocidadJob = viewModelScope.launch {
            while (tiempoRestante > 0 && enReto && retoSeleccionado == "VELOCIDAD" && !retoCompletado) {
                delay(1000)
                tiempoRestante--
            }
            if (tiempoRestante <= 0 && enReto && retoSeleccionado == "VELOCIDAD" && !retoCompletado) {
                mensajeResultado = "¡TIEMPO AGOTADO! ⏰"
                retoCompletado = false
                // Se mantiene enReto = true para que el usuario vea el resultado y decida salir/reintentar.
            }
        }
    }


    // --- NUEVO DETECTOR DE EASTER EGGS (NÚMEROS REPETIDOS) ---
    private fun verificarPatronesNumicos() {
        // Obtenemos el número visible como string
        val numberString = if (modoSeisCifras) {
            cifras.joinToString("")
        } else {
            cifras.subList(3, 6).joinToString("")
        }

        // Checamos si el número se repite (ej: 666 o 777,777)
        // Patrón: (\d)\1{2,} matches digits repeated 3+ times (666 or 666666)
        val regex = Regex("""(\d)\1{2,}""")
        if (regex.matches(numberString)) {
            // Evitar '000' si es en 3 cifras
            if (!modoSeisCifras && numberString == "000") return
            if (modoSeisCifras && numberString == "000000") return

            // Disparar solo si no lo hemos disparado para este número específico
            if (numberString != lastEasterEggTriggered) {
                lastEasterEggTriggered = numberString
                triggerRepeatingNumberEasterEgg()
            }
        } else {
            // Si el patrón se rompe, reseteamos el 'último triggered' para que pueda volver a ganar
            lastEasterEggTriggered = ""
        }
    }

    private fun triggerRepeatingNumberEasterEgg() {
        actualizarProgresoUsuario(xpGanada = 100f, monedasGanadas = 700) // +700 Monedas por Easter Egg
        dispararAnimacion(700)
    }

    // --- ANIMACIONES Y ESTADÍSTICAS ---
    private fun dispararAnimacion(monto: Int) {
        montoAnimacion = monto
        mostrarAnimacionMonedas = true
        // Eldelay y delay son Coroutines
        viewModelScope.launch { delay(1500); mostrarAnimacionMonedas = false }
    }

    private fun actualizarProgresoUsuario(xpGanada: Float, monedasGanadas: Int) = viewModelScope.launch {
        val actual = statsActuales.value ?: dao.getUserStatsOnce() ?: UserStats(nombre = "Carlos")
        dao.saveStats(actual.copy(xp = actual.xp + xpGanada, numicoins = actual.numicoins + monedasGanadas))
    }

    val nivelActual: Int get() = ((statsActuales.value?.xp ?: 0f) / 100).toInt() + 1
    val progresoNivel: Float get() = ((statsActuales.value?.xp ?: 0f) % 100) / 100f
    val datosSemana: StateFlow<List<Float>> = dao.getConteoRetosSemanales(System.currentTimeMillis() - (6 * DAY_MILLIS))
        .map { lista ->
            val inicioSemana = inicioSemanaBucketActual()
            val finSemana = inicioSemana + 6
            val porDia = lista.associate { it.dayBucket to it.total.toFloat() }
            (inicioSemana..finSemana).map { bucket -> porDia[bucket] ?: 0f }
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), List(7) { 0f })

    val rachaActual: StateFlow<Int> = dao.getDiasConActividadDesc()
        .map { dias ->
            val hoyBucket = System.currentTimeMillis() / DAY_MILLIS
            calcularRachaConGracia(dias.toSet(), hoyBucket)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val retosTotales: StateFlow<Int> = dao.getTotalRetosCompletados()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val retosHoy: StateFlow<Int> = dao.getTotalRetosDesde((System.currentTimeMillis() / DAY_MILLIS) * DAY_MILLIS)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)


    // --- TRADUCTOR Y ESTÉTICA ---
    fun obtenerNumeroEnPalabras(): String {
        val num = armarNumeroDesdeCifras(cifras, modoSeisCifras)
        return if (num == 0) "cero" else convertir(num).trim()
    }

    private fun convertir(n: Int): String {
        val unidades = listOf("", "uno", "dos", "tres", "cuatro", "cinco", "seis", "siete", "ocho", "nueve")
        val especiales = listOf("diez", "once", "doce", "trece", "catorce", "quince", "dieciséis", "diecisiete", "dieciocho", "diecinueve")
        val decenas = listOf("", "", "veinte", "treinta", "cuarenta", "cincuenta", "sesenta", "setenta", "ochenta", "noventa")
        val centenas = listOf("", "cien", "doscientos", "trescientos", "cuatrocientos", "quinientos", "seiscientos", "setecientos", "ochocientos", "novecientos")
        return when {
            n < 10 -> unidades[n]
            n < 20 -> especiales[n - 10]
            n < 30 -> if (n == 20) "veinte" else "veinti" + convertir(n % 10)
            n < 100 -> decenas[n / 10] + (if (n % 10 > 0) " y " + convertir(n % 10) else "")
            n == 100 -> "cien"
            n < 1000 -> if (n / 100 == 1) "cien ${convertir(n % 100)}" else centenas[n / 100] + " " + convertir(n % 100)
            n < 1000000 -> {
                val miles = n / 1000
                val resto = n % 1000
                val prefijo = if (miles == 1) "mil" else "${convertir(miles)} mil"
                if (resto == 0) prefijo else "$prefijo ${convertir(resto)}"
            }
            else -> "Número muy grande"
        }
    }

    fun obtenerColorCifra(etiqueta: String): Color {
        return when (etiqueta) {
            "CM" -> Color(0xFFE040FB); "DM" -> Color(0xFFFFD700); "UM" -> Color(0xFF00E5FF)
            "C"  -> Color(0xFF448AFF); "D"  -> Color(0xFF76FF03); "U"  -> Color(0xFFFF5252)
            else -> Color.White
        }
    }

    val colorSkinActual: Color
        get() = when (normalizarNombreSkin(statsActuales.value?.skinEquipada)) {
            "Noche Neón" -> Color(0xFFBB86FC)
            "Edición Dorada" -> Color(0xFFFFD700)
            "Rojo Cibernético" -> Color(0xFFFF4500)
            "Azul Océano" -> Color(0xFF42A5F5)
            "Brillo Menta" -> Color(0xFF69F0AE)
            "Destello Solar" -> Color(0xFFFFA726)
            "Pulso Violeta" -> Color(0xFF7C4DFF)
            "Clásico" -> Color(0xFFBDBDBD)
            else -> Color(0xFFBB86FC)
        }

    val skinsTienda = listOf(
        ItemVenta("Noche Neón", 0, Icons.Default.Star, Color(0xFFBB86FC), "Estilo inicial con brillo neón."),
        ItemVenta("Edición Dorada", 250, Icons.Default.EmojiEvents, Color(0xFFFFD700), "Acabado dorado que luce mucho."),
        ItemVenta("Rojo Cibernético", 400, Icons.Default.LocalFireDepartment, Color(0xFFFF4500), "Estilo rojo con vibra futurista."),
        ItemVenta("Azul Océano", 350, Icons.Default.Water, Color(0xFF42A5F5), "Tema azul suave y tranquilo."),
        ItemVenta("Brillo Menta", 350, Icons.Default.Favorite, Color(0xFF69F0AE), "Brillo verde menta."),
        ItemVenta("Destello Solar", 500, Icons.Default.WbSunny, Color(0xFFFFA726), "Estilo cálido y muy brillante."),
        ItemVenta("Pulso Violeta", 450, Icons.Default.Bolt, Color(0xFF7C4DFF), "Pulso violeta intenso."),
        ItemVenta("Clásico", 200, Icons.Default.Palette, Color(0xFFBDBDBD), "Estilo sencillo y bonito.")
    )

    // --- FUNCIONES PARA EL PERFIL ---
    fun obtenerLogros(): List<LogroData> = listOf(
        LogroData("Contador Pro", "Llegaste al nivel 7", nivelActual >= 7, Icons.Default.Star),
        LogroData("Ahorrador", "Juntaste 1000 monedas", (statsActuales.value?.numicoins ?: 0) >= 1000, Icons.Default.ThumbUp)
    )

    fun resetearTodo() = viewModelScope.launch {
        dao.resetearProgreso()
    }

    fun manejarAccionTienda(item: ItemVenta) = viewModelScope.launch {
         val actual = statsActuales.value ?: dao.getUserStatsOnce() ?: UserStats(nombre = "Carlos")
          if (normalizarNombreSkin(actual.skinEquipada) == normalizarNombreSkin(item.nombre)) return@launch
         if (actual.numicoins >= item.precio) {
            dao.saveStats(
                actual.copy(
                    numicoins = actual.numicoins - item.precio,
                    skinEquipada = item.nombre
                )
            )
         }
     }

    private fun normalizarNombreSkin(nombre: String?): String {
        return when (nombre) {
            "Neon Night" -> "Noche Neón"
            "Gold Edition" -> "Edición Dorada"
            "Cyber Red" -> "Rojo Cibernético"
            "Ocean Blue" -> "Azul Océano"
            "Mint Glow" -> "Brillo Menta"
            "Solar Flare" -> "Destello Solar"
            "Violet Pulse" -> "Pulso Violeta"
            "Mono Classic" -> "Clásico"
            else -> nombre ?: ""
        }
    }

    fun skinEquipada(nombre: String): Boolean = normalizarNombreSkin(statsActuales.value?.skinEquipada) == normalizarNombreSkin(nombre)

    fun coincidenSkins(nombreA: String?, nombreB: String?): Boolean {
        return normalizarNombreSkin(nombreA) == normalizarNombreSkin(nombreB)
    }

    fun puedeComprar(item: ItemVenta): Boolean {
        val actual = statsActuales.value ?: return false
        return normalizarNombreSkin(actual.skinEquipada) != normalizarNombreSkin(item.nombre) && actual.numicoins >= item.precio
    }
}
