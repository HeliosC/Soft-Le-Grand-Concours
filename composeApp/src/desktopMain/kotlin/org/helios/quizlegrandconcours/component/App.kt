package org.helios.quizlegrandconcours.component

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
import org.helios.quizlegrandconcours.IAdminAction
import org.helios.quizlegrandconcours.IChangeUserName
import org.helios.quizlegrandconcours.api.PlayerInfoAPI
import org.helios.quizlegrandconcours.model.QuestionGameData
import org.helios.quizlegrandconcours.model.QuizQuestionState
import org.helios.quizlegrandconcours.model.RoundGameState
import org.helios.quizlegrandconcours.util.repeatElementHorizontally
import org.helios.quizlegrandconcours.util.verticalPercentageOffset
import org.jetbrains.compose.ui.tooling.preview.Preview

const val RATIO_TO_1080 = 1.33f
@Composable
@Preview
fun App(
    currentQuestion: QuestionGameData?,
    state: MutableState<QuizQuestionState>,
    answers: List<Char?>,
    correctAnswer: MutableState<Char>,
    scores: List<Int>, //Inter only getScore
    scoresM2: List<Int>,
    players: List<PlayerInfoAPI>,
    adminAction: IAdminAction,
    desksState: SnapshotStateList<DeskState>,
    roundState: RoundGameState,
    iChangeUsername: IChangeUserName
) {
    val onScoreChangeOnDesk = object : OnScoreChangeOnDesk {
        override fun onScoreDecrease(id: Int) {
            adminAction.decreasePlayerScore(id)
        }

        override fun onScoreIncrease(id: Int) {
            adminAction.increasePlayerScore(id)
        }
    }

    MaterialTheme {
        Box(Modifier.fillMaxSize().background(Color.Cyan).padding(horizontal = 16.dp)) {
            var nDesk = 0

            val getDesk: @Composable RowScope.() -> Unit = {
                Desk(
                    modifier = deskModifier.weight(1f),
                    id = nDesk,
                    score = scores[nDesk] + (if (roundState == RoundGameState.M2) scoresM2[nDesk] else 0),
                    answer = answers.getOrNull(nDesk),
                    onScoreChangedOnDesk = onScoreChangeOnDesk,
                    correctAnswer = correctAnswer.value,
                    gameState = state.value,
                    player = players.getOrNull(nDesk),
                    deskState =
                    if (roundState == RoundGameState.M1 && desksState[nDesk] == DeskState.ELIMINATED)
                        DeskState.IDLE
                    else
                        desksState[nDesk],
                    iChangeUsername = iChangeUsername
                )

                nDesk++
            }

            verticalPercentageOffset(0f) {
                repeatElementHorizontally(7, 7) {
                    getDesk()
                }
            }

            verticalPercentageOffset(0.22f) {
                repeatElementHorizontally(6, 7) {
                    getDesk()
                }
            }

            verticalPercentageOffset(0.44f) {
                repeatElementHorizontally(5, 7) {
                    getDesk()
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
                        verticalPercentageOffset(0.75f) {
                            Box(Modifier.weight(1f))
                            Column(Modifier.weight(5f)) {
                                QuestionProgressBar(
                                    modifier = Modifier.padding(horizontal = 16.dp),
                                    state.value == QuizQuestionState.QUESTION_CD || state.value == QuizQuestionState.ANSWER_CD_END || state.value == QuizQuestionState.ANSWER_DISPLAYED || state.value == QuizQuestionState.CORRECT_ANSWERS_DISPLAYED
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
                                                .padding(8.dp)
                                                //.padding(16.dp)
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
                                                state = state.value,
                                                adminAction::onAnswerRevealed
                                            )
                                            Answer(
                                                modifier = answerModifier.weight(1f),
                                                question = currentQuestion,
                                                answer = AnswerEnum.B,
                                                idPosition = AnswerIdPositionEnum.LEFT,
                                                correctAnswer.value,
                                                state.value,
                                                adminAction::onAnswerRevealed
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
                                                adminAction::onAnswerRevealed
                                            )
                                            Answer(
                                                modifier = answerModifier.weight(1f),
                                                question = currentQuestion,
                                                answer = AnswerEnum.D,
                                                idPosition = AnswerIdPositionEnum.LEFT,
                                                correctAnswer.value,
                                                state.value,
                                                adminAction::onAnswerRevealed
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