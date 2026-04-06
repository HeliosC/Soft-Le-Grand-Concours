package org.helios.quizlegrandconcours.util

object ListUtil {
    fun <T> List<T>.splitIndexed(vararg parts: Int): List<List<IndexedValue<T>>> {
        val partsIterator = parts.iterator()
        var input: Iterable<IndexedValue<T>> = this.withIndex()
        val output: MutableList<List<IndexedValue<T>>> = mutableListOf()

        var part = 0
        while (partsIterator.hasNext()) {
             part += partsIterator.nextInt()

            input.groupBy {
                it.index < part
            }.let { groups ->
                input = groups.getOrDefault(false, listOf())
                output.add(groups.getOrDefault(true, listOf()))
            }
        }

        return output
    }
}
