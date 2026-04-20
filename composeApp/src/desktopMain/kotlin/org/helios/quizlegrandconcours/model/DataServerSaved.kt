package org.helios.quizlegrandconcours.model

import kotlinx.serialization.Serializable
import org.helios.quizlegrandconcours.component.DeskState
import org.helios.quizlegrandconcours.component.ThemeStatus
import org.helios.quizlegrandconcours.rounds.theFloor.StateTheFloor
import org.helios.quizlegrandconcours.rounds.theFloor.TheFloorPlayerStates
import org.helios.quizlegrandconcours.rounds.theFloor.TheFloorScore

@Serializable
data class DataServerSaved(
    val nCurrentQuestion: Int?,
    val playersData: List<PlayerDataServerSaved>,
    val theFloor: TheFloorDataServerSaved,
    val minute: MinuteDataServerSaved,
    val playersM3Data: List<PlayerRoundDataServerSaved>,
    val playersFINALData: List<PlayerRoundDataServerSaved>,
    val desksState: List<DeskState>,
    val themes: List<ThemeDataServerSaved>
)

@Serializable
data class PlayerDataServerSaved(
    val customName: String,
    val score: Int,
    val state: DeskState
)

@Serializable
data class PlayerRoundDataServerSaved(
    val id: Int,
    val score: Int
)

@Serializable
data class TheFloorDataServerSaved(
    val players: List<Int>,
    val scores: List<TheFloorScore.Duel>,
    val themes: List<ThemeDataServerSaved>,
    val playerStates: TheFloorPlayerStates,
    val playerStopWatches: Pair<Long, Long>,
    val state: StateTheFloor = StateTheFloor.DUEL
)

@Serializable
data class ThemeDataServerSaved(
    val status: ThemeStatus,
    val n: Int
)

@Serializable
data class MinuteDataServerSaved(
    val players: List<MinutePlayerDataServerSaved>,
    val currentPlayer: Int
)

@Serializable
data class MinutePlayerDataServerSaved(
    val player: Int,
    val stopWatch: Long
)
