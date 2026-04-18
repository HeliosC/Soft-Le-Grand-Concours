package org.helios.quizlegrandconcours.viewmodel.feature

interface IRoundSeeding {
    val seeding: Map<Int, Int>
    fun setPlayerSeeding(id: Int, seed: Int)
}
