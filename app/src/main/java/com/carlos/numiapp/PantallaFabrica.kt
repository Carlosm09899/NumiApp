package com.carlos.numiapp

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import androidx.compose.ui.text.style.TextOverflow
import com.carlos.numiapp.ui.theme.NumiMiniAppStyle



private val inicioFondo = NumiMiniAppStyle.fondoPrincipal
private val inicioCard = NumiMiniAppStyle.cardPrincipal
private val inicioCardSoft = NumiMiniAppStyle.cardSecundaria
private val inicioTexto = NumiMiniAppStyle.textoPrincipal
private val inicioTextoSoft = NumiMiniAppStyle.textoSecundario

@Composable
fun PantallaFabrica(viewModel: FabricaViewModel, onHablar: (String) -> Unit, onSonido: (Boolean) -> Unit) {
    val colorSkin = viewModel.colorSkinActual
    val context = LocalContext.current
    val fondoPantalla = NumiMiniAppStyle.fondoGradiente()
    val transicionBoton = rememberInfiniteTransition(label = "inicio-cta")
    val escalaBoton by transicionBoton.animateFloat(
        initialValue = 1f,
        targetValue = 1.03f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "escala-cta"
    )

    LaunchedEffect(viewModel.enReto, viewModel.retoSeleccionado, viewModel.numeroObjetivo) {
        if (viewModel.enReto) {
            val texto = if (viewModel.retoSeleccionado == "AUDITIVO") {
                "${viewModel.instruccionReto.lowercase()} ${viewModel.obtenerNumeroObjetivoEnPalabras()}"
            } else {
                viewModel.instruccionReto.lowercase()
            }
            onHablar(texto)
        }
    }

    val fontOperacion = when (viewModel.retoSeleccionado) {
        "MAYOR/MENOR" -> 30.sp
        "VELOCIDAD" -> 34.sp
        else -> 42.sp
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(fondoPantalla)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(
                    horizontal = NumiMiniAppStyle.paddingPantallaHorizontal,
                    vertical = NumiMiniAppStyle.paddingPantallaVertical
                )
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(NumiMiniAppStyle.separacionBloques),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .animateContentSize(),
                shape = RoundedCornerShape(NumiMiniAppStyle.radioCard),
                color = inicioCardSoft,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.08f))
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(11.dp))
                            .background(colorSkin.copy(alpha = 0.18f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.PlayArrow, contentDescription = null, tint = colorSkin)
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = stringResource(R.string.home_zone_title),
                            color = inicioTexto,
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp
                        )
                        Text(
                            text = stringResource(R.string.home_zone_subtitle),
                            color = inicioTextoSoft,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            AnimatedContent(
                targetState = viewModel.enReto,
                transitionSpec = {
                    (fadeIn(animationSpec = tween(320)) + slideInVertically(initialOffsetY = { it / 6 })) togetherWith
                        (fadeOut(animationSpec = tween(220)) + slideOutVertically(targetOffsetY = { -it / 10 }))
                },
                label = "estado-inicio"
            ) { enReto ->
                if (enReto) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize(),
                        shape = RoundedCornerShape(NumiMiniAppStyle.radioCard),
                        color = inicioCard,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f))
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Surface(
                                color = colorSkin.copy(alpha = 0.1f),
                                shape = CircleShape,
                                border = BorderStroke(1.dp, colorSkin.copy(alpha = 0.25f))
                            ) {
                                Text(
                                    text = "RETO: ${viewModel.retoSeleccionado}",
                                    color = colorSkin,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }

                            Spacer(Modifier.height(12.dp))

                            Text(
                                text = viewModel.instruccionReto,
                                color = inicioTexto,
                                fontSize = 16.sp,
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Medium
                            )

                            Text(
                                text = viewModel.operacionTexto,
                                color = colorSkin,
                                fontSize = fontOperacion,
                                fontWeight = FontWeight.Black,
                                textAlign = TextAlign.Center,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 12.dp)
                            )

                            AnimatedVisibility(visible = viewModel.retoSeleccionado == "VELOCIDAD") {
                                Text(
                                    text = "TIEMPO RESTANTE: ${viewModel.tiempoRestante}s",
                                    color = Color(0xFFFFD700),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                            }

                            AnimatedVisibility(visible = viewModel.mensajeResultado.isNotEmpty()) {
                                Text(
                                    text = viewModel.mensajeResultado,
                                    color = if (viewModel.retoCompletado) Color(0xFF76FF03) else Color(0xFFFF5252),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    textAlign = TextAlign.Center
                                )
                            }

                            Spacer(Modifier.height(16.dp))

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Button(
                                    onClick = {
                                        context.triggerHapticFeedback()
                                        viewModel.verificarReto { onSonido(it) }
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(50.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF76FF03)),
                                    shape = RoundedCornerShape(16.dp)
                                ) {
                                    Text(stringResource(R.string.review_button), color = Color.Black, fontWeight = FontWeight.Black)
                                }

                                FilledIconButton(
                                    onClick = { viewModel.cancelarReto() },
                                    modifier = Modifier.size(50.dp),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = Color(0xFF333333))
                                ) {
                                    Icon(Icons.Default.Close, contentDescription = null, tint = Color.White)
                                }
                            }
                        }
                    }
                } else {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .animateContentSize(),
                        shape = RoundedCornerShape(NumiMiniAppStyle.radioCard),
                        color = inicioCard,
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f))
                    ) {
                        Column(
                            modifier = Modifier.padding(20.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(
                                text = stringResource(R.string.home_ready_title),
                                color = inicioTexto,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black,
                                textAlign = TextAlign.Center
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                text = stringResource(R.string.home_ready_subtitle),
                                color = inicioTextoSoft,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(NumiMiniAppStyle.radioPill),
                color = inicioCardSoft,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f))
            ) {
                OutlinedButton(
                    onClick = {
                        context.triggerHapticFeedback()
                        viewModel.modoSeisCifras = !viewModel.modoSeisCifras
                    },
                    modifier = Modifier.fillMaxWidth(),
                    border = BorderStroke(0.dp, Color.Transparent),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                ) {
                    Text(
                        text = if (viewModel.modoSeisCifras) stringResource(R.string.hide_six_digits) else stringResource(R.string.unlock_six_digits),
                        color = inicioTexto,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(NumiMiniAppStyle.radioCard),
                color = inicioCard,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f))
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.Top
                    ) {
                        val etiquetas = listOf(
                            "CM" to "cien mil",
                            "DM" to "diez mil",
                            "UM" to "mil",
                            "C" to "centenas",
                            "D" to "decenas",
                            "U" to "unidades"
                        )
                        val rango = if (viewModel.modoSeisCifras) 0..5 else 3..5

                        rango.forEach { i ->
                            val (clave, textoVisible) = etiquetas[i]
                            val colorColumna = viewModel.obtenerColorCifra(clave)

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = textoVisible,
                                    color = inicioTextoSoft,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )

                                Text(
                                    text = "${viewModel.cifras[i]}",
                                    color = colorColumna,
                                    fontSize = 54.sp,
                                    fontWeight = FontWeight.Black,
                                    modifier = Modifier
                                        .clickable {
                                            context.triggerHapticFeedback(30)
                                            viewModel.cambiarCifra(i)
                                        }
                                        .padding(vertical = 2.dp)
                                )

                                repeat(viewModel.cifras[i]) {
                                    Box(
                                        modifier = Modifier
                                            .size(6.dp)
                                            .clip(CircleShape)
                                            .background(colorColumna)
                                    )
                                    Spacer(Modifier.height(3.dp))
                                }
                            }
                        }
                    }
                }
            }

            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(NumiMiniAppStyle.radioPill),
                color = inicioCard,
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.06f))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = viewModel.obtenerNumeroEnPalabras().uppercase(),
                        color = colorSkin,
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Black,
                        letterSpacing = 1.sp
                    )
                }
            }

            Button(
                onClick = {
                    context.triggerHapticFeedback()
                    viewModel.recompensaEscuchar(viewModel.obtenerNumeroEnPalabras(), onHablar)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(NumiMiniAppStyle.alturaBotonPrincipal)
                    .graphicsLayer(scaleX = escalaBoton, scaleY = escalaBoton),
                colors = ButtonDefaults.buttonColors(containerColor = colorSkin),
                shape = RoundedCornerShape(25.dp),
                elevation = ButtonDefaults.buttonElevation(10.dp)
            ) {
                Icon(Icons.Default.PlayArrow, null, tint = Color.Black)
                Text(stringResource(R.string.listen_button), color = Color.Black, fontWeight = FontWeight.ExtraBold, fontSize = 16.sp)
            }
        }

        if (viewModel.mostrarAnimacionMonedas) {
            AnimacionMonedasFlotantes(monto = viewModel.montoAnimacion)
        }
    }
}


// ✨ COMPOSABLE DE LA ANIMACIÓN (Verificada integración)
@Composable
fun AnimacionMonedasFlotantes(monto: Int) {
// 1. Creamos un valor animable que empieza en 0 (inicio)
    val animacionProgreso = remember { Animatable(0f) }

    // 2. LaunchedEffect dispara la animación UNA SOLA VEZ al aparecer
    LaunchedEffect(Unit) {
        animacionProgreso.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1500, easing = LinearOutSlowInEasing)
        )
    }

    // 3. Calculamos los valores basados en ese progreso (0.0 a 1.0)
    val yOffset = animacionProgreso.value * -250f // Sube hasta -250dp
    val alpha = 1f - animacionProgreso.value     // Se desvanece a 0

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "+$monto 🪙",
            color = Color(0xFFFFD700),
            fontSize = 45.sp,
            fontWeight = FontWeight.Black,
            modifier = Modifier
                .offset(y = yOffset.dp)
                .graphicsLayer(alpha = alpha) // Se va haciendo invisible
        )
    }
}