package org.helios.quizlegrandconcours.model.round

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.helios.quizlegrandconcours.viewmodel.RoundViewModel

class RoundsUIState(
    val roundsVM: List<Pair<String, RoundViewModel<out Round, out RoundState>>>,
    private val _currentRoundIndex: MutableStateFlow<Int> = MutableStateFlow(0)
) {
    val currentRoundIndex: StateFlow<Int> = _currentRoundIndex.asStateFlow()
    private val currentRound: Pair<String, RoundViewModel<out Round, out RoundState>> get() = roundsVM[currentRoundIndex.value]//.second
    val isLastRound: Boolean get() = currentRoundIndex.value == roundsVM.lastIndex

    @Suppress("UNCHECKED_CAST")
    fun <VM: RoundViewModel<out Round, out RoundState>> getVMByTag(tag: String): VM? =
        roundsVM.firstOrNull { it.first == tag }?.second as VM?

    fun setRound(tag: String): RoundViewModel<out Round, out RoundState> {
        _currentRoundIndex.value = roundsVM.indexOfFirst { it.first == tag }
        return currentRound.second
    }
}
