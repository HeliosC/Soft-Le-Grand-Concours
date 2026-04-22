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
import org.helios.quizlegrandconcours.component.AnswerStateEnum
import org.helios.quizlegrandconcours.rounds.qcm.QuizQuestionState

@Composable
fun getQuestionM3(): ImageVector {
    return ImageVector.Builder(
        name = "QuestionsM3",
        defaultWidth = 909.98.dp,
        defaultHeight = 174.73.dp,
        viewportWidth = 909.98f,
        viewportHeight = 174.73f
    ).apply {
        path(fill = SolidColor(Color(0xFF000000))) {
            moveTo(25.78f, 12.71f)
            lineTo(893.49f, 12.71f)
            arcTo(16.49f, 16.49f, 0f, isMoreThanHalf = false, isPositiveArc = true, 909.98f, 29.2f)
            lineTo(909.98f, 158.24f)
            arcTo(16.49f, 16.49f, 0f, isMoreThanHalf = false, isPositiveArc = true, 893.49f, 174.73f)
            lineTo(25.78f, 174.73f)
            arcTo(16.49f, 16.49f, 0f, isMoreThanHalf = false, isPositiveArc = true, 9.29f, 158.24f)
            lineTo(9.29f, 29.2f)
            arcTo(16.49f, 16.49f, 0f, isMoreThanHalf = false, isPositiveArc = true, 25.78f, 12.71f)
            close()
        }
        path(fill = SolidColor(Color(0xFFFFD200))) {
            moveTo(15.66f, 0f)
            lineTo(885.03f, 0f)
            arcTo(15.66f, 15.66f, 0f, isMoreThanHalf = false, isPositiveArc = true, 900.69f, 15.66f)
            lineTo(900.69f, 146.36f)
            arcTo(15.66f, 15.66f, 0f, isMoreThanHalf = false, isPositiveArc = true, 885.03f, 162.02f)
            lineTo(15.66f, 162.02f)
            arcTo(15.66f, 15.66f, 0f, isMoreThanHalf = false, isPositiveArc = true, 0f, 146.36f)
            lineTo(0f, 15.66f)
            arcTo(15.66f, 15.66f, 0f, isMoreThanHalf = false, isPositiveArc = true, 15.66f, 0f)
            close()
        }
    }.build()
}
