package org.helios.quizlegrandconcours.viewmodel.feature

import org.helios.quizlegrandconcours.model.TimerState
import org.helios.quizlegrandconcours.util.SoundPlayer

interface TimerManager {
    var timerState: TimerState

    fun startTimer(soundPlayer: SoundPlayer) {
        soundPlayer.stopAmbientSound()
        timerState = TimerState.START
    }

    fun pauseTimer(soundPlayer: SoundPlayer) {
        if (timerState == TimerState.PAUSE) {
            timerState = TimerState.START
            //ambientMusic?.start()
            soundPlayer.getAmbientSound { start() }
        } else if (timerState == TimerState.START) {
            timerState = TimerState.PAUSE
            soundPlayer.stopAmbientSound()
        }
    }

    fun resetTimer(soundPlayer: SoundPlayer) {
        timerState = TimerState.IDLE
        soundPlayer.stopAmbientSound()
    }

    fun onTimerAdd(player: Int, seconds: Int)
}
