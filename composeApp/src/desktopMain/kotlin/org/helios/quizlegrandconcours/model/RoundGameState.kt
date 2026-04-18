package org.helios.quizlegrandconcours.model

import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import korlibs.memory.toInt
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.helios.quizlegrandconcours.api.PlayerInfoAPI
import org.helios.quizlegrandconcours.component.DeskState
import org.helios.quizlegrandconcours.viewmodel.QCMViewModel
import org.helios.quizlegrandconcours.util.ScoreUtil.compareWithSeeding
import org.helios.quizlegrandconcours.viewmodel.HomeViewModel
import org.helios.quizlegrandconcours.viewmodel.PodiumViewModel
import org.helios.quizlegrandconcours.viewmodel.RoundViewModel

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

    val title: String
    val players: Int
    val qualified: Int

    //val generateNextRound: (rounds: Map<String, Round>) -> Pair<String, Round>?
    //TODO: LOAD QUESTIONS

    //fun copyState(state: RoundState): Round

    object Home//(
        //override val state: RoundState.Home = RoundState.Home(),
        //override val generateNextRound: (rounds: Map<String, Round>) -> Pair<String, Round>?
    : Round {
        override val legacyState: RoundGameState = RoundGameState.Home

        override val title: String = "HOME"
        override val players: Int = Int.MAX_VALUE
        override val qualified: Int = Int.MAX_VALUE

        /*override fun copyState(state: RoundState): Home {
            val state = state as? RoundState.Home ?: return this
            return copy(state = state)
        }*/
    }

    data class QCM(
        //override val state: RoundState.QCM = RoundState.QCM(),
        override val title: String = "QCM",
        override val players: Int,
        override val qualified: Int,
        //override val generateNextRound: (rounds: Map<String, Round>) -> Pair<String, Round>?
    ): Round {
        override val legacyState: RoundGameState = RoundGameState.M1
    }

    object Podium
        //override val state: RoundState.Podium = RoundState.Podium()
    : Round {
        override val legacyState: RoundGameState = RoundGameState.PODIUM

        override val title: String = "PODIUM"
        override val players: Int = Int.MAX_VALUE
        override val qualified: Int = Int.MAX_VALUE
        //override val generateNextRound: (rounds: Map<String, Round>) -> Pair<String, Round>? = { null }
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

    data class Podium(
        override val desksState: Map<Int, DeskState> = emptyMap(),
        override val players: List<Pair<Int, PlayerInfoAPI>> = emptyList(),
        val scores: Map<Int, Int> = emptyMap()
    ): RoundState
}

/*sealed interface RoundStateWithVM<R: Round, RS: RoundState>{
    val state: RS
    val viewmodel: RoundViewModel<R, RS>

    class QCM(
        override val state: RoundState.QCM,
        override val viewmodel: RoundViewModel<Round.QCM, RoundState.QCM>
    ): RoundStateWithVM<Round.QCM, RoundState.QCM>
}*/


class RoundsUIState(
    val roundsVM: List<Pair<String, RoundViewModel<out Round, out RoundState>>>,
    //val rounds: List<Pair<String, Round>>,
    private val _currentRoundIndex: MutableStateFlow<Int> = MutableStateFlow(0)
) {
    val currentRoundIndex: StateFlow<Int> = _currentRoundIndex.asStateFlow()
    private val currentRound: Pair<String, RoundViewModel<out Round, out RoundState>> get() = roundsVM[currentRoundIndex.value]//.second
    val isLastRound: Boolean get() = currentRoundIndex.value == roundsVM.lastIndex

    /*@Suppress("UNCHECKED_CAST")
    fun <R: Round> getRound(tag: String): R? =
        rounds.firstOrNull { it.first == tag }?.second as R?*/

    @Suppress("UNCHECKED_CAST")
    fun <VM: RoundViewModel<out Round, out RoundState>> getVMByTag(tag: String): VM? =
        roundsVM.firstOrNull { it.first == tag }?.second as VM?

    fun setRound(tag: String) {
        _currentRoundIndex.value = roundsVM.indexOfFirst { it.first == tag }
        println("ROUND SET ${currentRound.first}")

    }
}


/*class RoundsViewModel: ViewModel() {


    private val _uiState: MutableStateFlow<RoundsUIState> = MutableStateFlow(
        RoundsUIState(
            rounds = ROUNDS
        )
    )
    val uiState: StateFlow<RoundsUIState> = _uiState.asStateFlow()

    fun <R: Round> getRound(tag: String): R? =
        _uiState.value.getRound(tag)

    fun initNextRound() {
        val rounds = _uiState.value.rounds
        val currentRound = _uiState.value.currentRound

        val newNextRound = currentRound.initNextRound(rounds.toMap()) ?: return
        val nextRoundIndex = _uiState.value.rounds.indexOfFirst { it.first == newNextRound.first }.takeIf { it != -1 } ?: return

        val updatedRounds = rounds.toMutableList().also { it[nextRoundIndex] = it[nextRoundIndex].copy(second = newNextRound.second) }
        _uiState.value = _uiState.value.copy(rounds = updatedRounds)
    }

    @Suppress("UNCHECKED_CAST")
    fun <R: Round, RS: RoundState> editState(tag: String, edit: (RS) -> RS) {
        val rounds = _uiState.value.rounds

        val round = _uiState.value.getRound(tag) as? R ?: return
        val state = round.state as? RS ?: return

        val newState = edit(state)
        val newRound = round.copyState(newState)

        val roundIndex = rounds.indexOfFirst { it.first == tag }.takeIf { it != -1 } ?: return
        val newRounds = rounds.toMutableList().also {
            it[roundIndex] = it[roundIndex].copy(second = newRound)
        }

        _uiState.update { it.copy(rounds = newRounds) }
    }
}*/


//Declare Game rounds here
val ROUNDS: List<Pair<String, RoundViewModel<out Round, out RoundState>>> = listOf(
    "HOME" to HomeViewModel { rounds ->
        val homeState = (rounds.toMap()["HOME"] as? HomeViewModel)?.state?.value ?: return@HomeViewModel
        val qcmVM = rounds.toMap()["QCM"] as? QCMViewModel ?: return@HomeViewModel

        qcmVM.updateState {
            copy(
                players = homeState.players,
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
        val podiumVM = rounds.toMap()["PODIUM"] as? PodiumViewModel ?: return@QCMViewModel

        val sortedPlayers = qcmState.players.compareWithSeeding(qcmState.scores, qcmState.seeding)

        podiumVM.updateState {
            RoundState.Podium(
                players = sortedPlayers,
                scores = qcmState.scores
            )
        }
    },

    "PODIUM" to PodiumViewModel(Round.Podium) {}
)
