package org.helios.quizlegrandconcours.rounds.theFloor

import androidx.annotation.IntRange
import korlibs.datastructure.sumOfFloat
import kotlinx.serialization.Serializable

object TheFloorScore {

    @Serializable
    data class Duel(
        val player1: Int,
        val player2: Int,
        /** In seconds */
        val timeDiff: Float,
        val theme: Int,
        val scorePlayer1: Int,
        val scorePlayer2: Int
    )

    data class PlayerWithScores(
        val player: Int,
        val scores: List<PlayerItem>
    )

    data class PlayerItem(
        val opponent: Int,
        @IntRange(0, 1) val asPlayer: Int,
        val theme: Int,
        val timeDiff: Float,
        val score: Int
    ) {
        val won: Boolean
            get() = timeDiff >= 0
    }

    data class PlayerTotal(
        val id: Int,
        val wins: Int,
        val timeDiff: Float,
        val score: Int
    )

    private fun List<Duel>.getPlayerDuels(playerId: Int): List<Duel> =
        this.filter {
            it.player1 == playerId || it.player2 == playerId
        }

    /** Pair<Id, Pair<Wins, TimeDiff>>*/
    fun List<Duel>.getPlayerScores(playerId: Int): PlayerWithScores =
        PlayerWithScores(
            playerId,
            this.getPlayerDuels(playerId).mapNotNull {
                when {
                    it.player1 == playerId -> PlayerItem(it.player2, 0, it.theme, it.timeDiff, it.scorePlayer1)
                    it.player2 == playerId -> PlayerItem(it.player1, 1, it.theme, -it.timeDiff, it.scorePlayer2)
                    else -> null
                }
            }
        )

    fun List<Duel>.getPlayerTotal(playerId: Int): PlayerTotal =
        this.getPlayerScores(playerId).let {playerWithScores ->
            PlayerTotal(
                playerWithScores.player,
                playerWithScores.scores.count { it.won },
                playerWithScores.scores.sumOfFloat { it.timeDiff },
                playerWithScores.scores.sumOf { it.score }
            )
        }

    fun List<Duel>.getSortedPlayersTotal(playersId: List<Int>): List<PlayerTotal> =
        playersId.map { id ->
            this.getPlayerTotal(id)
        }.sortedWith(compareBy ({ -it.wins }, { -it.timeDiff }))

    fun List<Duel>.isLocked(playerId: Int): Boolean =
        when (TheFloorConst.FORMAT) {
            TheFloorConst.TheFloorFormat.CHAMPIONSHIP -> this.getPlayerDuels(playerId).count() >= TheFloorConst.MAX_DUELS_PER_PLAYER
            TheFloorConst.TheFloorFormat.CUP -> this.getPlayerScores(playerId).scores.any { !it.won }
        }
}
