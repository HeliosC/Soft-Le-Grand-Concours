package org.helios.quizlegrandconcours.viewmodel

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.ImageBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.flow.StateFlow
import org.helios.quizlegrandconcours.component.DeskState
import org.helios.quizlegrandconcours.model.round.Round
import org.helios.quizlegrandconcours.model.round.RoundState
import org.helios.quizlegrandconcours.model.RoundStateDataServerSaved

sealed class RoundViewModel<R: Round, RS: RoundState>: ViewModel() {
    abstract val state: StateFlow<RS>
    abstract val roundData: R
    abstract val initNextRound: (List<Pair<String, RoundViewModel<*,* >>>) -> Unit

    abstract suspend fun loadQuestions(questionFileSuffix: String)
    abstract fun toSavableState(): RoundStateDataServerSaved<RS>

    //TODO: remove when clean?
    abstract fun updateState(update: RS.() -> RS)

    abstract fun updateDeskState(update: (Map<Int, DeskState>) -> Map<Int, DeskState>)

    val images: MutableMap<String, ImageBitmap> = mutableMapOf()
}

@Composable
fun <R : Round, RS : RoundState, VM : RoundViewModel<R, RS>> VM.withState(
    //vm: VM,
    content: @Composable (vm: VM, state: RS) -> Unit
) {
    val state by this.state.collectAsStateWithLifecycle()
    content(this, state)
}
