package org.helios.quizlegrandconcours.model

import kotlinx.serialization.Serializable
import org.helios.quizlegrandconcours.model.round.RoundGameState

@Serializable
data class TieBreakData(
    val isTieBreakOn: Boolean = false,
    val players: Set<Int> = setOf(),
    val currentQuestion: Int = 0
)

val RoundGameState.isTieBreakable: Boolean
    get() = when (this) {
        RoundGameState.QCM, RoundGameState.SPLASH, RoundGameState.THEME_RUSH -> true
        RoundGameState.Home, RoundGameState.THE_FLOOR, RoundGameState.MINUTE, RoundGameState.WINNING_POINTS, RoundGameState.LOSING_POINTS, RoundGameState.PODIUM -> false
    }
