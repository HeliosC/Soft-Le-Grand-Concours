package org.helios.quizlegrandconcours.util

import androidx.compose.ui.graphics.Color

object ColorUtil {
    fun applyBlackFilter(color: Color, opacity: Float): Color {
        // Limiter l'opacité à la plage [0, 1]
        val clampedOpacity = opacity.coerceIn(0f, 1f)

        // Couleur noire avec l'opacité donnée
        val blackWithOpacity = Color.Black.copy(alpha = clampedOpacity)

        // Mélange manuel des composantes
        val r = (color.red * (1 - clampedOpacity)) + (blackWithOpacity.red * clampedOpacity)
        val g = (color.green * (1 - clampedOpacity)) + (blackWithOpacity.green * clampedOpacity)
        val b = (color.blue * (1 - clampedOpacity)) + (blackWithOpacity.blue * clampedOpacity)
        //val a = (color.alpha * (1 - clampedOpacity)) + (blackWithOpacity.alpha * clampedOpacity)
        val a = 1f

        // Retourner la nouvelle couleur
        return Color(red = r, green = g, blue = b, alpha = a)
    }
}