package com.carlos.numiapp

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.navigation.NavHostController
import androidx.compose.ui.res.stringResource
import kotlinx.coroutines.delay

@Composable
fun PantallaSplash(navController: NavHostController) {
    LaunchedEffect(Unit) {
        delay(1500)
        navController.navigate(Screen.Login.route) {
            popUpTo(Screen.Splash.route) { inclusive = true }
        }
    }
    Box(Modifier.fillMaxSize().background(Color(0xFF121212)), Alignment.Center) {
        Text(stringResource(R.string.splash_title), color = Color.White, fontSize = 60.sp, fontWeight = FontWeight.Black)
    }
}