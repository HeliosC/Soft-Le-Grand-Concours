package org.helios.quizlegrandconcours.model

import androidx.compose.ui.graphics.ImageBitmap
import kotlinx.serialization.Serializable
import org.helios.quizlegrandconcours.component.ThemeStatus
import org.helios.quizlegrandconcours.util.ImageUtil.findImagePathWithoutExtension
import org.helios.quizlegrandconcours.util.ImageUtil.findImageResourceWithoutExtension

@Serializable
sealed interface QuestionResourceType {
    @Serializable data class Url(val url: String): QuestionResourceType
    @Serializable data class File(val file: String): QuestionResourceType
}

interface IQuestionData {
    val n: Int
    val question: String
    val questionRes: QuestionResourceType?
    val info: String?
    val answer: String

    fun toAdminPanelDisplay(): String =
        "$n - $question" +
                answer.let { "\n\n-> $it" } +
                (info?.let { "\n\n-> $it" } ?: "")
}

@Serializable
data class QuestionQCMData(
    override val n: Int,
    override val question: String,
    val a: String,
    val b: String,
    val c: String,
    val d: String,
    override val questionRes: QuestionResourceType?,
    val imageType: QuestionQCMImageType,
    override val info: String?,
    override val answer: String
): IQuestionData {
    companion object {
        fun from(data: QuestionQCMJsonData, nQuestion: Int, basePath: String): QuestionQCMData {
            val shuffledAnswers = data.answers.shuffled()

            return QuestionQCMData(
                nQuestion,
                data.question,
                shuffledAnswers[0],
                shuffledAnswers[1],
                shuffledAnswers[2],
                shuffledAnswers[3],
                data.getResource(basePath),
                data.imageType ?: QuestionQCMImageType.NONE,
                data.info,
                data.answer
            )
        }
    }
}

@Serializable
data class QuestionClassicData(
    override val n: Int,
    override val question: String,
    override val info: String?,
    override val answer: String,
    override val questionRes: QuestionResourceType?
): IQuestionData {
    constructor(n: Int, data: QuestionClassicJson, basePath: String): this(
        n = n,
        question = data.question,
        info = data.info,
        answer = data.answer,
        data.getResource(basePath)
    )
}




@Serializable
data class ThemeWithQuestionsJson(
    val theme: String,
    val questions: List<QuestionClassicJson>
)

@Serializable
data class QuestionClassicJson(
    val question: String,
    val answer: String,
    val info: String? = null,
    val theme: String? = null,
    override val url: String? = null,
    override val file: String? = null,
): IQuestionResourceJson

interface IQuestionResourceJson {
    val url: String?
    val file: String?

    fun getResource(basePath: String): QuestionResourceType? {
        val (url, file) = url to file
        return when {
            url != null -> QuestionResourceType.Url(url)
            file != null -> QuestionResourceType.File(
                findImagePathWithoutExtension("files/$basePath/$file") ?: throw Exception("Cannot find resource for path: files/$basePath/$file")
            )
            else -> null
        }
    }
}

interface ITheme {
    val theme: String
    val status: ThemeStatus
    val n: Int

    fun copyTheme(status: ThemeStatus = this.status): ITheme

    companion object {
        fun <T: ITheme> List<T>.changeSelectedTheme(id: Int): MutableList<T> {
            return this.toMutableList().also { themes ->
                for ((i, theme) in themes.withIndex()) {
                    if (theme.status == ThemeStatus.SELECTED) {
                        themes[i] = themes[i].copyTheme(status = ThemeStatus.DISABLED) as T
                    }
                }

                themes[id] = themes[id].copyTheme(status = when (this[id].status) {
                    ThemeStatus.IDLE -> ThemeStatus.SELECTED
                    ThemeStatus.SELECTED -> ThemeStatus.DISABLED
                    ThemeStatus.DISABLED -> ThemeStatus.IDLE
                }) as T
            }
        }
    }

}

