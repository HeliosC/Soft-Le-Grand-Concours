package org.helios.quizlegrandconcours.viewmodel.feature

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import org.helios.quizlegrandconcours.component.DeskState
import org.helios.quizlegrandconcours.model.RoundGameState
import org.helios.quizlegrandconcours.model.TimerStateM3
import org.helios.quizlegrandconcours.rounds.TheFloorConst
import org.helios.quizlegrandconcours.rounds.TheFloorPlayerState
import org.helios.quizlegrandconcours.util.SoundPlayer
import kotlin.collections.get

/*object ITheFloorVM : TimerManager {
    override var timer: MutableState<TimerStateM3> = mutableStateOf(TimerStateM3.IDLE)

    override suspend fun startTimer(soundPlayer: SoundPlayer) {
        super.startTimer(soundPlayer)

        soundPlayer.playAmbientSound(TheFloorConst.Sound.COUNTDOWN) { loop(2) }

        //Player 2 begins
        playerStatesTheFloor.value = playerStatesTheFloor.value.copy(
            states = listOf(TheFloorPlayerState.WAITING, TheFloorPlayerState.ANSWERING)
        )
    }

    fun resetTimer(soundPlayer: SoundPlayer) {
        timerStateM3 = TimerStateM3.IDLE
        ambientMusic = null

        if (roundState.value == RoundGameState.THE_FLOOR) {
            theFloorStopWatches.first.reset()
            theFloorStopWatches.second.reset()

            playerStatesTheFloor.value = playerStatesTheFloor.value.copy(
                states = listOf(TheFloorPlayerState.IDLE, TheFloorPlayerState.IDLE),
                scores = listOf(0, 0)
            )
        }
    }

    fun onTimerAdd(player: Int, seconds: Int) {
                when (roundState.value) {
                    RoundGameState.THE_FLOOR -> {
                        when (player) {
                            0 -> { theFloorStopWatches.first.addTime(seconds) }
                            1 -> { theFloorStopWatches.second.addTime(seconds) }
                        }
                    }

                    RoundGameState.MINUTE -> {
                        minuteStopWatches[player]?.addTime(seconds)

                        if ((minuteStopWatches[player]?.timeMillis ?: 0) > 0 && desksState[player] == DeskState.ELIMINATED) {
                            desksState[player] = DeskState.NOT_PLAYING
                        }
                    }
                    else -> {}
                }
            }
}*/

interface TimerManager {
    var timer: MutableState<TimerStateM3>  //by remember { mutableStateOf(TimerStateM3.IDLE) }
        //get() = mutableStateOf(TimerStateM3.IDLE)
        //set(value) = TODO()

    suspend fun startTimer(soundPlayer: SoundPlayer) {
        soundPlayer.stopAmbientSound()
        timer.value = TimerStateM3.START
    }

    fun pauseTimer(soundPlayer: SoundPlayer) {
        if (timer.value == TimerStateM3.PAUSE) {
            timer.value = TimerStateM3.START
            //ambientMusic?.start()
            soundPlayer.getAmbientSound { start() }
        } else if (timer.value == TimerStateM3.START) {
            timer.value = TimerStateM3.PAUSE
            soundPlayer.stopAmbientSound()
        }
    }

    fun resetTimer(soundPlayer: SoundPlayer) {
        timer.value = TimerStateM3.IDLE
        soundPlayer.stopAmbientSound()
    }

    fun onTimerAdd(player: Int, seconds: Int)
}
