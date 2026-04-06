package org.helios.quizlegrandconcours.util

import org.helios.quizlegrandconcours.api.PlayerInfoAPI

object ScoreUtil {
    fun List<Pair<Int, PlayerInfoAPI>>.compareWithSeeding(
        scores: Map<Int, Int>,
        seeding: Map<Int, Int>
    ): List<Pair<Int, PlayerInfoAPI>> {
        return this.sortedWith(Comparator<Pair<Int, PlayerInfoAPI>> { (id1, _), (id2, _) ->
            -(scores[id1]?.compareTo(scores[id2] ?: 0) ?: 0)
        }.thenComparator { (id1, _), (id2, _) ->
            (seeding[id1]?.compareTo(seeding[id2] ?: Int.MAX_VALUE) ?: Int.MAX_VALUE)
        })
    }
}
