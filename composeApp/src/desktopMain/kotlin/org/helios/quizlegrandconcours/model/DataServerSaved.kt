package org.helios.quizlegrandconcours.model

import androidx.compose.runtime.snapshots.SnapshotStateList
import org.helios.quizlegrandconcours.component.DeskState
import org.helios.quizlegrandconcours.component.ThemeStatus

@kotlinx.serialization.Serializable
data class DataServerSaved(
    val nCurrentQuestion: Int?,
    val playersData: List<PlayerDataServerSaved>,
    val playersM3Data: List<PlayerRoundDataServerSaved>,
    val playersFINALData: List<PlayerRoundDataServerSaved>,
    val desksState: List<DeskState>,
    val themes: List<Pair<String, ThemeStatus>>
)

@kotlinx.serialization.Serializable
data class PlayerDataServerSaved(
    val customName: String,
    val score: Int,
    val state: DeskState
)

@kotlinx.serialization.Serializable
data class PlayerRoundDataServerSaved(
    val id: Int,
    val score: Int
)
