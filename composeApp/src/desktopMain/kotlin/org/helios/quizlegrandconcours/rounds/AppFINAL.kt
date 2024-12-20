package org.helios.quizlegrandconcours.rounds

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.DpOffset
import org.helios.quizlegrandconcours.IAdminAction
import org.helios.quizlegrandconcours.IChangeUserName
import org.helios.quizlegrandconcours.api.PlayerInfoAPI
import org.helios.quizlegrandconcours.component.Desk
import org.helios.quizlegrandconcours.component.DeskState
import org.helios.quizlegrandconcours.component.OnScoreChangeOnDesk
import org.helios.quizlegrandconcours.component.ThemeStatus
import org.helios.quizlegrandconcours.component.deskModifier
import org.helios.quizlegrandconcours.model.QuizQuestionState
import org.helios.quizlegrandconcours.model.RoundGameState
import org.helios.quizlegrandconcours.util.repeatElementHorizontally
import org.helios.quizlegrandconcours.util.verticalGrid1Layer
import org.jetbrains.compose.ui.tooling.preview.Preview

//const val RATIO_TO_1080 = 1.33f
@Composable
@Preview
fun AppFINAL(
    scores: SnapshotStateMap<Int, Int>, //Inter only getScore
    players: List<Pair<Int, PlayerInfoAPI>>,
    adminAction: IAdminAction,
    desksState: SnapshotStateList<DeskState>,
    iChangeUsername: IChangeUserName,
    playerBuzzerOrder: List<Int>,
    deskButtonHeight: MutableState<Int>,
    deskHeightUpdate: Boolean
) {
    val onScoreChangeOnDesk = object : OnScoreChangeOnDesk {
        override fun onScoreDecrease(id: Int) {
            adminAction.decreasePlayerScoreFINAL(id, 1)
        }

        override fun onScoreIncrease(id: Int) {
            adminAction.increasePlayerScoreFINAL(id, 1)
        }
    }

    MaterialTheme {
            Column(Modifier.fillMaxSize().background(Color.Transparent)) {
            Box(Modifier.weight(0.5f))
            Box(Modifier.weight(4f).fillMaxSize().background(Color.Transparent)
                //.padding(horizontal = 16.dp)
            ) {
                val getDesk: @Composable RowScope.(nDesk: Int) -> Unit = { nDesk ->
                    if (nDesk <= players.lastIndex) {
                        val id = players[nDesk].first
                        Desk(
                            modifier = deskModifier.weight(1f),
                            id = id,
                            score = scores[id] ?: 0,
                            answer = null,
                            onScoreChangedOnDesk = onScoreChangeOnDesk,
                            correctAnswer = 'X',
                            gameState = QuizQuestionState.SCORES,
                            player = players[nDesk].second,
                            deskState = desksState[id],
                            //visibleBuzzRemaining = 2 - playerBuzzerOrder.count { it == players[nDesk].first },
                            iChangeUsername = iChangeUsername,
                            deskButtonHeight = deskButtonHeight,
                            deskHeightUpdate = deskHeightUpdate,
                            withBuzzer = true,
                            isOnePlayerBuzzing = desksState.any { it.isBuzzing() },
                            hasBuzzersRemaining = desksState[id].hasBuzzersRemaining(RoundGameState.FINAL)
                        )
                    }
                }

                val deskOnLine1 = 3
                val maxDeskOnLine = 7

                verticalGrid1Layer {
                    repeatElementHorizontally(deskOnLine1, 4) { index ->
                        getDesk(index)
                    }
                }

                /*Box(modifier.fillMaxSize()) {
                    val elementWeight = 0.5f
                    Column {
                        Box(Modifier.weight((1-elementWeight)/2))

                        Row(Modifier.weight(elementWeight).background(Color.Transparent)) {
                            element.invoke(this)
                        }

                        Box(Modifier.weight((1-elementWeight)/2))
                    }
                }*/

                /*var nDesk = 0
                Column {
                    Box(Modifier.weight(22f))
                    Box(Modifier.weight(78f)) {
                        Row {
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
                                        deskState = desksState[nDesk],
                                        iChangeUsername = iChangeUsername
                                    )
                                    nDesk++
                                }
                            }
                            Box(Modifier.weight(2f))
                        }
                    }
                }*/
            }
            Box(Modifier.weight(0.5f))
        }
    }
}