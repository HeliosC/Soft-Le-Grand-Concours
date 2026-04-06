package org.helios.quizlegrandconcours.model

import kotlinx.serialization.Serializable

@Serializable
data class QuestionJsonDataWrapper(
    val questions: List<QuestionQCMJsonData>
)
