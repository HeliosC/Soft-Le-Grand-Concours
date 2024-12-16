package org.helios.quizlegrandconcours.model

import kotlinx.serialization.Serializable

@Serializable
data class QuestionJsonData(
    val question: String,
    val a: String,
    val b: String,
    val c: String,
    val d: String,
    val url: String? = null,
    val imageType: QuestionImageType? = null,
    val info: String? = null
)