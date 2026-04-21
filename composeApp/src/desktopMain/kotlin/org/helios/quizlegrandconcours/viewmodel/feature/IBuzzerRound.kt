package org.helios.quizlegrandconcours.viewmodel.feature

//VM
interface IBuzzerRound {
    fun onNextBuzzer()
    fun selectCurrentBuzzingPlayer(id: Int, buzzNumber: Int)
    fun updatePlayerWhoBuzzed(previousBuzzesPlayerId: List<Int>)
    fun onClearBuzzers()
}
