package org.helios.quizlegrandconcours.rounds.podium

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.helios.quizlegrandconcours.api.PlayerInfoAPI
import org.helios.quizlegrandconcours.component.PodiumPlayer
import org.helios.quizlegrandconcours.viewmodel.PodiumViewModel
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import quizlegrandconcours.composeapp.generated.resources.Res
import quizlegrandconcours.composeapp.generated.resources.podium

@Composable
@Preview
fun Podium(
    //roundState: RoundState.Podium,
    viewModel: PodiumViewModel,
    playersData: Map<Int, PlayerInfoAPI>,
    playerVoiceState: Map<Int, Boolean>
) {
    /*val playerWinningPointsOrdered = playersWinningPoints.map { it.first }.sortedByDescending { scoresWinningPoints.getOrDefault(it, 0) }.take(RoundGameState.WINNING_POINT.players)
    val playerThemeRushOrdered = playersThemeRush.map { it.first }.sortedByDescending { scoresThemeRush.getOrDefault(it, 0) }.filterNot { it in playerWinningPointsOrdered}

    val playerScoresTheFloorOrdered: List<TheFloorScore.PlayerTotal> = scoresTheFloor.getSortedPlayersTotal(playersTheFloor.map { it.first })
    val playerTheFloorOrdered = playerScoresTheFloorOrdered.map { it.id }.filterNot { it in (playerWinningPointsOrdered + playerThemeRushOrdered) }

    val playerQCMOrdered = players.indices.sortedByDescending { scores[it] }.filterNot { it in (playerWinningPointsOrdered + playerThemeRushOrdered + playerTheFloorOrdered) }


    val allPlayers: List<Int> = playerWinningPointsOrdered + playerThemeRushOrdered + playerTheFloorOrdered + playerQCMOrdered

    val getTotalScore: (Int) -> Int = { id ->
        (scores.getOrNull(id) ?: 0) + (scoresM2.getOrNull(id) ?: 0) + (playerScoresTheFloorOrdered.singleOrNull { it.id == id }?.score ?: 0) + scoresThemeRush.getOrDefault(id, 0) + scoresWinningPoints.getOrDefault(id, 0)
    }*/

    val uiState by viewModel.state.collectAsState()


    MaterialTheme {
        Box(Modifier.fillMaxSize()) {
            Image(
                modifier = Modifier.fillMaxSize(),
                painter = painterResource(Res.drawable.podium),
                contentDescription = ""
            )

            //1
            uiState.players.getOrNull(0)?.let {
                PodiumPlayer(
                    Modifier.align(Alignment.Center).offset(x = 5.dp, y = (-170).dp),
                    playersData[it] ?: return@let,
                    uiState.scores.getOrDefault(it, 0),
                    playerVoiceState.getOrDefault(it, false)
                )
            }

            //2
            uiState.players.getOrNull(1)?.let {
                PodiumPlayer(
                    Modifier.align(Alignment.Center).offset(x = (-315).dp, y = (-130).dp),
                    playersData[it] ?: return@let,
                    uiState.scores.getOrDefault(it, 0),
                    playerVoiceState.getOrDefault(it, false)
                )
            }

            //3
            uiState.players.getOrNull(2)?.let {
                PodiumPlayer(
                    Modifier.align(Alignment.Center).offset(x = 315.dp, y = (-100).dp),
                    playersData[it] ?: return@let,
                    uiState.scores.getOrDefault(it, 0),
                    playerVoiceState.getOrDefault(it, false)
                )
            }

            //4
            uiState.players.getOrNull(3)?.let {
                PodiumPlayer(
                    Modifier.align(Alignment.Center).offset(x = (-695).dp, y = (-65).dp),
                    playersData[it] ?: return@let,
                    uiState.scores.getOrDefault(it, 0),
                    playerVoiceState.getOrDefault(it, false)
                )
            }

            //5
            uiState.players.getOrNull(4)?.let {
                PodiumPlayer(
                    Modifier.align(Alignment.Center).offset(x = 695.dp, y = (-65).dp),
                    playersData[it] ?: return@let,
                    uiState.scores.getOrDefault(it, 0),
                    playerVoiceState.getOrDefault(it, false)
                )
            }

            if (uiState.players.size > 5) {
                Row(Modifier.align(Alignment.BottomCenter).padding(horizontal = 32.dp).padding(bottom = 32.dp).border(1.dp, Color.Transparent)) {
                    for (id in uiState.players.subList(5, uiState.players.size)) {
                        //if (player <= orderedPlayers.lastIndex) { //because score is filled with 0 if players != max players (20)
                            PodiumPlayer(
                                Modifier.weight(1f).scale(0.8f),
                                playersData[id] ?: continue,
                                uiState.scores.getOrDefault(id, 0),
                                playerVoiceState.getOrDefault(id, false)
                            )
                        //}
                    }
                }
            }
        }
    }
}
