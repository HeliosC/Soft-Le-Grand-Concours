package org.helios.quizlegrandconcours.rounds.losingPoints

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import org.helios.quizlegrandconcours.adminactions.IChangeUserName
import org.helios.quizlegrandconcours.adminactions.IDeskButtonHeightChange
import org.helios.quizlegrandconcours.api.PlayerInfoAPI
import org.helios.quizlegrandconcours.component.Desk
import org.helios.quizlegrandconcours.component.DeskState
import org.helios.quizlegrandconcours.component.deskModifier
import org.helios.quizlegrandconcours.rounds.qcm.QCMQuestionState
import org.helios.quizlegrandconcours.util.repeatElementHorizontally
import org.helios.quizlegrandconcours.util.verticalGrid1Layer
import org.helios.quizlegrandconcours.viewmodel.LosingPointsViewModel
import org.jetbrains.compose.ui.tooling.preview.Preview

@Composable
@Preview
fun LosingPointsRoundScreen(
    viewModel: LosingPointsViewModel,
    playersData: Map<Int, PlayerInfoAPI>,
    playerVoiceState: Map<Int, Boolean>,
    deskButtonHeight: Int,
    deskButtonHeightChange: IDeskButtonHeightChange,
    deskHeightUpdate: Boolean,
    iChangeUsername: IChangeUserName
) {
    val uiState by viewModel.state.collectAsState()

    MaterialTheme {
            Column(Modifier.fillMaxSize().background(Color.Transparent)) {
            Box(Modifier.weight(0.5f))
            Box(Modifier.weight(4f).fillMaxSize().background(Color.Transparent)) {
                val getDesk: @Composable RowScope.(nDesk: Int) -> Unit = { nDesk ->
                    if (nDesk <= uiState.players.lastIndex) {
                        val id = uiState.players[nDesk]
                        Desk(
                            modifier = deskModifier.weight(1f),
                            id = id,
                            score = uiState.hp[id] ?: 0,
                            answer = null,
                            onScoreChangedOnDesk = null,
                            gameState = QCMQuestionState.SCORES,
                            player = playersData[id],
                            deskState = uiState.desksState[id] ?: DeskState.IDLE,
                            iChangeUsername = iChangeUsername,
                            deskButtonHeight = deskButtonHeight,
                            deskButtonHeightChange = deskButtonHeightChange,
                            deskHeightUpdate = deskHeightUpdate,
                            withBuzzer = true,
                            isOnePlayerBuzzing = uiState.desksState.any { it.value.isBuzzing() },
                            hasBuzzersRemaining = uiState.desksState[id]?.hasBuzzersRemaining(viewModel.roundData.legacyState) ?: false,
                            isSpeaking = playerVoiceState[nDesk] ?: false
                        )
                    }
                }

                val deskOnLine1 = viewModel.roundData.players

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
