package org.helios.quizlegrandconcours.model.round

sealed interface Round {
    val legacyState: RoundGameState

    //to remove?
    val title: String
    val players: Int
    val qualified: Int

    //TODO: LOAD QUESTIONS

    object Home: Round {
        override val legacyState: RoundGameState = RoundGameState.Home

        override val title: String = "HOME"
        override val players: Int = Int.MAX_VALUE
        override val qualified: Int = Int.MAX_VALUE
    }

    data class QCM(
        override val title: String = "QCM",
        override val players: Int,
        override val qualified: Int,
    ): Round {
        override val legacyState: RoundGameState = RoundGameState.QCM
    }

    data class TheFloor(
        override val title: String = "THE FLOOR",
        override val players: Int,
        override val qualified: Int,
    ): Round {
        override val legacyState: RoundGameState = RoundGameState.THE_FLOOR
    }

    data class Minute(
        override val title: String = "MINUTE",
        override val players: Int,
        override val qualified: Int,
    ): Round {
        override val legacyState: RoundGameState = RoundGameState.MINUTE
    }

    data class ThemeRush(
        override val title: String = "THEME_RUSH",
        override val players: Int,
        override val qualified: Int,
    ): Round {
        override val legacyState: RoundGameState = RoundGameState.THEME_RUSH
    }

    data class WinningPoints(
        override val title: String = "WINNING POINTS",
        override val players: Int,
        override val qualified: Int,
    ): Round {
        override val legacyState: RoundGameState = RoundGameState.WINNING_POINTS
    }

    object Podium : Round {
        override val legacyState: RoundGameState = RoundGameState.PODIUM

        override val title: String = "PODIUM"
        override val players: Int = Int.MAX_VALUE
        override val qualified: Int = Int.MAX_VALUE
    }
}
