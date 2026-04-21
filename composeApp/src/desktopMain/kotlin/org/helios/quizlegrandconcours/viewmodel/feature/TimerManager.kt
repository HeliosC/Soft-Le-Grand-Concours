package org.helios.quizlegrandconcours.viewmodel.feature

import org.helios.quizlegrandconcours.model.TimerStateM3
import org.helios.quizlegrandconcours.util.SoundPlayer

interface TimerManager {
    var timerState: TimerStateM3

    suspend fun startTimer(soundPlayer: SoundPlayer) {
        soundPlayer.stopAmbientSound()
        timerState = TimerStateM3.START
    }

    fun pauseTimer(soundPlayer: SoundPlayer) {
        if (timerState == TimerStateM3.PAUSE) {
            timerState = TimerStateM3.START
            //ambientMusic?.start()
            soundPlayer.getAmbientSound { start() }
        } else if (timerState == TimerStateM3.START) {
            timerState = TimerStateM3.PAUSE
            soundPlayer.stopAmbientSound()
        }
    }

    fun resetTimer(soundPlayer: SoundPlayer) {
        timerState = TimerStateM3.IDLE
        soundPlayer.stopAmbientSound()
    }

    suspend fun onTimerAdd(player: Int, seconds: Int)
}
