package org.helios.quizlegrandconcours.rounds.splash

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.onClick
import androidx.compose.material.Card
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.helios.quizlegrandconcours.adminactions.IChangeUserName
import org.helios.quizlegrandconcours.adminactions.IDeskButtonHeightChange
import org.helios.quizlegrandconcours.api.PlayerInfoAPI
import org.helios.quizlegrandconcours.component.Desk
import org.helios.quizlegrandconcours.component.DeskState
import org.helios.quizlegrandconcours.component.deskModifier
import org.helios.quizlegrandconcours.model.TieBreakData
import org.helios.quizlegrandconcours.rounds.qcm.QCMQuestionState
import org.helios.quizlegrandconcours.util.repeatElementHorizontally
import org.helios.quizlegrandconcours.util.verticalGrid3Layers
import org.helios.quizlegrandconcours.viewmodel.SplashViewModel

@Composable
fun SplashRoundScreen(
    viewModel: SplashViewModel,
    playersData: Map<Int, PlayerInfoAPI>,
    tieBreakData: TieBreakData,
    playerVoiceState: Map<Int, Boolean>,
    deskButtonHeight: Int,
    deskButtonHeightChange: IDeskButtonHeightChange,
    deskHeightUpdate: Boolean,
    iChangeUsername: IChangeUserName
) {
    val uiState by viewModel.state.collectAsState()

    val scores by derivedStateOf {
        uiState.questions
            .map { it.state }
            .filterIsInstance<SplashQuestion.State.Won>()
            .map { it.team }
            .groupBy { it }
            .mapValues { it.value.count() }
    }

    val scoresByPlayer by derivedStateOf {
        uiState.teams.map { team -> listOf(team.player1, team.player2).map { player -> player to scores[team.type] } }.flatten().toMap()
    }

    MaterialTheme {
        Box(Modifier.fillMaxSize()) {
            Column(Modifier.padding(16.dp).fillMaxSize().align(Alignment.Center)) {
                Box(Modifier.weight(0.20f).border(width = 1.dp, color = Color.Transparent))

                Row(Modifier.weight(0.80f).border(width = 1.dp, color = Color.Transparent)) {
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(SplashConst.GRID_SIZE),
                        modifier = Modifier
                            .weight(0.5f)
                            .fillMaxHeight(0.9f)
                            .aspectRatio(1f, true)
                            .align(Alignment.CenterVertically)
                    ) {
                        itemsIndexed(uiState.questions) { index, question ->
                            SplashQuestionCard(question) { viewModel.selectQuestion(index) }
                        }
                    }

                    //Desks
                    Box(Modifier.weight(0.5f).fillMaxHeight(0.95f).align(Alignment.CenterVertically)) {
                        val getDesk: @Composable RowScope.(playerId: Int, playerAPI: PlayerInfoAPI?, team: SplashTeam.Type) -> Unit = { id, player, team  ->
                            Desk(
                                modifier = deskModifier.weight(1f),
                                id = id,
                                score = scoresByPlayer[id] ?: 0,
                                answer = null,
                                onScoreChangedOnDesk = null,
                                gameState = QCMQuestionState.SCORES,
                                player = player,
                                deskState = uiState.desksState[id] ?: DeskState.IDLE,
                                teamColor = team.color,
                                withBuzzer = tieBreakData.isTieBreakOn && id in tieBreakData.players,
                                isOnePlayerBuzzing = uiState.desksState.any { it.value.isBuzzing() },
                                hasBuzzersRemaining = uiState.desksState[id]?.hasBuzzersRemaining(viewModel.roundData.legacyState, tieBreakData, id) ?: false,
                                iChangeUsername = iChangeUsername,
                                deskButtonHeight = deskButtonHeight,
                                deskButtonHeightChange = deskButtonHeightChange,
                                deskHeightUpdate = deskHeightUpdate,
                                isSpeaking = playerVoiceState[id] ?: false
                            )
                        }

                        uiState.teams.forEachIndexed { rowIndex, team ->
                            verticalGrid3Layers(rowIndex) {
                                repeatElementHorizontally(elementsToDisplay = if (rowIndex == 1) 2 else 3, totalElement = 3) { indexInRow ->

                                    val playerIndexInTeam = when (rowIndex) {
                                        0 -> if (indexInRow > 1) {
                                            Box(Modifier.weight(1f))
                                            return@repeatElementHorizontally
                                        } else {
                                            indexInRow
                                        }

                                        2 -> if (indexInRow == 0) {
                                            Box(Modifier.weight(1f))
                                            return@repeatElementHorizontally
                                        } else {
                                            indexInRow -1
                                        }

                                        else -> indexInRow
                                    }

                                    val player = team.players[playerIndexInTeam]
                                    getDesk(player, playersData[player], team.type)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun SplashQuestionCard(
    question: SplashQuestion,
    selectQuestion: () -> Unit
) {
    Card(
        modifier = Modifier.aspectRatio(1f)
            .onClick { selectQuestion() },
        shape = RectangleShape,
        backgroundColor = when(question.state) {
            SplashQuestion.State.Idle -> Color.Black
            is SplashQuestion.State.Claimed -> Color.Black
            is SplashQuestion.State.Won -> question.state.team.color
            SplashQuestion.State.WrongAnswer -> Color.Gray
        },
        border = BorderStroke(
            width = 2.dp,
            color = when(question.state) {
                SplashQuestion.State.Idle -> Color.White
                is SplashQuestion.State.Claimed -> question.state.team.color
                is SplashQuestion.State.Won -> Color.White
                SplashQuestion.State.WrongAnswer -> Color.White
            }
        )
    ) {
        if (
            question.state is SplashQuestion.State.Idle ||
            question.state is SplashQuestion.State.Claimed
        ) {
            Text(
                modifier = Modifier.wrapContentSize(),
                text = question.theme,
                color = Color.White,
                fontSize = 16.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}
