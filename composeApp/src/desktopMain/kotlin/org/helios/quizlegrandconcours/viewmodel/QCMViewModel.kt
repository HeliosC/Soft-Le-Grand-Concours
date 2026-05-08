package org.helios.quizlegrandconcours.viewmodel

import io.ktor.client.HttpClient
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import org.helios.quizlegrandconcours.api.QuestionResponseAPI
import org.helios.quizlegrandconcours.api.ResultCall
import org.helios.quizlegrandconcours.api.toResource
import org.helios.quizlegrandconcours.component.DeskState
import org.helios.quizlegrandconcours.model.QuestionQCMData
import org.helios.quizlegrandconcours.model.QuestionQCMJsonData
import org.helios.quizlegrandconcours.rounds.qcm.QCMQuestionState
import org.helios.quizlegrandconcours.model.round.Round
import org.helios.quizlegrandconcours.model.round.RoundGameState
import org.helios.quizlegrandconcours.model.round.RoundState
import org.helios.quizlegrandconcours.model.RoundStateDataServerSaved
import org.helios.quizlegrandconcours.rounds.qcm.ConstQCM
import org.helios.quizlegrandconcours.rounds.qcm.QCMPlayerAnswer
import org.helios.quizlegrandconcours.util.ApiClient
import org.helios.quizlegrandconcours.util.DataFileManager
import org.helios.quizlegrandconcours.util.SoundPlayer
import org.helios.quizlegrandconcours.viewmodel.feature.IRoundSeeding
import org.helios.quizlegrandconcours.viewmodel.feature.IUpdatePlayerScore
import quizlegrandconcours.composeapp.generated.resources.Res

