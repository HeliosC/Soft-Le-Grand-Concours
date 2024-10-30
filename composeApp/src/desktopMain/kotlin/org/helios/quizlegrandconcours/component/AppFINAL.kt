package org.helios.quizlegrandconcours.component

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import org.helios.quizlegrandconcours.IAdminAction
import org.helios.quizlegrandconcours.IChangeUserName
import org.helios.quizlegrandconcours.api.PlayerInfoAPI
import org.helios.quizlegrandconcours.model.QuizQuestionState
import org.jetbrains.compose.ui.tooling.preview.Preview

//const val RATIO_TO_1080 = 1.33f
@Composable
@Preview
fun AppFINAL(
    scores: SnapshotStateMap<Int, Int>, //Inter only getScore
    players: List<Pair<Int, PlayerInfoAPI>>,
    adminAction: IAdminAction,
    iChangeUsername: IChangeUserName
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
        Box(Modifier.fillMaxSize().background(Color.Cyan).padding(horizontal = 16.dp)) {
            var nDesk = 0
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
                                    deskState = DeskState.IDLE,
                                    iChangeUsername = iChangeUsername
                                )
                                nDesk++
                            }
                        }
                        Box(Modifier.weight(2f))
                    }
                }
            }
        }
    }
}