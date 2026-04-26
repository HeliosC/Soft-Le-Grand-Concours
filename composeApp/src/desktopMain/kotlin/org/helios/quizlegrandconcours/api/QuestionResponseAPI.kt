package org.helios.quizlegrandconcours.api

import kotlinx.serialization.Serializable

@Serializable
data class QuestionResponseAPI(
    val answers: List<PlayerAnswer>
) {
    @Serializable
    data class PlayerAnswer(
        val playerId: String,
        val answer: Char?,
        val time: Int
    )
}
