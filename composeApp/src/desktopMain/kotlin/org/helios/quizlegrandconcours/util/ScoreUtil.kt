package org.helios.quizlegrandconcours.util

import org.helios.quizlegrandconcours.api.PlayerInfoAPI

object ScoreUtil {
    fun List<Int>.compareWithSeeding(
        scores: Map<Int, Int>,
        seeding: Map<Int, Int>
    ): List<Int> {
        return this.sortedWith(Comparator<Int> { id1, id2 ->
            -(scores[id1]?.compareTo(scores[id2] ?: 0) ?: 0)
        }.thenComparator { id1, id2 ->
            (seeding[id1]?.compareTo(seeding[id2] ?: Int.MAX_VALUE) ?: Int.MAX_VALUE)
        })
    }
}
