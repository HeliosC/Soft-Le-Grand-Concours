package org.helios.quizlegrandconcours.model

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.helios.quizlegrandconcours.api.PlayerInfoAPI
import org.helios.quizlegrandconcours.component.DeskState
import org.helios.quizlegrandconcours.component.ThemeStatus
import org.helios.quizlegrandconcours.rounds.M3.StateM3
import org.helios.quizlegrandconcours.rounds.theFloor.StateTheFloor
import org.helios.quizlegrandconcours.rounds.theFloor.TheFloorPlayerStates
import org.helios.quizlegrandconcours.rounds.theFloor.TheFloorScore
import org.helios.quizlegrandconcours.rounds.theFloor.TheFloorScore.getSortedPlayersTotal
import org.helios.quizlegrandconcours.viewmodel.QCMViewModel
import org.helios.quizlegrandconcours.util.ScoreUtil.compareWithSeeding
import org.helios.quizlegrandconcours.viewmodel.FinalViewModel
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
    M2("Manche 2"),
    THE_FLOOR("THE FLOOR", players = M1.qualified, qualified = 4, playerRows = intArrayOf(8, 8)),
    MINUTE("MINUTE", players = (M1.players - M1.qualified) + (THE_FLOOR.players - THE_FLOOR.qualified), qualified = 4, playerRows = intArrayOf(5, 4, 3)),
    M3("Manche 3", players = THE_FLOOR.qualified + MINUTE.qualified, qualified = 4, playerRows = intArrayOf(8)),
    FINAL("FINALE", players = M3.qualified, qualified = 1, playerRows = intArrayOf(4)),
    PODIUM("Podium")
}



sealed interface Round {
    //val state: RoundState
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
        override val legacyState: RoundGameState = RoundGameState.M1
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

    data class M3(
        override val title: String = "M3",
        override val players: Int,
        override val qualified: Int,
    ): Round {
        override val legacyState: RoundGameState = RoundGameState.M3
    }

    data class Final(
        override val title: String = "FINAL",
        override val players: Int,
        override val qualified: Int,
    ): Round {
        override val legacyState: RoundGameState = RoundGameState.FINAL
    }

    object Podium : Round {
        override val legacyState: RoundGameState = RoundGameState.PODIUM

        override val title: String = "PODIUM"
        override val players: Int = Int.MAX_VALUE
        override val qualified: Int = Int.MAX_VALUE
    }
}

data class GameUIState(
    val players: Map<Int, PlayerInfoAPI> = emptyMap(),
    val playerVoiceState: Map<Int, Boolean> = emptyMap(),
    val tieBreakData: TieBreakData = TieBreakData(),
)

class GameViewModel: ViewModel() {
    private val _uiState = MutableStateFlow(
        GameUIState()
    )
    val uiState: StateFlow<GameUIState> = _uiState.asStateFlow()
}

sealed interface RoundState {
    val desksState: Map<Int, DeskState>
    val players: List<Pair<Int, PlayerInfoAPI>>

    //TODO SAVE / RETRIEVE SERVER


    data class Home(
        override val desksState: Map<Int, DeskState> = emptyMap(),
        override val players: List<Pair<Int, PlayerInfoAPI>> = emptyList()
    ): RoundState

    data class QCM(
        override val desksState: Map<Int, DeskState> = emptyMap(),
        override val players: List<Pair<Int, PlayerInfoAPI>> = emptyList(),
        val scores: Map<Int, Int> = emptyMap(),
        val seeding: Map<Int, Int> = emptyMap(),
        val answers: Map<Int, Char?> = emptyMap(),
        val correctAnswer: Char? = null,
        val questions: List<QuestionM1Data> = emptyList(),
        val currentQuestionIndex: Int = -1,
        val questionState: QuizQuestionState = QuizQuestionState.SCORES,
        val isPreviousQuestionDisplayed: Boolean = false
    ): RoundState {
        val currentQuestion: QuestionM1Data?
            get() = questions.getOrNull(currentQuestionIndex)
    }

    data class TheFloor(
        override val desksState: Map<Int, DeskState> = emptyMap(),
        override val players: List<Pair<Int, PlayerInfoAPI>> = emptyList(),
        val scores: List<TheFloorScore.Duel> = emptyList(),
        val playerStates: TheFloorPlayerStates = TheFloorPlayerStates(),
        val themes: List<ThemeTheFloor> = listOf(),
        val isPreselectingThemes: Boolean = false,
        val state: StateTheFloor = StateTheFloor.OVERVIEW,
        val timerState: TimerStateM3 = TimerStateM3.IDLE
    ): RoundState {
        val currentQuestion: QuestionTheFloorData?
            get() = themes.singleOrNull { it.status == ThemeStatus.SELECTED }?.currentQuestion

        val playerScores: List<TheFloorScore.PlayerTotal> =
            scores.getSortedPlayersTotal(players.map { it.first })
    }

