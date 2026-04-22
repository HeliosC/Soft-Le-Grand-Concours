package org.helios.quizlegrandconcours.viewmodel

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.helios.quizlegrandconcours.adminactions.ISaveDataToServer
import org.helios.quizlegrandconcours.TEST_DATA
import org.helios.quizlegrandconcours.component.DeskState
import org.helios.quizlegrandconcours.component.stopwatch.StopWatch
import org.helios.quizlegrandconcours.model.QuestionClassicData
import org.helios.quizlegrandconcours.model.QuestionClassicJson
import org.helios.quizlegrandconcours.model.QuestionQCMData
import org.helios.quizlegrandconcours.model.QuestionQCMJsonData
import org.helios.quizlegrandconcours.model.round.Round
import org.helios.quizlegrandconcours.model.round.RoundState
import org.helios.quizlegrandconcours.model.RoundStateDataServerSaved
import org.helios.quizlegrandconcours.model.TimerState
import org.helios.quizlegrandconcours.rounds.minute.MinuteConst
import org.helios.quizlegrandconcours.util.DataFileManager
import org.helios.quizlegrandconcours.util.ISoundPlayer
import org.helios.quizlegrandconcours.util.SoundPlayer
import org.helios.quizlegrandconcours.viewmodel.feature.ICanEliminate
import org.helios.quizlegrandconcours.viewmodel.feature.IChangeQuestion
import org.helios.quizlegrandconcours.viewmodel.feature.IValidatePlayerAnswer
import org.helios.quizlegrandconcours.viewmodel.feature.TimerManager
import quizlegrandconcours.composeapp.generated.resources.Res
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
    override suspend fun loadQuestions(questionFileSuffix: String) {
        val questions = DataFileManager.loadList<QuestionClassicJson>(Res.readBytes("files/questions/questions-${roundData.fileSuffix}$questionFileSuffix.json")).mapIndexed { index, question ->
            QuestionClassicData(index + 1, question)
        }
        _state.update { it.copy(questions = questions) }
    }

    private val _state = MutableStateFlow(initialState)
    override val state: StateFlow<RoundState.Minute> = _state.asStateFlow()
    override fun toSavableState() = RoundStateDataServerSaved.Minute(state.value, stopWatches)

    override fun updateState(update: RoundState.Minute.() -> RoundState.Minute) {
        _state.value = update(state.value)
    }

    override fun updateDeskState(update: (Map<Int, DeskState>) -> Map<Int, DeskState>) {
        _state.update { it.copy(desksState = update(it.desksState)) }
    }

    override var timerState: TimerState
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

    fun initMinutePlayersAndRound(stopWatchTimes: Map<Int, Long> = mapOf()) {
        if (stopWatches.isNotEmpty()) {
          stopWatches.forEach { (id, stopWatch) ->
              val time = stopWatchTimes[id] ?: return@forEach
              stopWatch.setTime(time)
          }
            return
        }

        state.value.players.forEach { (id, _) ->
            _stopWatches[id] = getMinutePlayerStopwatch(id, stopWatchTimes[id])
        }

        _state.update { it.copy(
            currentPlayer = it.players.firstOrNull()?.first ?: 0,
            timerState = TimerState.IDLE
        ) }
    }

    fun getMinutePlayerStopwatch(id: Int, defaultTime: Long?): StopWatch {
        return StopWatch(
            maxTime = defaultTime ?: if (TEST_DATA) 5_000 else MinuteConst.MAX_TIME,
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
        val playerNotEliminated = state.value.players.filterNot { state.value.desksState[it.first] == DeskState.ELIMINATED }.map { it.first }
        if (playerNotEliminated.size <= 1) return

        val currentPlayerIndex = playerNotEliminated.indexOfFirst { it == state.value.currentPlayer }
        val nextPlayerId = playerNotEliminated[(currentPlayerIndex + 1) % playerNotEliminated.size]

        _state.update { state -> state.copy(
            timerState = TimerState.PAUSE,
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
        if (state.value.timerState == TimerState.START) {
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
