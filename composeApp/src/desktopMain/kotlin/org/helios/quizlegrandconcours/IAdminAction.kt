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


    //fun onTimerAdd(player: Int, seconds: Int)
    //fun selectTheme(id: Int, preselect: Boolean = false)

    //Buzzer
    //val getPlayerBuzzerCurrentID: Int?
    //val playerBuzzerOrder: List<Int>
    //val playerBuzzerCurrentPosition: Int

    //fun nextBuzzer()
    //fun previousBuzzer()
    //fun clearCurrentBuzzer()
    //fun clearBuzzers()
    //fun resetWS()

    //M1
    /*
    fun displayNextM1Question()
    fun displayM1Question()
    fun sendM1QuestionToDiscordAndStartCountdown()
    fun displayAnswers()
    fun onAnswerRevealed(answer: Char)
    fun closeM1Question()
    fun setPlayersAfterM1(players: List<Pair<Int, PlayerInfoAPI>>, seeding: Map<Int, Int>)
    */

    //M2
    /*fun getPointsToAdd(): Int
    fun increasePointsToAdd()
    fun decreasePointsToAdd()
    //fun increasePlayerScore(id: Int, points: Int? = null)
    //fun decreasePlayerScore(id: Int, points: Int? = null) //TODO: increase score fonction manche : 1 seule methode
    fun eliminatePlayer(id: Int, isEliminated: Boolean)
    fun setPlayersAfterM2(players: List<Pair<Int, PlayerInfoAPI>>, seeding: Map<Int, Int>)*/

    //THE FLOOR
    /** [theFloorPlayer] is player 0 or player 1 */
    /*fun onTheFloorSelectPlayer(theFloorPlayer: Int, id: Int, isChecked: Boolean)
    fun theFloorSwitchToDuel()
    fun theFloorSwitchState()
    fun onTheFloorCorrectAnswer()
    fun onTheFloorSkip()
    fun onTheFloorAddScore(player1: Int, player2: Int)
    /** [theFloorPlayer] is player 0 or player 1 */
    fun onTheFloorEditPlayerScoreInDuel(theFloorPlayer: Int, scoreDiff: Int)
    fun onTheFloorDeleteDuel(player1: Int, player2: Int)
    fun setPlayersAfterTheFloor(sortedPlayers: List<Pair<Int, PlayerInfoAPI>>)*/

    //MINUTE
    /*fun onMinuteSelectPlayer(id: Int)
    fun onMinuteCorrectAnswer()
    fun setPlayersAfterMinute(players: List<Pair<Int, PlayerInfoAPI>>)*/

    //timer
    /*fun startTimer()
    fun pauseTimer()
    fun resetTimer()*/

    //M3
    /*fun increasePlayerScoreM3(id: Int)
    fun decreasePlayerScoreM3(id: Int)
    fun playerPlayedM3(id: Int)
    fun switchStateM3(playerM3: Int)
    fun setPlayersAfterM3(players: List<Pair<Int, PlayerInfoAPI>>, seeding: Map<Int, Int>)*/

    //FINAL
    /*fun increasePlayerScoreFINAL(id: Int, points: Int)
    fun decreasePlayerScoreFINAL(id: Int, points: Int)*/
}
