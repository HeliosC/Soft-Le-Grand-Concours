package org.helios.quizlegrandconcours.rounds

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.helios.quizlegrandconcours.api.PlayerInfoAPI
import org.helios.quizlegrandconcours.component.PodiumPlayer
import org.helios.quizlegrandconcours.model.RoundGameState
import org.helios.quizlegrandconcours.rounds.TheFloorScore.getSortedPlayersTotal
import org.jetbrains.compose.ui.tooling.preview.Preview
import quizlegrandconcours.composeapp.generated.resources.Res
import quizlegrandconcours.composeapp.generated.resources.podium

@Composable
@Preview
fun Podium(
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
) {
    val playerFinalOrdered = playersFINAL.map { it.first }.sortedByDescending { scoresFINAL.getOrDefault(it, 0) }.take(RoundGameState.FINAL.players)
    val playerM3Ordered = playersM3.map { it.first }.sortedByDescending { scoresM3.getOrDefault(it, 0) }.filterNot { it in playerFinalOrdered}
    //val playerM2Ordered = players.mapIndexed { index, player -> index to player }.sortedByDescending { scores[it.first] + scoresM2[it.first] }.filterNot { it.first in playerFinalOrdered.map { it.first } || it.first in playerM3Ordered.take(2).map { it.first } }
    //val playerM2Ordered = playerM3Ordered.takeLast(max(playerM3Ordered.size - 2, 0))

    val playerScoresTheFloorOrdered: List<TheFloorScore.PlayerTotal> = scoresTheFloor.getSortedPlayersTotal(playersTheFloor.map { it.first })
    val playerTheFloorOrdered = playerScoresTheFloorOrdered.map { it.id }.filterNot { it in (playerFinalOrdered + playerM3Ordered) }

    val playerM1Ordered = players.indices.sortedByDescending { scores[it] }.filterNot { it in (playerFinalOrdered + playerM3Ordered + playerTheFloorOrdered) }

    //Id, Score
    //val scoresFinalOrdered: List<Pair<Int, Int>> = scoresFINAL.toList().sortedByDescending { it.second }.take(3)
    //val scoresM3Ordered: List<Pair<Int, Int>> = scoresM3.toList().sortedByDescending { it.second }.take(5).filterNot { it.first in scoresFINAL.keys }
    //val scoresM2Ordered: List<Pair<Int, Int>> = scores.indices.map { it to (scores[it] + scoresM2[it]) }.filterNot { it.first }.sortedByDescending { it.second }

    val allPlayers: List<Int> = playerFinalOrdered + playerM3Ordered + playerTheFloorOrdered + playerM1Ordered

    val getTotalScore: (Int) -> Int = { id ->
        (scores.getOrNull(id) ?: 0) + (scoresM2.getOrNull(id) ?: 0) + (playerScoresTheFloorOrdered.singleOrNull { it.id == id }?.score ?: 0) + scoresM3.getOrDefault(id, 0) + scoresFINAL.getOrDefault(id, 0)
    }

    MaterialTheme {
        Box(Modifier.fillMaxSize()) {
            Image(
                modifier = Modifier.fillMaxSize(),
                painter = org.jetbrains.compose.resources.painterResource(Res.drawable.podium),
                contentDescription = ""
            )

            //1
            allPlayers.getOrNull(0)?.let {
                PodiumPlayer(
                    Modifier.align(Alignment.Center).offset(x = 5.dp, y = (-170).dp),
                    players[it],
                    getTotalScore(it),
                    playerVoiceState[it]
                )
            }

            //2
            allPlayers.getOrNull(1)?.let {
                PodiumPlayer(
                    Modifier.align(Alignment.Center).offset(x = (-315).dp, y = (-130).dp),
                    players[it],
                    getTotalScore(it),
                    playerVoiceState[it]
                )
            }

            //3
            allPlayers.getOrNull(2)?.let {
                PodiumPlayer(
                    Modifier.align(Alignment.Center).offset(x = 315.dp, y = (-100).dp),
                    players[it],
                    getTotalScore(it),
                    playerVoiceState[it]
                )
            }

            //4
            allPlayers.getOrNull(3)?.let {
                PodiumPlayer(
                    Modifier.align(Alignment.Center).offset(x = (-695).dp, y = (-65).dp),
                    players[it],
                    getTotalScore(it),
                    playerVoiceState[it]
                )
            }

            //5
            allPlayers.getOrNull(4)?.let {
                PodiumPlayer(
                    Modifier.align(Alignment.Center).offset(x = 695.dp, y = (-65).dp),
                    players[it],
                    getTotalScore(it),
                    playerVoiceState[it]
                )
            }

            if (allPlayers.size > 5) {
                Row(Modifier.align(Alignment.BottomCenter).padding(horizontal = 32.dp).padding(bottom = 32.dp).border(1.dp, Color.Transparent)) {
                    for (id in allPlayers.subList(5, allPlayers.size)) {
                        if (id <= players.lastIndex) { //because score is filled with 0 if players != max players (20)
                            PodiumPlayer(
                                Modifier.weight(1f).scale(0.8f),
                                players[id],
                                getTotalScore(id),
                                playerVoiceState[id]
                            )
                        }
                    }
                }
            }
        }
    }
}
