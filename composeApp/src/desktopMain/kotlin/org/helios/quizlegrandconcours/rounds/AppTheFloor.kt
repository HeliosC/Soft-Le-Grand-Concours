package org.helios.quizlegrandconcours.rounds

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.serialization.Serializable
import org.helios.quizlegrandconcours.api.PlayerInfoAPI
import org.helios.quizlegrandconcours.component.TheFloorPlayerDesk
import org.helios.quizlegrandconcours.component.ThemeStatus
import org.helios.quizlegrandconcours.component.stopwatch.StopWatch
import org.helios.quizlegrandconcours.model.TheFloorQuestionType
import org.helios.quizlegrandconcours.model.ThemeTheFloor
import org.helios.quizlegrandconcours.model.TimerStateM3
import org.jetbrains.compose.ui.tooling.preview.Preview

enum class StateTheFloor {
    OVERVIEW,
    DUEL
}

@Serializable
data class TheFloorScore(
    val player1: Int,
    val player2: Int,
    /** In seconds */
    val timeDiff: Float,
    val theme: Int
)

@Composable
@Preview
fun AppTheFloor(
    players: List<Pair<Int, PlayerInfoAPI>>,
    scores: List<TheFloorScore>,
    themes: List<ThemeTheFloor>,
    playerStates: MutableState<TheFloorPlayerStates>,
    timerState: TimerStateM3,
    playerStopWatches: Pair<StopWatch, StopWatch>,
    state: StateTheFloor = StateTheFloor.DUEL
) {
    val coroutineScope = rememberCoroutineScope()

    //var currentTheme by remember { mutableStateOf<Int?>(null) }
    val currentThemeIndex = themes.singleOrNull { it.status == ThemeStatus.SELECTED }?.let {
        themes.indexOf(it)
    }
    val currentTheme = currentThemeIndex?.let { themes[currentThemeIndex] }

    //val currentQuestion = currentTheme?.let {currentTheme.questions.getOrNull(currentTheme.n) }
    val currentQuestion = currentTheme?.currentQuestion

    //var currentPlayer by remember { mutableStateOf(CurrentPlayerDuel.NONE) }

    /*coroutineScope.launch {
        Timer().schedule(timerTask {
            currentPlayer = CurrentPlayerDuel.PLAYER_1
        }, 3000)

        /*Timer().schedule(timerTask {
            currentPlayer = CurrentPlayerDuel.PLAYER_2
        }, 6000)*/
    }*/


    MaterialTheme {
        Box(Modifier.fillMaxSize()) {

            if (state == StateTheFloor.OVERVIEW) {

            }
            else if (state == StateTheFloor.DUEL) {
                Column(Modifier.fillMaxSize()) {
                    //image
                    Column(Modifier.weight(0.66f)) {
                        Spacer(Modifier.weight(0.33f))

                        val imageToDisplay: TheFloorQuestionType? = when(timerState) {
                            TimerStateM3.IDLE, TimerStateM3.PAUSE -> null
                            TimerStateM3.START, TimerStateM3.END ->
                                if (playerStates.value.shouldDisplayAnswer) {
                                    currentQuestion?.imageAnswer?.let { TheFloorQuestionType.Image(it) } ?: currentQuestion?.imageQuestion
                                } else {
                                    currentQuestion?.imageQuestion
                                }
                        }
                        imageToDisplay?.let {
                            when (imageToDisplay) {
                                is TheFloorQuestionType.Image -> {
                                    Image(
                                        modifier = Modifier.fillMaxSize().weight(0.33f),
                                        painter = BitmapPainter(imageToDisplay.question),
                                        contentDescription = ""
                                    )
                                }

                                is TheFloorQuestionType.Text -> {
                                    Text(
                                        modifier = Modifier.fillMaxWidth(),
                                        text = imageToDisplay.question,
                                        fontSize = 75.sp,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }

                            Text(
                                modifier = Modifier.fillMaxWidth(),
                                text = currentQuestion?.clue ?: "",
                                fontSize = 42.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                        //Spacer(Modifier.weight(0.33f))
                    }

                    //Player info
                    Row(Modifier.weight(0.34f).border(width = 2.dp, color = Color.Transparent)) {
                        //Player 1
                        TheFloorPlayerDesk(
                            Modifier.weight(1f).align(Alignment.CenterVertically),
                            players.toMap()[playerStates.value.player1]?.nickname ?: "",
                            playerStates.value.player1state,
                            timerState,
                            playerStopWatches.first
                        ) /*{
                        playerStates.value = playerStates.value.copy(
                            states = listOf(TheFloorPlayerState.BLOCKED, TheFloorPlayerState.ANSWERED)
                        )
                    }*/

                        Column(Modifier.weight(1f).align(Alignment.CenterVertically)) {
                            Text(
                                text = currentTheme?.theme ?: "",
                                fontSize = 50.sp,
                                modifier = Modifier.align(Alignment.CenterHorizontally),
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = if (playerStates.value.shouldDisplayAnswer) currentQuestion?.answer ?: "" else "",
                                fontSize = 40.sp,
                                modifier = Modifier.align(Alignment.CenterHorizontally),
                                textAlign = TextAlign.Center
                            )
                        }

                        //Player 2
                        TheFloorPlayerDesk(
                            Modifier.weight(1f).align(Alignment.CenterVertically),
                            players.toMap()[playerStates.value.player2]?.nickname ?: "",
                            playerStates.value.player2state,
                            timerState,
                            playerStopWatches.second
                        ) /*{
                        playerStates.value = playerStates.value.copy(
                            states = listOf(TheFloorPlayerState.ANSWERED, TheFloorPlayerState.BLOCKED)
                        )
                    }*/
                    }
                }
            }
        }
    }
}

/*enum class CurrentPlayerDuel {
    NONE,
    PLAYER_1,
    PLAYER_2
}*/

enum class TheFloorPlayerState {
    IDLE, //before start
    ANSWERING,
    ANSWERED,
    BLOCKED,
    WAITING //waiting opponent to answer
}

@Serializable
data class TheFloorPlayerStates(
    val states: List<TheFloorPlayerState> = listOf(TheFloorPlayerState.IDLE, TheFloorPlayerState.IDLE),
    val players: List<Int?> = listOf(null, null)
) {
    val player1 = players[0]
    val player2 = players[1]

    val player1state = states[0]
    val player2state = states[1]

    val shouldDisplayAnswer = states.any { it in listOf(TheFloorPlayerState.ANSWERED, TheFloorPlayerState.BLOCKED) }

    val currentPlayer = states.singleOrNull {
        when(it) {
            TheFloorPlayerState.ANSWERING,
            TheFloorPlayerState.ANSWERED,
            TheFloorPlayerState.BLOCKED -> true

            TheFloorPlayerState.WAITING,
            TheFloorPlayerState.IDLE -> false
        }
    }?.let { states.indexOf(it) }

    val currentAnsweringPlayer = states
        .singleOrNull { it == TheFloorPlayerState.ANSWERING }
        ?.let { states.indexOf(it) }
}
