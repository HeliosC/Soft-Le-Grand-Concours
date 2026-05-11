package org.helios.quizlegrandconcours

import org.helios.quizlegrandconcours.component.DeskState
import org.helios.quizlegrandconcours.model.round.DeskArrangement
import org.helios.quizlegrandconcours.model.round.Round
import org.helios.quizlegrandconcours.model.round.RoundState
import org.helios.quizlegrandconcours.rounds.podium.PodiumUtil
import org.helios.quizlegrandconcours.rounds.splash.SplashTeam
import org.helios.quizlegrandconcours.rounds.theFloor.ThemeArrangement
import org.helios.quizlegrandconcours.util.ScoreUtil.compareWithSeeding
import org.helios.quizlegrandconcours.viewmodel.HomeViewModel
import org.helios.quizlegrandconcours.viewmodel.LosingPointsViewModel
import org.helios.quizlegrandconcours.viewmodel.PodiumViewModel
import org.helios.quizlegrandconcours.viewmodel.QCMViewModel
import org.helios.quizlegrandconcours.viewmodel.RoundViewModel
import org.helios.quizlegrandconcours.viewmodel.SplashViewModel
import org.helios.quizlegrandconcours.viewmodel.TheFloorViewModel

/** Used to refence a specific round of the format declared in [ROUNDS] */
object RoundTag {
    const val HOME = "HOME"
    const val QCM = "QCM"
    const val THE_FLOOR = "THE_FLOOR"
    const val THE_FLOOR_2 = "THE_FLOOR_2"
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
        val qcmVM = rounds.toMap()[RoundTag.QCM] as? QCMViewModel ?: return@HomeViewModel

