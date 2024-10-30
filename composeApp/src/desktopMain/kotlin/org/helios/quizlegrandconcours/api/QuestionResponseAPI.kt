package org.helios.quizlegrandconcours.api

import kotlinx.serialization.Serializable

@Serializable
data class QuestionResponseAPI(
    val answers: List<Char?>
)