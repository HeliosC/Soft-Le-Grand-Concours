package org.helios.quizlegrandconcours.viewmodel

import androidx.lifecycle.viewModelScope
import korlibs.io.async.launch
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.helios.quizlegrandconcours.TEST_DATA
import org.helios.quizlegrandconcours.component.DeskState
import org.helios.quizlegrandconcours.component.ThemeStatus
import org.helios.quizlegrandconcours.component.stopwatch.StopWatch
import org.helios.quizlegrandconcours.model.ITheme
import org.helios.quizlegrandconcours.model.ITheme.Companion.changeSelectedTheme
import org.helios.quizlegrandconcours.model.round.Round
import org.helios.quizlegrandconcours.model.round.RoundState
import org.helios.quizlegrandconcours.model.RoundStateDataServerSaved
import org.helios.quizlegrandconcours.model.ThemeTheFloor
import org.helios.quizlegrandconcours.model.ThemeTheFloorJson
import org.helios.quizlegrandconcours.model.TimerState
import org.helios.quizlegrandconcours.rounds.theFloor.StateTheFloor
import org.helios.quizlegrandconcours.rounds.theFloor.TheFloorConst
import org.helios.quizlegrandconcours.rounds.theFloor.TheFloorPlayerState
import org.helios.quizlegrandconcours.rounds.theFloor.TheFloorScore
import org.helios.quizlegrandconcours.rounds.theFloor.TheFloorScore.isLocked
import org.helios.quizlegrandconcours.util.DataFileManager
import org.helios.quizlegrandconcours.util.SoundPlayer
import org.helios.quizlegrandconcours.viewmodel.feature.ICanEliminate
import org.helios.quizlegrandconcours.viewmodel.feature.IChangeQuestion
import org.helios.quizlegrandconcours.viewmodel.feature.IThemeRound
import org.helios.quizlegrandconcours.viewmodel.feature.IValidatePlayerAnswer
import org.helios.quizlegrandconcours.viewmodel.feature.TimerManager
import quizlegrandconcours.composeapp.generated.resources.Res
import java.util.Timer
import kotlin.concurrent.timerTask

