package com.carlos.numiapp.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

object NumiMiniAppStyle {
    val fondoPrincipal = Color(0xFF080611)
    val fondoSecundario = Color(0xFF120B1F)
    val fondoProfundo = Color(0xFF090711)

    val cardPrincipal = Color(0xFF141022)
    val cardSecundaria = Color(0xFF1A1530)

    val textoPrincipal = Color.White
    val textoSecundario = Color(0xFFB6AFC8)

    val acentoRosa = Color(0xFFFF7BD5)

    val bordeSuave = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f))

    // Escala visual compartida para mantener todas las pantallas con el mismo ritmo.
    val paddingPantallaHorizontal = 14.dp
    val paddingPantallaVertical = 14.dp
    val separacionBloques = 12.dp
    val separacionBloquesGrande = 24.dp

    val radioHero: Dp = 34.dp
    val radioCard: Dp = 30.dp
    val radioPill: Dp = 20.dp
    val radioBadge: Dp = 10.dp

    val alturaBarraProgreso = 9.dp
    val alturaBotonPrincipal = 55.dp

    private val fondoGradienteBrush: Brush = Brush.verticalGradient(
        listOf(fondoPrincipal, fondoSecundario, fondoProfundo)
    )

    fun fondoGradiente(): Brush = fondoGradienteBrush
}


