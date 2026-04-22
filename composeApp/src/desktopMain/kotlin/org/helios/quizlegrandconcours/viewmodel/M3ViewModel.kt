package org.helios.quizlegrandconcours.viewmodel

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.helios.quizlegrandconcours.component.DeskState
import org.helios.quizlegrandconcours.component.ThemeStatus
import org.helios.quizlegrandconcours.model.ITheme
import org.helios.quizlegrandconcours.model.ITheme.Companion.changeSelectedTheme
import org.helios.quizlegrandconcours.model.round.Round
import org.helios.quizlegrandconcours.model.round.RoundState
import org.helios.quizlegrandconcours.model.RoundStateDataServerSaved
import org.helios.quizlegrandconcours.model.TimerStateM3
import org.helios.quizlegrandconcours.rounds.m3.StateM3
import org.helios.quizlegrandconcours.util.SoundPlayer
import org.helios.quizlegrandconcours.viewmodel.feature.IChangeQuestion
import org.helios.quizlegrandconcours.viewmodel.feature.IRoundSeeding
import org.helios.quizlegrandconcours.viewmodel.feature.IThemeRound
import org.helios.quizlegrandconcours.viewmodel.feature.IUpdatePlayerScore
import org.helios.quizlegrandconcours.viewmodel.feature.IValidatePlayerAnswer
import org.helios.quizlegrandconcours.viewmodel.feature.TimerManager

class M3ViewModel(
    override val roundData: Round.M3,
    initialState: RoundState.M3 = RoundState.M3(),
    override val initNextRound: (List<Pair<String, RoundViewModel<out Round, out RoundState>>>) -> Unit
): RoundViewModel<Round.M3, RoundState.M3>(),
    IChangeQuestion,
    TimerManager,
    IThemeRound,
    IValidatePlayerAnswer,
    IRoundSeeding,
    IUpdatePlayerScore
{
    private val _state = MutableStateFlow(initialState)
    override val state: StateFlow<RoundState.M3> = _state.asStateFlow()
    override fun toSavableState() = RoundStateDataServerSaved.M3(state.value)

    override fun updateState(update: RoundState.M3.() -> RoundState.M3) {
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

    override var timerState: TimerStateM3
        get() = state.value.timerState
        set(value) { _state.update { it.copy(timerState = value) }}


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

    override fun decreasePlayerScore(points: Int) {
        decreasePlayerScore(state.value.currentPlayer, points)
    }

    override suspend fun onCorrectAnswer(soundPlayer: SoundPlayer) {
        increasePlayerScore(state.value.currentPlayer, 1)
        nextQuestion()
    }

    override suspend fun onRejectAnswer(soundPlayer: SoundPlayer) {
        nextQuestion()
    }

    override fun nextQuestion() {
        state.value.themes.indexOfFirst { it.status == ThemeStatus.SELECTED }.takeIf { it != -1 }?.let { index ->
            _state.update { it.copy(
                themes = it.themes.toMutableList().also { themes ->
                    themes[index] = themes[index].copy(n = themes[index].n + 1)
                }
            )}
        }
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

    override fun onTimerAdd(player: Int, seconds: Int) {
        //TODO("NOT IMPLEMENTED FOR THIS ROUND")
    }

    override fun getThemes(): List<ITheme> = state.value.themes

    override fun selectTheme(id: Int) {
        _state.update { it.copy(
            themes = it.themes.changeSelectedTheme(id)
        ) }
    }

    fun playerPlayed(id: Int) {
        _state.update { it.copy(
            desksState = it.desksState.toMutableMap().also { desksState ->
                desksState[id] = if(desksState[id] == DeskState.ALL_BUZZ_USED) {
                    DeskState.IDLE
                } else {
                    DeskState.ALL_BUZZ_USED
                }
            }
        )}
    }

    fun switchState(player: Int, saveDataToServer: () -> Unit) {
        when (state.value.state) {
            StateM3.OVERVIEW -> {
                _state.update { it.copy(
                    currentPlayer = player,
                    timerState = TimerStateM3.IDLE,
                    state = StateM3.QUESTIONS
                )}
            }
            StateM3.QUESTIONS -> {
                _state.update { state -> state.copy(
                    themes = state.themes.toMutableList().also {
                        for ((i, theme) in it.withIndex()) {
                            if (theme.status == ThemeStatus.SELECTED) {
                                it[i] = it[i].copy(status = ThemeStatus.DISABLED)
                            }
                        }
                    },
                    desksState = state.desksState.toMutableMap().also {
                        it[state.currentPlayer] = DeskState.ALL_BUZZ_USED
                    },
                    state = StateM3.OVERVIEW
                )}

                saveDataToServer()
            }
        }
    }
}
