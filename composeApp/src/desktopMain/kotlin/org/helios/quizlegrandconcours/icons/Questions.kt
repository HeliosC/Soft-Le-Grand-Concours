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
fun getQuestion(answer: Char?, stateM1: QuizQuestionState): ImageVector {
    return ImageVector.Builder(
        name = "Questions",
        defaultWidth = 1207.9.dp,
        defaultHeight = 529.5.dp,
        viewportWidth = 1207.9f,
        viewportHeight = 529.5f
    ).apply {

        val animDuration = if (stateM1 != QuizQuestionState.QUESTION_DISPLAYED) 1000 else 0

        val colorA by animateColorAsState(
            when (answer) {
                null -> AnswerStateEnum.IDLE
                'A' -> AnswerStateEnum.CORRECT
                else -> AnswerStateEnum.WRONG
            }.color,
            animationSpec = tween(animDuration, easing = LinearEasing),
            label = "colorA"
        )
        val colorB by animateColorAsState(
            when (answer) {
                null -> AnswerStateEnum.IDLE
                'B' -> AnswerStateEnum.CORRECT
                else -> AnswerStateEnum.WRONG
            }.color,
            animationSpec = tween(animDuration, easing = LinearEasing),
            label = "colorB"
        )
        val colorC by animateColorAsState(
            when (answer) {
                null -> AnswerStateEnum.IDLE
                'C' -> AnswerStateEnum.CORRECT
                else -> AnswerStateEnum.WRONG
            }.color,
            animationSpec = tween(animDuration, easing = LinearEasing),
            label = "colorC"
        )
        val colorD by animateColorAsState(
            when (answer) {
                null -> AnswerStateEnum.IDLE
                'D' -> AnswerStateEnum.CORRECT
                else -> AnswerStateEnum.WRONG
            }.color,
            animationSpec = tween(animDuration, easing = LinearEasing),
            label = "colorD"
        )

        path(fill = SolidColor(Color(0xFF000000))) {
            moveTo(84.7f, 284.3f)
            lineTo(512.8f, 284.3f)
            arcTo(15.2f, 15.2f, 0f, isMoreThanHalf = false, isPositiveArc = true, 528f, 299.5f)
            lineTo(528f, 364f)
            arcTo(15.2f, 15.2f, 0f, isMoreThanHalf = false, isPositiveArc = true, 512.8f, 379.2f)
            lineTo(84.7f, 379.2f)
            arcTo(15.2f, 15.2f, 0f, isMoreThanHalf = false, isPositiveArc = true, 69.5f, 364f)
            lineTo(69.5f, 299.5f)
            arcTo(15.2f, 15.2f, 0f, isMoreThanHalf = false, isPositiveArc = true, 84.7f, 284.3f)
            close()
        }
        //A
        path(fill = SolidColor(colorA)) {
            moveTo(71.1f, 271.5f)
            lineTo(499.7f, 271.5f)
            arcTo(14.9f, 14.9f, 0f, isMoreThanHalf = false, isPositiveArc = true, 514.7f, 286.4f)
            lineTo(514.7f, 351.5f)
            arcTo(14.9f, 14.9f, 0f, isMoreThanHalf = false, isPositiveArc = true, 499.7f, 366.5f)
            lineTo(71.1f, 366.5f)
            arcTo(14.9f, 14.9f, 0f, isMoreThanHalf = false, isPositiveArc = true, 56.2f, 351.5f)
            lineTo(56.2f, 286.4f)
            arcTo(14.9f, 14.9f, 0f, isMoreThanHalf = false, isPositiveArc = true, 71.1f, 271.5f)
            close()
        }
        path(fill = SolidColor(Color(0xFF000000))) {
            moveTo(707.2f, 284.3f)
            lineTo(1134.8f, 284.3f)
            arcTo(15.4f, 15.4f, 0f, isMoreThanHalf = false, isPositiveArc = true, 1150.2f, 299.7f)
            lineTo(1150.2f, 363.8f)
            arcTo(15.4f, 15.4f, 0f, isMoreThanHalf = false, isPositiveArc = true, 1134.8f, 379.2f)
            lineTo(707.2f, 379.2f)
            arcTo(15.4f, 15.4f, 0f, isMoreThanHalf = false, isPositiveArc = true, 691.8f, 363.8f)
            lineTo(691.8f, 299.7f)
            arcTo(15.4f, 15.4f, 0f, isMoreThanHalf = false, isPositiveArc = true, 707.2f, 284.3f)
            close()
        }
        //B
        path(fill = SolidColor(colorB)) {
            moveTo(693.4f, 271.5f)
            lineTo(1122.1f, 271.5f)
            arcTo(14.9f, 14.9f, 0f, isMoreThanHalf = false, isPositiveArc = true, 1136.9f, 286.4f)
            lineTo(1136.9f, 351.6f)
            arcTo(14.9f, 14.9f, 0f, isMoreThanHalf = false, isPositiveArc = true, 1122.1f, 366.5f)
            lineTo(693.4f, 366.5f)
            arcTo(14.9f, 14.9f, 0f, isMoreThanHalf = false, isPositiveArc = true, 678.5f, 351.6f)
            lineTo(678.5f, 286.4f)
            arcTo(14.9f, 14.9f, 0f, isMoreThanHalf = false, isPositiveArc = true, 693.4f, 271.5f)
            close()
        }
        path(fill = SolidColor(Color(0xFF000000))) {
            moveTo(84.7f, 434.5f)
            lineTo(512.7f, 434.5f)
            arcTo(15.2f, 15.2f, 0f, isMoreThanHalf = false, isPositiveArc = true, 528f, 449.8f)
            lineTo(528f, 514.3f)
            arcTo(15.2f, 15.2f, 0f, isMoreThanHalf = false, isPositiveArc = true, 512.7f, 529.5f)
            lineTo(84.7f, 529.5f)
            arcTo(15.2f, 15.2f, 0f, isMoreThanHalf = false, isPositiveArc = true, 69.5f, 514.3f)
            lineTo(69.5f, 449.8f)
            arcTo(15.2f, 15.2f, 0f, isMoreThanHalf = false, isPositiveArc = true, 84.7f, 434.5f)
            close()
        }
        //C
        path(fill = SolidColor(colorC)) {
            moveTo(71.3f, 421.8f)
            lineTo(499.5f, 421.8f)
            arcTo(15.2f, 15.2f, 0f, isMoreThanHalf = false, isPositiveArc = true, 514.7f, 436.9f)
            lineTo(514.7f, 501.6f)
            arcTo(15.2f, 15.2f, 0f, isMoreThanHalf = false, isPositiveArc = true, 499.5f, 516.7f)
            lineTo(71.3f, 516.7f)
            arcTo(15.2f, 15.2f, 0f, isMoreThanHalf = false, isPositiveArc = true, 56.2f, 501.6f)
            lineTo(56.2f, 436.9f)
            arcTo(15.2f, 15.2f, 0f, isMoreThanHalf = false, isPositiveArc = true, 71.3f, 421.8f)
            close()
        }
        path(fill = SolidColor(Color(0xFF000000))) {
            moveTo(707f, 434.5f)
            lineTo(1135f, 434.5f)
            arcTo(15.2f, 15.2f, 0f, isMoreThanHalf = false, isPositiveArc = true, 1150.2f, 449.7f)
            lineTo(1150.2f, 514.3f)
            arcTo(15.2f, 15.2f, 0f, isMoreThanHalf = false, isPositiveArc = true, 1135f, 529.5f)
            lineTo(707f, 529.5f)
            arcTo(15.2f, 15.2f, 0f, isMoreThanHalf = false, isPositiveArc = true, 691.8f, 514.3f)
            lineTo(691.8f, 449.7f)
            arcTo(15.2f, 15.2f, 0f, isMoreThanHalf = false, isPositiveArc = true, 707f, 434.5f)
            close()
        }
        //D
        path(fill = SolidColor(colorD)) {
        //path(fill = SolidColor(Color(0xFF22b573))) {
            moveTo(693.6f, 421.8f)
            lineTo(1121.8f, 421.8f)
            arcTo(15.1f, 15.1f, 0f, isMoreThanHalf = false, isPositiveArc = true, 1136.9f, 436.9f)
            lineTo(1136.9f, 501.6f)
            arcTo(15.1f, 15.1f, 0f, isMoreThanHalf = false, isPositiveArc = true, 1121.8f, 516.7f)
            lineTo(693.6f, 516.7f)
            arcTo(15.1f, 15.1f, 0f, isMoreThanHalf = false, isPositiveArc = true, 678.5f, 501.6f)
            lineTo(678.5f, 436.9f)
            arcTo(15.1f, 15.1f, 0f, isMoreThanHalf = false, isPositiveArc = true, 693.6f, 421.8f)
            close()
        }
        path(fill = SolidColor(Color(0xFF000000))) {
            moveTo(28.8f, 14.3f)
            lineTo(1191.4f, 14.3f)
            arcTo(16.5f, 16.5f, 0f, isMoreThanHalf = false, isPositiveArc = true, 1207.9f, 30.8f)
            lineTo(1207.9f, 180.6f)
            arcTo(16.5f, 16.5f, 0f, isMoreThanHalf = false, isPositiveArc = true, 1191.4f, 197.1f)
            lineTo(28.8f, 197.1f)
            arcTo(16.5f, 16.5f, 0f, isMoreThanHalf = false, isPositiveArc = true, 12.3f, 180.6f)
            lineTo(12.3f, 30.8f)
            arcTo(16.5f, 16.5f, 0f, isMoreThanHalf = false, isPositiveArc = true, 28.8f, 14.3f)
            close()
        }
        path(fill = SolidColor(Color(0xFFFFD200))) {
            moveTo(15.7f, 0f)
            lineTo(1179.9f, 0f)
            arcTo(15.7f, 15.7f, 0f, isMoreThanHalf = false, isPositiveArc = true, 1195.5f, 15.7f)
            lineTo(1195.5f, 167.1f)
            arcTo(15.7f, 15.7f, 0f, isMoreThanHalf = false, isPositiveArc = true, 1179.9f, 182.8f)
            lineTo(15.7f, 182.8f)
            arcTo(15.7f, 15.7f, 0f, isMoreThanHalf = false, isPositiveArc = true, 0f, 167.1f)
            lineTo(0f, 15.7f)
            arcTo(15.7f, 15.7f, 0f, isMoreThanHalf = false, isPositiveArc = true, 15.7f, 0f)
            close()
        }
    }.build()
}
