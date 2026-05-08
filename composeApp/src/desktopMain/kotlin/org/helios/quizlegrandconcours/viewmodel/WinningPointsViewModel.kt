package org.helios.quizlegrandconcours.viewmodel

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.helios.quizlegrandconcours.buzzer.BuzzerManager
import org.helios.quizlegrandconcours.viewmodel.feature.IBuzzerRound
import org.helios.quizlegrandconcours.component.DeskState
import org.helios.quizlegrandconcours.model.QuestionClassicData
import org.helios.quizlegrandconcours.model.QuestionClassicJson
import org.helios.quizlegrandconcours.model.round.Round
import org.helios.quizlegrandconcours.model.round.RoundState
import org.helios.quizlegrandconcours.model.RoundStateDataServerSaved
import org.helios.quizlegrandconcours.rounds.winningPoints.WinningPointsConst
import org.helios.quizlegrandconcours.util.DataFileManager
import org.helios.quizlegrandconcours.util.SoundPlayer
import org.helios.quizlegrandconcours.viewmodel.feature.IChangeQuestion
import org.helios.quizlegrandconcours.viewmodel.feature.IUpdatePlayerScore
import org.helios.quizlegrandconcours.viewmodel.feature.IValidatePlayerAnswer
import quizlegrandconcours.composeapp.generated.resources.Res
import kotlin.collections.set

class WinningPointsViewModel(
    override val roundData: Round.WinningPoints,
    initialState: RoundState.WinningPoints = RoundState.WinningPoints(),
    override val initNextRound: (List<Pair<String, RoundViewModel<out Round, out RoundState>>>) -> Unit
): RoundViewModel<Round.WinningPoints, RoundState.WinningPoints>(),
    IChangeQuestion,
    IValidatePlayerAnswer,
    IUpdatePlayerScore,
    IBuzzerRound
{
    override suspend fun loadQuestions(questionFileSuffix: String) {
        val questions = DataFileManager.loadList<QuestionClassicJson>(Res.readBytes("files/questions/questions-${roundData.fileSuffix}$questionFileSuffix.json")).mapIndexed { index, question ->
            QuestionClassicData(index + 1, question, roundData.fileSuffix)
        }
        _state.update { it.copy(questions = questions) }
    }

    private val _state = MutableStateFlow(initialState)
    override val state: StateFlow<RoundState.WinningPoints> = _state.asStateFlow()
    override fun toSavableState() = RoundStateDataServerSaved.WinningPoints(state.value)

    override fun updateState(update: RoundState.WinningPoints.() -> RoundState.WinningPoints) {
        _state.value = update(state.value)
    }

    override fun updateDeskState(update: (Map<Int, DeskState>) -> Map<Int, DeskState>) {
        _state.update { it.copy(desksState = update(it.desksState)) }
    }

    override fun increasePlayerScore(id: Int, points: Int) {
        _state.update { it.copy(
            scores = it.scores.toMutableMap().also { scores ->
                scores[id] = (scores[id] ?: 0) + points
            }
        )}
    }

    override fun decreasePlayerScore(id: Int, points: Int) {
        _state.update { it.copy(
            scores = it.scores.toMutableMap().also { scores ->
                scores[id] = (scores[id] ?: 0) - points
            }
        )}
    }

    override fun nextQuestion() {
        _state.update { it.copy(
            currentQuestionIndex = it.currentQuestionIndex + 1
        )}
    }

    override fun previousQuestion() {
        _state.update { it.copy(
            currentQuestionIndex = it.currentQuestionIndex - 1
        )}
    }

    override suspend fun onCorrectAnswer(soundPlayer: SoundPlayer, saveDataToServer: () -> Unit) {
        val buzzerManager = buzzerManager ?: return

        buzzerManager.playerBuzzerCurrentID?.let { buzzerId ->
            val buzzNumber = buzzerManager.state.value.playerBuzzerOrder
                .subList(0, buzzerManager.state.value.playerBuzzerCurrentPosition + 1)
                .count { id -> id == buzzerId }

            increasePlayerScore(buzzerId, if (buzzNumber < WinningPointsConst.MAX_BUZZER_PER_PLAYER) 2 else 1)

            buzzerManager.clearBuzzers()

            saveDataToServer()
        }
    }

    override suspend fun onRejectAnswer(soundPlayer: SoundPlayer, saveDataToServer: () -> Unit) {
        buzzerManager?.nextBuzzer()
    }

    private var buzzerManager: BuzzerManager? = null
    fun setBuzzerManager(buzzerManager: BuzzerManager) {
        this.buzzerManager = buzzerManager
    }

    override fun onNextBuzzer() {
        val buzzerManager = buzzerManager ?: return

        if (buzzerManager.state.value.playerBuzzerOrder.count { it == buzzerManager.playerBuzzerCurrentID } < WinningPointsConst.MAX_BUZZER_PER_PLAYER) {
            buzzerManager.clearCurrentBuzzer()
        }
    }

    override fun selectCurrentBuzzingPlayer(id: Int, buzzNumber: Int) {
        _state.update { state -> state.copy(
            desksState = state.desksState.toMutableMap().also {
                it[id] = if (buzzNumber < WinningPointsConst.MAX_BUZZER_PER_PLAYER) {
                    DeskState.FIRST_BUZZING
                } else {
                    DeskState.LAST_BUZZING
                }
            }
        ) }
    }

    override fun updatePlayerWhoBuzzed(previousBuzzesPlayerId: List<Int>) {
        _state.update { state -> state.copy(
            desksState = state.desksState.toMutableMap().also { desksState ->
                previousBuzzesPlayerId.forEach { id ->
                    desksState[id] = if (previousBuzzesPlayerId.count { it == id } < WinningPointsConst.MAX_BUZZER_PER_PLAYER) {
                        DeskState.FIRST_BUZZ_USED
                    } else {
                        DeskState.ALL_BUZZ_USED
                    }
                }
            }
        ) }
    }

    override fun onClearBuzzers() {
        _state.update { state -> state.copy(
            desksState = state.desksState.toMutableMap().also { it.forEach { (id, state) ->
                if (state.isInABuzzingOrientedState()) {
                    it[id] = DeskState.IDLE //TODO - ok ??
                }
            }}
        ) }
    }
}
