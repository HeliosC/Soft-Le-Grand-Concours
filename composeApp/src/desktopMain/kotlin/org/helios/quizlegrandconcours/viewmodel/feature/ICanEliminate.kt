package org.helios.quizlegrandconcours.viewmodel.feature

interface ICanEliminate {
    fun canEliminate(): Boolean = true
    fun isEliminate(id: Int): Boolean
    fun eliminatePlayer(id: Int, eliminate: Boolean)
}