class QCMViewModel(
    override val roundData: Round.QCM,
    initialState: RoundState.QCM = RoundState.QCM(),
    override val initNextRound: (List<Pair<String, RoundViewModel<out Round, out RoundState>>>) -> Unit
): RoundViewModel<Round.QCM, RoundState.QCM>(),
    IUpdatePlayerScore,
    IRoundSeeding
{
    override suspend fun loadQuestions(questionFileSuffix: String) {
        val questions = DataFileManager.loadList<QuestionQCMJsonData>(Res.readBytes("files/questions/questions-${roundData.fileSuffix}$questionFileSuffix.json"))
            .mapIndexed { index, questionJsonData ->
                QuestionQCMData.from(questionJsonData, index + 1, roundData.imageFolder)
            }
        _state.update { it.copy(
            questions = questions,
            currentQuestionIndex = -1
        ) }
    }

    private val _state = MutableStateFlow(initialState)
    override val state: StateFlow<RoundState.QCM> = _state.asStateFlow()
    override fun toSavableState() = RoundStateDataServerSaved.QCM(state.value)

    override fun updateState(update: RoundState.QCM.() -> RoundState.QCM) {
        _state.value = update(state.value)
    }

    override fun updateDeskState(update: (Map<Int, DeskState>) -> Map<Int, DeskState>) {
        _state.update { it.copy(desksState = update(it.desksState)) }
    }

    override val seeding: Map<Int, Int>
        get() = state.value.seeding

    override fun setPlayerSeeding(id: Int, seed: Int) {
        _state.update { it.copy(
            seeding = it.seeding.toMutableMap().also { seeding ->
                seeding[id] = seed
            }
        )}
    }

    override fun increasePlayerScore(id: Int, points: Int) {
        if (state.value.questionState != QCMQuestionState.SCORES || state.value.isPreviousQuestionDisplayed) return

        if (roundData.legacyState == RoundGameState.QCM) {
            _state.update { it.copy(
                scores = it.scores.toMutableMap().also { scores ->
                    scores[id] = (scores[id] ?: 0) + points
                }
            )}
        }
    }

    override fun decreasePlayerScore(id: Int, points: Int) {
        if (roundData.legacyState == RoundGameState.QCM) {
            _state.update { it ->
                it.copy(
                    scores = it.scores.toMutableMap().also { scores ->
                        scores[id] = (scores[id] ?: 0) - points
                    }
                )
            }
        }
    }

    fun displayNextQuestion() {
        if ((state.value.currentQuestionIndex + 1) in state.value.questions.indices
            && state.value.questionState == QCMQuestionState.SCORES
            && state.value.currentQuestionIndex <= state.value.questions.lastIndex
            && !state.value.isPreviousQuestionDisplayed
        ) {
            _state.update { it.copy(
                currentQuestionIndex = it.currentQuestionIndex + 1,
                questionState = QCMQuestionState.QUESTION_DISPLAYED
            ) }
        }
    }

    fun displayQuestion() {
        if (state.value.currentQuestionIndex in state.value.questions.indices && state.value.questionState == QCMQuestionState.PLAYER_ANSWERS_DISPLAYED || state.value.questionState == QCMQuestionState.SCORES) {
            _state.update { it.copy(
                isPreviousQuestionDisplayed = !it.isPreviousQuestionDisplayed
            ) }
        }
    }

    suspend fun sendQuestionToDiscordAndStartCountdown(apiClient: HttpClient, soundPlayer: SoundPlayer, saveDataToServer: () -> Unit) {
        if (state.value.questionState == QCMQuestionState.QUESTION_DISPLAYED) {
            _state.update {
                it.copy(questionState = QCMQuestionState.QUESTION_CD)
            }

            soundPlayer.playAmbientSound(
                ConstQCM.Sound.COUNTDOWN
            ){ start() }

            val response: ResultCall<QuestionResponseAPI> = try {
                apiClient.post("http://localhost:3000/question") {
                    contentType(ContentType.Application.Json)
                    setBody(_state.value.currentQuestion)
                }.toResource()
            } catch (e: Exception) {
                ResultCall.Error(Exception("Failed to send question: $e"))
            }

            println("response: $response")

            when (response) {
                is ResultCall.Error -> {
                    println("GET ANSWERS FAILED: " + response.exception)
                    _state.update {
                        it.copy(questionState = QCMQuestionState.QUESTION_DISPLAYED)
                    }
                }
                is ResultCall.Success -> {
                    println("GET ANSWERS: " + response.data.answers)
                    _state.update {
                        it.copy(
                            answers = response.data.answers.associate { answer ->
                                ApiClient.clientIdToPlayerId(answer.playerId) to QCMPlayerAnswer(answer.answer, answer.time)
                            },
                            questionState = QCMQuestionState.ANSWER_CD_END
                        )
                    }
                    saveDataToServer()
                }
            }
        }
    }

    fun displayAnswers() {
        if (state.value.questionState == QCMQuestionState.CORRECT_ANSWER_DISPLAYED) {
            _state.update {
                it.copy(questionState = QCMQuestionState.PLAYER_ANSWERS_DISPLAYED)
            }
        }
    }

    fun onAnswerRevealed(answer: Char) {
        if (state.value.questionState == QCMQuestionState.ANSWER_CD_END || state.value.questionState == QCMQuestionState.CORRECT_ANSWER_DISPLAYED) {
            _state.update {
                it.copy(
                    questionState = QCMQuestionState.CORRECT_ANSWER_DISPLAYED,
                    correctAnswer = answer
                )
            }

            val desksState = state.value.desksState.toMutableMap()
            state.value.players.forEach { id ->
                val playerAnswer = state.value.answers[id]?.answer
                if (state.value.desksState[id] != DeskState.ELIMINATED) {
                    desksState[id] =
                        if (playerAnswer == state.value.correctAnswer) DeskState.CORRECT_ANSWER else DeskState.WRONG_ANSWER
                }
            }

            _state.update {
                it.copy(desksState = desksState)
            }
        }
    }

    fun closeQCMQuestion(saveDataToServer: () -> Unit) {
        if (state.value.questionState == QCMQuestionState.PLAYER_ANSWERS_DISPLAYED && !state.value.isPreviousQuestionDisplayed) {
            val scores = state.value.scores.toMutableMap()
            state.value.answers.forEach { (id, answer) ->
                if (answer.answer == state.value.correctAnswer) {
                    scores[id] = (scores[id] ?: 0) + 1
                }
            }

            val desksState = state.value.desksState.toMutableMap()
            desksState.forEach { (id, deskState) ->
                if (deskState != DeskState.ELIMINATED) desksState[id] = DeskState.IDLE
            }

            _state.update { it.copy(
                questionState = QCMQuestionState.SCORES,
                scores = scores,
                desksState = desksState,
                answers = mutableMapOf(),
                times = it.times.toMutableMap().also { times ->
                    it.answers.forEach { answer ->
                        times[answer.key] = (times[answer.key] ?: 0) + answer.value.time
                    }
                }
            )}

            saveDataToServer()
        }
    }
}
