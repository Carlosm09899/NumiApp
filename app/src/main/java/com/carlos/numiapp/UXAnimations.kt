package com.carlos.numiapp

import android.content.Context
import androidx.compose.animation.EnterTransition
import androidx.compose.animation.ExitTransition
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.core.tween
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer

/**
 * Especificaciones de transición suave entre rutas (fade-through).
 * Crea una sensación fluida sin distracción.
 */
object NavigationTransitions {
    fun fadeThrough(
        durationMillis: Int = 300,
        delayMillis: Int = 0
    ): Pair<EnterTransition, ExitTransition> {
        return Pair(
            fadeIn(animationSpec = tween(durationMillis, delayMillis)),
            fadeOut(animationSpec = tween(durationMillis / 2))
        )
    }

}

/**
 * Triggerear vibración háptica en el dispositivo usando VibratorManager.
 * Crea feedback táctil para interacciones clave de forma segura.
 */
fun Context.triggerHapticFeedback(ms: Long = 50) {
    try {
        @Suppress("DEPRECATION")
        val vibrator = getSystemService(Context.VIBRATOR_SERVICE) as? android.os.Vibrator ?: return
        @Suppress("DEPRECATION")
        vibrator.vibrate(ms)
    } catch (e: Exception) {
        // Silently fail if vibration not available
    }
}




