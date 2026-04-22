package org.helios.quizlegrandconcours.component.theFloor

import androidx.compose.foundation.layout.Column
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.sp
import org.helios.quizlegrandconcours.component.stopwatch.StopWatch
import org.helios.quizlegrandconcours.component.stopwatch.stopwatchPlayer
import org.helios.quizlegrandconcours.model.TimerState
import org.helios.quizlegrandconcours.rounds.theFloor.TheFloorPlayerState

@Composable
fun TheFloorPlayerDesk(
    modifier: Modifier,
    name: String,
    playerState: TheFloorPlayerState,
    duelState: TimerState,
    //onTimerEnd: () -> Unit,
    stopwatch: StopWatch
) {
    Column(modifier) {
        Text(
            text = name,
            fontSize = 40.sp,
            color = when (playerState) {
                TheFloorPlayerState.IDLE -> Color.White
                TheFloorPlayerState.ANSWERING -> Color.White
                TheFloorPlayerState.ANSWERED -> Color.Green
                TheFloorPlayerState.BLOCKED -> Color.Red
                TheFloorPlayerState.WAITING -> Color.Black
            },
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )

        stopwatchPlayer(
            modifier = Modifier.align(Alignment.CenterHorizontally),
            // maxTime = if (TEST_DATA) 5_000 else 45_000,
            //timePattern = "ss",
            stopwatch = stopwatch,
            state = when (duelState) {
                TimerState.IDLE -> duelState
                TimerState.START ->
                    if (playerState in listOf(TheFloorPlayerState.ANSWERING, TheFloorPlayerState.BLOCKED))
                        TimerState.START
                    else
                        TimerState.PAUSE
                TimerState.PAUSE -> duelState
                TimerState.END -> duelState
            },
            //onTimeEnd = onTimerEnd
        )

        /*CircularCountdown(
            state = when (duelState) {
                TimerState.IDLE -> duelState
                TimerState.START ->
                    if (playerState in listOf(TheFloorPlayerState.ANSWERING, TheFloorPlayerState.BLOCKED))
                        TimerState.START
                    else
                        TimerState.PAUSE
                TimerState.PAUSE -> duelState
                TimerState.END -> duelState
            }
            ,
            totalTime = if (TEST_DATA) 5 else 45,
        )*/
    }
}
