package org.helios.quizlegrandconcours

import androidx.compose.runtime.*
import androidx.compose.ui.input.key.*
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.*
import io.ktor.client.*
import io.ktor.client.call.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.client.utils.EmptyContent.contentType
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import korlibs.audio.sound.playAndWait
import korlibs.audio.sound.readAudioStream
import korlibs.io.file.std.toVfs
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import org.helios.quizlegrandconcours.util.ResultCall
import org.helios.quizlegrandconcours.util.toResource
import org.jetbrains.compose.resources.ExperimentalResourceApi
import quizlegrandconcours.composeapp.generated.resources.Res
import java.io.File

@Serializable
data class QuestionJsonData(
    val question: String,
    val a: String,
    val b: String,
    val c: String,
    val d: String,
    val url: String? = null
)

@Serializable
data class QuestionGameData(
    val n: String,
    val question: String,
    val a: String,
    val b: String,
    val c: String,
    val d: String,
    val url: String? = null
) {
    constructor(data: QuestionJsonData, nQuestion: Int): this(
        nQuestion.toString(),
        data.question,
        data.a,
        data.b,
        data.c,
        data.d,
        data.url,
    )
}

@Serializable
data class QuestionResponseAPI(
    val answers: List<Char?>
)

@Serializable
data class PlayerInfoAPI(
    val nickname: String,
    val avatarURL: String?
)

@OptIn(ExperimentalResourceApi::class)
suspend fun loadData(path: String): List<QuestionJsonData> {
    val readBytes = Res.readBytes(path)
    val jsonString = String(readBytes)
    return Json.decodeFromString(jsonString)
}

fun main() = application {
    val coroutineScope = rememberCoroutineScope()

    val client = HttpClient(CIO) {
        install(ContentNegotiation) {
            json(Json {
                prettyPrint = true
                coerceInputValues = true
                ignoreUnknownKeys = true
            })
        }
        engine {
            endpoint.connectTimeout = 35_000
            endpoint.socketTimeout = 35_000
            endpoint.keepAliveTime = 30_000
        }
        //install(Logging)
    }

    var players by remember { mutableStateOf(listOf<PlayerInfoAPI>()) }

    coroutineScope.launch {
        val playersResponse: ResultCall<List<PlayerInfoAPI>> =
            try {
                client.get("http://localhost:3000/players") {
                    contentType(ContentType.Application.Json)
                }.toResource()
            } catch (e: Exception) {
                ResultCall.Error(Exception("CALL FAILED $e"))
            }

        when (playersResponse) {
            is ResultCall.Error -> {
                println("GET PLAYERS ERROR " + playersResponse.exception)
            }
            is ResultCall.Success -> {
                players = playersResponse.data
            }
        }
    }
    var questions: Iterator<QuestionGameData> = listOf<QuestionGameData>().iterator()
    val path = "files/questions.json"
    coroutineScope.launch {
        questions = loadData(path).mapIndexed { index, questionJsonData ->
            QuestionGameData(questionJsonData, index + 1)
        }.iterator()
    }

    //var nCurrentQuestion by remember { mutableStateOf(-1) }
    var currentQuestion by remember { mutableStateOf<QuestionGameData?>(null) }
    var answers by remember { mutableStateOf<List<Char?>>(listOf()) }
    val state = remember { mutableStateOf(QuizQuestionState.SCORES) }

    val nPlayers = 20
    val scores = remember { mutableStateListOf<Int>() }
    for (i in 0 until nPlayers) scores.add(0)

    var correctAnswer = remember { mutableStateOf('X')} //nullable?

    val sound = File("src/commonMain/composeResources/files/questionCD.mp3").toVfs()

    val displayQuestion: () -> Unit = {
        if (state.value == QuizQuestionState.SCORES && questions.hasNext()) {
            currentQuestion = questions.next()
            state.value = QuizQuestionState.QUESTION_DISPLAYED
        }
    }

    val sendQuestionToDiscordAndStartCountdown: () -> Unit = {
        if (state.value == QuizQuestionState.QUESTION_DISPLAYED) {
            state.value = QuizQuestionState.QUESTION_CD
            coroutineScope.launch {
                sound.readAudioStream().playAndWait()
            }

            coroutineScope.launch {
                val response: ResultCall<QuestionResponseAPI> = try {
                    client.post("http://localhost:3000/question") {
                        contentType(ContentType.Application.Json)
                        setBody(currentQuestion)
                    }.toResource()
                } catch (e: Exception) {
                    ResultCall.Error(Exception("Failed to send question: $e"))
                }

                println("response: $response")

                when (response) {
                    is ResultCall.Error -> {
                        println("GET ANSWERS FAILED " + response.exception)
                        state.value = QuizQuestionState.QUESTION_DISPLAYED
                    }
                    is ResultCall.Success -> {
                        answers = response.data.answers
                        state.value = QuizQuestionState.ANSWER_DISPLAYED
                    }
                }

            }
        }
    }

    val closeQuestion: () -> Unit = {
        if (state.value == QuizQuestionState.CORRECT_ANSWERS_DISPLAYED) {
            answers.forEachIndexed { index, answer ->
                if (answer == correctAnswer.value) {
                    scores[index]++
                }
            }

            state.value = QuizQuestionState.SCORES
            answers = mutableStateListOf()
        }
    }

    Window(
        onCloseRequest = ::exitApplication,
        title = "QuizLeGrandConcours",
        state = WindowState(
            //placement = WindowPlacement.Maximized,
            size = DpSize(1920.dp, 1080.dp)
        ),
        resizable = false,
        onKeyEvent = {
            if (it.type == KeyEventType.KeyDown) {
                when(it.key) {
                    Key.F1 -> {
                        displayQuestion.invoke()
                        true
                    }
                    Key.F2 -> {
                        sendQuestionToDiscordAndStartCountdown()
                        true
                    }
                    Key.F3 -> {
                        closeQuestion.invoke()
                        true
                    }
                    else -> false
                }
            } else {
                false
            }
        }
    ) {
        App(currentQuestion, state, answers, correctAnswer, scores, players)
    }
}

enum class QuizQuestionState {
    SCORES,
    QUESTION_DISPLAYED,
    QUESTION_CD,
    ANSWER_DISPLAYED,
    CORRECT_ANSWERS_DISPLAYED
}





