package org.helios.quizlegrandconcours

import org.helios.quizlegrandconcours.component.DeskState
import org.helios.quizlegrandconcours.model.round.Round
import org.helios.quizlegrandconcours.model.round.RoundState
import org.helios.quizlegrandconcours.rounds.theFloor.TheFloorScore
import org.helios.quizlegrandconcours.rounds.theFloor.TheFloorScore.getSortedPlayersTotal
import org.helios.quizlegrandconcours.util.ScoreUtil.compareWithSeeding
import org.helios.quizlegrandconcours.viewmodel.HomeViewModel
import org.helios.quizlegrandconcours.viewmodel.ThemeRushViewModel
import org.helios.quizlegrandconcours.viewmodel.MinuteViewModel
import org.helios.quizlegrandconcours.viewmodel.PodiumViewModel
import org.helios.quizlegrandconcours.viewmodel.QCMViewModel
import org.helios.quizlegrandconcours.viewmodel.RoundViewModel
import org.helios.quizlegrandconcours.viewmodel.TheFloorViewModel

//Declare Game rounds here
val ROUNDS: List<Pair<String, RoundViewModel<out Round, out RoundState>>> = listOf(
    "HOME" to HomeViewModel { rounds ->
        val homeState = (rounds.toMap()["HOME"] as? HomeViewModel)?.state?.value ?: return@HomeViewModel
        //val qcmVM = rounds.toMap()["QCM"] as? QCMViewModel ?: return@HomeViewModel

        /*qcmVM.updateState {
            copy(
                players = homeState.players,
            )
        }*/

        val nextVM = rounds.toMap()["THE_FLOOR"] as? TheFloorViewModel ?: return@HomeViewModel

        nextVM.updateState {
            copy(
                players = homeState.players.take(16),
                desksState = homeState.players.take(16).toMap().mapValues { DeskState.IDLE }
            )
        }

        val nextVM2 = rounds.toMap()["MINUTE"] as? MinuteViewModel ?: return@HomeViewModel

        nextVM2.updateState {
            copy(
                players = homeState.players.take(12),
                desksState = homeState.players.take(12).toMap().mapValues { DeskState.IDLE }
            )
        }
    },

    "QCM" to QCMViewModel(
        Round.QCM(
            players = 12,
            qualified = 12
        )
    ) { rounds ->
        val qcmState = (rounds.toMap()["QCM"] as? QCMViewModel)?.state?.value ?: return@QCMViewModel
        val tfVM = rounds.toMap()["THE_FLOOR"] as? TheFloorViewModel ?: return@QCMViewModel

        val sortedPlayers = qcmState.players.compareWithSeeding(qcmState.scores, qcmState.seeding)

        tfVM.updateState {
            copy(
                players = sortedPlayers
            )
        }
    },

    "THE_FLOOR" to TheFloorViewModel(
        Round.TheFloor(
            players = 12,
            qualified = 12
        )
    ) { rounds ->
        val qcmState = (rounds.toMap()["QCM"] as? QCMViewModel)?.state?.value ?: return@TheFloorViewModel
        val tfState = (rounds.toMap()["THE_FLOOR"] as? TheFloorViewModel)?.state?.value ?: return@TheFloorViewModel
        val podiumVM = rounds.toMap()["PODIUM"] as? PodiumViewModel ?: return@TheFloorViewModel

        val playerScores: List<TheFloorScore.PlayerTotal> = tfState.scores.getSortedPlayersTotal(tfState.players.map { it.first })

        val sortedPlayers = playerScores.map { playerTotal ->
            playerTotal.id to tfState.players.first { it.first == playerTotal.id }.second
        } //safe case if playersWithId[it.first] == null (shouldn't happen)


        podiumVM.updateState {
            RoundState.Podium(
                players = sortedPlayers,
                scores = qcmState.scores + playerScores.associate { it.id to it.score } //PAS BON
            )
        }
    },

    "MINUTE" to MinuteViewModel(
        Round.Minute(
            players = 10,
            qualified = 4
        )
    ) { rounds ->
        //playersWinningPoints = players.compareWithSeeding(scoresThemeRush, seeding).take(RoundGameState.THEME_RUSH.qualified)

        val state = (rounds.toMap()["MINUTE"] as? MinuteViewModel)?.state?.value ?: return@MinuteViewModel
        val nextVM = rounds.toMap()["THEME_RUSH"] as? ThemeRushViewModel ?: return@MinuteViewModel

        nextVM.updateState {
            RoundState.ThemeRush(
                players = state.players.take(8)
            )
        }
    },

    "THEME_RUSH" to ThemeRushViewModel(
        Round.ThemeRush(
            players = 8,
            qualified = 4
        )
    ) {
        //playersWinningPoints = players.compareWithSeeding(scoresThemeRush, seeding).take(RoundGameState.THEME_RUSH.qualified)
    },

    /*"WINNING POINTS" to WinningPointsViewModel(
        Round.WinningPoints(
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

    "PODIUM" to PodiumViewModel(Round.Podium) {}
)