class TheFloorViewModel(
    override val roundData: Round.TheFloor,
    initialState: RoundState.TheFloor = RoundState.TheFloor(),
    override val initNextRound: (List<Pair<String, RoundViewModel<out Round, out RoundState>>>) -> Unit
): RoundViewModel<Round.TheFloor, RoundState.TheFloor>(),
    IChangeQuestion,
    TimerManager,
    IThemeRound,
    IValidatePlayerAnswer,
    ICanEliminate
{
    override suspend fun loadQuestions(questionFileSuffix: String) {
        val themes = DataFileManager.loadList<ThemeTheFloorJson>(Res.readBytes("files/TheFloor/${roundData.fileSuffix}$questionFileSuffix.json")).mapIndexed { index, theme ->
            ThemeTheFloor.fromJson(theme, roundData.imageFolder)
        }
        _state.update { it.copy(themes = themes) }
    }

    private val _state = MutableStateFlow(initialState)
    override val state: StateFlow<RoundState.TheFloor> = _state.asStateFlow()
    override fun toSavableState() = RoundStateDataServerSaved.TheFloor(state.value)

    override fun updateState(update: RoundState.TheFloor.() -> RoundState.TheFloor) {
        _state.value = update(state.value)
    }

    override fun updateDeskState(update: (Map<Int, DeskState>) -> Map<Int, DeskState>) {
        _state.update { it.copy(desksState = update(it.desksState)) }
    }

    override var timerState: TimerState
        get() = state.value.timerState
        set(value) { _state.update { it.copy(timerState = value) }}

    override fun startTimer(soundPlayer: SoundPlayer) {
        super.startTimer(soundPlayer)

        viewModelScope.launch {
            soundPlayer.playAmbientSound(TheFloorConst.Sound.COUNTDOWN) { loop(2) }
        }

        //Player 2 begins
        _state.update { it.copy(
            playerStates = it.playerStates.copy(
                states = listOf(TheFloorPlayerState.WAITING, TheFloorPlayerState.ANSWERING)
            )
        )}
    }

    override fun resetTimer(soundPlayer: SoundPlayer) {
        super.resetTimer(soundPlayer)

        stopWatches.first.reset()
        stopWatches.second.reset()

        _state.update { it.copy(
            playerStates = it.playerStates.copy(
                states = listOf(TheFloorPlayerState.IDLE, TheFloorPlayerState.IDLE),
                scores = listOf(0, 0)
            )
        )}
    }

    override fun onTimerAdd(player: Int, seconds: Int) {
        when (player) {
            0 -> { stopWatches.first.addTime(seconds) }
            1 -> { stopWatches.second.addTime(seconds) }
        }
    }

    private var _stopWatches: Pair<StopWatch, StopWatch>? = null // StopWatch {} to StopWatch {}
    val stopWatches : Pair<StopWatch, StopWatch>
        get() = _stopWatches ?: (StopWatch {} to StopWatch {})

    fun initStopWatches(soundPlayer: SoundPlayer) {
        if (_stopWatches != null) return

        _stopWatches = StopWatch(
            maxTime = if (TEST_DATA) 5_000 else 45_000,
            format = { seconds, ns -> StopWatch.formatNumber(seconds + if (ns > 0) 1 else 0, 2, 2) },
            onTimerEnd = {
                onStopWatchTimerEnd(stopWatchOutOfTime = 0, soundPlayer)
            }
        ) to StopWatch(
            maxTime = if (TEST_DATA) 5_000 else 45_000,
            format = { seconds, ns -> StopWatch.formatNumber(seconds + if (ns > 0) 1 else 0, 2, 2) },
            onTimerEnd = {
                onStopWatchTimerEnd(stopWatchOutOfTime = 1, soundPlayer)
            }
        )
    }

    private fun onStopWatchTimerEnd(stopWatchOutOfTime: Int, soundPlayer: SoundPlayer) {
        _state.update { it.copy(
            playerStates = it.playerStates.copy(
                states = if (stopWatchOutOfTime == 0) {
                    listOf(TheFloorPlayerState.BLOCKED, TheFloorPlayerState.ANSWERED)
                } else {
                    listOf(TheFloorPlayerState.ANSWERED, TheFloorPlayerState.BLOCKED)
                }
            )
        )}

        timerState = TimerState.END

        viewModelScope.launch {
            soundPlayer.playSound(
                TheFloorConst.Sound.TIMEOUT,
                stopAmbientSound = true
            ) { start() }
        }
    }

    override fun nextQuestion() {
        setTheFloorNextQuestion {}
    }

    override fun previousQuestion() {
        state.value.themes.indexOfFirst { it.status == ThemeStatus.SELECTED }.takeIf { it != -1 }?.let { index ->
            _state.update { it.copy(
                themes = it.themes.toMutableList().also { themes ->
                    themes[index] = themes[index].copy(n = themes[index].n - 1)
                }
            )}
        }
    }

    override fun getThemes(): List<ITheme> = state.value.themes

    override fun selectTheme(id: Int) {
        if (state.value.isPreselectingThemes) {
            state.value.playerStates.player1?.let { player1 ->
                val themePlayers = state.value.themes[id].players.toMutableList()

                val indexOfPlayer = themePlayers.indexOf(player1)
                if (indexOfPlayer == -1) {
                    themePlayers.indexOf(null).takeIf { it != -1 }?.let { indexOfNull ->
                        themePlayers[indexOfNull] = player1
                    }
                } else {
                    themePlayers[indexOfPlayer] = null
                }

                _state.update { state -> state.copy(
                    themes = state.themes.toMutableList().also { it[id] = it[id].copy(players = themePlayers) }
                ) }
            }
        } else {
            val themes = state.value.themes.changeSelectedTheme(id)

            val themePlayers = themes[id].players
            when (themes[id].status) {
                ThemeStatus.IDLE -> {}
                ThemeStatus.SELECTED -> {
                    themePlayers.getOrNull(0)?.let { onTheFloorSelectPlayer(0, it, true) }
                    themePlayers.getOrNull(1)?.let { onTheFloorSelectPlayer(1, it, true) }
                }

                ThemeStatus.DISABLED -> {}
            }


            _state.update { state -> state.copy(
                themes = themes,
                playerStates = state.playerStates.copy(players = state.themes[id].players)
            ) }
        }
    }

    fun setPreselectingMode(isPreselecting: Boolean) {
        _state.update { it.copy(
            isPreselectingThemes = isPreselecting
        )}
    }

    override fun canEliminate(): Boolean = TheFloorConst.CAN_ELIMINATE_IN_ROUND
    override fun isEliminate(id: Int): Boolean = state.value.desksState[id] == DeskState.ELIMINATED

    override fun eliminatePlayer(id: Int, eliminate: Boolean) {
        _state.update { state -> state.copy(
            desksState = state.desksState.toMutableMap().also {
                it[id] = if (eliminate) DeskState.ELIMINATED else DeskState.IDLE
            }
        )}
    }

    fun onTheFloorSelectPlayer(theFloorPlayer: Int, id: Int, isChecked: Boolean) {
        val playersDuel = state.value.playerStates.players.toMutableList().also {
            it[theFloorPlayer] = if (isChecked) id else null
        }

        val deskStates = state.value.desksState.toMutableMap().also { deskStates ->
            when(theFloorPlayer) {
                0 -> {
                    if (isChecked) {
                        state.value.players.filter {
                            deskStates[it] != DeskState.ELIMINATED && deskStates[it] != DeskState.LOCKED
                        }.forEach { id ->
                            deskStates[id] = DeskState.NOT_PLAYING
                        }
                        deskStates[id] = DeskState.IDLE
                    } else {
                        state.value.players.filter {
                            deskStates[it] != DeskState.ELIMINATED && deskStates[it] != DeskState.LOCKED
                        }.forEach { id ->
                            deskStates[id] = DeskState.IDLE
                        }
                    }
                }
                1 -> {
                    deskStates[id] = if (isChecked) DeskState.IDLE else DeskState.NOT_PLAYING
                }
            }
        }

        _state.update { it.copy(
            desksState = deskStates,
            playerStates = it.playerStates.copy(players = playersDuel)
        ) }
    }

    override suspend fun onCorrectAnswer(soundPlayer: SoundPlayer, saveDataToServer: () -> Unit) {
        soundPlayer.playSound(TheFloorConst.Sound.CORRECT) { start() }

        val currentPlayer = state.value.playerStates.currentAnsweringPlayer ?: return

        _state.update { state -> state.copy(
            playerStates = state.playerStates.copy(
                states = state.playerStates.states.toMutableList().also {
                    it[currentPlayer] = TheFloorPlayerState.ANSWERED
                },
                scores = state.playerStates.scores.toMutableList().also {
                    it[currentPlayer] += 1
                }
            )
        )}

        Timer().schedule(timerTask {
            if (timerState == TimerState.END) return@timerTask

            setTheFloorNextQuestion {
                _state.update { state -> state.copy(
                    playerStates = state.playerStates.copy(
                        states = state.playerStates.states.toMutableList().also {
                            it[currentPlayer] = TheFloorPlayerState.WAITING
                            it[1-currentPlayer] = TheFloorPlayerState.ANSWERING
                        }
                    )
                ) }
            }
        }, 2000)
    }

    override suspend fun onRejectAnswer(soundPlayer: SoundPlayer, saveDataToServer: () -> Unit) {
        soundPlayer.playSound(TheFloorConst.Sound.INCORRECT) { start() }

        val currentPlayer = state.value.playerStates.currentAnsweringPlayer ?: return

        _state.update { state -> state.copy(
            playerStates = state.playerStates.copy(
                states = state.playerStates.states.toMutableList().also {
                    it[currentPlayer] = TheFloorPlayerState.BLOCKED
                }
            )
        )}

        Timer().schedule(timerTask {
            if (timerState == TimerState.END) return@timerTask

            setTheFloorNextQuestion {
                _state.update { state -> state.copy(
                    playerStates = state.playerStates.copy(
                        states = state.playerStates.states.toMutableList().also {
                            it[currentPlayer] = TheFloorPlayerState.ANSWERING
                        }
                    )
                )}
            }
        }, 3000)
}

    fun setTheFloorNextQuestion(onHasNextQuestion: () -> Unit) {
        state.value.themes.indexOfFirst { it.status == ThemeStatus.SELECTED }.takeIf { it != -1 }?.let { index ->
            val themes = state.value.themes.toMutableList().also { themes ->
                themes[index] = themes[index].copy(n = themes[index].n + 1)
            }

            //Si plus d'images dispo
            if (themes[index].n >= themes[index].questions.size) {
                timerState = TimerState.END

                _state.update { it.copy(
                    themes = themes,
                    playerStates = it.playerStates.copy(
                        states = if (stopWatches.first.timeMillis > stopWatches.second.timeMillis) {
                            listOf(TheFloorPlayerState.ANSWERED, TheFloorPlayerState.BLOCKED)
                        } else {
                            listOf(TheFloorPlayerState.BLOCKED, TheFloorPlayerState.ANSWERED)
                        }
                    )
                ) }
            } else {
                _state.update { it.copy(
                    themes = themes
                )}
                onHasNextQuestion.invoke()
            }
        }
    }

    fun theFloorSwitchToDuel() {
        _state.update { it.copy(
            state = StateTheFloor.DUEL
        )}
    }

    fun theFloorSwitchState() {
        _state.update { it.copy(
            state = when (it.state) {
                StateTheFloor.OVERVIEW -> StateTheFloor.DUEL
                StateTheFloor.DUEL -> StateTheFloor.OVERVIEW
            }
        )}
    }

    fun onTheFloorAddScore(player1: Int, player2: Int, soundPlayer: SoundPlayer, saveDataToServer: () -> Unit) {
        soundPlayer.stopAmbientSound()

        state.value.themes.indexOfFirst { it.status == ThemeStatus.SELECTED }.takeIf { it != -1 }?.let { theme ->
            //to override a score
            val currentDuelIndexIfExist = state.value.scores.indexOfFirst { it.player1 == player1 && it.player2 == player2 && it.theme == theme }.takeIf { it != -1 }

            val score = TheFloorScore.Duel(
                player1,
                player2,
                (stopWatches.first.timeMillis - stopWatches.second.timeMillis) / 1000f,
                theme,
                state.value.playerStates.scores[0],
                state.value.playerStates.scores[1]
            )

            val themes = state.value.themes.toMutableList()
            val scores = state.value.scores.toMutableList()
            val desksState = state.value.desksState.toMutableMap()

            if (currentDuelIndexIfExist != null) { //state
                themes[scores[currentDuelIndexIfExist].theme] = themes[scores[currentDuelIndexIfExist].theme].copy(status = ThemeStatus.IDLE)
                scores[currentDuelIndexIfExist] = score
            } else {
                scores.add(score)
            }

            themes[theme] = themes[theme].copy(status = ThemeStatus.DISABLED)

            if (scores.isLocked(player1)) {
                desksState[player1] = DeskState.LOCKED
            }
            if (scores.isLocked(player2)) {
                desksState[player2] = DeskState.LOCKED
            }

            state.value.players.filter {
                desksState[it] != DeskState.ELIMINATED && desksState[it] != DeskState.LOCKED
            }.forEach { id ->
                desksState[id] = DeskState.IDLE
            }

            _state.update { it.copy(
                state = StateTheFloor.OVERVIEW,
                themes = themes,
                scores = scores,
                desksState = desksState
            )}
        }

        saveDataToServer()

        Timer().schedule(timerTask {
            _state.update { it.copy(
                playerStates = it.playerStates.copy(
                    players = listOf(null, null),
                    states = listOf(TheFloorPlayerState.IDLE, TheFloorPlayerState.IDLE),
                    scores = listOf(0, 0)
                )
            )}

            resetTimer(soundPlayer)
        }, TheFloorConst.ANIM_DURATION.toLong())
    }

    fun onTheFloorEditPlayerScoreInDuel(theFloorPlayer: Int, scoreDiff: Int) {
        _state.update { state -> state.copy(
            playerStates = state.playerStates.copy(
                scores = state.playerStates.scores.toMutableList().also {
                    it[theFloorPlayer] += scoreDiff
                }
            )
        )}
    }

    fun onTheFloorDeleteDuel(player1: Int, player2: Int) {
        state.value.themes.indexOfFirst { it.status == ThemeStatus.SELECTED }.takeIf { it != -1 }?.let { theme ->
            state.value.scores.indexOfFirst { it.player1 == player1 && it.player2 == player2 && it.theme == theme }.takeIf { it != -1 }?.let { scoreIndex ->

                _state.update { state -> state.copy(
                    themes = state.themes.toMutableList().also { themes ->
                        themes[state.scores[scoreIndex].theme] = themes[state.scores[scoreIndex].theme].copy(status = ThemeStatus.IDLE)
                    },
                    scores = state.scores.toMutableList().also { it.removeAt(scoreIndex) }
                )}
            }
        }
    }

    override val areThemesRevealed: Boolean
        get() = _state.value.areThemesRevealed

    override fun revealThemes() {
        _state.update { it.copy(
            areThemesRevealed = !it.areThemesRevealed
        ) }
    }
}
