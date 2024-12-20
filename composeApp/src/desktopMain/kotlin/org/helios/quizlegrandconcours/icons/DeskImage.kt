package org.helios.quizlegrandconcours.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp
import org.helios.quizlegrandconcours.component.DeskState
import org.helios.quizlegrandconcours.util.ColorUtil

fun getPupitreSvg(color: Color, state: DeskState): ImageVector {
    //if (_PupitreSvg != null) {
        //return _PupitreSvg!!
    //}

    _PupitreSvg = ImageVector.Builder(
        name = "PupitreSvg",
        defaultWidth = 356.5.dp,
        defaultHeight = 586.45.dp,
        viewportWidth = 356.5f,
        viewportHeight = 586.45f
    ).apply {
        path(fill = SolidColor(Color(0xFF000000))) {
            moveTo(356.5f, 205f)
            lineToRelative(-9.84f, 0f)
            lineToRelative(1.93f, -10.55f)
            lineToRelative(-336.27f, 0f)
            lineToRelative(3.17f, 10.55f)
            lineToRelative(-11.08f, 0f)
            lineToRelative(3.68f, 55.58f)
            lineToRelative(15.43f, 0f)
            lineToRelative(1.64f, 12.56f)
            lineToRelative(23.19f, 0f)
            lineToRelative(42.04f, 280.11f)
            lineToRelative(-45.63f, 0f)
            lineToRelative(2.84f, 33.2f)
            lineToRelative(265.89f, 0f)
            lineToRelative(2.66f, -33.2f)
            lineToRelative(-45.12f, 0f)
            lineToRelative(41.53f, -280.11f)
            lineToRelative(22.82f, 0f)
            lineToRelative(1.99f, -12.56f)
            lineToRelative(15.69f, 0f)
            lineToRelative(3.44f, -55.58f)
            close()
        }
        path(fill = SolidColor(Color(0xFFFFFFFF))) {
            moveTo(11.76f, 199.01f)
            lineToRelative(-3.22f, -14.45f)
            lineToRelative(335.06f, 0f)
            lineToRelative(-1.95f, 14.45f)
            lineToRelative(-329.89f, 0f)
            close()
        }
        path(fill = SolidColor(Color(0xFF000000))) {
            moveTo(343.03f, 185.06f)
            lineToRelative(-1.82f, 13.45f)
            horizontalLineTo(12.16f)
            lineToRelative(-3f, -13.45f)
            horizontalLineToRelative(333.87f)
            moveTo(344.18f, 184.06f)
            horizontalLineTo(7.91f)
            lineToRelative(3.44f, 15.45f)
            horizontalLineToRelative(330.73f)
            lineToRelative(2.09f, -15.45f)
            horizontalLineToRelative(0f)
            close()
        }
        path(fill = SolidColor(Color(0xFFFFFFFF))) {
            moveTo(21.19f, 266.23f)
            lineToRelative(-1.63f, -12.45f)
            lineToRelative(312.95f, 0f)
            lineToRelative(-1.97f, 12.45f)
            lineToRelative(-309.35f, 0f)
            close()
        }
        path(fill = SolidColor(Color(0xFF000000))) {
            moveTo(331.93f, 254.28f)
            lineToRelative(-1.81f, 11.45f)
            horizontalLineTo(21.62f)
            lineToRelative(-1.5f, -11.45f)
            horizontalLineToRelative(311.8f)
            moveTo(333.1f, 253.28f)
            horizontalLineTo(18.99f)
            lineToRelative(1.76f, 13.45f)
            horizontalLineToRelative(310.22f)
            lineToRelative(2.13f, -13.45f)
            horizontalLineToRelative(0f)
            close()
        }
        path(fill = SolidColor(Color(0xFFFFD200))) {
            moveTo(4.15f, 253.67f)
            lineToRelative(-3.62f, -54.58f)
            lineToRelative(351.03f, 0f)
            lineToRelative(-3.39f, 54.58f)
            lineToRelative(-344.02f, 0f)
            close()
        }
        path(fill = SolidColor(Color(0xFF000000))) {
            moveTo(351.02f, 199.59f)
            lineToRelative(-3.32f, 53.58f)
            horizontalLineTo(4.61f)
            lineToRelative(-3.54f, -53.58f)
            horizontalLineToRelative(349.96f)
            moveTo(352.09f, 198.59f)
            horizontalLineTo(0f)
            lineToRelative(3.68f, 55.58f)
            horizontalLineToRelative(344.97f)
            lineToRelative(3.44f, -55.58f)
            horizontalLineToRelative(0f)
            close()
        }

        //Fond coloré
        path(
            //fill = SolidColor(Color(0xFFFFD200)),
            fill = SolidColor(color),
            strokeLineWidth = 1000f
        ) {
            moveTo(86.53f, 547.14f)
            lineToRelative(-42.15f, -280.8f)
            lineToRelative(263.32f, 0f)
            lineToRelative(-41.63f, 280.8f)
            lineToRelative(-179.54f, 0f)
            close()
        }
        path(fill = SolidColor(Color(0xFF000000))) {
            moveTo(307.12f, 266.84f)
            lineToRelative(-41.49f, 279.8f)
            horizontalLineTo(86.96f)
            lineToRelative(-42f, -279.8f)
            horizontalLineToRelative(262.16f)
            moveTo(308.28f, 265.84f)
            horizontalLineTo(43.8f)
            lineToRelative(42.3f, 281.8f)
            horizontalLineToRelative(180.4f)
            lineToRelative(41.79f, -281.8f)
            horizontalLineToRelative(-0.01f)
            close()
        }
        path(fill = SolidColor(Color(0xFF000000))) {
            moveTo(234.67f, 485.18f)
            lineToRelative(-106.13f, 0f)
            lineToRelative(-25.12f, -167.36f)
            lineToRelative(156.07f, 0f)
            lineToRelative(-24.82f, 167.36f)
            close()
        }

        //Score
        path(fill = SolidColor(Color(0xFFFFFFFF))) {
            moveTo(123.49f, 478.49f)
            lineToRelative(-24.82f, -165.36f)
            lineToRelative(154.75f, 0f)
            lineToRelative(-24.52f, 165.36f)
            lineToRelative(-105.41f, 0f)
            close()
        }
        path(fill = SolidColor(Color(0xFF000000))) {
            moveTo(252.26f, 314.13f)
            lineToRelative(-24.22f, 163.36f)
            horizontalLineToRelative(-103.69f)
            lineToRelative(-24.52f, -163.36f)
            horizontalLineToRelative(152.43f)
            moveTo(254.58f, 312.13f)
            horizontalLineTo(97.51f)
            lineToRelative(25.12f, 167.36f)
            horizontalLineToRelative(107.13f)
            lineToRelative(24.82f, -167.36f)
            horizontalLineToRelative(0f)
            close()
        }

        //bas
        path(fill = SolidColor(Color(0xFFFFFFFF))) {
            moveTo(43.64f, 579.54f)
            lineToRelative(-2.74f, -32.2f)
            lineToRelative(270.29f, 0f)
            lineToRelative(-2.57f, 32.2f)
            lineToRelative(-264.98f, 0f)
            close()
        }
        path(fill = SolidColor(Color(0xFF000000))) {
            moveTo(310.65f, 547.84f)
            lineToRelative(-2.49f, 31.2f)
            horizontalLineTo(44.1f)
            lineToRelative(-2.66f, -31.2f)
            horizontalLineToRelative(269.21f)
            moveTo(311.74f, 546.84f)
            horizontalLineTo(40.35f)
            lineToRelative(2.83f, 33.2f)
            horizontalLineToRelative(265.9f)
            lineToRelative(2.65f, -33.2f)
            horizontalLineToRelative(0.01f)
            close()
        }
        path(fill = SolidColor(Color(0xFF000000))) {
            moveTo(338.52f, 247.37f)
            lineToRelative(-322.62f, -2f)
            lineToRelative(-2.36f, -33.63f)
            lineToRelative(327.56f, 2f)
            lineToRelative(-2.58f, 33.63f)
            close()
        }

        //Pseudo
        path(fill = SolidColor(Color(0xFFFFFFFF))) {
            moveTo(13.46f, 242.87f)
            lineToRelative(-2.29f, -36.39f)
            lineToRelative(326.49f, 0f)
            lineToRelative(-2.52f, 36.39f)
            lineToRelative(-321.68f, 0f)
            close()
        }
        path(fill = SolidColor(Color(0xFF000000))) {
            moveTo(337.12f, 206.98f)
            lineToRelative(-2.45f, 35.38f)
            horizontalLineTo(13.93f)
            lineToRelative(-2.23f, -35.38f)
            horizontalLineToRelative(325.42f)
            moveTo(338.19f, 205.98f)
            horizontalLineTo(10.63f)
            lineToRelative(2.36f, 37.38f)
            horizontalLineToRelative(322.62f)
            lineToRelative(2.59f, -37.38f)
            horizontalLineToRelative(0f)
            close()
        }

        //356.5f
        path(fill = SolidColor(Color(0x006D2144))) { //0xFF6D2144
            moveTo(356.5f/2.01f, 82.3f)
            moveToRelative(-80.8f, 0f)
            arcToRelative(80.8f, 80.8f, 0f, isMoreThanHalf = true, isPositiveArc = true, 161.6f, 0f)
            arcToRelative(80.8f, 80.8f, 0f, isMoreThanHalf = true, isPositiveArc = true, -161.6f, 0f)
        }

        val strokeLineWidthDelta = 2f
        val radius = 80.8f - strokeLineWidthDelta //
        path(
            stroke = SolidColor(Color(0x00000000)),//ColorUtil.applyBlackFilter(Color(0x00FFFFFF), state.blackTint)),
            strokeLineWidth = 3f + strokeLineWidthDelta
        ) {
            moveTo(356.5f/2.01f, 82.3f)
            moveToRelative(-radius, 0f)
            arcToRelative(radius, radius, 0f, isMoreThanHalf = true, isPositiveArc = true, 161.6f, 0f)
            arcToRelative(radius, radius, 0f, isMoreThanHalf = true, isPositiveArc = true, -161.6f, 0f)
        }

        /*path(fill = SolidColor(Color(0xFF6D2144))) {
            moveTo(174.59f, 82.3f)
            moveToRelative(-80.8f, 0f)
            arcToRelative(80.8f, 80.8f, 0f, isMoreThanHalf = true, isPositiveArc = true, 161.6f, 0f)
            arcToRelative(80.8f, 80.8f, 0f, isMoreThanHalf = true, isPositiveArc = true, -161.6f, 0f)
        }

        path(
            stroke = SolidColor(Color(0xFFFFFFFF)),
            strokeLineWidth = 3f
        ) {
            moveTo(174.59f, 82.3f)
            moveToRelative(-80.8f, 0f)
            arcToRelative(80.8f, 80.8f, 0f, isMoreThanHalf = true, isPositiveArc = true, 161.6f, 0f)
            arcToRelative(80.8f, 80.8f, 0f, isMoreThanHalf = true, isPositiveArc = true, -161.6f, 0f)
        }*/
    }.build()

    return _PupitreSvg!!
}

@Suppress("ObjectPropertyName")
private var _PupitreSvg: ImageVector? = null
