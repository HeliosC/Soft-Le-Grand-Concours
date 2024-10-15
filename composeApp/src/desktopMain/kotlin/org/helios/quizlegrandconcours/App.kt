package org.helios.quizlegrandconcours

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import org.helios.quizlegrandconcours.component.*
import org.jetbrains.compose.ui.tooling.preview.Preview

const val RATIO_TO_1080 = 1.33f
@Composable
@Preview
fun App(
    currentQuestion: QuestionGameData?,
    state: MutableState<QuizQuestionState>,
    answers: List<Char?>,
    correctAnswer: MutableState<Char>,
    scores: SnapshotStateList<Int>,
    players: List<PlayerInfoAPI>
) {

    println("players ${players.toList()}")

    //var isQuestionLoading = remember { mutableStateOf(state.value == QuizQuestionState.QUESTION_CD)}

    val onScoreChange = object : OnScoreChange {
        override fun onScoreDecrease(id: Int) {
            scores[id] = scores[id] - 1
        }

        override fun onScoreIncrease(id: Int) {
            scores[id] = scores[id] + 1
        }
    }

    val onAnswerRevealed: (Char) -> Unit = {
        if (state.value == QuizQuestionState.ANSWER_DISPLAYED || state.value == QuizQuestionState.CORRECT_ANSWERS_DISPLAYED) {
            state.value = QuizQuestionState.CORRECT_ANSWERS_DISPLAYED
            correctAnswer.value = it
        }
    }

    MaterialTheme {
        Box(Modifier.fillMaxSize().background(Color.Cyan).padding(horizontal = 16.dp)) {
            var nDesk = 0

            Column {
                Row(Modifier.weight(9f)) {
                    repeat(7) {

                        Desk(
                            modifier = deskModifier.weight(1f),
                            id = nDesk,
                            score = scores[nDesk],
                            state = state.value,
                            answer = answers.getOrNull(nDesk),
                            correctAnswer = correctAnswer.value,
                            player = players.getOrNull(nDesk),
                            onScoreChanged = onScoreChange
                        )
                        nDesk++
                    }
                }
            }

            Column {
                Box(Modifier.weight(22f))
                Row(Modifier.weight(78f)) {
                    Box(Modifier.weight(1/2f))
                    repeat(6) {
                        Desk(
                            modifier = deskModifier.weight(1f),
                            id = nDesk,
                            score = scores[nDesk],
                            answer = answers.getOrNull(nDesk),
                            onScoreChanged = onScoreChange,
                            correctAnswer = correctAnswer.value,
                            state = state.value,
                            player = players.getOrNull(nDesk)
                        )
                        nDesk++
                    }
                    Box(Modifier.weight(1/2f))
                }
            }

            Column {
                Box(Modifier.weight(44f))
                Row(Modifier.weight(56f)) {
                    Box(Modifier.weight(1f))
                    repeat(5) {
                        Desk(
                            modifier = deskModifier.weight(1f),
                            id = nDesk,
                            score = scores[nDesk],
                            answer = answers.getOrNull(nDesk),
                            onScoreChanged = onScoreChange,
                            correctAnswer = correctAnswer.value,
                            state = state.value,
                            player = players.getOrNull(nDesk)
                        )
                        nDesk++
                    }
                    Box(Modifier.weight(1f))
                }
            }

            //Question Section
            AnimatedVisibility(
                visible = state.value != QuizQuestionState.SCORES,
                enter = slideInVertically(initialOffsetY = { fullHeight -> fullHeight/2 }),
                exit = slideOutVertically(targetOffsetY = { fullHeight -> fullHeight/2 }),
            ) {
                if (currentQuestion != null) {
                    Column {
                        Box(Modifier.weight(75f))
                        Row(Modifier.weight(25f)) {
                            Box(Modifier.weight(1f))
                            Column(Modifier.weight(5f)) {

                                println("App ${state.value}")
                                QuestionProgressBar(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    state.value == QuizQuestionState.QUESTION_CD || state.value == QuizQuestionState.ANSWER_DISPLAYED || state.value == QuizQuestionState.CORRECT_ANSWERS_DISPLAYED
                                )
                                Row {
                                    //Image
                                    if (currentQuestion.url != null) {
                                        Box(Modifier.padding(16.dp).aspectRatio(16/9f).fillMaxHeight().background(Color.Transparent)) {
                                            AsyncImage(
                                                modifier = Modifier.fillMaxSize(),
                                                model = currentQuestion.url,
                                                contentDescription = "Question illustration",
                                                filterQuality = FilterQuality.High
                                            )
                                        }
                                    }
                                    //Question
                                    Column(Modifier.fillMaxSize()) {
                                        Text(
                                            modifier = Modifier
                                                .fillMaxSize()
                                                .padding(16.dp)
                                                .weight(2f)
                                                .background(Color.Blue, CircleShape)
                                                .wrapContentHeight(align = Alignment.CenterVertically),
                                            color = Color.White,
                                            text = "${currentQuestion.n}) ${currentQuestion.question}",
                                            textAlign = TextAlign.Center
                                        )
                                        Row(rawAnswerModifier.weight(1f)) {
                                            Answer(
                                                modifier = answerModifier.weight(1f),
                                                question = currentQuestion,
                                                answer = AnswerEnum.A,
                                                idPosition = AnswerIdPositionEnum.RIGHT,
                                                correctAnswer = correctAnswer.value,
                                                state = state.value
                                            ) { onAnswerRevealed(it) }
                                            Answer(
                                                modifier = answerModifier.weight(1f),
                                                question = currentQuestion,
                                                answer = AnswerEnum.B,
                                                idPosition = AnswerIdPositionEnum.LEFT,
                                                correctAnswer.value,
                                                state.value,
                                                { onAnswerRevealed(it) }
                                            )
                                        }
                                        Row(rawAnswerModifier.weight(1f)) {
                                            Answer(
                                                modifier = answerModifier.weight(1f),
                                                question = currentQuestion,
                                                answer = AnswerEnum.C,
                                                idPosition = AnswerIdPositionEnum.RIGHT,
                                                correctAnswer.value,
                                                state.value,
                                                { onAnswerRevealed(it) }
                                            )
                                            Answer(
                                                modifier = answerModifier.weight(1f),
                                                question = currentQuestion,
                                                answer = AnswerEnum.D,
                                                idPosition = AnswerIdPositionEnum.LEFT,
                                                correctAnswer.value,
                                                state.value,
                                                { onAnswerRevealed(it) }
                                            )
                                        }
                                    }
                                }
                            }
                            Box(Modifier.weight(1f))
                        }
                    }
                }
            }
        }
    }
}