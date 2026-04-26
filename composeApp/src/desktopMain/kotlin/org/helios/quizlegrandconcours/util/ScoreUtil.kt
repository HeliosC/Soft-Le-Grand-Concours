package org.helios.quizlegrandconcours.util

object ScoreUtil {
    fun List<Int>.compareWithSeeding(
        scores: Map<Int, Int>,
        seeding: Map<Int, Int>
    ): List<Int> {
        return this.withIndex().sortedWith(Comparator<IndexedValue<Int>> { (_, id1), (_, id2) ->
            -(scores[id1] ?: 0).compareTo(scores[id2] ?: 0)
        }.thenComparator { (_, id1), (_, id2) ->
            (seeding[id1] ?: Int.MAX_VALUE).compareTo(seeding[id2] ?: Int.MAX_VALUE)
        }.thenComparator { (index1, _), (index2, _) ->
            index1.compareTo(index2)
        }).map { it.value }
    }
}