    data class Minute(
        override val desksState: Map<Int, DeskState> = emptyMap(),
        override val players: List<Pair<Int, PlayerInfoAPI>> = emptyList(),
        val currentPlayer: Int = 0,
        val questions: List<QuestionClassicData> = emptyList(),
        val currentQuestionIndex: Int = 0,
        val timerState: TimerStateM3 = TimerStateM3.IDLE
    ): RoundState {
        val currentQuestion: QuestionClassicData?
            get() = questions.getOrNull(currentQuestionIndex)
    }

    data class M3(
        override val desksState: Map<Int, DeskState> = emptyMap(),
        override val players: List<Pair<Int, PlayerInfoAPI>> = emptyList(),
        val currentPlayer: Int = 0,
        val state: StateM3 = StateM3.OVERVIEW,
        val scores: Map<Int, Int> = emptyMap(),
        val seeding: Map<Int, Int> = emptyMap(),
        val themes: List<ThemeWithQuestionsData> = listOf(),
        val timerState: TimerStateM3 = TimerStateM3.IDLE
    ): RoundState {
        val currentQuestion: QuestionClassicData?
            get() = themes.singleOrNull { it.status == ThemeStatus.SELECTED }?.currentQuestion
    }

    data class Final(
        override val desksState: Map<Int, DeskState> = emptyMap(),
        override val players: List<Pair<Int, PlayerInfoAPI>> = emptyList(),
        val scores: Map<Int, Int> = emptyMap(),
        val seeding: Map<Int, Int> = emptyMap(),
        val questions: List<QuestionClassicData> = emptyList(),
        val currentQuestionIndex: Int = 0
    ): RoundState {
        val currentQuestion: QuestionClassicData?
            get() = questions.getOrNull(currentQuestionIndex)
    }

    data class Podium(
        override val desksState: Map<Int, DeskState> = emptyMap(),
        override val players: List<Pair<Int, PlayerInfoAPI>> = emptyList(),
        val scores: Map<Int, Int> = emptyMap()
    ): RoundState
}

class RoundsUIState(
    val roundsVM: List<Pair<String, RoundViewModel<out Round, out RoundState>>>,
    private val _currentRoundIndex: MutableStateFlow<Int> = MutableStateFlow(0)
) {
    val currentRoundIndex: StateFlow<Int> = _currentRoundIndex.asStateFlow()
    private val currentRound: Pair<String, RoundViewModel<out Round, out RoundState>> get() = roundsVM[currentRoundIndex.value]//.second
    val isLastRound: Boolean get() = currentRoundIndex.value == roundsVM.lastIndex

    @Suppress("UNCHECKED_CAST")
    fun <VM: RoundViewModel<out Round, out RoundState>> getVMByTag(tag: String): VM? =
        roundsVM.firstOrNull { it.first == tag }?.second as VM?

    fun setRound(tag: String): RoundViewModel<out Round, out RoundState> {
        _currentRoundIndex.value = roundsVM.indexOfFirst { it.first == tag }
        return currentRound.second
    }
}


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

    /*"QCM" to QCMViewModel(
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
    },*/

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
        //playersFINAL = players.compareWithSeeding(scoresM3, seeding).take(RoundGameState.M3.qualified)

        val state = (rounds.toMap()["MINUTE"] as? MinuteViewModel)?.state?.value ?: return@MinuteViewModel
        val nextVM = rounds.toMap()["M3"] as? M3ViewModel ?: return@MinuteViewModel

        nextVM.updateState {
            RoundState.M3(
                players = state.players.take(8)
            )
        }
    },

    "M3" to M3ViewModel(
        Round.M3(
            players = 8,
            qualified = 4
        )
    ) {
        //playersFINAL = players.compareWithSeeding(scoresM3, seeding).take(RoundGameState.M3.qualified)
    },

    /*"FINAL" to FinalViewModel(
        Round.Final(
            players = 4,
            qualified = 1
        )
    ) { rounds ->

    },*/

    /*if (sortedPlayers.isEmpty()) return

    playersM3 = sortedPlayers.take(RoundGameState.THE_FLOOR.qualified)
            playersMinute = playersMinute.take((players.size - RoundGameState.M1.qualified).coerceAtLeast(0)) +
            sortedPlayers.takeLast((sortedPlayers.size - RoundGameState.THE_FLOOR.qualified).coerceAtLeast(0)).reversed()
            initMinutePlayersAndRound()*/

    "PODIUM" to PodiumViewModel(Round.Podium) {}
)
