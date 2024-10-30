package org.helios.quizlegrandconcours.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import org.helios.quizlegrandconcours.IAdminAction
import org.helios.quizlegrandconcours.IChangeUserName
import org.helios.quizlegrandconcours.api.PlayerInfoAPI
import org.helios.quizlegrandconcours.model.QuizQuestionState
import org.helios.quizlegrandconcours.model.TimerStateM3
import org.jetbrains.compose.ui.tooling.preview.Preview
import kotlin.time.Duration.Companion.seconds

//const val RATIO_TO_1080 = 1.33f
@Composable
@Preview
fun AppM3(
    scores: SnapshotStateMap<Int, Int>, //Inter only getScore
    players: List<Pair<Int, PlayerInfoAPI>>,
    adminAction: IAdminAction,
    desksState: SnapshotStateList<DeskState>,
    iChangeUsername: IChangeUserName,
    themes: List<Pair<String, Boolean>>,
    timerState: TimerStateM3
) {
    val onScoreChangeOnDesk = object : OnScoreChangeOnDesk {
        override fun onScoreDecrease(id: Int) {
            adminAction.decreasePlayerScoreM3(id)
        }

        override fun onScoreIncrease(id: Int) {
            adminAction.increasePlayerScoreM3(id)
        }
    }

    var timer by remember { mutableStateOf(0) }
    if (timerState == TimerStateM3.IDLE) {
        timer = 90
    }

    LaunchedEffect(timerState) {
        if (timerState != TimerStateM3.START) cancel("Timer stopped")

        while(timer > 0) {
            delay(1.seconds)
            timer--
        }
        cancel("timer end")
    }

    MaterialTheme {
        Box(Modifier.fillMaxSize().background(Color.Cyan).padding(horizontal = 16.dp)) {
            Column {
                Row(Modifier.weight(22f).wrapContentHeight(Alignment.CenterVertically)) {
                    Box(Modifier.weight(2f))
                    Column(Modifier.weight(3f)) {
                        Row {
                            for (theme in themes.subList(0, themes.size/2)) {
                                Button(
                                    modifier = ThemeButtonStyle.weight(1f),
                                    colors = ButtonDefaults.buttonColors(
                                        backgroundColor = if (theme.second) Color.Gray else Color.Blue,
                                        contentColor = Color.White
                                    ),
                                    onClick = { adminAction.selectTheme(themes.indexOf(theme), !theme.second) }
                                ) {
                                    Text(theme.first)
                                }
                            }
                        }
                        Row {
                            for (theme in themes.subList(themes.size/2, themes.size)) {
                                Button(
                                    modifier = ThemeButtonStyle.weight(1f),
                                    colors = ButtonDefaults.buttonColors(
                                        backgroundColor = if (theme.second) Color.Gray else Color.Blue,
                                        contentColor = Color.White
                                    ),
                                    onClick = { adminAction.selectTheme(themes.indexOf(theme), !theme.second) }
                                ) {
                                    Text(theme.first)
                                }
                            }
                        }
                    }
                    Box(Modifier.weight(2f))
                }

                Box(Modifier.weight(78f))
            }

            Row {
                Box(Modifier.weight(2f).fillMaxSize().align(Alignment.CenterVertically)) {
                    Text(
                        modifier = Modifier.align(Alignment.Center),
                        text = timer.toString(),
                        textAlign = TextAlign.Center,
                        style = TextStyle(
                            fontSize = TextUnit(100f, TextUnitType.Sp)
                        )
                    )
                }
                Box(Modifier.weight(3f))
                Box(Modifier.weight(2f).fillMaxSize().align(Alignment.CenterVertically)) {
                    Text(
                        modifier = Modifier.align(Alignment.Center),
                        text = timer.toString(),
                        textAlign = TextAlign.Center,
                        style = TextStyle(
                            fontSize = TextUnit(100f, TextUnitType.Sp)
                        )
                    )
                }
            }

            var nDesk = 0
            Column {
                Box(Modifier.weight(22f))
                Row(Modifier.weight(78f)) {
                    Box(Modifier.weight(2f))
                    repeat(3) {
                        if (players.size > nDesk) {
                            Desk(
                                modifier = deskModifier.weight(1f),
                                id = players[nDesk].first,
                                score = scores[players[nDesk].first] ?: 0,
                                answer = null,
                                onScoreChangedOnDesk = onScoreChangeOnDesk,
                                correctAnswer = 'X',
                                gameState = QuizQuestionState.SCORES,
                                player = players[nDesk].second,
                                deskState = desksState[players[nDesk].first],
                                iChangeUsername = iChangeUsername
                            )
                            nDesk++
                        }
                    }
                    Box(Modifier.weight(2f))
                }
            }

            Column {
                Box(Modifier.weight(44f))
                Row(Modifier.weight(56f)) {
                    Box(Modifier.weight(2.5f))
                    repeat(2) {
                        if (players.size > nDesk) {
                            Desk(
                                modifier = deskModifier.weight(1f),
                                id = players[nDesk].first,
                                score = scores[players[nDesk].first] ?: 0,
                                answer = null,
                                onScoreChangedOnDesk = onScoreChangeOnDesk,
                                correctAnswer = 'X',
                                gameState = QuizQuestionState.SCORES,
                                player = players[nDesk].second,
                                deskState = desksState[players[nDesk].first],
                                iChangeUsername = iChangeUsername
                            )
                            nDesk++
                        }
                    }
                    Box(Modifier.weight(2.5f))
                }
            }
        }
    }
}

val ThemeButtonStyle = Modifier.padding(5.dp)