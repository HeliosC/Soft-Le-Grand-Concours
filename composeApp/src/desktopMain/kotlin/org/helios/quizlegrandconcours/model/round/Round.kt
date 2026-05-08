package org.helios.quizlegrandconcours.model.round

import org.helios.quizlegrandconcours.rounds.theFloor.ThemeArrangement
import org.jetbrains.compose.resources.DrawableResource
import quizlegrandconcours.composeapp.generated.resources.Res
import quizlegrandconcours.composeapp.generated.resources.titre_manche_demifinale
import quizlegrandconcours.composeapp.generated.resources.titre_manche_duels
import quizlegrandconcours.composeapp.generated.resources.titre_manche_finale
import quizlegrandconcours.composeapp.generated.resources.titre_manche_repechages
import quizlegrandconcours.composeapp.generated.resources.titre_manche_warmup

sealed interface Round {
    val legacyState: RoundGameState

    val fileSuffix: String
    val titleResource: DrawableResource?
    val players: Int
    val arrangement: DeskArrangement
    val qualified: Int

    val imageFolder: String get() = fileSuffix

    object Home: Round {
        override val legacyState: RoundGameState = RoundGameState.Home

        override val fileSuffix: String = "HOME"
        override val titleResource: DrawableResource? = null
        override val players: Int = Int.MAX_VALUE
        override val qualified: Int = Int.MAX_VALUE
        override val arrangement: DeskArrangement = DeskArrangement(0, listOf(listOf()))
    }

    data class QCM(
        override val fileSuffix: String = "QCM",
        override val players: Int,
        override val qualified: Int,
        override val arrangement: DeskArrangement,
        override val titleResource: DrawableResource = Res.drawable.titre_manche_warmup
    ): Round {
        override val legacyState: RoundGameState = RoundGameState.QCM
    }

    data class TheFloor(
        override val fileSuffix: String = "TheFloor",
        override val players: Int,
        override val qualified: Int,
        override val arrangement: DeskArrangement,
        val themeArrangement: ThemeArrangement,
        override val titleResource: DrawableResource = Res.drawable.titre_manche_duels
    ): Round {
        override val legacyState: RoundGameState = RoundGameState.THE_FLOOR
        override val imageFolder: String = "$fileSuffix/Images"
    }

    data class Splash(
        override val fileSuffix: String = "Splash",
        override val players: Int,
        override val qualified: Int,
        override val arrangement: DeskArrangement,
        override val titleResource: DrawableResource = Res.drawable.titre_manche_repechages
    ): Round {
        override val legacyState: RoundGameState = RoundGameState.SPLASH
    }


    data class Minute(
        override val fileSuffix: String = "Minute",
        override val players: Int,
        override val qualified: Int,
        override val arrangement: DeskArrangement,
        override val titleResource: DrawableResource = Res.drawable.titre_manche_repechages
    ): Round {
        override val legacyState: RoundGameState = RoundGameState.MINUTE
    }

    data class ThemeRush(
        override val fileSuffix: String = "ThemeRush",
        override val players: Int,
        override val qualified: Int,
        override val arrangement: DeskArrangement,
        override val titleResource: DrawableResource = Res.drawable.titre_manche_demifinale
    ): Round {
        override val legacyState: RoundGameState = RoundGameState.THEME_RUSH
    }

    data class WinningPoints(
        override val fileSuffix: String = "WinningPoints",
        override val players: Int,
        override val qualified: Int,
        override val arrangement: DeskArrangement,
        override val titleResource: DrawableResource = Res.drawable.titre_manche_finale
    ): Round {
        override val legacyState: RoundGameState = RoundGameState.WINNING_POINTS
    }

    data class LosingPoints(
        override val fileSuffix: String = "LosingPoints",
        override val players: Int,
        override val qualified: Int,
        override val arrangement: DeskArrangement,
        override val titleResource: DrawableResource = Res.drawable.titre_manche_finale
    ): Round {
        override val legacyState: RoundGameState = RoundGameState.LOSING_POINTS
    }

    object Podium : Round {
        override val legacyState: RoundGameState = RoundGameState.PODIUM

        override val fileSuffix: String = "PODIUM"
        override val titleResource: DrawableResource? = null
        override val players: Int = Int.MAX_VALUE
        override val qualified: Int = Int.MAX_VALUE
        override val arrangement: DeskArrangement = DeskArrangement(0, listOf(listOf()))
    }

}
