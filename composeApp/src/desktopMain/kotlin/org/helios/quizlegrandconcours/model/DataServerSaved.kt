package org.helios.quizlegrandconcours.model

import kotlinx.serialization.Serializable
import org.helios.quizlegrandconcours.api.PlayerInfoAPI
import org.helios.quizlegrandconcours.component.DeskState
import org.helios.quizlegrandconcours.component.ThemeStatus
import org.helios.quizlegrandconcours.component.stopwatch.StopWatch
import org.helios.quizlegrandconcours.model.RoundStateDataServerSaved.Home
import org.helios.quizlegrandconcours.model.round.RoundState
import org.helios.quizlegrandconcours.rounds.qcm.QCMPlayerAnswer
import org.helios.quizlegrandconcours.rounds.themeRush.ThemeRushState
import org.helios.quizlegrandconcours.rounds.qcm.QCMQuestionState
import org.helios.quizlegrandconcours.rounds.splash.SplashQuestion
import org.helios.quizlegrandconcours.rounds.splash.SplashTeam
import org.helios.quizlegrandconcours.rounds.theFloor.StateTheFloor
import org.helios.quizlegrandconcours.rounds.theFloor.TheFloorPlayerStates
import org.helios.quizlegrandconcours.rounds.theFloor.TheFloorScore
import org.helios.quizlegrandconcours.viewmodel.GameViewModel

@Serializable
data class DataServerSaved(
    val game: GameStateDataServerSaved,
    val rounds: List<Pair<String, RoundStateDataServerSaved<*>>>
)

@Serializable
data class GameStateDataServerSaved(
    val playersData: HashMap<Int, PlayerInfoAPI>,
    val playerVoiceState: HashMap<Int, Boolean>,
    val questionsBonus: List<QuestionClassicData>,
    val tieBreakData: TieBreakData,
    var displayedInfoImage: QuestionResourceType?
) {
    constructor(state: GameViewModel.GameUIState): this(
        HashMap(state.playersData),
        HashMap(state.playerVoiceState),
        state.questionsBonus,
        state.tieBreakData,
        state.displayResource
    )

    fun toState() = GameViewModel.GameUIState(
        playersData,
        playerVoiceState,
        questionsBonus,
        tieBreakData,
        displayedInfoImage
    )
}

@Serializable
sealed interface RoundStateDataServerSaved<RS: RoundState> {
    fun toState(currentState: RS): RS

    @Serializable
    data class Home(
        val desksState: HashMap<Int, DeskState>,
        val players: List<Int>
    ): RoundStateDataServerSaved<RoundState.Home> {
        constructor(state: RoundState.Home): this(
            HashMap(state.desksState),
            state.players
        )

        override fun toState(currentState: RoundState.Home) = RoundState.Home(
            desksState,
            players
        )
    }

    @Serializable
    data class QCM(
        val desksState: HashMap<Int, DeskState>,
        val players: List<Int>,
        val scores: HashMap<Int, Int>,
        val seeding: HashMap<Int, Int>,
        val answers: HashMap<Int, QCMPlayerAnswer>,
        val times: HashMap<Int, Int>,
        val correctAnswer: Char?,
        val questions: List<QuestionQCMData>,
        val currentQuestionIndex: Int,
        val questionState: QCMQuestionState,
        val isPreviousQuestionDisplayed: Boolean
    ): RoundStateDataServerSaved<RoundState.QCM> {
        constructor(state: RoundState.QCM): this(
            HashMap(state.desksState),
            state.players,
            HashMap(state.scores),
            HashMap(state.seeding),
            HashMap(state.answers),
            HashMap(state.times),
            state.correctAnswer,
            state.questions,
            state.currentQuestionIndex,
            state.questionState,
            state.isPreviousQuestionDisplayed
        )

        override fun toState(currentState: RoundState.QCM) = RoundState.QCM(
            desksState,
            players,
            scores,
            seeding,
            answers,
            times,
            correctAnswer,
            questions,
            currentQuestionIndex,
            questionState,
            isPreviousQuestionDisplayed
        )
    }

    @Serializable
    data class TheFloor(
        val desksState: HashMap<Int, DeskState>,
        val players: List<Int>,
        val scores: List<TheFloorScore.Duel>,
        val playerStates: TheFloorPlayerStates,
        val themes: List<ThemeDataServerSaved>,
        val isPreselectingThemes: Boolean,
        val state: StateTheFloor,
        val timerState: TimerState
    ): RoundStateDataServerSaved<RoundState.TheFloor> {
        constructor(state: RoundState.TheFloor): this(
            HashMap(state.desksState),
            state.players,
            state.scores,
            state.playerStates,
            state.themes.map { ThemeDataServerSaved(it) },
            state.isPreselectingThemes,
            state.state,
            state.timerState,
        )

        override fun toState(currentState: RoundState.TheFloor) = RoundState.TheFloor(
            desksState,
            players,
            scores,
            playerStates,
            currentState.themes.mapNotNull { currentTheme ->
                val retrievedTheme = themes.firstOrNull { it.theme == currentTheme.theme } ?: return@mapNotNull null

                currentTheme.copy(
                    players = retrievedTheme.players,
                    status = retrievedTheme.status,
                    n = retrievedTheme.n,
                    questions = currentTheme.questions.map { currentQuestion ->
                        val retrievedQuestion = retrievedTheme.questions.firstOrNull { it.answer == currentQuestion.answer } ?: return@map currentQuestion

                        currentQuestion.copy(n = retrievedQuestion.n)
                    }.sortedBy { it.n }
                )
            },
            isPreselectingThemes,
            state,
            timerState
        )
    }

