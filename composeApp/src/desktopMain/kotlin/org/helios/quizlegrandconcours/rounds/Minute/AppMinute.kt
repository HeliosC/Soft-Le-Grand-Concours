package org.helios.quizlegrandconcours.rounds.Minute

import androidx.compose.foundation.background
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.foundation.layout.*
import androidx.compose.material.Text
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.helios.quizlegrandconcours.IChangeUserName
import org.helios.quizlegrandconcours.IDeskButtonHeightChange
import org.helios.quizlegrandconcours.api.PlayerInfoAPI
import org.helios.quizlegrandconcours.component.Desk
import org.helios.quizlegrandconcours.component.DeskState
import org.helios.quizlegrandconcours.component.OnScoreChangeOnDesk
import org.helios.quizlegrandconcours.component.deskModifier
import org.helios.quizlegrandconcours.component.stopwatch.StopWatch
import org.helios.quizlegrandconcours.component.stopwatch.stopwatchPlayer
import org.helios.quizlegrandconcours.model.QuizQuestionState
import org.helios.quizlegrandconcours.model.RoundGameState
import org.helios.quizlegrandconcours.model.TimerStateM3
import org.helios.quizlegrandconcours.util.GlobalConst
import org.helios.quizlegrandconcours.util.ListUtil.splitIndexed
import org.helios.quizlegrandconcours.util.repeatElementHorizontally
import org.helios.quizlegrandconcours.util.verticalGrid3Layers
import org.helios.quizlegrandconcours.viewmodel.FinalViewModel
import org.helios.quizlegrandconcours.viewmodel.MinuteViewModel
import org.jetbrains.compose.ui.tooling.preview.Preview

object MinuteConst {
    const val MAX_TIME = 40_000L

    object Sound {
        const val TIMEOUT = GlobalConst.Sound.TIMEOUT
    }
}

@Composable
@Preview
fun AppMinute(
    viewModel: MinuteViewModel,
    playerVoiceState: Map<Int, Boolean>,
    deskButtonHeight: Int,
    deskButtonHeightChange: IDeskButtonHeightChange,
    deskHeightUpdate: Boolean,
    iChangeUsername: IChangeUserName

    //players: List<Pair<Int, PlayerInfoAPI>>,
    //currentPlayer: Int,
    //desksState: SnapshotStateList<DeskState>,
    //playerStopWatches: SnapshotStateMap<Int, StopWatch>,
    //timerState: TimerStateM3,
    //playerVoiceState : List<Boolean>,
    //deskButtonHeight: MutableState<Int>,
    //deskHeightUpdate: Boolean,

    //scores: SnapshotStateMap<Int, Int>
) {
    val uiState by viewModel.state.collectAsState()

    MaterialTheme {
        Column(Modifier.background(Color.Transparent).padding(16.dp).fillMaxSize()) {
            Box(Modifier.weight(1f).fillMaxSize().background(Color.Transparent))

            Box(Modifier.weight(4f).fillMaxSize().background(Color.Transparent)) {
                val getDesk: @Composable RowScope.(nDesk: Int) -> Unit = { nDesk ->
                    if (nDesk <= uiState.players.lastIndex) {
                        val (id, player) = uiState.players[nDesk]

                        Desk(
                            modifier = deskModifier.weight(1f).wrapContentHeight(),
                            id = id,
                            score = 0,
                            answer = null,
                            onScoreChangedOnDesk = object : OnScoreChangeOnDesk {
                                override fun onScoreIncrease(id: Int) {}
                                override fun onScoreDecrease(id: Int) {}
                            },
                            gameState = QuizQuestionState.SCORES,
                            player = player,
                            deskState = uiState.desksState[id] ?: DeskState.IDLE, //Playing / Waiting / eliminated
                            iChangeUsername = iChangeUsername,
                            deskButtonHeight = deskButtonHeight,
                            deskButtonHeightChange = deskButtonHeightChange,
                            deskHeightUpdate = deskHeightUpdate,
                            isSpeaking = playerVoiceState[nDesk] ?: false
                        ) {
                            viewModel.stopWatches[id]?.let {
                                stopwatchPlayer(
                                    state = if (id == uiState.currentPlayer) uiState.timerState else TimerStateM3.PAUSE,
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

                uiState.players.splitIndexed(*RoundGameState.MINUTE.playerRows).forEachIndexed { rowIndex, playersRow ->
                    verticalGrid3Layers(rowIndex) {
                        repeatElementHorizontally(playersRow.size, RoundGameState.MINUTE.playerRows.max() + 2) { indexInRow ->
                            getDesk(playersRow[indexInRow].index)
                        }
                    }
                }
            }
        }
    }
}
