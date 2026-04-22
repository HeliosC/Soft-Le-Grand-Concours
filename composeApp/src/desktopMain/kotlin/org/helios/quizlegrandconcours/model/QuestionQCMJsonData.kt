package org.helios.quizlegrandconcours.model

import kotlinx.serialization.Serializable

@Serializable
data class QuestionQCMJsonData(
    val question: String,
    val answers: List<String>,
    val answer: String,
    val url: String? = null,
    val imageType: QuestionImageType? = null,
    val info: String? = null
)

enum class QuestionImageType {
    NONE,
    VERTICAL,
    HORIZONTAL
}
