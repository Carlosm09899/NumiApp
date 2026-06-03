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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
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

private val cuentaFondo = NumiMiniAppStyle.fondoPrincipal
private val cuentaCard = NumiMiniAppStyle.cardPrincipal
private val cuentaCardSoft = NumiMiniAppStyle.cardSecundaria
private val cuentaTexto = NumiMiniAppStyle.textoPrincipal
private val cuentaTextoSoft = NumiMiniAppStyle.textoSecundario

@Composable
fun PantallaPerfil(viewModel: FabricaViewModel) {
    val stats by viewModel.statsActuales.collectAsState()
    val colorSkin = viewModel.colorSkinActual
    val monedas = stats?.numicoins ?: 0
    val nivel = viewModel.nivelActual
    val progreso = (viewModel.progresoNivel * 100).toInt()
    val logros = viewModel.obtenerLogros()
    val logrosDesbloqueados = logros.count { it.desbloqueado }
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
                color = cuentaCard,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f))
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(
                        modifier = Modifier
                            .size(110.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(colorSkin.copy(alpha = 0.9f), Color(0xFF8F5EFF), Color(0xFF24163A))
                                )
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Person,
                            contentDescription = null,
                            modifier = Modifier.size(56.dp),
                            tint = Color.White
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    Text(
                        text = (stats?.nombre ?: "Usuario").uppercase(),
                        color = cuentaTexto,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Black
                    )

                    Spacer(Modifier.height(4.dp))

                    Text(
                        text = "CUENTA NUMI",
                        color = cuentaTextoSoft,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )

                    Spacer(Modifier.height(14.dp))

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        CuentaPill(
                            icono = Icons.Default.Bolt,
                            valor = monedas.toString(),
                                etiqueta = "MONEDAS",
                            acento = Color(0xFFFFC75A),
                            modifier = Modifier.weight(1f)
                        )
                        CuentaPill(
                            icono = Icons.Default.Star,
                            valor = nivel.toString(),
                            etiqueta = "NIVEL",
                            acento = Color(0xFFFF7BD5),
                            modifier = Modifier.weight(1f)
                        )
                        CuentaPill(
                            icono = Icons.Default.Timeline,
                            valor = "$progreso%",
                                etiqueta = "AVANCE",
                            acento = Color(0xFF7CE2FF),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        item {
            Surface(
                shape = RoundedCornerShape(NumiMiniAppStyle.radioPill),
                color = cuentaCard,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 14.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0x22FF7BD5)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.EmojiEvents, contentDescription = null, tint = Color(0xFFFF7BD5))
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Logros desbloqueados: $logrosDesbloqueados/${logros.size}",
                        color = cuentaTexto,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        item {
            Text(
                text = "LOGROS",
                color = cuentaTexto,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black
            )
        }

        items(
            items = logros,
            key = { logro -> logro.titulo },
            contentType = { "logro" }
        ) { logro ->
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = if (logro.desbloqueado) cuentaCard else cuentaCardSoft,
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
                            .background(
                                if (logro.desbloqueado) colorSkin.copy(alpha = 0.2f)
                                else Color.White.copy(alpha = 0.06f)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = logro.icono,
                            contentDescription = null,
                            tint = if (logro.desbloqueado) colorSkin else cuentaTextoSoft
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(logro.titulo, color = cuentaTexto, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                        Text(logro.descripcion, color = cuentaTextoSoft, fontSize = 12.sp)
                    }
                    Surface(
                        color = Color.White.copy(alpha = 0.08f),
                        shape = RoundedCornerShape(999.dp)
                    ) {
                        Text(
                            text = if (logro.desbloqueado) "LISTO" else "BLOQUEADO",
                            color = if (logro.desbloqueado) Color(0xFF86F4B4) else cuentaTextoSoft,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp)
                        )
                    }
                }
            }
        }

        item {
            Button(
                onClick = { viewModel.resetearTodo() },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0x33FF4E6A),
                    contentColor = Color(0xFFFF6B84)
                ),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(stringResource(R.string.reset_progress), fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
private fun CuentaPill(
    icono: androidx.compose.ui.graphics.vector.ImageVector,
    valor: String,
    etiqueta: String,
    acento: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = cuentaCardSoft,
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(9.dp))
                    .background(acento.copy(alpha = 0.18f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icono, contentDescription = null, tint = acento)
            }
            Spacer(Modifier.height(7.dp))
            Text(text = valor, color = cuentaTexto, fontSize = 16.sp, fontWeight = FontWeight.Black)
            Text(text = etiqueta, color = cuentaTextoSoft, fontSize = 9.sp, fontWeight = FontWeight.Bold)
        }
    }
}