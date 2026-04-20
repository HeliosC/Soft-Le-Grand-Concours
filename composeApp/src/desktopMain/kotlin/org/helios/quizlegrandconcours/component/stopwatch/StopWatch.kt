package org.helios.quizlegrandconcours.component.stopwatch

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import korlibs.memory.divRound
import kotlinx.coroutines.*
import kotlinx.serialization.Serializable
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.time.DurationUnit
import kotlin.time.toDuration

@Serializable
class StopWatch(
    private val maxTime: Long = 60_000L,
   // private val timePattern : String = "ss:SS",
    private val format: (seconds: Long, nanoseconds: Int) -> String = { seconds, _ -> seconds.toString() },
    private val onTimerEnd: suspend () -> Unit
) {
    var formattedTime by mutableStateOf(formatTime(maxTime))

    private var coroutineScope = CoroutineScope(Dispatchers.Main)
    private var isActive = false

    var timeMillis = maxTime
    private var lastTimestamp = 0L

    fun start() {
        if (isActive) return

        coroutineScope.launch {
            lastTimestamp = System.currentTimeMillis()
            this@StopWatch.isActive = true

            while (this@StopWatch.isActive) {
                delay(10)
                timeMillis -= System.currentTimeMillis() - lastTimestamp
                checkTimerEnd()

                lastTimestamp = System.currentTimeMillis()
                formattedTime = formatTime(timeMillis)
            }
        }
    }

    private suspend fun checkTimerEnd() {
        if (timeMillis <= 0L) {
            timeMillis = 0
            pause()
            onTimerEnd.invoke()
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

    suspend fun addTime(secondsToAdd: Int) {
        timeMillis += secondsToAdd * 1000
        checkTimerEnd()
        formattedTime = formatTime(timeMillis)
    }

    suspend fun setTime(timeMillis: Long) {
        this.timeMillis = timeMillis
        checkTimerEnd()
        formattedTime = formatTime(timeMillis)
    }

    private fun formatTime(timeMillis: Long): String {
        val duration = timeMillis.toDuration(DurationUnit.MILLISECONDS)


        return duration.toComponents { seconds, nanoseconds ->
            format.invoke(seconds, nanoseconds)
            //"$seconds:${formatNanoseconds(nanoseconds, 2)}"
        }

        /*val localDateTime = LocalDateTime.ofInstant(
            Instant.ofEpochMilli(timeMillis),
            ZoneId.systemDefault()
        )
        val formatter = DateTimeFormatter.ofPattern(
            timePattern,
            Locale.getDefault()
        )
        return localDateTime.format(formatter)*/
    }

    companion object {
        fun formatNumber(number: Number, maxInputDigits: Int, outputDigits: Int): String {
            val fraction = number.toInt().divRound(10.0.pow(maxInputDigits-outputDigits).roundToInt()).toString()
            return "0".repeat((outputDigits - fraction.length).coerceAtLeast(0)) + fraction
        }
    }
}
