package org.helios.quizlegrandconcours.model

import kotlinx.serialization.Serializable
import org.helios.quizlegrandconcours.api.PlayerInfoAPI
import org.helios.quizlegrandconcours.component.DeskState
import org.helios.quizlegrandconcours.component.ThemeStatus
import org.helios.quizlegrandconcours.component.stopwatch.StopWatch
import org.helios.quizlegrandconcours.model.RoundStateDataServerSaved.Final
import org.helios.quizlegrandconcours.model.RoundStateDataServerSaved.M3
import org.helios.quizlegrandconcours.model.RoundStateDataServerSaved.Minute
import org.helios.quizlegrandconcours.model.RoundStateDataServerSaved.QCM
import org.helios.quizlegrandconcours.rounds.m3.StateM3
import org.helios.quizlegrandconcours.rounds.theFloor.StateTheFloor
import org.helios.quizlegrandconcours.rounds.theFloor.TheFloorPlayerStates
import org.helios.quizlegrandconcours.rounds.theFloor.TheFloorScore

@Serializable
data class DataServerSaved(
    val rounds: List<Pair<String, RoundStateDataServerSaved<*>>>
)

@Serializable
sealed interface RoundStateDataServerSaved<RS: RoundState> {
    fun toState(currentState: RS): RS

    @Serializable
    data class Home(
        val desksState: HashMap<Int, DeskState>,
        val players: List<Pair<Int, PlayerInfoAPI>>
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
        val players: List<Pair<Int, PlayerInfoAPI>>,
        val scores: HashMap<Int, Int>,
        val seeding: HashMap<Int, Int>,
        val answers: HashMap<Int, Char?>,
        val correctAnswer: Char?,
        val questions: List<QuestionM1Data>,
        val currentQuestionIndex: Int,
        val questionState: QuizQuestionState,
        val isPreviousQuestionDisplayed: Boolean
    ): RoundStateDataServerSaved<RoundState.QCM> {
        constructor(state: RoundState.QCM): this(
            HashMap(state.desksState),
            state.players,
            HashMap(state.scores),
            HashMap(state.seeding),
            HashMap(state.answers),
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
        val players: List<Pair<Int, PlayerInfoAPI>>,
        val scores: List<TheFloorScore.Duel>,
        val playerStates: TheFloorPlayerStates,
        val themes: List<ThemeDataServerSaved>,
        val isPreselectingThemes: Boolean,
        val state: StateTheFloor,
        val timerState: TimerStateM3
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
    data class Minute(
        val desksState: HashMap<Int, DeskState>,
        val players: List<Pair<Int, PlayerInfoAPI>>,
        val currentPlayer: Int,
        val questions: List<QuestionClassicData> ,
        val currentQuestionIndex: Int,
        val timerState: TimerStateM3,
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
    data class M3(
        val desksState: HashMap<Int, DeskState>,
        val players: List<Pair<Int, PlayerInfoAPI>>,
        val currentPlayer: Int,
        val state: StateM3,
        val scores: HashMap<Int, Int>,
        val seeding: HashMap<Int, Int>,
        val themes: List<ThemeWithQuestionsData>,
        val timerState: TimerStateM3
    ): RoundStateDataServerSaved<RoundState.M3> {
        constructor(state: RoundState.M3): this(
            HashMap(state.desksState),
            state.players,
            state.currentPlayer,
            state.state,
            HashMap(state.scores),
            HashMap(state.seeding),
            state.themes,
            state.timerState
        )

        override fun toState(currentState: RoundState.M3) = RoundState.M3(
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
    data class Final(
        val desksState: HashMap<Int, DeskState>,
        val players: List<Pair<Int, PlayerInfoAPI>>,
        val scores: HashMap<Int, Int>,
        val seeding: HashMap<Int, Int>,
        val questions: List<QuestionClassicData>,
        val currentQuestionIndex: Int
    ): RoundStateDataServerSaved<RoundState.Final> {
        constructor(state: RoundState.Final): this(
            HashMap(state.desksState),
            state.players,
            HashMap(state.scores),
            HashMap(state.seeding),
            state.questions,
            state.currentQuestionIndex,
        )

        override fun toState(currentState: RoundState.Final) = RoundState.Final(
            desksState,
            players,
            scores,
            seeding,
            questions,
            currentQuestionIndex
        )
    }

    @Serializable
    data class Podium(
        val desksState: HashMap<Int, DeskState>,
        val players: List<Pair<Int, PlayerInfoAPI>>,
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
