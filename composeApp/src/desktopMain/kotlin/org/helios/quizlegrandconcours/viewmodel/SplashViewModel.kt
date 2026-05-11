package org.helios.quizlegrandconcours.viewmodel

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.helios.quizlegrandconcours.component.DeskState
import org.helios.quizlegrandconcours.model.QuestionClassicJson
import org.helios.quizlegrandconcours.model.round.Round
import org.helios.quizlegrandconcours.model.round.RoundState
import org.helios.quizlegrandconcours.model.RoundStateDataServerSaved
import org.helios.quizlegrandconcours.rounds.splash.SplashConst
import org.helios.quizlegrandconcours.rounds.splash.SplashQuestion
import org.helios.quizlegrandconcours.rounds.splash.SplashQuestion.Companion.getSelectedQuestionIndex
import org.helios.quizlegrandconcours.rounds.splash.SplashTeam
import org.helios.quizlegrandconcours.util.DataFileManager
import org.helios.quizlegrandconcours.util.SoundPlayer
import org.helios.quizlegrandconcours.viewmodel.feature.IRoundSeeding
import org.helios.quizlegrandconcours.viewmodel.feature.IValidatePlayerAnswer
import quizlegrandconcours.composeapp.generated.resources.Res
import kotlin.collections.set

class SplashViewModel(
    override val roundData: Round.Splash,
    initialState: RoundState.Splash = RoundState.Splash(),
    override val initNextRound: (List<Pair<String, RoundViewModel<out Round, out RoundState>>>) -> Unit
): RoundViewModel<Round.Splash, RoundState.Splash>(),
    IValidatePlayerAnswer,
    IRoundSeeding
{
    override suspend fun loadQuestions(questionFileSuffix: String) {
        val questions = DataFileManager.loadList<QuestionClassicJson>(Res.readBytes("files/questions/questions-${roundData.fileSuffix}$questionFileSuffix.json")).mapIndexed { index, question ->
            SplashQuestion(index + 1, question, roundData.imageFolder)
        }.also {
            if (it.size != SplashConst.GRID_SIZE * SplashConst.GRID_SIZE) {
                throw Exception("[SPLASH]: expected ${SplashConst.GRID_SIZE * SplashConst.GRID_SIZE} questions but ${it.size} loaded")
            }
        }

        _state.update { it.copy(questions = questions) }
    }

    private val _state = MutableStateFlow(initialState)
    override val state: StateFlow<RoundState.Splash> = _state.asStateFlow()
    override fun toSavableState() = RoundStateDataServerSaved.Splash(state.value)

    override fun updateState(update: RoundState.Splash.() -> RoundState.Splash) {
        _state.value = update(state.value)
    }

    override fun updateDeskState(update: (Map<Int, DeskState>) -> Map<Int, DeskState>) {
        _state.update { it.copy(desksState = update(it.desksState)) }
    }

    override val seeding: Map<Int, Int>
        get() = state.value.seeding

    override fun setPlayerSeeding(id: Int, seed: Int) {
        _state.update { it.copy(
            seeding = it.seeding.toMutableMap().also { seeding ->
                seeding[id] = seed
            }
        )}
    }

    fun selectTeam(selectedTeam: SplashTeam?) {
        _state.update { it.copy(
            currentTeam = selectedTeam?.type,
            desksState = it.desksState.toMutableMap().also { desksState ->
                state.value.teams.forEach { team ->
                    team.players.forEach { player ->
                        desksState[player] =
                            if (selectedTeam == null || team.type == selectedTeam.type) {
                                DeskState.IDLE
                            } else {
                                DeskState.NOT_PLAYING
                            }
                    }
                }
            }
        ) }
    }

    private fun getNextTeam(currentTeam: SplashTeam.Type) =
        state.value.teams.let { teams ->
            teams[(teams.indexOfFirst { it.type == currentTeam } + 1) % teams.size]
        }


    fun selectQuestion(indexSelected: Int) {
        val currentTeam = state.value.currentTeam ?: return
        if (state.value.questions[indexSelected].state != SplashQuestion.State.Idle) return

        _state.update { it.copy(
            questions = it.questions.mapIndexed { index, question ->
                question.copy(state = when {
                    question.state is SplashQuestion.State.Claimed -> SplashQuestion.State.Idle
                    index == indexSelected -> SplashQuestion.State.Claimed(currentTeam)
                    else -> question.state
                })
            }
        ) }
    }

    override suspend fun onCorrectAnswer(soundPlayer: SoundPlayer, saveDataToServer: () -> Unit) {
        val questionIndex = state.value.questions.getSelectedQuestionIndex() ?: return
        val currentTeam = state.value.currentTeam ?: return

        val neighbours = listOf(
            questionIndex,
            questionIndex + SplashConst.GRID_SIZE, questionIndex - SplashConst.GRID_SIZE
        ).filter { it in 0 until SplashConst.GRID_SIZE * SplashConst.GRID_SIZE }.toMutableList()

        if (questionIndex % SplashConst.GRID_SIZE != 0) {
            neighbours.add(questionIndex - 1)
        }
        if (questionIndex % SplashConst.GRID_SIZE != (SplashConst.GRID_SIZE - 1)) {
            neighbours.add(questionIndex + 1)
        }

        _state.update { it.copy(
            questions = it.questions.toMutableList().also { questions ->
                neighbours.forEach { neighbour ->
                    questions[neighbour] = questions[neighbour].copy(state = SplashQuestion.State.Won(currentTeam))
                }
            },
        ) }
        selectTeam(getNextTeam(currentTeam))

        saveDataToServer()
    }

    override suspend fun onRejectAnswer(soundPlayer: SoundPlayer, saveDataToServer: () -> Unit) {
        val questionIndex = state.value.questions.getSelectedQuestionIndex() ?: return
        val currentTeam = state.value.currentTeam ?: return

        _state.update { it.copy(
            questions = it.questions.toMutableList().also { questions ->
                questions[questionIndex] = questions[questionIndex].copy(state = SplashQuestion.State.WrongAnswer)
            }
        ) }
        selectTeam(getNextTeam(currentTeam))

        saveDataToServer()
    }

    fun resetQuestion(questionIndex: Int) {
        _state.update { it.copy(
            questions = it.questions.toMutableList().also { questions ->
                questions[questionIndex] = questions[questionIndex].copy(state = SplashQuestion.State.Idle)
            }
        ) }
    }

    fun revealTeams() {
        _state.update { it.copy(
            areTeamsRevealed = !it.areTeamsRevealed
        ) }
    }

    fun revealThemes() {
        _state.update { it.copy(
            areThemesRevealed = !it.areThemesRevealed
        ) }
    }
}
