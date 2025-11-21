package org.helios.quizlegrandconcours.icons

import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.*
import androidx.compose.ui.unit.dp
import androidx.compose.ui.graphics.vector.*
import androidx.compose.ui.graphics.vector.path
import org.helios.quizlegrandconcours.icons.TheFloorDuelLayout.theFloorBackground

object TheFloorDuelLayout {
    val theFloorBackground = Color(0xFFffd200)
}

@Composable
fun getTheFloorDuelClueLayout(): ImageVector {
    return ImageVector.Builder(
        name = "TheFloorClue",
        defaultWidth = 838.dp + 4.dp,
        defaultHeight = 75.96.dp + 4.dp,
        viewportWidth = 838f + 4f,
        viewportHeight = 75.96f + 4f
    ).apply {
        val dx = 562f - 10.4f - 2f
        val dy = 797.9f - 2f

        path(
            fill = SolidColor(Color.White),
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2f
        ) {
            moveTo(562f - dx, 797.9f - dy)
            lineTo(1379.1f - dx, 797.9f - dy)
            arcTo(10.4f, 10.4f, 0f, isMoreThanHalf = false, isPositiveArc = true, 1389.6f - dx, 808.3f - dy)
            lineTo(1389.6f - dx, 863.4f - dy)
            arcTo(10.4f, 10.4f, 0f, isMoreThanHalf = false, isPositiveArc = true, 1379.1f - dx, 873.9f - dy)
            lineTo(562f - dx, 873.9f - dy)
            arcTo(10.4f, 10.4f, 0f, isMoreThanHalf = false, isPositiveArc = true, 551.6f - dx, 863.4f - dy)
            lineTo(551.6f - dx, 808.3f - dy)
            arcTo(10.4f, 10.4f, 0f, isMoreThanHalf = false, isPositiveArc = true, 562f - dx, 797.9f - dy)
            close()
        }
    }.build()
}

@Composable
fun getTheFloorDuelLayout(player1BackgroundColor: Color, player2BackgroundColor: Color): ImageVector {
    return ImageVector.Builder(
            name = "TheFloor",
            defaultWidth = 1920.dp,
            defaultHeight = 1080.dp,
            viewportWidth = 1920f,
            viewportHeight = 1080f
    ).apply {

        path(
            fill = SolidColor(theFloorBackground),
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2f
        ) {
            moveTo(447.7f, 261.8f)
            horizontalLineToRelative(1024.5f)
            verticalLineToRelative(576.3f)
            horizontalLineToRelative(-1024.5f)
            close()
        }

        //Clue moves in another component

        path(
            fill = SolidColor(theFloorBackground),
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2f
        ) {
            moveTo(543.2f, 898.8f)
            horizontalLineToRelative(833.4f)
            curveToRelative(6f, 0f, 10.9f, 4.9f, 10.9f, 10.9f)
            verticalLineToRelative(65f)
            horizontalLineToRelative(-855f)
            verticalLineToRelative(-65.3f)
            curveToRelative(0f, -5.9f, 4.8f, -10.7f, 10.7f, -10.7f)
            close()
        }
        path(
            fill = SolidColor(theFloorBackground),
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2f
        ) {
            moveTo(390.5f, 975f)
            horizontalLineToRelative(1139f)
            verticalLineToRelative(76f)
            horizontalLineToRelative(-1139f)
            close()
        }
        path(
            fill = SolidColor(player1BackgroundColor),
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2f
        ) {
            moveTo(307.1f, 920.4f)
            horizontalLineToRelative(225.1f)
            verticalLineToRelative(54.4f)
            horizontalLineToRelative(-236f)
            verticalLineToRelative(-43.5f)
            curveToRelative(0f, -6f, 4.9f, -10.9f, 10.9f, -10.9f)
            close()
        }
        path(
            fill =  SolidColor(player1BackgroundColor),
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2f
        ) {
            moveTo(296.3f, 975f)
            horizontalLineToRelative(94f)
            verticalLineToRelative(76f)
            horizontalLineToRelative(-94f)
            close()
        }
        path(
            fill = SolidColor(player2BackgroundColor),
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2f
        ) {
            moveTo(1387.8f, 920.4f)
            horizontalLineToRelative(225.6f)
            curveToRelative(5.8f, 0f, 10.4f, 4.7f, 10.4f, 10.4f)
            verticalLineToRelative(44f)
            horizontalLineToRelative(-236f)
            verticalLineToRelative(-54.4f)
            horizontalLineToRelative(0f)
            close()
        }
        path(
            fill = SolidColor(player2BackgroundColor),
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 2f
        ) {
            moveTo(1529.8f, 975f)
            horizontalLineToRelative(94f)
            verticalLineToRelative(76f)
            horizontalLineToRelative(-94f)
            close()
        }
    }.build()
}
