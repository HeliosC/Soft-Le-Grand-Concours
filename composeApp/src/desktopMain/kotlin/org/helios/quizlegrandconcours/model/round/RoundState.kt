package org.helios.quizlegrandconcours.model.round

import org.helios.quizlegrandconcours.component.DeskState
import org.helios.quizlegrandconcours.component.ThemeStatus
import org.helios.quizlegrandconcours.model.QuestionClassicData
import org.helios.quizlegrandconcours.model.QuestionQCMData
import org.helios.quizlegrandconcours.model.QuestionTheFloorData
import org.helios.quizlegrandconcours.model.ThemeTheFloor
import org.helios.quizlegrandconcours.model.ThemeWithQuestionsData
import org.helios.quizlegrandconcours.model.TimerState
import org.helios.quizlegrandconcours.rounds.qcm.QCMPlayerAnswer
import org.helios.quizlegrandconcours.rounds.themeRush.ThemeRushState
import org.helios.quizlegrandconcours.rounds.qcm.QCMQuestionState
import org.helios.quizlegrandconcours.rounds.splash.SplashQuestion
import org.helios.quizlegrandconcours.rounds.splash.SplashQuestion.Companion.getSelectedQuestionIndex
import org.helios.quizlegrandconcours.rounds.splash.SplashTeam
import org.helios.quizlegrandconcours.rounds.theFloor.StateTheFloor
import org.helios.quizlegrandconcours.rounds.theFloor.TheFloorPlayerStates
import org.helios.quizlegrandconcours.rounds.theFloor.TheFloorScore
import org.helios.quizlegrandconcours.rounds.theFloor.TheFloorScore.getSortedPlayersTotal

sealed interface RoundState {
    val desksState: Map<Int, DeskState>
    val players: List<Int>

    data class Home(
        override val desksState: Map<Int, DeskState> = emptyMap(),
        override val players: List<Int> = emptyList()
    ): RoundState

    data class QCM(
        override val desksState: Map<Int, DeskState> = emptyMap(),
        override val players: List<Int> = emptyList(),
        val scores: Map<Int, Int> = emptyMap(),
        val seeding: Map<Int, Int> = emptyMap(),
        val answers: Map<Int, QCMPlayerAnswer> = emptyMap(),
        val times: Map<Int, Int> = emptyMap(),
        val correctAnswer: Char? = null,
        val questions: List<QuestionQCMData> = emptyList(),
        val currentQuestionIndex: Int = -1,
        val questionState: QCMQuestionState = QCMQuestionState.SCORES,
        val isPreviousQuestionDisplayed: Boolean = false
    ): RoundState {

        val currentQuestion: QuestionQCMData?
            get() = questions.getOrNull(currentQuestionIndex)
    }

    data class Splash(
        override val desksState: Map<Int, DeskState> = emptyMap(),
        override val players: List<Int> = emptyList(),
        val seeding: Map<Int, Int> = emptyMap(),
        val teams: List<SplashTeam> = emptyList(),
        val currentTeam: SplashTeam.Type? = null,
        val questions: List<SplashQuestion> = emptyList(),
        val areTeamsRevealed: Boolean = false,
        val areThemesRevealed: Boolean = false
    ): RoundState {
        val currentQuestion: SplashQuestion?
            get() = questions.getSelectedQuestionIndex()?.let { questions.getOrNull(it) }

        val scores: Map<SplashTeam.Type, Int>
            get() = questions
                .map { it.state }
                .filterIsInstance<SplashQuestion.State.Won>()
                .map { it.team }
                .groupBy { it }
                .mapValues { it.value.count() }
    }

    data class TheFloor(
        override val desksState: Map<Int, DeskState> = emptyMap(),
        override val players: List<Int> = emptyList(),
        val scores: List<TheFloorScore.Duel> = emptyList(),
        val playerStates: TheFloorPlayerStates = TheFloorPlayerStates(),
        val themes: List<ThemeTheFloor> = listOf(),
        val isPreselectingThemes: Boolean = false,
        val state: StateTheFloor = StateTheFloor.OVERVIEW,
        val timerState: TimerState = TimerState.IDLE,
        val areThemesRevealed: Boolean = false
    ): RoundState {
        val currentQuestion: QuestionTheFloorData?
            get() = themes.singleOrNull { it.status == ThemeStatus.SELECTED }?.currentQuestion

        val playerScores: List<TheFloorScore.PlayerTotal>
            get() = scores.getSortedPlayersTotal(players)
    }

    data class Minute(
        override val desksState: Map<Int, DeskState> = emptyMap(),
        override val players: List<Int> = emptyList(),
        val currentPlayer: Int = 0,
        val questions: List<QuestionClassicData> = emptyList(),
        val currentQuestionIndex: Int = 0,
        val timerState: TimerState = TimerState.IDLE
    ): RoundState {
        val currentQuestion: QuestionClassicData?
            get() = questions.getOrNull(currentQuestionIndex)
    }

    data class ThemeRush(
        override val desksState: Map<Int, DeskState> = emptyMap(),
        override val players: List<Int> = emptyList(),
        val currentPlayer: Int = 0,
        val state: ThemeRushState = ThemeRushState.OVERVIEW,
        val scores: Map<Int, Int> = emptyMap(),
        val seeding: Map<Int, Int> = emptyMap(),
        val themes: List<ThemeWithQuestionsData> = listOf(),
        val timerState: TimerState = TimerState.IDLE,
        val areThemesRevealed: Boolean = true
    ): RoundState {
        val currentQuestion: QuestionClassicData?
            get() = themes.singleOrNull { it.status == ThemeStatus.SELECTED }?.currentQuestion
    }

    data class WinningPoints(
        override val desksState: Map<Int, DeskState> = emptyMap(),
        override val players: List<Int> = emptyList(),
        val scores: Map<Int, Int> = emptyMap(),
        val seeding: Map<Int, Int> = emptyMap(),
        val questions: List<QuestionClassicData> = emptyList(),
        val currentQuestionIndex: Int = 0
    ): RoundState {
        val currentQuestion: QuestionClassicData?
            get() = questions.getOrNull(currentQuestionIndex)
    }

    data class LosingPoints(
        override val desksState: Map<Int, DeskState> = emptyMap(),
        override val players: List<Int> = emptyList(),
        val hp: Map<Int, Int> = emptyMap(),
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
        override val players: List<Int> = emptyList(),
        val scores: Map<Int, Int> = emptyMap()
    ): RoundState
}
