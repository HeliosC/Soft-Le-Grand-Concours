package org.helios.quizlegrandconcours.viewmodel

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.helios.quizlegrandconcours.component.DeskState
import org.helios.quizlegrandconcours.model.QuestionClassicData
import org.helios.quizlegrandconcours.model.QuestionClassicJson
import org.helios.quizlegrandconcours.model.RoundStateDataServerSaved
import org.helios.quizlegrandconcours.model.round.Round
import org.helios.quizlegrandconcours.model.round.RoundState
import org.helios.quizlegrandconcours.util.DataFileManager
import quizlegrandconcours.composeapp.generated.resources.Res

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

    override suspend fun loadQuestions(questionFileSuffix: String) {}
}
