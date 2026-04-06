package org.helios.quizlegrandconcours.component.stopwatch

import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.foundation.layout.*
import androidx.compose.material.Button
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.helios.quizlegrandconcours.model.TimerStateM3
import org.helios.quizlegrandconcours.rounds.StateM3

@Composable
fun StopwatchDisplay(
    formattedTime: String,
    onStartClick: () -> Unit,
    onPauseClick: () -> Unit,
    onResetClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = formattedTime,
            fontWeight = FontWeight.Bold,
            fontSize = 42.sp,
            color = Color.Black
        )
        Spacer(Modifier.height(16.dp))
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Button(onStartClick) {
                Text("Start")
            }
            Spacer(Modifier.width(16.dp))
            Button(onPauseClick) {
                Text("Pause")
            }
            Spacer(Modifier.width(16.dp))
            Button(onResetClick) {
                Text("Reset")
            }
        }
    }
}

@Composable
@Preview
fun stopwatchPreview() {
    MaterialTheme {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.fillMaxSize()
        ) {
            val stopwatch = remember { StopWatch {} }

            StopwatchDisplay(
                formattedTime = stopwatch.formattedTime,
                onStartClick = stopwatch::start,
                onPauseClick = stopwatch::pause,
                onResetClick = stopwatch::reset
            )
        }
    }
}
@Composable
fun stopwatchPlayer(
    modifier: Modifier = Modifier,
    state: TimerStateM3,
    stopwatch: StopWatch,
    //fontSize: TextUnit = 42.sp,
    content: (@Composable BoxScope.() -> Unit)? = null
    /*maxTime: Long,
    timePattern : String,
    onTimeEnd: () -> Unit*/
) {
    /*val stopwatch2 = remember {
        StopWatch(
            maxTime = maxTime,
            timePattern = timePattern,
            onTimerEnd = onTimeEnd
        )
    }*/

    Box(modifier = modifier) {
        if (content != null) {
            content()
        } else {
            Text(
                text = stopwatch.formattedTime,
                fontWeight = FontWeight.Bold,
                fontSize = 42.sp,
                color = Color.Black
            )
        }

        when (state) {
            TimerStateM3.IDLE -> { } //stopwatch.reset()
            TimerStateM3.START -> stopwatch.start()
            TimerStateM3.PAUSE -> stopwatch.pause()
            TimerStateM3.END -> stopwatch.pause()
        }
    }
}
