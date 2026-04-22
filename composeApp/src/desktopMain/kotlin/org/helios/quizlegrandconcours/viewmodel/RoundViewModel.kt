package org.helios.quizlegrandconcours.viewmodel

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.helios.quizlegrandconcours.component.DeskState
import org.helios.quizlegrandconcours.model.Round
import org.helios.quizlegrandconcours.model.RoundState
import org.helios.quizlegrandconcours.model.RoundStateDataServerSaved

@Composable
fun <R : Round, RS : RoundState, VM : RoundViewModel<R, RS>> VM.withState(
    //vm: VM,
    content: @Composable (vm: VM, state: RS) -> Unit
) {
    val state by this.state.collectAsStateWithLifecycle()
    content(this, state)
}

interface IChangeQuestion {
    fun nextQuestion()
    fun previousQuestion()
}

sealed class RoundViewModel<R: Round, RS: RoundState>: ViewModel() {
    abstract val state: StateFlow<RS>
    abstract val roundData: R

    abstract val initNextRound: (List<Pair<String, RoundViewModel<*,* >>>) -> Unit

    abstract fun toSavableState(): RoundStateDataServerSaved<RS>

    //TODO: remove when clean?
    abstract fun updateState(update: RS.() -> RS)

    abstract fun updateDeskState(update: (Map<Int, DeskState>) -> Map<Int, DeskState>)
}

class HomeViewModel(
    override val roundData: Round.Home = Round.Home,
    initialState: RoundState.Home = RoundState.Home(),
    override val initNextRound: (List<Pair<String, RoundViewModel<*,* >>>) -> Unit
): RoundViewModel<Round.Home, RoundState.Home>() {
    private val _state = MutableStateFlow(initialState)
    override val state: StateFlow<RoundState.Home> = _state.asStateFlow()
    override fun toSavableState() = RoundStateDataServerSaved.Home(state.value)

    override fun updateState(update: RoundState.Home.() -> RoundState.Home) {
        _state.value = update(state.value)
    }

    override fun updateDeskState(update: (Map<Int, DeskState>) -> Map<Int, DeskState>) {
        _state.update { it.copy(desksState = update(it.desksState)) }
    }
}

class PodiumViewModel(
    override val roundData: Round.Podium,
    initialState: RoundState.Podium = RoundState.Podium(),
    override val initNextRound: (List<Pair<String, RoundViewModel<*,* >>>) -> Unit
): RoundViewModel<Round.Podium, RoundState.Podium>() {
    private val _state = MutableStateFlow(initialState)
    override val state: StateFlow<RoundState.Podium> = _state.asStateFlow()
    override fun toSavableState() = RoundStateDataServerSaved.Podium(state.value)

    override fun updateState(update: RoundState.Podium.() -> RoundState.Podium) {
        _state.value = update(state.value)
    }

    override fun updateDeskState(update: (Map<Int, DeskState>) -> Map<Int, DeskState>) {
        _state.update { it.copy(desksState = update(it.desksState)) }
    }
}
