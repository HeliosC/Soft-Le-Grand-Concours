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
import org.helios.quizlegrandconcours.model.QuizQuestionState
import org.helios.quizlegrandconcours.model.Round
import org.helios.quizlegrandconcours.model.RoundGameState
import org.helios.quizlegrandconcours.model.RoundState
import org.helios.quizlegrandconcours.rounds.qcm.ConstQCM
import org.helios.quizlegrandconcours.util.SoundPlayer
import org.helios.quizlegrandconcours.viewmodel.feature.IRoundSeeding
import org.helios.quizlegrandconcours.viewmodel.feature.IUpdatePlayerScore

class QCMViewModel(
    override val roundData: Round.QCM,
    initialState: RoundState.QCM = RoundState.QCM(),
    override val initNextRound: (List<Pair<String, RoundViewModel<out Round, out RoundState>>>) -> Unit
): RoundViewModel<Round.QCM, RoundState.QCM>(),
    IUpdatePlayerScore,
    IRoundSeeding
{
    private val _state = MutableStateFlow(initialState)
    override val state: StateFlow<RoundState.QCM> = _state.asStateFlow()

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
        if (state.value.questionState != QuizQuestionState.SCORES || state.value.isPreviousQuestionDisplayed) return

        if (roundData.legacyState == RoundGameState.M1) {
            _state.update { it.copy(
                scores = it.scores.toMutableMap().also { scores ->
                    scores[id] = (scores[id] ?: 0) + points
                }
            )}
        }
        /*if (roundData.legacyState == RoundGameState.M2) {
            scoresM2 = scoresM2.toMutableList().let {
                it[id] += (points ?: pointsToAdd)
                it
            }
        }*/
    }

    override fun decreasePlayerScore(id: Int, points: Int) {
        if (roundData.legacyState == RoundGameState.M1) {
            _state.update { it ->
                it.copy(
                    scores = it.scores.toMutableMap().also { scores ->
                        scores[id] = (scores[id] ?: 0) - points
                    }
                )
            }
        }
        /*if (roundData.legacyState == RoundGameState.M2) {
            scoresM2 = scoresM2.toMutableList().let {
                it[id] -= (points ?: pointsToAdd)
                it
            }
        }*/
    }

    fun displayNextM1Question() {
        if ((state.value.currentQuestionIndex + 1) in state.value.questions.indices
            && state.value.questionState == QuizQuestionState.SCORES
            && state.value.currentQuestionIndex <= state.value.questions.lastIndex
            && !state.value.isPreviousQuestionDisplayed
        ) {
            //currentQuestion = questionsQCM.next()
            //state.value = QuizQuestionState.QUESTION_DISPLAYED

            _state.update { it.copy(
                currentQuestionIndex = it.currentQuestionIndex + 1,
                questionState = QuizQuestionState.QUESTION_DISPLAYED
            ) }
        }
    }

    fun displayM1Question() {
        if (state.value.currentQuestionIndex in state.value.questions.indices && state.value.questionState == QuizQuestionState.PLAYER_ANSWERS_DISPLAYED || state.value.questionState == QuizQuestionState.SCORES) {
            _state.update { it.copy(
                isPreviousQuestionDisplayed = !it.isPreviousQuestionDisplayed
            ) }
        }
    }

    suspend fun sendM1QuestionToDiscordAndStartCountdown(apiClient: HttpClient, soundPlayer: SoundPlayer) {
        if (state.value.questionState == QuizQuestionState.QUESTION_DISPLAYED) {
            _state.update {
                it.copy(questionState = QuizQuestionState.QUESTION_CD)
            }

            //kotlinx.coroutines.coroutineScope.launch {
                soundPlayer.playAmbientSound(
                    ConstQCM.Sound.COUNTDOWN
                ){ start() }
            //}

            //kotlinx.coroutines.coroutineScope.launch {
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
                            it.copy(questionState = QuizQuestionState.QUESTION_DISPLAYED)
                        }
                    }
                    is ResultCall.Success -> {
                        println("GET ANSWERS: " + response.data.answers)
                        //answers = response.data.answers
                        _state.update {
                            it.copy(
                                answers = response.data.answers.mapIndexed { id, player -> id to player }.toMap(),
                                questionState = QuizQuestionState.ANSWER_CD_END
                            )
                        }
                    }
                }
            //}
        }
    }

    fun displayAnswers() {
        if (state.value.questionState == QuizQuestionState.CORRECT_ANSWER_DISPLAYED) {
            _state.update {
                it.copy(questionState = QuizQuestionState.PLAYER_ANSWERS_DISPLAYED)
            }
        }
    }

    fun onAnswerRevealed(answer: Char) {
        if (state.value.questionState == QuizQuestionState.ANSWER_CD_END || state.value.questionState == QuizQuestionState.CORRECT_ANSWER_DISPLAYED) {
            _state.update {
                it.copy(
                    questionState = QuizQuestionState.CORRECT_ANSWER_DISPLAYED,
                    correctAnswer = answer
                )
            }

            val desksState = state.value.desksState.toMutableMap()
            state.value.players.forEach { (id, _) ->
                val playerAnswer = state.value.answers[id] //?: ""
                //}
                //answers.forEachIndexed { id, playerAnswer ->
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

    fun closeM1Question(saveDataToServer: () -> Unit) {
        if (state.value.questionState == QuizQuestionState.PLAYER_ANSWERS_DISPLAYED && !state.value.isPreviousQuestionDisplayed) {
            val scores = state.value.scores.toMutableMap()
            state.value.answers.forEach { (id, answer) ->
                if (answer == state.value.correctAnswer) {
                    scores[id] = (scores[id] ?: 0) + 1
                }
            }

            val desksState = state.value.desksState.toMutableMap()
            desksState.forEach { (id, deskState) ->
                if (deskState != DeskState.ELIMINATED) desksState[id] = DeskState.IDLE
            }

            _state.update { it.copy(
                questionState = QuizQuestionState.SCORES,
                scores = scores,
                desksState = desksState,
                answers = mutableMapOf()
            )}

            //state.value = QuizQuestionState.SCORES
            //answers = mutableStateListOf()

            saveDataToServer()
        }
    }

    /*fun setPlayersAfterM1(players: List<Pair<Int, PlayerInfoAPI>>, seeding: Map<Int, Int>) {
        if (players.isEmpty()) return

        val sortedPlayers = players.compareWithSeeding(scoresM1.mapIndexed { index, score -> index to score }.toMap(), seeding)
        playersTheFloor = sortedPlayers.take(RoundGameState.M1.qualified)
        playersMinute = sortedPlayers.takeLast((sortedPlayers.size - RoundGameState.M1.qualified).coerceAtLeast(0)).reversed()
    }*/
}