        val players = homeState.players.take(qcmVM.roundData.players)
        qcmVM.updateState {
            copy(
                players = players,
                desksState = players.associateWith { DeskState.IDLE }
            )
        }
    },

    RoundTag.QCM to QCMViewModel(
        Round.QCM(
            players = 12,
            qualified = 12,
            arrangement = DeskArrangement(
                layersMaxDeskSize = 6,
                arrangement = listOf(
                    listOf(DeskArrangement.Desk(5)),
                    listOf(DeskArrangement.Desk(4)),
                    listOf(DeskArrangement.Desk(3))
                )
            )
        )
    ) { rounds ->
        val qcmState = (rounds.toMap()[RoundTag.QCM] as? QCMViewModel)?.state?.value ?: return@QCMViewModel
        val theFloorVM = rounds.toMap()[RoundTag.THE_FLOOR] as? TheFloorViewModel ?: return@QCMViewModel

        val sortedPlayers = qcmState.players.compareWithSeeding(qcmState.scores, qcmState.times)

        theFloorVM.updateState {
            copy(
                players = sortedPlayers,
                desksState = sortedPlayers.associateWith { DeskState.IDLE }
            )
        }
    },

    RoundTag.THE_FLOOR to TheFloorViewModel(
        Round.TheFloor(
            players = 12,
            qualified = 6,
            arrangement = DeskArrangement(
                layersMaxDeskSize = 7,
                arrangement = listOf(
                    listOf(DeskArrangement.Desk(6)),
                    listOf(DeskArrangement.Desk(3), DeskArrangement.Space(1), DeskArrangement.Desk(3))
                )
            ),
            themeArrangement = ThemeArrangement(rows = 3, columns = 4, emptySlots = listOf(8))
        )
    ) { rounds ->
        val theFloorVM = (rounds.toMap()[RoundTag.THE_FLOOR] as? TheFloorViewModel) ?: return@TheFloorViewModel
        val theFloorState = theFloorVM.state.value
        val splashVM = rounds.toMap()[RoundTag.SPLASH] as? SplashViewModel ?: return@TheFloorViewModel

        val sortedPlayers = theFloorState.playerScores.map { it.id }
        val repechage = sortedPlayers.subList(theFloorVM.roundData.qualified, theFloorVM.roundData.qualified + splashVM.roundData.players)

        splashVM.updateState {
            copy(
                players = repechage,
                desksState = repechage.associateWith { DeskState.IDLE },
                teams = repechage.shuffled().chunked(2).mapIndexed { index, players ->
                    SplashTeam(
                        players.first(),
                        players.last(),
                        SplashTeam.Type.entries[index]
                    )
                }
            )
        }
    },

    RoundTag.SPLASH to SplashViewModel(
        Round.Splash(
            players = 6,
            qualified = 2,
            arrangement = DeskArrangement(
                layersMaxDeskSize = 3,
                arrangement = listOf(
                    listOf(DeskArrangement.Desk(2), DeskArrangement.Space(1)),
                    listOf(DeskArrangement.Desk(2)),
                    listOf(DeskArrangement.Space(1), DeskArrangement.Desk(2))
                )
            )
        )
    ) { rounds ->
        val theFloorVM = (rounds.toMap()[RoundTag.THE_FLOOR] as? TheFloorViewModel) ?: return@SplashViewModel
        val theFloorState = theFloorVM.state.value

        val splashVM = (rounds.toMap()[RoundTag.SPLASH] as? SplashViewModel) ?: return@SplashViewModel
        val splashState = splashVM.state.value

        val theFloor2VM = (rounds.toMap()[RoundTag.THE_FLOOR_2] as? TheFloorViewModel) ?: return@SplashViewModel

        val sortedTheFloorPlayers = theFloorState.playerScores.map { it.id }
        val winningSplashPlayers = splashState.teams.firstOrNull { it.type == splashState.scores.maxByOrNull { it.value }?.key }?.players
            ?.sortedBy { id -> sortedTheFloorPlayers.indexOfFirst { it == id } }?: return@SplashViewModel

        val qualified = sortedTheFloorPlayers.take(theFloorVM.roundData.qualified) + winningSplashPlayers.take(splashVM.roundData.qualified)
        theFloor2VM.updateState {
            copy(
                players = qualified,
                desksState = qualified.associateWith { DeskState.IDLE },
                themes = theFloorState.themes,
                areThemesRevealed = true
            )
        }
    },

    RoundTag.THE_FLOOR_2 to TheFloorViewModel(
        Round.TheFloor(
            players = 8,
            qualified = 4,
            arrangement = DeskArrangement(
                layersMaxDeskSize = 6,
                arrangement = listOf(
                    listOf(DeskArrangement.Desk(4)),
                    listOf(DeskArrangement.Desk(2), DeskArrangement.Space(1), DeskArrangement.Desk(2))
                )
            ),
            themeArrangement = ThemeArrangement(rows = 3, columns = 4, emptySlots = listOf(8))
        )
    ) { rounds ->
        val theFloor2VM = (rounds.toMap()[RoundTag.THE_FLOOR_2] as? TheFloorViewModel) ?: return@TheFloorViewModel
        val theFloorState = theFloor2VM.state.value

        val finalVM = rounds.toMap()[RoundTag.LOSING_POINTS] as? LosingPointsViewModel ?: return@TheFloorViewModel

        //order players
        val sortedPlayers = theFloorState.playerScores.map { it.id }

        val qualified = sortedPlayers.take(finalVM.roundData.players)
        finalVM.updateState {
            copy(
                players = qualified,
                desksState = qualified.associateWith { DeskState.IDLE }
            )
        }
    },

    RoundTag.LOSING_POINTS to LosingPointsViewModel(
        Round.LosingPoints(
            players = 4,
            qualified = 1,
            arrangement = DeskArrangement(
                layersMaxDeskSize = 5,
                arrangement = listOf(
                    listOf(DeskArrangement.Desk(4)),
                )
            )
        )
    ) { rounds ->
        val qcmState = (rounds.toMap()[RoundTag.QCM] as? QCMViewModel)?.state?.value ?: return@LosingPointsViewModel
        val theFloor1State = (rounds.toMap()[RoundTag.THE_FLOOR] as? TheFloorViewModel)?.state?.value ?: return@LosingPointsViewModel
        val theFloor2State = (rounds.toMap()[RoundTag.THE_FLOOR_2] as? TheFloorViewModel)?.state?.value ?: return@LosingPointsViewModel
        val finalState = (rounds.toMap()[RoundTag.LOSING_POINTS] as? LosingPointsViewModel)?.state?.value ?: return@LosingPointsViewModel

        val podiumVM = rounds.toMap()[RoundTag.PODIUM] as? PodiumViewModel ?: return@LosingPointsViewModel

        val sortedPlayers = PodiumUtil.generatePlayerList(
            finalState.players.compareWithSeeding(finalState.hp, finalState.seeding),
            theFloor2State.playerScores.map { it.id },
            theFloor1State.playerScores.map { it.id },
            qcmState.players.compareWithSeeding(qcmState.scores, qcmState.seeding)
        )

        val totalScores = PodiumUtil.generateTotalScores(
            qcmState.scores,
            theFloor1State.playerScores.associate { it.id to it.score },
            theFloor2State.playerScores.associate { it.id to it.score },
            finalState.scores
        )

        podiumVM.updateState {
            copy(
                players = sortedPlayers,
                scores = totalScores
            )
        }
    },

    RoundTag.PODIUM to PodiumViewModel(Round.Podium) {}
)
