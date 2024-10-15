package org.helios.quizlegrandconcours.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Text
import androidx.compose.material.ripple.LocalRippleTheme
import androidx.compose.material.ripple.RippleAlpha
import androidx.compose.material.ripple.RippleTheme
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import org.helios.quizlegrandconcours.QuestionGameData
import org.helios.quizlegrandconcours.QuizQuestionState

@Composable
fun Answer(
    modifier: Modifier,
    question: QuestionGameData,
    answer: AnswerEnum,
    idPosition: AnswerIdPositionEnum,
    correctAnswer: Char,
    state: QuizQuestionState,
    onAnswerRevealed: (Char) -> Unit
) {
    val answerState = if (state != QuizQuestionState.CORRECT_ANSWERS_DISPLAYED)
        AnswerStateEnum.IDLE
    else {
        if(correctAnswer == answer.answer)
            AnswerStateEnum.CORRECT
        else
            AnswerStateEnum.WRONG
    }

    val animatedAnswerColor by animateColorAsState(
        answerState.color,
        animationSpec = tween(1000, easing = LinearEasing),
        label = "color"
    )

    CompositionLocalProvider(LocalRippleTheme provides NoRippleTheme) {
        Button(
            modifier = modifier
                .padding(16.dp)
                //.drawBehind { drawRect(answerState.color) },
                .background(animatedAnswerColor, CircleShape),
            colors = ButtonDefaults.textButtonColors(Color.Transparent),
            elevation = null,
            onClick = { onAnswerRevealed(answer.answer) }
        ) {
            if (idPosition == AnswerIdPositionEnum.LEFT) {
                AnswerId(answer)
            }

            Text(
                modifier = Modifier
                    .fillMaxHeight()
                    .weight(1f)
                    .wrapContentHeight(align = Alignment.CenterVertically),
                text = answer.getAnswerFromData.invoke(question),
                textAlign = TextAlign.Center,
                color = Color.White
            )

            if (idPosition == AnswerIdPositionEnum.RIGHT) {
                AnswerId(answer)
            }
        }
    }
}

@Composable
fun AnswerId(answer: AnswerEnum) {
    Text(
        modifier = Modifier,
        text = answer.answer.toString(),
        color = Color.White
    )
}

enum class AnswerEnum(val answer: Char, val getAnswerFromData: (QuestionGameData) -> String) {
    A('A', { it.a }),
    B('B', { it.b }),
    C('C', { it.c }),
    D('D', { it.d })
}

enum class AnswerStateEnum(val color: Color) {
    IDLE(Color.Blue),
    CORRECT(Color.Green),
    WRONG(Color.Gray)
}

enum class AnswerIdPositionEnum {
    LEFT,
    RIGHT
}

val answerModifier = Modifier.fillMaxWidth()//.padding(16.dp).background(Color.Blue, CircleShape)
val rawAnswerModifier = Modifier.fillMaxWidth()

private object NoRippleTheme : RippleTheme {
    @Composable
    override fun defaultColor() = Color.Unspecified

    @Composable
    override fun rippleAlpha(): RippleAlpha = RippleAlpha(0.0f,0.0f,0.0f,0.0f)
}

