package org.helios.quizlegrandconcours.component

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.LinearProgressIndicator
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import org.helios.quizlegrandconcours.model.TimerStateM3
import quizlegrandconcours.composeapp.generated.resources.BD_Cartoon_Shout
import quizlegrandconcours.composeapp.generated.resources.Res

@Composable
fun CircularCountdown(
    state: TimerStateM3,
    totalTime: Int = 10, // Total countdown time in seconds
    ringColor: Color = Color(0xFFffd200),
    backgroundColor: Color = Color.White,
    modifier: Modifier = Modifier,
    scale: Float = 1f,
    onTimerEnd: () -> Unit = {}
) {
    //val startLoading = state == TimerStateM3.START

    val fontTime = FontFamily(org.jetbrains.compose.resources.Font(Res.font.BD_Cartoon_Shout))

    //var isLoading by remember { mutableStateOf(false) }

    // State to track the elapsed time
    var elapsedTime by remember { mutableStateOf(0) }
    if (state == TimerStateM3.IDLE) {
        elapsedTime = 0
    }
    if (state == TimerStateM3.END) {
        elapsedTime = totalTime
    }
    //println("isLoading $isLoading")
    println("elapsedTime $elapsedTime")

    //targetValue = if (isLoading && startLoading) 1f else 0f,
    //animationSpec = tween(durationMillis = if (isLoading && startLoading) progressAnimDuration else 0, easing = LinearEasing),


    // Calculate the progress of the ring (percentage completed)
    /*val progress by animateFloatAsState(
        targetValue = elapsedTime.toFloat() / totalTime,
        animationSpec = tween(durationMillis = 1000, easing = LinearEasing)
    )*/
    val progress by animateFloatAsState(
        //targetValue = if (isLoading && startLoading) (elapsedTime+1).toFloat() / totalTime else 0f,
        //animationSpec = tween(durationMillis = if (isLoading && startLoading) 1000 else 0, easing = LinearEasing),
        targetValue = if (state != TimerStateM3.IDLE) (elapsedTime+1).toFloat() / totalTime else 0f,
        animationSpec = tween(durationMillis = if (state != TimerStateM3.IDLE) 1000 else 0, easing = LinearEasing),
        )

    /*if (startLoading && !isLoading) {
        LaunchedEffect(key1 = true) {
            isLoading = true
        }
    }*/

    /*if (startLoading && !isLoading) {
        // Countdown logic
        LaunchedEffect(Unit) {
            isLoading = true
        }
    }*/
    //if (startLoading && isLoading) {
    if (state == TimerStateM3.START) {
        // Countdown logic
        LaunchedEffect(Unit) {
            while (elapsedTime < totalTime) {
                delay(1000)
                elapsedTime += 1
            }
            if (elapsedTime == totalTime) {
                onTimerEnd.invoke()
            }
        }
    }

    // UI for the countdown
    Box(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp).border(color = Color.Transparent, width = 1.dp),
        contentAlignment = Alignment.Center
    ) {
        val stroke = 16f //* scale

        val length = 200f * scale
        val shader = 6f * scale
        val totalSize = length + shader

        val size = Size(length, length)
        val offset = Offset(shader/2, shader/2)
        val offsetShader = Offset(shader/2 + shader, shader/2 + shader)

        // Draw the ring
        Canvas(modifier = Modifier.size(totalSize.dp)) {
            //shader
            drawArc(
                color = Color.Black,
                startAngle = -90f,
                sweepAngle = 360f,
                useCenter = false,
                size = size,
                style = Stroke(width = stroke, cap = StrokeCap.Butt),
                topLeft = offsetShader
            )

            // Draw the background ring
            drawArc(
                color = backgroundColor,
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                size = size,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
                topLeft = offset
            )

            // Draw the progress ring
            drawArc(
                color = ringColor,
                startAngle = -90f,
                sweepAngle = 360f * progress,
                useCenter = false,
                size = size,
                style = Stroke(width = stroke, cap = StrokeCap.Butt),
                topLeft = offset
            )
        }


        // Display the remaining time
        Text(
            text = "${totalTime - elapsedTime}",
            color = Color.Black,
            modifier = Modifier.align(Alignment.Center).padding(top = 15.dp, start = 5.dp),
            fontFamily = fontTime,
            fontSize = TextUnit(70f * scale, TextUnitType.Sp),
            fontWeight = FontWeight.Bold

        )
    }
}

@Composable
fun PreviewCircularCountdown() {
    //CircularCountdown()
}

@Composable
fun QuestionProgressBar(
    modifier: Modifier,
    startLoading: Boolean
) {
    var isLoading by remember { mutableStateOf(false) }

    val progressAnimDuration = 13_000
    val progressAnimation by animateFloatAsState(
        targetValue = if (isLoading && startLoading) 1f else 0f,
        animationSpec = tween(durationMillis = if (isLoading && startLoading) progressAnimDuration else 0, easing = LinearEasing),
    )

    if (startLoading && !isLoading) {
        LaunchedEffect(key1 = true) {
            isLoading = true
        }
    }

    LinearProgressIndicator(
        progress = progressAnimation,
        modifier = modifier
            .fillMaxWidth()
            .height(16.dp)
            .clip(RoundedCornerShape(8.dp)),
    )
}