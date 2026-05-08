package org.helios.quizlegrandconcours.model

import kotlinx.serialization.Serializable

@Serializable
data class QuestionQCMJsonData(
    val question: String,
    val answers: List<String>,
    val answer: String,
    override val url: String? = null,
    override val file: String? = null,
    val imageType: QuestionQCMImageType? = null,
    val info: String? = null
): IQuestionResourceJson

enum class QuestionQCMImageType {
    NONE,
    VERTICAL,
    HORIZONTAL
}
