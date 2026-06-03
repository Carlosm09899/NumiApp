package com.carlos.numiapp

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue // ESTE ES EL QUE MATA EL ERROR DE DELEGATE
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.*
import com.carlos.numiapp.ui.theme.NumiMiniAppStyle
import kotlin.math.max


private val progresoFondo = NumiMiniAppStyle.fondoPrincipal
private val progresoCard = NumiMiniAppStyle.cardPrincipal
private val progresoCardSoft = NumiMiniAppStyle.cardSecundaria
private val progresoTexto = NumiMiniAppStyle.textoPrincipal
private val progresoTextoSoft = NumiMiniAppStyle.textoSecundario

@Composable
fun PantallaInsights(viewModel: FabricaViewModel) {
    val stats by viewModel.statsActuales.collectAsState()
    val datosSemana by viewModel.datosSemana.collectAsState()
    val rachaActual by viewModel.rachaActual.collectAsState()

    val colorSkin = viewModel.colorSkinActual
    val dias = remember { etiquetasUltimos7Dias() }
    val indiceHoy = remember { indiceDiaSemanaActual() }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(NumiMiniAppStyle.fondoGradiente())
            .padding(
                horizontal = NumiMiniAppStyle.paddingPantallaHorizontal,
                vertical = NumiMiniAppStyle.paddingPantallaVertical
            )
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(NumiMiniAppStyle.radioHero),
            color = progresoCard,
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f))
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(Color(0xFFFF5DB1), Color(0xFF8F5EFF), Color(0xFF25163A))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text = "↑", color = Color.White, fontSize = 24.sp, fontWeight = FontWeight.Black)
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("TU AVANCE", color = progresoTexto, fontSize = 24.sp, fontWeight = FontWeight.Black)
                        Text("Aquí ves cómo vas y cuánto te falta", color = progresoTextoSoft, fontSize = 12.sp)
                    }
                }

                Spacer(Modifier.height(14.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    ProgresoPill(
                        modifier = Modifier.weight(1f),
                        etiqueta = "MONEDAS",
                        valor = "${stats?.numicoins ?: 0}",
                        acento = Color(0xFFFFC75A)
                    )
                    ProgresoPill(
                        modifier = Modifier.weight(1f),
                        etiqueta = "RACHA",
                        valor = "$rachaActual",
                        acento = Color(0xFFFF7BD5)
                    )
                    ProgresoPill(
                        modifier = Modifier.weight(1f),
                        etiqueta = "NIVEL",
                        valor = "${viewModel.nivelActual}",
                        acento = Color(0xFF7CE2FF)
                    )
                }
            }
        }

        Spacer(Modifier.height(NumiMiniAppStyle.separacionBloquesGrande))

        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false),
            shape = RoundedCornerShape(NumiMiniAppStyle.radioCard),
            color = progresoCard,
            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f))
        ) {
            Column(modifier = Modifier.padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "LO QUE HICISTE ESTA SEMANA",
                        color = progresoTexto,
                        fontWeight = FontWeight.Black,
                        fontSize = 18.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = "VER MÁS",
                        color = Color(0xFFFF7BD5),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.Bottom
                ) {
                    dias.forEachIndexed { i, dia ->
                        val valor = datosSemana.getOrElse(i) { 0f }
                        val alturaBarra = if (valor <= 0f) 2.dp else max(6f, valor * 15f).dp.coerceAtMost(130.dp)

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .height(140.dp)
                                    .width(16.dp),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(16.dp)
                                        .height(alturaBarra)
                                        .background(
                                            if (i == indiceHoy) colorSkin else Color(0xFF42A5F5),
                                            RoundedCornerShape(4.dp)
                                        )
                                )
                            }
                            Text(
                                dia,
                                color = progresoTextoSoft,
                                fontSize = 10.sp,
                                modifier = Modifier.padding(top = 6.dp)
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(NumiMiniAppStyle.radioPill),
                    color = progresoCardSoft,
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f))
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Text(
                            text = "Avance de nivel",
                            color = progresoTexto,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )

                        Spacer(Modifier.height(10.dp))

                        LinearProgressIndicator(
                            progress = { viewModel.progresoNivel },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(NumiMiniAppStyle.alturaBarraProgreso)
                                .clip(CircleShape),
                            color = colorSkin,
                            trackColor = Color.White.copy(alpha = 0.08f)
                        )

                        Spacer(Modifier.height(8.dp))

                        Text(
                            text = "Vas en el ${viewModel.nivelActual} y te falta poquito para subir",
                            color = progresoTextoSoft,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ProgresoPill(
    modifier: Modifier = Modifier,
    etiqueta: String,
    valor: String,
    acento: Color
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(NumiMiniAppStyle.radioPill),
        color = progresoCardSoft,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(acento.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Text(text = valor.take(1), color = acento, fontWeight = FontWeight.Black)
            }
            Spacer(Modifier.height(8.dp))
            Text(text = valor, color = progresoTexto, fontSize = 18.sp, fontWeight = FontWeight.Black)
            Text(text = etiqueta, color = progresoTextoSoft, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        }
    }
}