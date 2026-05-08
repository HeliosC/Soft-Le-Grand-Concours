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
import org.helios.quizlegrandconcours.rounds.losingPoints.LosingPointsConst
import org.helios.quizlegrandconcours.util.DataFileManager
import org.helios.quizlegrandconcours.util.SoundPlayer
import org.helios.quizlegrandconcours.viewmodel.feature.ICanEliminate
import org.helios.quizlegrandconcours.viewmodel.feature.IChangeQuestion
import org.helios.quizlegrandconcours.viewmodel.feature.IUpdatePlayerScore
import org.helios.quizlegrandconcours.viewmodel.feature.IValidatePlayerAnswer
import quizlegrandconcours.composeapp.generated.resources.Res
import kotlin.collections.set

class LosingPointsViewModel(
    override val roundData: Round.LosingPoints,
    initialState: RoundState.LosingPoints = RoundState.LosingPoints(),
    override val initNextRound: (List<Pair<String, RoundViewModel<out Round, out RoundState>>>) -> Unit
): RoundViewModel<Round.LosingPoints, RoundState.LosingPoints>(),
    IChangeQuestion,
    IValidatePlayerAnswer,
    IUpdatePlayerScore,
    IBuzzerRound,
    ICanEliminate
{

    fun initVM(buzzerManager: BuzzerManager) {
        println("INIT VM ${state.value.players}")
        setBuzzerManager(buzzerManager)

        _state.update { state -> state.copy(
            hp = state.hp.toMutableMap().also { hp ->
                state.players.forEach { player ->
                    hp[player] = LosingPointsConst.HP_START
                }
            }
        ) }
    }

    override suspend fun loadQuestions(questionFileSuffix: String) {
        val questions = DataFileManager.loadList<QuestionClassicJson>(Res.readBytes("files/questions/questions-${roundData.fileSuffix}$questionFileSuffix.json")).mapIndexed { index, question ->
            QuestionClassicData(index + 1, question, roundData.fileSuffix)
        }
        _state.update { it.copy(questions = questions) }
    }

    private val _state = MutableStateFlow(initialState)
    override val state: StateFlow<RoundState.LosingPoints> = _state.asStateFlow()
    override fun toSavableState() = RoundStateDataServerSaved.LosingPoints(state.value)

    override fun updateState(update: RoundState.LosingPoints.() -> RoundState.LosingPoints) {
        _state.value = update(state.value)
    }

    override fun updateDeskState(update: (Map<Int, DeskState>) -> Map<Int, DeskState>) {
        _state.update { it.copy(desksState = update(it.desksState)) }
    }

    override fun isEliminate(id: Int): Boolean = state.value.desksState[id] == DeskState.ELIMINATED

    override fun eliminatePlayer(id: Int, eliminate: Boolean) {
        _state.update { state -> state.copy(
            desksState = state.desksState.toMutableMap().also {
                it[id] = if (eliminate) DeskState.ELIMINATED else DeskState.IDLE
            }
        )}
    }

    override fun increasePlayerScore(id: Int, points: Int) {
        val newPlayerHP = (state.value.hp[id] ?: 0) + points

        _state.update { it.copy(
            hp = it.hp.toMutableMap().also { hp ->
                hp[id] = newPlayerHP
            }
        )}

        if (isEliminate(id) && newPlayerHP > 0) {
            eliminatePlayer(id, false)
        }
    }

    override fun decreasePlayerScore(id: Int, points: Int) {
        val newPlayerHP = ((state.value.hp[id] ?: 0) - points).coerceAtLeast(0)

        _state.update { it.copy(
            hp = it.hp.toMutableMap().also { hp ->
                hp[id] = newPlayerHP
            }
        )}

        if (newPlayerHP <= 0) {
            eliminatePlayer(id, true)
        }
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
            state.value.players.forEach {  playerId ->
                if (playerId != buzzerId) {
                    decreasePlayerScore(playerId, 1)
                }
            }

            _state.update { state -> state.copy(
                /*hp = state.hp.toMutableMap().also { hp ->
                    state.players.forEach { playerId ->
                        if (playerId != buzzerId) {
                            hp[playerId] = (hp.getOrDefault(playerId, 0) -1).coerceAtLeast(0)
                        }
                    }
                },*/
                scores = state.scores.toMutableMap().also { scores ->
                    scores[buzzerId] = (scores[buzzerId] ?: 0) + 1
                }
            ) }

            buzzerManager.clearBuzzers()

            saveDataToServer()
        }
    }

    override suspend fun onRejectAnswer(soundPlayer: SoundPlayer, saveDataToServer: () -> Unit) {
        buzzerManager?.nextBuzzer()
    }

    private var buzzerManager: BuzzerManager? = null
    private fun setBuzzerManager(buzzerManager: BuzzerManager) {
        this.buzzerManager = buzzerManager
    }

    override fun onNextBuzzer() { }

    override fun selectCurrentBuzzingPlayer(id: Int, buzzNumber: Int) {
        _state.update { state -> state.copy(
            desksState = state.desksState.toMutableMap().also {
                it[id] = DeskState.LAST_BUZZING
            }
        ) }
    }

    override fun updatePlayerWhoBuzzed(previousBuzzesPlayerId: List<Int>) {
        _state.update { state -> state.copy(
            desksState = state.desksState.toMutableMap().also { desksState ->
                previousBuzzesPlayerId.forEach { id ->
                    desksState[id] = DeskState.ALL_BUZZ_USED
                }
            }
        ) }
    }

    override fun onClearBuzzers() {
        _state.update { state -> state.copy(
            desksState = state.desksState.toMutableMap().also { it.forEach { (id, state) ->
                if (state.isInABuzzingOrientedState()) {
                    it[id] = DeskState.IDLE
                }
            }}
        ) }
    }
}
