package com.carlos.numiapp

import android.media.MediaPlayer
import android.os.Bundle
import android.speech.tts.TextToSpeech
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.navigation.compose.*
import com.carlos.numiapp.ui.theme.NumiMiniAppStyle
import com.carlos.numiapp.ui.theme.NumiAppTheme
import java.util.Locale

class MainActivity : ComponentActivity() {
    private var tts: TextToSpeech? = null
    private var mpMoneda: MediaPlayer? = null
    private var mpError: MediaPlayer? = null

    private fun playEffect(player: MediaPlayer?) {
        player ?: return
        runCatching {
            if (player.isPlaying) player.seekTo(0)
            player.start()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val database = NumiDatabase.getDatabase(this)
        val dao = database.userStatsDao()

        // Configuración de Voz y Sonidos
        tts = TextToSpeech(this) { if (it != TextToSpeech.ERROR) tts?.language = Locale("es", "MX") }
        mpMoneda = MediaPlayer.create(this, R.raw.acierto)
        mpError = MediaPlayer.create(this, R.raw.error)

        enableEdgeToEdge()
        setContent {
            NumiAppTheme {
                val navController = rememberNavController()
                val viewModel: FabricaViewModel = androidx.lifecycle.viewmodel.compose.viewModel(
                    factory = FabricaViewModelFactory(dao)
                )
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val mostrarBarra = navBackStackEntry?.destination?.route !in listOf("splash", "login")

                Scaffold(
                    bottomBar = { if (mostrarBarra) BarraNavegacionUnica(navController) }
                ) { padding ->
                    val (enter, exit) = NavigationTransitions.fadeThrough(durationMillis = 300)
                    NavHost(navController, "splash", Modifier.padding(padding)) {
                        composable(
                            "splash",
                            enterTransition = { fadeIn(animationSpec = tween(400)) },
                            exitTransition = { fadeOut(animationSpec = tween(200)) }
                        ) { PantallaSplash(navController) }
                        composable(
                            "login",
                            enterTransition = { enter },
                            exitTransition = { exit }
                        ) { PantallaLogin(navController) }
                        composable(
                            "home",
                            enterTransition = { enter },
                            exitTransition = { exit }
                        ) {
                            PantallaFabrica(
                                viewModel = viewModel,
                                onHablar = { tts?.speak(it, TextToSpeech.QUEUE_FLUSH, null, null) },
                                onSonido = { correcto ->
                                    if (correcto) playEffect(mpMoneda) else playEffect(mpError)
                                }
                            )
                        }
                        composable(
                            "retos",
                            enterTransition = { enter },
                            exitTransition = { exit }
                        ) {
                            PantallaRetos(viewModel = viewModel) { navController.navigate("home") }
                        }
                        composable(
                            "insights",
                            enterTransition = { enter },
                            exitTransition = { exit }
                        ) { PantallaInsights(viewModel) }
                        composable(
                            "tienda",
                            enterTransition = { enter },
                            exitTransition = { exit }
                        ) { PantallaTienda(viewModel) }
                        composable(
                            "perfil",
                            enterTransition = { enter },
                            exitTransition = { exit }
                        ) { PantallaPerfil(viewModel) }
                    }
                }
            }
        }
    }

    override fun onStop() {
        super.onStop()
        tts?.stop()
        runCatching { mpMoneda?.pause(); mpMoneda?.seekTo(0) }
        runCatching { mpError?.pause(); mpError?.seekTo(0) }
    }

    override fun onDestroy() {
        super.onDestroy()
        tts?.stop()
        tts?.shutdown()
        tts = null

        runCatching { mpMoneda?.release() }
        runCatching { mpError?.release() }
        mpMoneda = null
        mpError = null
    }
}

@Composable
fun BarraNavegacionUnica(navController: NavHostController) {
    val items = listOf(
        NavData("Inicio", "home", Icons.Default.Home),
        NavData("Retos", "retos", Icons.Default.Layers),
        NavData("Progreso", "insights", Icons.Default.GpsFixed),
        NavData("Tienda", "tienda", Icons.Default.Explore),
        NavData("Cuenta", "perfil", Icons.Default.Person)
    )
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(
                horizontal = NumiMiniAppStyle.paddingPantallaHorizontal,
                vertical = 10.dp
            )
    ) {
        Surface(
            shape = RoundedCornerShape(NumiMiniAppStyle.radioPill),
            color = NumiMiniAppStyle.cardPrincipal,
            contentColor = NumiMiniAppStyle.textoPrincipal,
            shadowElevation = 12.dp,
            border = NumiMiniAppStyle.bordeSuave
        ) {
            NavigationBar(containerColor = Color.Transparent, tonalElevation = 0.dp) {
                items.forEach { item ->
                    NavigationBarItem(
                        selected = currentRoute == item.route,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.startDestinationId)
                                launchSingleTop = true
                            }
                        },
                        icon = { Icon(item.icon, null) },
                        label = { Text(item.title, fontSize = 9.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = NumiMiniAppStyle.acentoRosa,
                            selectedTextColor = NumiMiniAppStyle.textoPrincipal,
                            unselectedIconColor = Color(0xFF8E84A3),
                            unselectedTextColor = Color(0xFF8E84A3),
                            indicatorColor = NumiMiniAppStyle.acentoRosa.copy(alpha = 0.2f)
                        )
                    )
                }
            }
        }
    }
}

data class NavData(val title: String, val route: String, val icon: ImageVector)