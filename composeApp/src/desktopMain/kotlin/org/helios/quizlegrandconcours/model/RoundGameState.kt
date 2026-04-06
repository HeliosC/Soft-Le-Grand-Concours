package org.helios.quizlegrandconcours.model

enum class RoundGameState(
    val title: String,
    val players: Int = Int.MAX_VALUE,
    val qualified: Int = Int.MAX_VALUE,
    val playerRows: IntArray = intArrayOf(players)
) {
    Home("Accueil"),
    M1("Manche 1", players = 16, qualified = 16, playerRows = intArrayOf(5, 6, 5)),
    M2("Manche 2"),
    THE_FLOOR("THE FLOOR", players = M1.qualified, qualified = 4, playerRows = intArrayOf(8, 8)),
    MINUTE("MINUTE", players = (M1.players - M1.qualified) + (THE_FLOOR.players - THE_FLOOR.qualified), qualified = 4, playerRows = intArrayOf(5, 4, 3)),
    M3("Manche 3", players = THE_FLOOR.qualified + MINUTE.qualified, qualified = 4, playerRows = intArrayOf(8)),
    FINAL("FINALE", players = M3.qualified, qualified = 1, playerRows = intArrayOf(4)),
    PODIUM("Podium")
}
