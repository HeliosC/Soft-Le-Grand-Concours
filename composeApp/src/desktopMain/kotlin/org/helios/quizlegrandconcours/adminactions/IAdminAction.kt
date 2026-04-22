package org.helios.quizlegrandconcours.adminactions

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
