package org.helios.quizlegrandconcours.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import org.helios.quizlegrandconcours.model.QuestionGameData
import org.helios.quizlegrandconcours.model.QuizQuestionState
import quizlegrandconcours.composeapp.generated.resources.Raleway_Bold
import quizlegrandconcours.composeapp.generated.resources.Res

@Composable
fun Answer2(
    modifier: Modifier,
    question: QuestionGameData,
    answer: AnswerEnum,
    idPosition: AnswerIdPositionEnum,
    correctAnswer: Char,
    state: QuizQuestionState,
    onAnswerRevealed: (Char) -> Unit
) {
    val fontAnswer = FontFamily(org.jetbrains.compose.resources.Font(Res.font.Raleway_Bold))

    val answerTextColor by animateColorAsState(
        if (state == QuizQuestionState.CORRECT_ANSWER_DISPLAYED || state == QuizQuestionState.PLAYER_ANSWERS_DISPLAYED || state == QuizQuestionState.SCORES) Color.White else Color.Black,
        animationSpec = tween(if (state != QuizQuestionState.QUESTION_DISPLAYED) 500 else 0, easing = LinearEasing),
        label = "colorAnswer"
    )

    val answerTextStyle = TextStyle(
        color = answerTextColor,
        //color = if (state == QuizQuestionState.CORRECT_ANSWER_DISPLAYED || state == QuizQuestionState.PLAYER_ANSWERS_DISPLAYED) Color.White else Color.Black,
        fontFamily = fontAnswer,
        fontSize = TextUnit(30f, TextUnitType.Sp),
        fontWeight = FontWeight.SemiBold
    )

    CompositionLocalProvider(LocalRippleTheme provides NoRippleTheme) {
        Button(
            modifier = modifier.fillMaxSize().background(Color.Transparent).wrapContentWidth(Alignment.Start),
            colors = ButtonDefaults.textButtonColors(Color.Transparent),
            //contentPadding = PaddingValues(16.dp, 0.dp),
            elevation = null,
            onClick = { onAnswerRevealed(answer.answer) }
        ) {
            AnswerId2(answer, answerTextStyle)

            Text(
                modifier = Modifier.wrapContentHeight(align = Alignment.CenterVertically),
                text = answer.getAnswerFromData.invoke(question),
                textAlign = TextAlign.Start,
                style = answerTextStyle,
            )
        }
    }
}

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
    val answerState = if (state != QuizQuestionState.PLAYER_ANSWERS_DISPLAYED)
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
                //.padding(16.dp)
                .padding(8.dp)
                //.drawBehind { drawRect(answerState.color) },
                .background(animatedAnswerColor, CircleShape),
            colors = ButtonDefaults.textButtonColors(Color.Transparent),
            //contentPadding = PaddingValues(320.dp, 0.dp),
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
                //fontSize = TextUnit(55f, TextUnitType.Sp),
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

@Composable
fun AnswerId2(answer: AnswerEnum, answerTextStyle: TextStyle) {
    Text(
        modifier = Modifier.fillMaxHeight().wrapContentHeight(align = Alignment.CenterVertically).padding(start = 8.dp).background(color = Color.Transparent),
        text = answer.answer.toString() + ") ",
        style = answerTextStyle
    )
}

enum class AnswerEnum(val answer: Char, val getAnswerFromData: (QuestionGameData) -> String) {
    A('A', { it.a }),
    B('B', { it.b }),
    C('C', { it.c }),
    D('D', { it.d })
}

enum class AnswerStateEnum(val color: Color) {
    IDLE(Color(0xFFFFFFFF)),
    CORRECT(Color(0xFF22b573)),
    WRONG(Color(0xFFb70009))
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