@Serializable
data class ThemeWithQuestionsData(
    override val theme: String,
    override val status: ThemeStatus,
    override val n: Int,
    val questions: List<QuestionClassicData>
): ITheme {
    val currentQuestion: QuestionClassicData?
        get() = questions.getOrNull(n)

    override fun copyTheme(status: ThemeStatus): ITheme {
        return this.copy(status = status)
    }

    constructor(data: ThemeWithQuestionsJson, basePath: String): this(
        data.theme,
        ThemeStatus.IDLE,
        0,
        data.questions.mapIndexed { index, question ->
            QuestionClassicData(index + 1, question.question, null, question.answer, question.getResource(basePath))
        }
    )
}

//***** THE FLOOR ******
typealias TheFloorImageBitmaps = Map<String, Map<String, ImageBitmap>>

enum class ThemeTheFloorType {
    Photos, Texte
}

@Serializable
data class ThemeTheFloor(
    override val theme: String,
    override val status: ThemeStatus,
    val type: ThemeTheFloorType,
    val info: String?,
    override val n: Int,
    val questions: List<QuestionTheFloorData>,
    val players: List<Int?> = listOf(null, null)
): ITheme {
    companion object {
        private const val IMAGE_ANSWER_SUFFIX = "_rp"

        suspend fun fromJson(data: ThemeTheFloorJson, basePath: String) =
            ThemeTheFloor(
                data.theme,
                ThemeStatus.IDLE,
                data.type,
                data.info,
                0,
                data.images.sortedBy { it.difficulty }.mapIndexed { index, image ->
                    QuestionTheFloorData(
                        n = index + 1,
                        imageQuestion = when (data.type) {
                            ThemeTheFloorType.Photos -> TheFloorQuestionType.Image(
                                findImagePathWithoutExtension("files/${basePath}/${data.folder}/${image.name}")
                                    ?: throw Exception("Cannot find resource for path: files/${basePath}/${data.folder}/${image.name}")
                            )
                            ThemeTheFloorType.Texte -> TheFloorQuestionType.Text(image.name)
                        },
                        imageAnswer = when (data.type) {
                            ThemeTheFloorType.Photos -> findImagePathWithoutExtension("files/${basePath}/${data.folder}/${image.name + IMAGE_ANSWER_SUFFIX}")?.let { path ->
                                TheFloorQuestionType.Image(path)
                            }

                            ThemeTheFloorType.Texte -> null
                        },
                        difficulty = image.difficulty,
                        clue = image.clue,
                        answer = image.answer ?: image.name
                    )
                }
            )

    }

    override fun copyTheme(status: ThemeStatus): ITheme {
        return this.copy(status = status)
    }

    val currentQuestion: QuestionTheFloorData?
        get() = questions.getOrNull(n)
}

@Serializable
data class QuestionTheFloorData (
    override val n: Int,
    val imageQuestion: TheFloorQuestionType,
    val imageAnswer: TheFloorQuestionType.Image?,
    val difficulty: Int?,
    val clue: String?,
    override val answer: String
): IQuestionData {
    override val questionRes: QuestionResourceType? = null

    override val question: String
        get() = answer

    override val info: String?
        get() = null

    override fun toAdminPanelDisplay(): String =
        "$n - ${difficulty?.let { "($it) " } ?: ""}$answer" +
                (clue?.let { "\n\n$it" } ?: "")
}

@Serializable
sealed interface TheFloorQuestionType {

    @Serializable
    data class Image(val file: String): TheFloorQuestionType
    data class Text(val question: String): TheFloorQuestionType
}

@Serializable
data class ThemeTheFloorJson(
    val theme: String,
    val type: ThemeTheFloorType,
    val folder: String,
    val info: String?,
    val images: List<QuestionTheFloorJson>
)

@Serializable
data class QuestionTheFloorJson(
    val name: String,
    val difficulty: Int? = null,
    val clue: String? = null,
    val answer: String? = null
)
