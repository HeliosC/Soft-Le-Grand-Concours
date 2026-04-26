package org.helios.quizlegrandconcours.rounds.podium

object PodiumUtil {
    fun generatePlayerList(
        vararg orderedPlayerLists: List<Int>
    ): List<Int> {
        val podiumPlayerList = mutableListOf<Int>()

        orderedPlayerLists.forEach { roundPlayers ->
            roundPlayers.forEach { id ->
                if (id !in podiumPlayerList) {
                    podiumPlayerList.add(id)
                }
            }
        }

        return podiumPlayerList
    }

    fun generateTotalScores(
        vararg scores: Map<Int, Int>
    ): Map<Int, Int> {
        val totalScores = mutableMapOf<Int, Int>()

        scores.forEach { scoreList ->
            scoreList.forEach { (id, score) ->
                totalScores[id] = (totalScores[id] ?: 0) + score
            }
        }

        return totalScores
    }
}
