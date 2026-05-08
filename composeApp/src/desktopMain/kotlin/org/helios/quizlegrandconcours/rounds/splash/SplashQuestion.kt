package org.helios.quizlegrandconcours.rounds.splash

import kotlinx.serialization.Serializable
import org.helios.quizlegrandconcours.model.IQuestionData
import org.helios.quizlegrandconcours.model.QuestionClassicJson
import org.helios.quizlegrandconcours.model.QuestionResourceType

@Serializable
data class SplashQuestion(
    override val n: Int,
    val theme: String,
    override val question: String,
    override val info: String?,
    override val answer: String,
    override val questionRes: QuestionResourceType?,
    val state: State
): IQuestionData {
    constructor(n: Int, fromJSON: QuestionClassicJson, basePath: String): this(
        n = n,
        theme = fromJSON.theme!!,
        question = fromJSON.question,
        info = fromJSON.info,
        answer = fromJSON.answer,
        questionRes = fromJSON.getResource(basePath),
        state = State.Idle
    )

    @Serializable
    sealed interface State {
        @Serializable object Idle: State
        @Serializable data class Claimed(val team: SplashTeam.Type): State
        @Serializable data class Won(val team: SplashTeam.Type): State
        @Serializable object WrongAnswer: State
    }

    companion object {
        fun List<SplashQuestion>.getSelectedQuestionIndex() =
            this.indexOfFirst { it.state is State.Claimed }.takeIf { it != -1 }
    }
}
