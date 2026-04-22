package org.helios.quizlegrandconcours.viewmodel

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.helios.quizlegrandconcours.component.DeskState
import org.helios.quizlegrandconcours.model.RoundStateDataServerSaved
import org.helios.quizlegrandconcours.model.round.Round
import org.helios.quizlegrandconcours.model.round.RoundState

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

    override suspend fun loadQuestions(questionFileSuffix: String) {}
}
