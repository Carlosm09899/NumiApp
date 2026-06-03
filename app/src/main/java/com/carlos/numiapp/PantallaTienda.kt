package com.carlos.numiapp

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.carlos.numiapp.ui.theme.NumiMiniAppStyle

private val fondoCard = NumiMiniAppStyle.cardPrincipal
private val fondoCardSoft = NumiMiniAppStyle.cardSecundaria
private val textoPrimario = NumiMiniAppStyle.textoPrincipal
private val textoSecundario = NumiMiniAppStyle.textoSecundario

@Composable
fun PantallaTienda(viewModel: FabricaViewModel) {
    val stats by viewModel.statsActuales.collectAsState()
    val juegosHoy by viewModel.retosHoy.collectAsState()
    val juegosTotales by viewModel.retosTotales.collectAsState()
    val monedas = stats?.numicoins ?: 0
    val skinEquipadaActual = stats?.skinEquipada.orEmpty()
    val fondoPantalla = NumiMiniAppStyle.fondoGradiente()

    val usoActual = juegosTotales
    val usoMeta = maxOf(50, ((juegosTotales / 50) + 1) * 50)
    val progresoUso = if (usoMeta == 0) 0f else (usoActual / usoMeta.toFloat())

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(fondoPantalla)
    ) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(
                start = NumiMiniAppStyle.paddingPantallaHorizontal,
                top = NumiMiniAppStyle.paddingPantallaVertical,
                end = NumiMiniAppStyle.paddingPantallaHorizontal,
                bottom = 120.dp
            ),
            verticalArrangement = Arrangement.spacedBy(NumiMiniAppStyle.separacionBloques)
        ) {
            item {
                HeroTokensCard(monedas = monedas)
            }

            item {
                GatesProgressCard(
                    usoActual = usoActual,
                    usoMeta = usoMeta,
                    progresoUso = progresoUso
                )
            }

            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(horizontal = 2.dp)
                ) {
                    item {
                        StatPill(
                            icono = Icons.Default.Bolt,
                            valor = juegosHoy.toString(),
                            etiqueta = "JUEGOS HOY",
                            acento = Color(0xFF00D0FF)
                        )
                    }
                    item {
                        StatPill(
                            icono = Icons.Default.Security,
                            valor = formatearMiles(juegosTotales),
                            etiqueta = "JUEGOS TOTALES",
                            acento = Color(0xFF9D63FF)
                        )
                    }
                }
            }

            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "MÁS POPULARES",
                        color = textoPrimario,
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Black
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Default.LocalFireDepartment,
                        contentDescription = null,
                        tint = Color(0xFFFF8A3D)
                    )
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(
                        items = viewModel.skinsTienda,
                        key = { item -> item.nombre },
                        contentType = { "skin" }
                    ) { item ->
                        val equipada = viewModel.coincidenSkins(skinEquipadaActual, item.nombre)
                        TrendingStoreCard(
                            item = item,
                            equipada = equipada,
                            puedeComprar = !equipada && monedas >= item.precio,
                            monedas = monedas,
                            onComprar = { viewModel.manejarAccionTienda(item) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroTokensCard(monedas: Int) {
    val digitos = monedas.coerceAtLeast(0).toString().takeLast(3).padStart(3, '0')

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(NumiMiniAppStyle.radioHero),
        color = fondoCard,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                digitos.forEachIndexed { i, digito ->
                    val colorBloque = when (i) {
                        0 -> Color(0xFF7CE2FF)
                        1 -> Color(0xFFFF7BD5)
                        else -> Color(0xFFFFC75A)
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colorBloque.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, colorBloque.copy(alpha = 0.45f))
                    ) {
                        Box(
                            modifier = Modifier
                                .size(54.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = digito.toString(),
                                color = colorBloque,
                                fontWeight = FontWeight.Black,
                                fontSize = 28.sp
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(listOf(Color(0xFFFC50B7), Color(0xFF975BFF)))
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = "T", color = Color.White, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.width(8.dp))
                Text(
                    text = formatearMiles(monedas),
                    color = textoPrimario,
                    fontWeight = FontWeight.Black,
                    fontSize = 48.sp
                )
            }

            Spacer(Modifier.height(4.dp))

            Text(
                text = "MONEDAS DISPONIBLES",
                color = textoSecundario,
                fontSize = 16.sp,
                letterSpacing = 1.2.sp,
                fontWeight = FontWeight.SemiBold
            )

            Spacer(Modifier.height(16.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(20.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color(0x66512A7A), Color(0x667D3A8F), Color(0x664A2A7A))
                        )
                    )
            )
        }
    }
}

@Composable
private fun GatesProgressCard(usoActual: Int, usoMeta: Int, progresoUso: Float) {
    Surface(
        shape = RoundedCornerShape(NumiMiniAppStyle.radioPill),
        color = fondoCard,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f))
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.Bolt, contentDescription = null, tint = Color(0xFFFFC75A))
                Spacer(Modifier.width(8.dp))
                Text(
                    text = "USO DE RETOS",
                    color = textoPrimario,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "${formatearMiles(usoActual)} / ${formatearMiles(usoMeta)}",
                    color = textoPrimario,
                    fontWeight = FontWeight.Bold,
                    fontSize = 22.sp
                )
            }

            Spacer(Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = { progresoUso.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(NumiMiniAppStyle.alturaBarraProgreso)
                    .clip(RoundedCornerShape(999.dp)),
                color = Color(0xFFFFB200),
                trackColor = Color(0x33FFFFFF)
            )

            Spacer(Modifier.height(10.dp))

            Text(
                text = "Usa los retos para desbloquear premios",
                color = textoSecundario,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun StatPill(icono: ImageVector, valor: String, etiqueta: String, acento: Color) {
    Surface(
        modifier = Modifier.width(176.dp),
        shape = RoundedCornerShape(22.dp),
        color = fondoCard,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(acento.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icono, contentDescription = null, tint = acento)
            }
            Spacer(Modifier.width(10.dp))
            Column {
                Text(text = valor, color = textoPrimario, fontSize = 30.sp, fontWeight = FontWeight.Black)
                Text(text = etiqueta, color = textoSecundario, fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun TrendingStoreCard(
    item: ItemVenta,
    equipada: Boolean,
    puedeComprar: Boolean,
    monedas: Int,
    onComprar: () -> Unit
) {
    val context = LocalContext.current
    val etiqueta = when {
        equipada -> "ACTIVA"
        item.precio == 0 -> "GRATIS"
        else -> "DESTACADO"
    }

    Surface(
        modifier = Modifier.width(215.dp),
        shape = RoundedCornerShape(22.dp),
        color = fondoCard,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(item.color.copy(alpha = 0.35f), Color(0xFF1C1A34), Color(0xFF151126))
                        )
                    )
            ) {
                Box(
                    modifier = Modifier
                        .padding(12.dp)
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.28f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(imageVector = item.icono, contentDescription = item.nombre, tint = item.color)
                }

                Surface(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(10.dp),
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White.copy(alpha = 0.12f)
                ) {
                    Text(
                        text = etiqueta,
                        color = textoPrimario,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = item.nombre,
                    color = textoPrimario,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp,
                    maxLines = 1
                )
                Spacer(Modifier.height(3.dp))
                Text(
                    text = item.descripcion,
                    color = textoSecundario,
                    fontSize = 13.sp,
                    maxLines = 2
                )
                Spacer(Modifier.height(8.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (item.precio == 0) "GRATIS" else "${item.precio} 🪙",
                        color = item.color,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        modifier = Modifier.weight(1f)
                    )
                    Button(
                        onClick = {
                            context.triggerHapticFeedback()
                            onComprar()
                        },
                        enabled = puedeComprar,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (puedeComprar) item.color else Color(0xFF2F2940),
                            contentColor = Color.Black,
                            disabledContainerColor = Color(0xFF2F2940),
                            disabledContentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = when {
                                equipada -> "EQUIPADA"
                                monedas < item.precio -> "SIN MONEDAS"
                                else -> "COMPRAR"
                            },
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

private fun formatearMiles(valor: Int): String {
    return valor.toString().reversed().chunked(3).joinToString(",").reversed()
}

