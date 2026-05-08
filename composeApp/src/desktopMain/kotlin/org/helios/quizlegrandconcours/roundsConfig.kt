package org.helios.quizlegrandconcours

import org.helios.quizlegrandconcours.component.DeskState
import org.helios.quizlegrandconcours.model.round.Round
import org.helios.quizlegrandconcours.model.round.RoundState
import org.helios.quizlegrandconcours.rounds.splash.SplashTeam
import org.helios.quizlegrandconcours.rounds.theFloor.TheFloorScore
import org.helios.quizlegrandconcours.rounds.theFloor.TheFloorScore.getSortedPlayersTotal
import org.helios.quizlegrandconcours.util.ScoreUtil.compareWithSeeding
import org.helios.quizlegrandconcours.viewmodel.HomeViewModel
import org.helios.quizlegrandconcours.viewmodel.LosingPointsViewModel
import org.helios.quizlegrandconcours.viewmodel.ThemeRushViewModel
import org.helios.quizlegrandconcours.viewmodel.MinuteViewModel
import org.helios.quizlegrandconcours.viewmodel.PodiumViewModel
import org.helios.quizlegrandconcours.viewmodel.QCMViewModel
import org.helios.quizlegrandconcours.viewmodel.RoundViewModel
import org.helios.quizlegrandconcours.viewmodel.SplashViewModel
import org.helios.quizlegrandconcours.viewmodel.TheFloorViewModel
import org.helios.quizlegrandconcours.viewmodel.WinningPointsViewModel
import java.lang.ProcessBuilder.Redirect.to

/** Used to refence a specific round of the format declared in [ROUNDS] */
object RoundTag {
    const val HOME = "HOME"
    const val QCM = "QCM"
    const val THE_FLOOR = "THE_FLOOR"
    const val SPLASH = "SPLASH"
    const val MINUTE = "MINUTE"
    const val THEME_RUSH = "THEME_RUSH"
    const val WINNING_POINTS = "WINNING_POINTS"
    const val LOSING_POINTS = "LOSING_POINTS"
    const val PODIUM = "PODIUM"
}

/** Declare Game format here */
val ROUNDS: List<Pair<String, RoundViewModel<out Round, out RoundState>>> = listOf(
    RoundTag.HOME to HomeViewModel { rounds ->
        val homeState = (rounds.toMap()[RoundTag.HOME] as? HomeViewModel)?.state?.value ?: return@HomeViewModel
        //val qcmVM = rounds.toMap()["QCM"] as? QCMViewModel ?: return@HomeViewModel

        /*qcmVM.updateState {
            copy(
                players = homeState.players,
            )
        }*/

        val nextVM = rounds.toMap()[RoundTag.THE_FLOOR] as? TheFloorViewModel ?: return@HomeViewModel

        nextVM.updateState {
            copy(
                players = homeState.players.take(12),
                desksState = homeState.players.take(12).associateWith { DeskState.IDLE }
            )
        }

        val nextVM2 = rounds.toMap()[RoundTag.SPLASH] as? SplashViewModel ?: return@HomeViewModel

        nextVM2.updateState {
            val players = homeState.players.take(6)
            copy(
                players = players,
                desksState = homeState.players.take(6).associateWith { DeskState.IDLE },
                teams = players.chunked(2).mapIndexed { index, players ->
                    SplashTeam(
                        players.first(),
                        players.last(),
                        SplashTeam.Type.entries[index]
                    )
                }
            )
        }
    },

    /*RoundTag.QCM to QCMViewModel(
        Round.QCM(
            players = 12,
            qualified = 12
        )
    ) { rounds ->
        val qcmState = (rounds.toMap()[RoundTag.QCM] as? QCMViewModel)?.state?.value ?: return@QCMViewModel
        val tfVM = rounds.toMap()[RoundTag.THE_FLOOR] as? TheFloorViewModel ?: return@QCMViewModel

        val sortedPlayers = qcmState.players.compareWithSeeding(qcmState.scores, qcmState.seeding)

        tfVM.updateState {
            copy(
                players = sortedPlayers
            )
        }
    },*/

    RoundTag.THE_FLOOR to TheFloorViewModel(
        Round.TheFloor(
            players = 12,
            qualified = 12
        )
    ) { rounds ->
        /*val qcmState = (rounds.toMap()[RoundTag.QCM] as? QCMViewModel)?.state?.value ?: return@TheFloorViewModel
        val tfState = (rounds.toMap()[RoundTag.THE_FLOOR] as? TheFloorViewModel)?.state?.value ?: return@TheFloorViewModel
        val podiumVM = rounds.toMap()[RoundTag.PODIUM] as? PodiumViewModel ?: return@TheFloorViewModel

        val playerScores: List<TheFloorScore.PlayerTotal> = tfState.scores.getSortedPlayersTotal(tfState.players.map { it })

        val sortedPlayers = playerScores.map { playerTotal -> playerTotal.id }

        podiumVM.updateState {
            RoundState.Podium(
                players = sortedPlayers,
                scores = qcmState.scores + playerScores.associate { it.id to it.score } //PAS BON
            )
        }*/
    },

    "SPLASH" to SplashViewModel(
        Round.Splash(
            players = 12,
            qualified = 12
        )
    ) { rounds ->
        val qcmState = (rounds.toMap()["QCM"] as? QCMViewModel)?.state?.value ?: return@SplashViewModel
        val tfVM = rounds.toMap()["THE_FLOOR"] as? TheFloorViewModel ?: return@SplashViewModel

        val sortedPlayers = qcmState.players.compareWithSeeding(qcmState.scores, qcmState.seeding)

        tfVM.updateState {
            copy(
                players = sortedPlayers
            )
        }
    },

    /*RoundTag.LOSING_POINTS to LosingPointsViewModel(
        Round.LosingPoints(
            players = 4,
            qualified = 1
        )
    ) { rounds ->

    },*/

    /*if (sortedPlayers.isEmpty()) return

    playersThemeRush = sortedPlayers.take(RoundGameState.THE_FLOOR.qualified)
            playersMinute = playersMinute.take((players.size - RoundGameState.QCM.qualified).coerceAtLeast(0)) +
            sortedPlayers.takeLast((sortedPlayers.size - RoundGameState.THE_FLOOR.qualified).coerceAtLeast(0)).reversed()
            initMinutePlayersAndRound()*/

    RoundTag.PODIUM to PodiumViewModel(Round.Podium) {}
)
