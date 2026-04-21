package org.helios.quizlegrandconcours

import org.helios.quizlegrandconcours.api.PlayerInfoAPI
import org.helios.quizlegrandconcours.model.RoundGameState
import org.helios.quizlegrandconcours.util.SoundPlayer

interface ISaveDataToServer {
    fun saveDataToServer()
    fun retrieveDataFromServer()
}

/** for keyboard shortcut actions */
interface IAdminKeyAction {
    fun correctAnswer()
    fun rejectAnswer()
    fun nextQuestion()
    fun previousQuestion()
    fun pauseTimer()
}

interface IAdminAction:
    ISaveDataToServer,
    IAdminKeyAction
{
    fun changeRound(roundTag: String)
    fun displayInfoImage(url: String)
}
