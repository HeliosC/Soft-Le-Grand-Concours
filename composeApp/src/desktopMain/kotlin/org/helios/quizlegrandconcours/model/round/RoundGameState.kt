package org.helios.quizlegrandconcours.model.round

enum class RoundGameState(
    val title: String,
    val players: Int = Int.MAX_VALUE,
    val qualified: Int = Int.MAX_VALUE,
    val playerRows: IntArray = intArrayOf(players)
) {
    Home("Accueil"),
    QCM("QCM", players = 16, qualified = 16, playerRows = intArrayOf(5, 6, 5)),
    THE_FLOOR("THE FLOOR", players = QCM.qualified, qualified = 4, playerRows = intArrayOf(8, 8)),
    SPLASH("SPLASH", players = 6, qualified = 2, playerRows = intArrayOf(2, 2, 2)),
    MINUTE("MINUTE", players = (QCM.players - QCM.qualified) + (THE_FLOOR.players - THE_FLOOR.qualified), qualified = 4, playerRows = intArrayOf(5, 4, 3)),
    THEME_RUSH("THEME RUSH", players = THE_FLOOR.qualified + MINUTE.qualified, qualified = 4, playerRows = intArrayOf(8)),
    WINNING_POINTS("WINNING POINTS", players = THEME_RUSH.qualified, qualified = 1, playerRows = intArrayOf(4)),
    LOSING_POINTS("LOSING POINTS", players = THEME_RUSH.qualified, qualified = 1, playerRows = intArrayOf(4)),
    PODIUM("Podium")
}
