package org.helios.quizlegrandconcours.viewmodel

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.helios.quizlegrandconcours.api.PlayerInfoAPI
import org.helios.quizlegrandconcours.model.QuestionClassicData
import org.helios.quizlegrandconcours.model.TieBreakData
import kotlin.collections.set

class GameViewModel: ViewModel() {
    private val _uiState = MutableStateFlow(
        GameUIState()
    )
    val uiState: StateFlow<GameUIState> = _uiState.asStateFlow()

    fun setPlayers(playersData: Map<Int, PlayerInfoAPI>) {
        _uiState.update { it.copy(
            playersData = playersData
        )}
    }

    fun renamePlayer(id: Int, newUsername: String) {
        _uiState.update { it.copy(
            playersData = it.playersData.toMutableMap().also { playersData ->
                playersData[id] = playersData[id]?.copy(nickname = newUsername) ?: return
            }
        )}
    }

    fun onPlayerSpeakUpdate(id: Int, isSpeaking: Boolean) {
        _uiState.update { it.copy(
            playerVoiceState = it.playerVoiceState.toMutableMap().also { playerVoiceState ->
                playerVoiceState[id] = isSpeaking
            }
        )}
    }

    fun setBonusQuestions(questions: List<QuestionClassicData>) {
        _uiState.update { it.copy(
            questionsBonus = questions
        )}
    }

    fun setDisplayImage(url: String) {
        _uiState.update { it.copy(
            displayedInfoImage = if (url == uiState.value.displayedInfoImage) {
                null
            } else {
                url
            }
        )}
    }

    fun changeBonusQuestion(diff: Int) {
        _uiState.update { it.copy(
            tieBreakData = it.tieBreakData.copy(currentQuestion = it.tieBreakData.currentQuestion + diff)
        ) }
    }

    fun setTieBreak(isTieBreakOn: Boolean) {
        _uiState.update { it.copy(
            tieBreakData = it.tieBreakData.copy(isTieBreakOn = isTieBreakOn)
        ) }
    }

    fun addTieBreakPlayer(id: Int) {
        _uiState.update { it.copy(
            tieBreakData = it.tieBreakData.copy(
                players = it.tieBreakData.players.toMutableSet().also { players -> players.add(id) }
            )
        ) }
    }

    fun removeTieBreakPlayer(id: Int) {
        _uiState.update { it.copy(
            tieBreakData = it.tieBreakData.copy(
                players = it.tieBreakData.players.toMutableSet().also { players -> players.remove(id) }
            )
        ) }
    }

    data class GameUIState(
        val playersData: Map<Int, PlayerInfoAPI> = emptyMap(),
        val playerVoiceState: Map<Int, Boolean> = emptyMap(),
        val questionsBonus: List<QuestionClassicData> = listOf(),
        val tieBreakData: TieBreakData = TieBreakData(),
        var displayedInfoImage: String? = null
    )
}
