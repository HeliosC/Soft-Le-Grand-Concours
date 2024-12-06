package org.helios.quizlegrandconcours.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

val TitleBackground: ImageVector
    get() {
        if (_TitleBackground != null) {
            return _TitleBackground!!
        }
        _TitleBackground = ImageVector.Builder(
            name = "Fond titre",
            defaultWidth = 789.26.dp,
            defaultHeight = 213.5.dp,
            viewportWidth = 789.26f,
            viewportHeight = 213.5f
        ).apply {
            path(fill = SolidColor(Color(0xFF000000))) {
                moveTo(747.86f, 45.23f)
                lineToRelative(11.4f, -42.4f)
                lineToRelative(23.8f, 16.22f)
                lineToRelative(-35.2f, 26.18f)
                close()
            }
            path(fill = SolidColor(Color(0xFF000000))) {
                moveTo(757.91f, 48.53f)
                lineToRelative(23.24f, -16.82f)
                lineToRelative(8.11f, 19.22f)
                lineToRelative(-31.35f, -2.4f)
                close()
            }
            path(fill = SolidColor(Color(0xFF000000))) {
                moveTo(730.27f, 54.72f)
                horizontalLineTo(23.65f)
                curveToRelative(-8.58f, 0f, -15.53f, 6.95f, -15.53f, 15.53f)
                verticalLineToRelative(89.13f)
                curveToRelative(0f, 8.58f, 6.95f, 15.53f, 15.53f, 15.53f)
                horizontalLineToRelative(475.66f)
                curveToRelative(24.6f, 25.57f, 62.25f, 42.49f, 105.3f, 37.83f)
                curveToRelative(-12.09f, -3.62f, -22.8f, -11.65f, -29.67f, -22.23f)
                curveToRelative(-2.93f, -4.51f, -4.99f, -9.91f, -6.29f, -15.6f)
                horizontalLineToRelative(161.62f)
                curveToRelative(8.58f, 0f, 15.53f, -6.95f, 15.53f, -15.53f)
                verticalLineToRelative(-89.13f)
                curveToRelative(0f, -8.58f, -6.95f, -15.53f, -15.53f, -15.53f)
                close()
            }
            path(
                fill = SolidColor(Color(0xFFFFD200)),
                stroke = SolidColor(Color(0xFF000000)),
                strokeLineWidth = 2f
            ) {
                moveTo(723.15f, 46.07f)
                horizontalLineTo(16.53f)
                curveToRelative(-8.58f, 0f, -15.53f, 6.95f, -15.53f, 15.53f)
                verticalLineToRelative(89.13f)
                curveToRelative(0f, 8.58f, 6.95f, 15.53f, 15.53f, 15.53f)
                horizontalLineToRelative(475.66f)
                curveToRelative(24.6f, 25.57f, 62.25f, 42.49f, 105.3f, 37.83f)
                curveToRelative(-12.09f, -3.62f, -22.8f, -11.65f, -29.67f, -22.23f)
                curveToRelative(-2.93f, -4.51f, -4.99f, -9.91f, -6.29f, -15.6f)
                horizontalLineToRelative(161.62f)
                curveToRelative(8.58f, 0f, 15.53f, -6.95f, 15.53f, -15.53f)
                verticalLineTo(61.59f)
                curveToRelative(0f, -8.58f, -6.95f, -15.53f, -15.53f, -15.53f)
                close()
            }
            path(fill = SolidColor(Color(0xFFFFD200))) {
                moveTo(743.84f, 40.4f)
                lineToRelative(12.39f, -40.4f)
                lineToRelative(22.81f, 14.21f)
                lineToRelative(-35.2f, 26.19f)
                close()
            }
            path(fill = SolidColor(Color(0xFFFFD200))) {
                moveTo(753.88f, 43.7f)
                lineToRelative(24.25f, -14.82f)
                lineToRelative(7.11f, 17.22f)
                lineToRelative(-31.36f, -2.4f)
                close()
            }
        }.build()

        return _TitleBackground!!
    }

@Suppress("ObjectPropertyName")
private var _TitleBackground: ImageVector? = null