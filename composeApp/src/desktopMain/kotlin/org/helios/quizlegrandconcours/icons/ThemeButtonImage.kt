package org.helios.quizlegrandconcours.icons

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import org.helios.quizlegrandconcours.component.ThemeStatus
import org.helios.quizlegrandconcours.util.ColorUtil

@Composable
fun getThemeButtonImage(
    status: ThemeStatus,
    height: Float = 125.78f,
    customWidthRatio: Float?
): ImageVector {
    val baseRatio = 385.74f / height
    val widthRatio = customWidthRatio ?: baseRatio
    val widthDelta = height * (widthRatio - baseRatio)

    return ImageVector.Builder(
        name = "Theme",
        defaultWidth = (height * widthRatio).dp,
        defaultHeight = height.dp,
        viewportWidth = height * widthRatio,
        viewportHeight = height
    ).apply {
        val colorTheme by animateColorAsState(
            if (!status.blackTint) status.color else ColorUtil.applyBlackFilter(status.color, 0.2f),
            animationSpec = tween(1000, easing = LinearEasing),
            label = "colorA"
        )

        path(fill = SolidColor(Color(0xFF000000))) {
            moveTo(52.45f, 41.35f)
            lineTo(370.55f + widthDelta, 41.35f)
            arcTo(15.19f, 15.19f, 0f, isMoreThanHalf = false, isPositiveArc = true, 385.74f + widthDelta, 56.54f)
            lineTo(385.74f + widthDelta, 110.58f)
            arcTo(15.19f, 15.19f, 0f, isMoreThanHalf = false, isPositiveArc = true, 370.55f + widthDelta, 125.77f)
            lineTo(52.45f, 125.77f)
            arcTo(15.19f, 15.19f, 0f, isMoreThanHalf = false, isPositiveArc = true, 37.26f, 110.58f)
            lineTo(37.26f, 56.54f)
            arcTo(15.19f, 15.19f, 0f, isMoreThanHalf = false, isPositiveArc = true, 52.45f, 41.35f)
            close()
        }
        path(fill = SolidColor(colorTheme)) {
            moveTo(42.1f, 30f)
            lineTo(360.7f + widthDelta, 30f)
            arcTo(14.94f, 14.94f, 0f, isMoreThanHalf = false, isPositiveArc = true, 375.64f + widthDelta, 44.94f)
            lineTo(375.64f + widthDelta, 99.48f)
            arcTo(14.94f, 14.94f, 0f, isMoreThanHalf = false, isPositiveArc = true, 360.7f + widthDelta, 114.42f)
            lineTo(42.1f, 114.42f)
            arcTo(14.94f, 14.94f, 0f, isMoreThanHalf = false, isPositiveArc = true, 27.16f, 99.48f)
            lineTo(27.16f, 44.94f)
            arcTo(14.94f, 14.94f, 0f, isMoreThanHalf = false, isPositiveArc = true, 42.1f, 30f)
            close()
        }
        path(fill = SolidColor(Color(0xFF000000))) {
            moveTo(24.39f, 26.64f)
            lineToRelative(-6.71f, -24.97f)
            lineToRelative(-14.03f, 9.55f)
            lineToRelative(20.74f, 15.42f)
            close()
        }
        path(fill = SolidColor(Color(0xFF000000))) {
            moveTo(18.47f, 28.59f)
            lineToRelative(-13.69f, -9.91f)
            lineToRelative(-4.78f, 11.32f)
            lineToRelative(18.47f, -1.41f)
            close()
        }
        path(fill = SolidColor(colorTheme)) {
            moveTo(26.76f, 23.8f)
            lineToRelative(-7.3f, -23.8f)
            lineToRelative(-13.44f, 8.37f)
            lineToRelative(20.74f, 15.43f)
            close()
        }
        path(fill = SolidColor(colorTheme)) {
            moveTo(20.84f, 25.74f)
            lineToRelative(-14.28f, -8.73f)
            lineToRelative(-4.19f, 10.14f)
            lineToRelative(18.47f, -1.41f)
            close()
        }
    }.build()
 }
