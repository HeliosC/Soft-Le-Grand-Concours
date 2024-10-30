package org.helios.quizlegrandconcours.model

@kotlinx.serialization.Serializable
data class DataServerSaved(
    val nCurrentQuestion: Int?,
    val playersData: List<PlayerDataServerSaved>,
    val playersM3Data: List<PlayerRoundDataServerSaved>,
    val playersFINALData: List<PlayerRoundDataServerSaved>,
    val themes: List<Pair<String, Boolean>>
)

@kotlinx.serialization.Serializable
data class PlayerDataServerSaved(
    val customName: String,
    val score: Int,
    val isEliminated: Boolean
)

@kotlinx.serialization.Serializable
data class PlayerRoundDataServerSaved(
    val id: Int,
    val score: Int
)
