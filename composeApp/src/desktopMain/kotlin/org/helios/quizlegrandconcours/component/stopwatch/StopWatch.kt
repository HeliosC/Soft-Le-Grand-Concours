package org.helios.quizlegrandconcours.component.stopwatch

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import kotlinx.coroutines.*
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.*
import kotlin.math.max

class StopWatch(
    private val maxTime: Long = 60_000L,
    private val timePattern : String = "ss:SS",
    private val onTimerEnd: () -> Unit
) {
    var formattedTime by mutableStateOf(formatTime(maxTime))

    private var coroutineScope = CoroutineScope(Dispatchers.Main)
    private var isActive = false

    private var timeMillis = maxTime
    private var lastTimestamp = 0L

    fun start() {
        if (isActive) return

        coroutineScope.launch {
            lastTimestamp = System.currentTimeMillis()
            this@StopWatch.isActive = true

            while (this@StopWatch.isActive) {
                delay(10)
                timeMillis -= System.currentTimeMillis() - lastTimestamp
                if (timeMillis < 0L) {
                    timeMillis = 0
                    pause()
                    onTimerEnd.invoke()
                }

                lastTimestamp = System.currentTimeMillis()
                formattedTime = formatTime(timeMillis)
            }
        }
    }

    fun pause() {
        isActive = false
    }

    fun reset() {
        coroutineScope.cancel()
        coroutineScope = CoroutineScope((Dispatchers.Main))
        isActive = false
        timeMillis = maxTime
        lastTimestamp = 0L
        formattedTime = formatTime(maxTime)
    }

    fun addTime(secondsToAdd: Int) {
        timeMillis += secondsToAdd * 1000
        formattedTime = formatTime(timeMillis)
    }

    private fun formatTime(timeMillis: Long): String {
        val localDateTime = LocalDateTime.ofInstant(
            Instant.ofEpochMilli(timeMillis),
            ZoneId.systemDefault()
        )
        val formatter = DateTimeFormatter.ofPattern(
            timePattern,
            Locale.getDefault()
        )
        return localDateTime.format(formatter)
    }
}
