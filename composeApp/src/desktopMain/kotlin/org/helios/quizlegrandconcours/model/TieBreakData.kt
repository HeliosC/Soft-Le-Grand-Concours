package org.helios.quizlegrandconcours.model

import org.helios.quizlegrandconcours.model.round.RoundGameState

data class TieBreakData(
    val isTieBreakOn: Boolean = false,
    val players: Set<Int> = setOf(),
    val currentQuestion: Int = 0
)

val RoundGameState.isTieBreakable: Boolean
    get() = when (this) {
        RoundGameState.M1, RoundGameState.M3 -> true
        RoundGameState.Home, RoundGameState.THE_FLOOR, RoundGameState.MINUTE, RoundGameState.FINAL, RoundGameState.PODIUM -> false
    }
