package org.helios.quizlegrandconcours.viewmodel.feature

import org.helios.quizlegrandconcours.util.SoundPlayer

interface IValidatePlayerAnswer {
    suspend fun onCorrectAnswer(soundPlayer: SoundPlayer)
    suspend fun onRejectAnswer(soundPlayer: SoundPlayer)
}
