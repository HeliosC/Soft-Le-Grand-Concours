package org.helios.quizlegrandconcours.rounds.final

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import org.helios.quizlegrandconcours.IAdminAction
import org.helios.quizlegrandconcours.IChangeUserName
import org.helios.quizlegrandconcours.IDeskButtonHeightChange
import org.helios.quizlegrandconcours.api.PlayerInfoAPI
import org.helios.quizlegrandconcours.component.Desk
import org.helios.quizlegrandconcours.component.DeskState
import org.helios.quizlegrandconcours.component.OnScoreChangeOnDesk
import org.helios.quizlegrandconcours.component.deskModifier
import org.helios.quizlegrandconcours.model.QuizQuestionState
import org.helios.quizlegrandconcours.model.RoundGameState
import org.helios.quizlegrandconcours.util.repeatElementHorizontally
import org.helios.quizlegrandconcours.util.verticalGrid1Layer
import org.helios.quizlegrandconcours.viewmodel.FinalViewModel
import org.jetbrains.compose.ui.tooling.preview.Preview

object FinalConst {
    const val MAX_BUZZER_PER_PLAYER = 1
}

//const val RATIO_TO_1080 = 1.33f
@Composable
@Preview
fun AppFINAL(
    viewModel: FinalViewModel,
    playerVoiceState: Map<Int, Boolean>,
    deskButtonHeight: Int,
    deskButtonHeightChange: IDeskButtonHeightChange,
    deskHeightUpdate: Boolean,
    iChangeUsername: IChangeUserName
) {
    val uiState by viewModel.state.collectAsState()

    val onScoreChangeOnDesk = object : OnScoreChangeOnDesk {
        override fun onScoreDecrease(id: Int) {
            viewModel.decreasePlayerScore(id, 1)
        }

        override fun onScoreIncrease(id: Int) {
            viewModel.increasePlayerScore(id, 1)
        }
    }

    MaterialTheme {
            Column(Modifier.fillMaxSize().background(Color.Transparent)) {
            Box(Modifier.weight(0.5f))
            Box(Modifier.weight(4f).fillMaxSize().background(Color.Transparent)
                //.padding(horizontal = 16.dp)
            ) {
                val getDesk: @Composable RowScope.(nDesk: Int) -> Unit = { nDesk ->
                    if (nDesk <= uiState.players.lastIndex) {
                        val (id, player) = uiState.players[nDesk]
                        Desk(
                            modifier = deskModifier.weight(1f),
                            id = id,
                            score = uiState.scores[id] ?: 0,
                            answer = null,
                            onScoreChangedOnDesk = onScoreChangeOnDesk,
                            gameState = QuizQuestionState.SCORES,
                            player = player,
                            deskState = uiState.desksState[id] ?: DeskState.IDLE,
                            //visibleBuzzRemaining = 2 - playerBuzzerOrder.count { it == players[nDesk].first },
                            iChangeUsername = iChangeUsername,
                            deskButtonHeight = deskButtonHeight,
                            deskButtonHeightChange = deskButtonHeightChange,
                            deskHeightUpdate = deskHeightUpdate,
                            withBuzzer = true,
                            isOnePlayerBuzzing = uiState.desksState.any { it.value.isBuzzing() },
                            hasBuzzersRemaining = uiState.desksState[id]?.hasBuzzersRemaining(RoundGameState.FINAL) ?: false,
                            isSpeaking = playerVoiceState[nDesk] ?: false
                        )
                    }
                }

                val deskOnLine1 = RoundGameState.FINAL.players

                verticalGrid1Layer {
                    repeatElementHorizontally(deskOnLine1, deskOnLine1 + 1) { index ->
                        getDesk(index)
                    }
                }
            }
            Box(Modifier.weight(0.5f))
        }
    }
}
