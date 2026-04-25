package org.helios.quizlegrandconcours.adminactions

import org.helios.quizlegrandconcours.model.round.Round
import org.helios.quizlegrandconcours.model.round.RoundState
import org.helios.quizlegrandconcours.viewmodel.RoundViewModel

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
    fun initNextRound(nextRoundVM: RoundViewModel<out Round, out RoundState>)
    fun displayInfoImage(url: String)
}
