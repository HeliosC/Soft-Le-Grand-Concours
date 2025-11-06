package org.helios.quizlegrandconcours.model

enum class RoundGameState(val title: String, val qualified: Int = Int.MAX_VALUE) {
    Home("Accueil"),
    M1("Manche 1"),
    M2("Manche 2"),
    THE_FLOOR("THE FLOOR", 6),
    MINUTE("MINUTE", 2),
    M3("Manche 3"),
    FINAL("FINALE", 4),
    PODIUM("Podium")
}
