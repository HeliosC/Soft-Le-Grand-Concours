package org.helios.quizlegrandconcours.viewmodel

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.helios.quizlegrandconcours.BuzzerManager
import org.helios.quizlegrandconcours.ISaveDataToServer
import org.helios.quizlegrandconcours.TEST_DATA
import org.helios.quizlegrandconcours.viewmodel.feature.IBuzzerRound
import org.helios.quizlegrandconcours.component.DeskState
import org.helios.quizlegrandconcours.component.stopwatch.StopWatch
import org.helios.quizlegrandconcours.model.Round
import org.helios.quizlegrandconcours.model.RoundGameState
import org.helios.quizlegrandconcours.model.RoundState
import org.helios.quizlegrandconcours.model.TimerStateM3
import org.helios.quizlegrandconcours.rounds.Minute.MinuteConst
import org.helios.quizlegrandconcours.rounds.final.FinalConst
import org.helios.quizlegrandconcours.rounds.theFloor.TheFloorConst
import org.helios.quizlegrandconcours.util.ISoundPlayer
import org.helios.quizlegrandconcours.util.SoundPlayer
import org.helios.quizlegrandconcours.viewmodel.feature.ICanEliminate
import org.helios.quizlegrandconcours.viewmodel.feature.IUpdatePlayerScore
import org.helios.quizlegrandconcours.viewmodel.feature.IValidatePlayerAnswer
import org.helios.quizlegrandconcours.viewmodel.feature.TimerManager
import kotlin.collections.set

class MinuteViewModel(
    override val roundData: Round.Minute,
    initialState: RoundState.Minute = RoundState.Minute(),
    override val initNextRound: (List<Pair<String, RoundViewModel<out Round, out RoundState>>>) -> Unit
): RoundViewModel<Round.Minute, RoundState.Minute>(),
    ICanEliminate,
    IChangeQuestion,
    IValidatePlayerAnswer,
    TimerManager
{
    private val _state = MutableStateFlow(initialState)
    override val state: StateFlow<RoundState.Minute> = _state.asStateFlow()

    override fun updateState(update: RoundState.Minute.() -> RoundState.Minute) {
        _state.value = update(state.value)
    }

    override fun updateDeskState(update: (Map<Int, DeskState>) -> Map<Int, DeskState>) {
        _state.update { it.copy(desksState = update(it.desksState)) }
    }

    override var timerState: TimerStateM3
        get() = state.value.timerState
        set(value) { _state.update { it.copy(timerState = value) }}

    private var saveData: ISaveDataToServer? = null
    private var soundPlayer: ISoundPlayer? = null

    fun initVM(saveData: ISaveDataToServer, soundPlayer: ISoundPlayer) {
        this.saveData = saveData
        this.soundPlayer = soundPlayer
        initMinutePlayersAndRound()
    }

    private var _stopWatches: MutableMap<Int, StopWatch> = mutableMapOf()
    val stopWatches : Map<Int, StopWatch>
        get() = _stopWatches

    fun initMinutePlayersAndRound() {
        state.value.players.forEach { (id, _) ->
            _stopWatches[id] = getMinutePlayerStopwatch(id)
        }

        _state.update { it.copy(
            currentPlayer = it.players.firstOrNull()?.first ?: 0,
            timerState = TimerStateM3.IDLE
        ) }
    }

    fun getMinutePlayerStopwatch(id: Int): StopWatch {
        return StopWatch(
            maxTime = if (TEST_DATA) 5_000 else MinuteConst.MAX_TIME,
            //timePattern = "ss:SS",
            format = { seconds, nanoseconds -> "${StopWatch.formatNumber(seconds, 2, 2)}:${StopWatch.formatNumber(nanoseconds, 9, 2)}" },
            onTimerEnd = {
                eliminatePlayer(id, true)
            }
        )
    }

    override fun isEliminate(id: Int): Boolean = state.value.desksState[id] == DeskState.ELIMINATED
    override fun eliminatePlayer(id: Int, eliminate: Boolean) {
        if (eliminate) {
            minuteSkipToNextPlayer()

            _state.update { state -> state.copy(
                desksState = state.desksState.toMutableMap().also { it[id] = DeskState.ELIMINATED}
            ) }

            viewModelScope.launch {
                soundPlayer?.playSound(MinuteConst.Sound.TIMEOUT, stopAmbientSound = true) { start() }
            }
        }
    }

    fun minuteSkipToNextPlayer() {
        //timerStateM3 = TimerStateM3.PAUSE

        val playerNotEliminated = state.value.players.filterNot { state.value.desksState[it.first] == DeskState.ELIMINATED }.map { it.first }

        if (playerNotEliminated.size <= 1) return

        /*playerNotEliminated.filter { state.value.desksState[it.first] == DeskState.CORRECT_ANSWER }.forEach { (id, _) ->
            desksState[id] = DeskState.NOT_PLAYING
        }*/

        val currentPlayerIndex = playerNotEliminated.indexOfFirst { it == state.value.currentPlayer }
        val nextPlayerId = playerNotEliminated[(currentPlayerIndex + 1) % playerNotEliminated.size]
        //currentPlayerMinute.value = nextPlayerId
        //desksState[nextPlayerId] = DeskState.IDLE

        _state.update { state -> state.copy(
            timerState = TimerStateM3.PAUSE,
            currentPlayer = nextPlayerId,
            desksState = state.desksState.toMutableMap().also { desksState ->
                playerNotEliminated.forEach { id ->
                    if (id != state.currentPlayer && desksState[id] == DeskState.CORRECT_ANSWER) {
                        desksState[id] = DeskState.NOT_PLAYING
                    }
                }

                desksState[nextPlayerId] = DeskState.IDLE
            }
        ) }
    }

    fun onMinuteSelectPlayer(id: Int) {
        if (state.value.desksState[id] != DeskState.ELIMINATED) {
            _state.update { state -> state.copy(
                desksState = state.desksState.toMutableMap().also { desksState ->
                    desksState.forEach {
                        if(it.value != DeskState.ELIMINATED) {
                            desksState[it.key] = DeskState.NOT_PLAYING
                        }
                    }
                    desksState[id] = DeskState.IDLE
                },
                currentPlayer = id
            ) }
        }
    }

    override fun onTimerAdd(player: Int, seconds: Int) {
        stopWatches[player]?.addTime(seconds)

        if ((stopWatches[player]?.timeMillis ?: 0) > 0 && state.value.desksState[player] == DeskState.ELIMINATED) {
            _state.update { state -> state.copy(
                desksState = state.desksState.toMutableMap().also { it[player] = DeskState.NOT_PLAYING }
            ) }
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

    override suspend fun onCorrectAnswer(soundPlayer: SoundPlayer) {
        if (state.value.timerState == TimerStateM3.START) {
            _state.update { it.copy(
                desksState = it.desksState.toMutableMap().also { desksState ->
                    desksState[state.value.currentPlayer] = DeskState.CORRECT_ANSWER
                }
            ) }

            minuteSkipToNextPlayer()
            nextQuestion()

            saveData?.saveDataToServer()
        }
    }

    override suspend fun onRejectAnswer(soundPlayer: SoundPlayer) {
        nextQuestion()
    }
}
