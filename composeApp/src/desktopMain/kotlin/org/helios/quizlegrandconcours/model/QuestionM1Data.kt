package org.helios.quizlegrandconcours.model

import kotlinx.serialization.Serializable
import org.helios.quizlegrandconcours.component.ThemeStatus

interface IQuestionData {
    val n: Int
    val question: String
    val info: String?
}

@Serializable
data class QuestionM1Data(
    override val n: Int,
    override val question: String,
    val a: String,
    val b: String,
    val c: String,
    val d: String,
    val url: String? = null,
    val imageType: QuestionImageType,
    override val info: String?
): IQuestionData {
    constructor(data: QuestionJsonData, nQuestion: Int): this(
        nQuestion,
        data.question,
        data.a,
        data.b,
        data.c,
        data.d,
        data.url,
        data.imageType ?: QuestionImageType.NONE,
        data.info
    )
}

@Serializable
data class QuestionClassicData(
    override val n: Int,
    override val question: String,
    override val info: String?
): IQuestionData

@Serializable
data class ThemeWithQuestionsJson(
    val theme: String,
    val questions: List<String>
)

@Serializable
data class ThemeWithQuestionsData(
    val theme: String,
    val status: ThemeStatus,
    var n: Int,
    val questions: List<QuestionClassicData>
) {
    val currentQuestion: QuestionClassicData?
        get() = questions.getOrNull(n)

    constructor(data: ThemeWithQuestionsJson): this(
        data.theme,
        ThemeStatus.IDLE,
        0,
        data.questions.mapIndexed { index, question ->
            QuestionClassicData(index, question, null)
        }
    )
}