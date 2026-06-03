package com.carlos.numiapp

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.res.stringResource
import com.carlos.numiapp.ui.theme.NumiMiniAppStyle
import java.util.Locale

private val gatesFondo = NumiMiniAppStyle.fondoPrincipal
private val gatesCard = NumiMiniAppStyle.cardPrincipal
private val gatesCardSoft = NumiMiniAppStyle.cardSecundaria
private val gatesTexto = NumiMiniAppStyle.textoPrincipal
private val gatesTextoSoft = NumiMiniAppStyle.textoSecundario

@Composable
fun PantallaRetos(viewModel: FabricaViewModel, onSeleccion: () -> Unit) {
    val stats by viewModel.statsActuales.collectAsState()
    val totalRetos = viewModel.listaRetos.size
    val completados = ((stats?.xp ?: 0f) / 50f).toInt().coerceIn(0, totalRetos)
    val progreso = if (totalRetos == 0) 0f else completados / totalRetos.toFloat()
    val colorSkinActual = viewModel.colorSkinActual
    val fondoPantalla = NumiMiniAppStyle.fondoGradiente()

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(fondoPantalla)
            .padding(horizontal = NumiMiniAppStyle.paddingPantallaHorizontal),
        contentPadding = PaddingValues(top = NumiMiniAppStyle.paddingPantallaVertical, bottom = 110.dp),
        verticalArrangement = Arrangement.spacedBy(NumiMiniAppStyle.separacionBloques)
    ) {
        item {
            Surface(
                shape = RoundedCornerShape(NumiMiniAppStyle.radioCard),
                color = gatesCard,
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
                                        listOf(Color(0xFFFC50B7), Color(0xFF8F5EFF), Color(0xFF25163A))
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Bolt, contentDescription = null, tint = Color.White)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                    text = "RETOS",
                                color = gatesTexto,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                    text = "Elige un reto y empieza a jugar",
                                color = gatesTextoSoft,
                                fontSize = 12.sp
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))
                    Text(
                        text = "Progreso de retos",
                        color = gatesTextoSoft,
                        fontSize = 12.sp
                    )
                    Spacer(Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = { progreso.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(NumiMiniAppStyle.alturaBarraProgreso)
                            .clip(RoundedCornerShape(999.dp)),
                        color = Color(0xFFFFB200),
                        trackColor = Color.White.copy(alpha = 0.1f)
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        text = "$completados de $totalRetos retos",
                        color = gatesTextoSoft,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium
                    )
                }
            }
        }

        item {
            GatePill(
                icono = Icons.Default.Star,
                valor = totalRetos.toString(),
                etiqueta = "RETOS DISPONIBLES",
                acento = Color(0xFFFF7BD5)
            )
        }

        item {
            Text(
                text = stringResource(R.string.retos_title).uppercase(Locale.ROOT),
                color = gatesTexto,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black
            )
        }

        itemsIndexed(
            items = viewModel.listaRetos,
            key = { _, nombreReto -> nombreReto },
            contentType = { _, _ -> "reto" }
        ) { index, nombreReto ->
            val badge = when (index % 3) {
                0 -> "DESTACADO"
                1 -> "NUEVO"
                else -> "FAVORITO"
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        viewModel.seleccionarReto(nombreReto)
                        onSeleccion()
                    },
                colors = CardDefaults.cardColors(containerColor = gatesCard),
                shape = RoundedCornerShape(20.dp),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colorSkinActual.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Star, null, tint = colorSkinActual)
                    }
                    Spacer(Modifier.width(16.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            nombreReto.uppercase(Locale.ROOT),
                            color = gatesTexto,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Toca para empezar este reto",
                            color = gatesTextoSoft,
                            fontSize = 11.sp
                        )
                    }
                    Surface(
                        color = gatesCardSoft,
                        shape = RoundedCornerShape(999.dp),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
                    ) {
                        Text(
                            text = badge,
                            color = Color(0xFFFF7BD5),
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GatePill(icono: androidx.compose.ui.graphics.vector.ImageVector, valor: String, etiqueta: String, acento: Color) {
    Surface(
        color = gatesCard,
        shape = RoundedCornerShape(20.dp),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(acento.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icono, contentDescription = null, tint = acento)
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(text = valor, color = gatesTexto, fontSize = 18.sp, fontWeight = FontWeight.Black)
                Text(text = etiqueta, color = gatesTextoSoft, fontSize = 10.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}
