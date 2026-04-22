package org.helios.quizlegrandconcours.rounds.theFloor

import kotlinx.serialization.Serializable

//TODO: use array instead of list?
@Serializable
data class TheFloorPlayerStates(
    val states: List<TheFloorPlayerState> = listOf(TheFloorPlayerState.IDLE, TheFloorPlayerState.IDLE),
    val players: List<Int?> = listOf(null, null),
    val scores: List<Int> = listOf(0, 0)
) {
    val player1 = players[0]
    val player2 = players[1]

    val player1state = states[0]
    val player2state = states[1]

    val shouldDisplayAnswer = states.any { it in listOf(TheFloorPlayerState.ANSWERED, TheFloorPlayerState.BLOCKED) }

    val currentPlayer = states.singleOrNull {
        when(it) {
            TheFloorPlayerState.ANSWERING,
            TheFloorPlayerState.ANSWERED,
            TheFloorPlayerState.BLOCKED -> true

            TheFloorPlayerState.WAITING,
            TheFloorPlayerState.IDLE -> false
        }
    }?.let { states.indexOf(it) }

    val currentAnsweringPlayer = states
        .singleOrNull { it == TheFloorPlayerState.ANSWERING }
        ?.let { states.indexOf(it) }
}

enum class TheFloorPlayerState {
    IDLE, //before start
    ANSWERING,
    ANSWERED,
    BLOCKED,
    WAITING //waiting opponent to answer
}
