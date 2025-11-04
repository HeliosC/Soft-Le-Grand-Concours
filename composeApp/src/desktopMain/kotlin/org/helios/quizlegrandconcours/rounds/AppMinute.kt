package org.helios.quizlegrandconcours.rounds

import androidx.compose.foundation.background
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.foundation.layout.*
import androidx.compose.material.Text
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.helios.quizlegrandconcours.IChangeUserName
import org.helios.quizlegrandconcours.api.PlayerInfoAPI
import org.helios.quizlegrandconcours.component.Desk
import org.helios.quizlegrandconcours.component.DeskState
import org.helios.quizlegrandconcours.component.OnScoreChangeOnDesk
import org.helios.quizlegrandconcours.component.deskModifier
import org.helios.quizlegrandconcours.component.stopwatch.StopWatch
import org.helios.quizlegrandconcours.component.stopwatch.stopwatchPlayer
import org.helios.quizlegrandconcours.model.QuestionClassicData
import org.helios.quizlegrandconcours.model.QuizQuestionState
import org.helios.quizlegrandconcours.model.TimerStateM3
import org.helios.quizlegrandconcours.util.repeatElementHorizontally
import org.helios.quizlegrandconcours.util.verticalGrid3Layers
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
@Preview
fun AppMinute(
    players: List<Pair<Int, PlayerInfoAPI>>,
    currentPlayer: Int,
    desksState: SnapshotStateList<DeskState>,
    playerStopWatches: SnapshotStateMap<Int, StopWatch>,
    timerState: TimerStateM3,
    deskButtonHeight: MutableState<Int>,
    deskHeightUpdate: Boolean,

    //scores: SnapshotStateMap<Int, Int>
) {
    MaterialTheme {
        Column(Modifier.background(Color.Transparent).padding(16.dp).fillMaxSize()) {
            Box(Modifier.weight(1f).fillMaxSize().background(Color.Transparent))

            Box(Modifier.weight(4f).fillMaxSize().background(Color.Transparent)) {
                val getDesk: @Composable RowScope.(nDesk: Int) -> Unit = { nDesk ->
                    if (nDesk <= players.lastIndex) {
                        val id = players[nDesk].first

                        Desk(
                            modifier = deskModifier.weight(1f).wrapContentHeight(),
                            id = id,
                            score = 0,
                            answer = null,
                            onScoreChangedOnDesk = object : OnScoreChangeOnDesk {
                                override fun onScoreIncrease(id: Int) {}
                                override fun onScoreDecrease(id: Int) {}
                            },
                            correctAnswer = 'X',
                            gameState = QuizQuestionState.SCORES,
                            player = players[nDesk].second,
                            deskState = desksState[id], //Playing / Waiting / eliminated
                            iChangeUsername = object : IChangeUserName { override fun newUsername(id: Int, username: String) {} },
                            deskButtonHeight = deskButtonHeight,
                            deskHeightUpdate = deskHeightUpdate
                        ) {
                            playerStopWatches[id]?.let {
                                stopwatchPlayer(
                                    state = if (id == currentPlayer) timerState else TimerStateM3.PAUSE,
                                    stopwatch = it
                                ) {
                                    val (seconds, fraction) = it.formattedTime.split(":")

                                    Column(
                                        modifier = Modifier.fillMaxHeight(),
                                        verticalArrangement = Arrangement.Center,
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = seconds,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 30.sp,
                                            color = Color.Black
                                        )

                                        Text(
                                            text = fraction,
                                            fontWeight = FontWeight.Normal,
                                            fontSize = 25.sp,
                                            color = Color.Black
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                val deskOnLine1 = 3
                val deskOnLine2 = 2
                val deskOnLine3 = 1
                val maxDeskOnLine = 6

                verticalGrid3Layers(0) {
                    repeatElementHorizontally(deskOnLine1, maxDeskOnLine) { index ->
                        getDesk(index)
                    }
                }

                verticalGrid3Layers(1) {
                    repeatElementHorizontally(deskOnLine2, maxDeskOnLine) { index ->
                        getDesk(index + deskOnLine1)
                    }
                }

                verticalGrid3Layers(2) {
                    repeatElementHorizontally(deskOnLine3, maxDeskOnLine) { index ->
                        getDesk(index + deskOnLine1 + deskOnLine2)
                    }
                }
            }
        }
    }
}
