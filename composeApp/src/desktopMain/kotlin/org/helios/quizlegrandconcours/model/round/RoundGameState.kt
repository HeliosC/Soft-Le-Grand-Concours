package org.helios.quizlegrandconcours.model.round

import org.helios.quizlegrandconcours.component.DeskState
import org.helios.quizlegrandconcours.rounds.theFloor.TheFloorScore
import org.helios.quizlegrandconcours.rounds.theFloor.TheFloorScore.getSortedPlayersTotal
import org.helios.quizlegrandconcours.util.ScoreUtil.compareWithSeeding
import org.helios.quizlegrandconcours.viewmodel.QCMViewModel
import org.helios.quizlegrandconcours.viewmodel.HomeViewModel
import org.helios.quizlegrandconcours.viewmodel.M3ViewModel
import org.helios.quizlegrandconcours.viewmodel.MinuteViewModel
import org.helios.quizlegrandconcours.viewmodel.PodiumViewModel
import org.helios.quizlegrandconcours.viewmodel.RoundViewModel
import org.helios.quizlegrandconcours.viewmodel.TheFloorViewModel
import kotlin.collections.plus

enum class RoundGameState(
    val title: String,
    val players: Int = Int.MAX_VALUE,
    val qualified: Int = Int.MAX_VALUE,
    val playerRows: IntArray = intArrayOf(players)
) {
    Home("Accueil"),
    M1("Manche 1", players = 16, qualified = 16, playerRows = intArrayOf(5, 6, 5)),
    THE_FLOOR("THE FLOOR", players = M1.qualified, qualified = 4, playerRows = intArrayOf(8, 8)),
    MINUTE("MINUTE", players = (M1.players - M1.qualified) + (THE_FLOOR.players - THE_FLOOR.qualified), qualified = 4, playerRows = intArrayOf(5, 4, 3)),
    M3("Manche 3", players = THE_FLOOR.qualified + MINUTE.qualified, qualified = 4, playerRows = intArrayOf(8)),
    FINAL("FINALE", players = M3.qualified, qualified = 1, playerRows = intArrayOf(4)),
    PODIUM("Podium")
}
