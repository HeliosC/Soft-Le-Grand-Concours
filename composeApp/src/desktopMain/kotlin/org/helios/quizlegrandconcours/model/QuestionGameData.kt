package org.helios.quizlegrandconcours.model

import kotlinx.serialization.Serializable

@Serializable
data class QuestionGameData(
    val n: String,
    val question: String,
    val a: String,
    val b: String,
    val c: String,
    val d: String,
    val url: String? = null,
    val imageType: QuestionImageType
) {
    constructor(data: QuestionJsonData, nQuestion: Int): this(
        nQuestion.toString(),
        data.question,
        data.a,
        data.b,
        data.c,
        data.d,
        data.url,
        data.imageType ?: QuestionImageType.NONE
    )
}