    @Serializable
    data class Splash(
        val desksState: HashMap<Int, DeskState>,
        val players: List<Int>,
        val seeding: HashMap<Int, Int>,
        val teams: List<SplashTeam>,
        val currentTeam: SplashTeam.Type?,
        val questions: List<SplashQuestion>
    ): RoundStateDataServerSaved<RoundState.Splash> {
        constructor(state: RoundState.Splash): this(
            HashMap(state.desksState),
            state.players,
            HashMap(state.seeding),
            state.teams,
            state.currentTeam,
            state.questions
        )

        override fun toState(currentState: RoundState.Splash) = RoundState.Splash(
            desksState,
            players,
            seeding,
            teams,
            currentTeam,
            questions
        )
    }

    @Serializable
    data class Minute(
        val desksState: HashMap<Int, DeskState>,
        val players: List<Int>,
        val currentPlayer: Int,
        val questions: List<QuestionClassicData>,
        val currentQuestionIndex: Int,
        val timerState: TimerState,
        val stopWatchTimes: HashMap<Int, Long>
    ): RoundStateDataServerSaved<RoundState.Minute> {
        constructor(state: RoundState.Minute, stopWatches: Map<Int, StopWatch>): this(
            HashMap(state.desksState),
            state.players,
            state.currentPlayer,
            state.questions,
            state.currentQuestionIndex,
            state.timerState,
            HashMap(stopWatches.mapValues { it.value.timeMillis })
        )

        override fun toState(currentState: RoundState.Minute) = RoundState.Minute(
            desksState,
            players,
            currentPlayer,
            questions,
            currentQuestionIndex,
            timerState
        )
    }

    @Serializable
    data class ThemeRush(
        val desksState: HashMap<Int, DeskState>,
        val players: List<Int>,
        val currentPlayer: Int,
        val state: ThemeRushState,
        val scores: HashMap<Int, Int>,
        val seeding: HashMap<Int, Int>,
        val themes: List<ThemeWithQuestionsData>,
        val timerState: TimerState
    ): RoundStateDataServerSaved<RoundState.ThemeRush> {
        constructor(state: RoundState.ThemeRush): this(
            HashMap(state.desksState),
            state.players,
            state.currentPlayer,
            state.state,
            HashMap(state.scores),
            HashMap(state.seeding),
            state.themes,
            state.timerState
        )

        override fun toState(currentState: RoundState.ThemeRush) = RoundState.ThemeRush(
            desksState,
            players,
            currentPlayer,
            state,
            scores,
            seeding,
            themes,
            timerState
        )
    }

    @Serializable
    data class WinningPoints(
        val desksState: HashMap<Int, DeskState>,
        val players: List<Int>,
        val scores: HashMap<Int, Int>,
        val seeding: HashMap<Int, Int>,
        val questions: List<QuestionClassicData>,
        val currentQuestionIndex: Int
    ): RoundStateDataServerSaved<RoundState.WinningPoints> {
        constructor(state: RoundState.WinningPoints): this(
            HashMap(state.desksState),
            state.players,
            HashMap(state.scores),
            HashMap(state.seeding),
            state.questions,
            state.currentQuestionIndex,
        )

        override fun toState(currentState: RoundState.WinningPoints) = RoundState.WinningPoints(
            desksState,
            players,
            scores,
            seeding,
            questions,
            currentQuestionIndex
        )
    }

    @Serializable
    data class LosingPoints(
        val desksState: HashMap<Int, DeskState>,
        val players: List<Int>,
        val hp: HashMap<Int, Int>,
        val scores: HashMap<Int, Int>,
        val seeding: HashMap<Int, Int>,
        val questions: List<QuestionClassicData>,
        val currentQuestionIndex: Int
    ): RoundStateDataServerSaved<RoundState.LosingPoints> {
        constructor(state: RoundState.LosingPoints): this(
            HashMap(state.desksState),
            state.players,
            HashMap(state.hp),
            HashMap(state.scores),
            HashMap(state.seeding),
            state.questions,
            state.currentQuestionIndex,
        )

        override fun toState(currentState: RoundState.LosingPoints) = RoundState.LosingPoints(
            desksState,
            players,
            hp,
            scores,
            seeding,
            questions,
            currentQuestionIndex
        )
    }

    @Serializable
    data class Podium(
        val desksState: HashMap<Int, DeskState>,
        val players: List<Int>,
        val scores: HashMap<Int, Int>
    ): RoundStateDataServerSaved<RoundState.Podium> {
        constructor(state: RoundState.Podium): this(
            HashMap(state.desksState),
            state.players,
            HashMap(state.scores)
        )

        override fun toState(currentState: RoundState.Podium) = RoundState.Podium(
            desksState,
            players,
            scores
        )
    }
}

@Serializable
data class ThemeDataServerSaved(
    val theme: String,
    val status: ThemeStatus,
    val n: Int,
    val players: List<Int?>,
    val questions: List<Question>
) {
    constructor(theme: ThemeTheFloor): this(
        theme = theme.theme,
        status = theme.status,
        n = theme.n,
        players = theme.players,
        questions = theme.questions.map { Question(it) }
    )

    @Serializable
    data class Question(
        val n: Int,
        val answer: String
    ) {
        constructor(question: QuestionTheFloorData): this(
            question.n,
            question.answer
        )
    }
}
