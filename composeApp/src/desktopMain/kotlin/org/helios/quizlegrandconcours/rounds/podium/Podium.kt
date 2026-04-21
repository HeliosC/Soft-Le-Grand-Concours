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
    /*orderedPlayers: List<Pair<Int, PlayerInfoAPI>>,
    scores: Map<Int, Int>,*/
    viewModel: PodiumViewModel,
    playerVoiceState: Map<Int, Boolean>
    /*
    players: List<PlayerInfoAPI>,
    playersTheFloor: List<Pair<Int, PlayerInfoAPI>>,
    playersM3: List<Pair<Int, PlayerInfoAPI>>,
    playersFINAL: List<Pair<Int, PlayerInfoAPI>>,
    scores: List<Int>,
    scoresM2: List<Int>,
    scoresTheFloor: List<TheFloorScore.Duel>,
    scoresM3: Map<Int, Int>,
    scoresFINAL: Map<Int, Int>,
    playerVoiceState: List<Boolean>
    */
) {
    /*val playerFinalOrdered = playersFINAL.map { it.first }.sortedByDescending { scoresFINAL.getOrDefault(it, 0) }.take(RoundGameState.FINAL.players)
    val playerM3Ordered = playersM3.map { it.first }.sortedByDescending { scoresM3.getOrDefault(it, 0) }.filterNot { it in playerFinalOrdered}

    val playerScoresTheFloorOrdered: List<TheFloorScore.PlayerTotal> = scoresTheFloor.getSortedPlayersTotal(playersTheFloor.map { it.first })
    val playerTheFloorOrdered = playerScoresTheFloorOrdered.map { it.id }.filterNot { it in (playerFinalOrdered + playerM3Ordered) }

    val playerM1Ordered = players.indices.sortedByDescending { scores[it] }.filterNot { it in (playerFinalOrdered + playerM3Ordered + playerTheFloorOrdered) }


    val allPlayers: List<Int> = playerFinalOrdered + playerM3Ordered + playerTheFloorOrdered + playerM1Ordered

    val getTotalScore: (Int) -> Int = { id ->
        (scores.getOrNull(id) ?: 0) + (scoresM2.getOrNull(id) ?: 0) + (playerScoresTheFloorOrdered.singleOrNull { it.id == id }?.score ?: 0) + scoresM3.getOrDefault(id, 0) + scoresFINAL.getOrDefault(id, 0)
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
                    it.second,
                    uiState.scores.getOrDefault(it.first, 0),
                    playerVoiceState.getOrDefault(it.first, false)
                )
            }

            //2
            uiState.players.getOrNull(1)?.let {
                PodiumPlayer(
                    Modifier.align(Alignment.Center).offset(x = (-315).dp, y = (-130).dp),
                    it.second,
                    uiState.scores.getOrDefault(it.first, 0),
                    playerVoiceState.getOrDefault(it.first, false)
                )
            }

            //3
            uiState.players.getOrNull(2)?.let {
                PodiumPlayer(
                    Modifier.align(Alignment.Center).offset(x = 315.dp, y = (-100).dp),
                    it.second,
                    uiState.scores.getOrDefault(it.first, 0),
                    playerVoiceState.getOrDefault(it.first, false)
                )
            }

            //4
            uiState.players.getOrNull(3)?.let {
                PodiumPlayer(
                    Modifier.align(Alignment.Center).offset(x = (-695).dp, y = (-65).dp),
                    it.second,
                    uiState.scores.getOrDefault(it.first, 0),
                    playerVoiceState.getOrDefault(it.first, false)
                )
            }

            //5
            uiState.players.getOrNull(4)?.let {
                PodiumPlayer(
                    Modifier.align(Alignment.Center).offset(x = 695.dp, y = (-65).dp),
                    it.second,
                    uiState.scores.getOrDefault(it.first, 0),
                    playerVoiceState.getOrDefault(it.first, false)
                )
            }

            if (uiState.players.size > 5) {
                Row(Modifier.align(Alignment.BottomCenter).padding(horizontal = 32.dp).padding(bottom = 32.dp).border(1.dp, Color.Transparent)) {
                    for (player in uiState.players.subList(5, uiState.players.size)) {
                        //if (player <= orderedPlayers.lastIndex) { //because score is filled with 0 if players != max players (20)
                            PodiumPlayer(
                                Modifier.weight(1f).scale(0.8f),
                                player.second,
                                uiState.scores.getOrDefault(player.first, 0),
                                playerVoiceState.getOrDefault(player.first, false)
                            )
                        //}
                    }
                }
            }
        }
    }
}
