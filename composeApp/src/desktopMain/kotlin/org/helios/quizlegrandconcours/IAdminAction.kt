package org.helios.quizlegrandconcours

import org.helios.quizlegrandconcours.api.PlayerInfoAPI
import org.helios.quizlegrandconcours.model.RoundGameState

interface IAdminAction {
    //Generic
    fun saveDataToServer()
    fun retrieveDataFromServer()

    //Buzzer
    fun nextBuzzer()
    fun previousBuzzer()
    fun clearBuzzers()

    //M1
    fun displayNextQuestion()
    fun displayQuestion()
    fun sendQuestionToDiscordAndStartCountdown()
    fun displayAnswers()
    fun onAnswerRevealed(answer: Char)
    fun closeQuestion()

    //M2
    fun getPointsToAdd(): Int
    fun increasePointsToAdd()
    fun decreasePointsToAdd()
    fun increasePlayerScore(id: Int, points: Int? = null)
    fun decreasePlayerScore(id: Int, points: Int? = null) //TODO: increase score fonction manche : 1 seule methode
    fun eliminatePlayer(id: Int, isEliminated: Boolean)

    //M3
    fun setPlayersM3(players: List<Pair<Int, PlayerInfoAPI>>)
    fun increasePlayerScoreM3(id: Int)
    fun decreasePlayerScoreM3(id: Int)
    fun selectTheme(id: Int, isSelected: Boolean)
    fun startTimer()
    fun pauseTimer()
    fun resetTimer()

    //FINAL
    fun setPlayersFINAL(players: List<Pair<Int, PlayerInfoAPI>>)
    fun increasePlayerScoreFINAL(id: Int, points: Int)
    fun decreasePlayerScoreFINAL(id: Int, points: Int)

    fun changeRound(round: RoundGameState)
}