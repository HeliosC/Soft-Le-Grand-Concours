package org.helios.quizlegrandconcours.viewmodel.feature

interface IUpdatePlayerScore {
    fun increasePlayerScore(id: Int, points: Int)
    fun decreasePlayerScore(id: Int, points: Int)
    fun decreasePlayerScore(points: Int) {}
}
