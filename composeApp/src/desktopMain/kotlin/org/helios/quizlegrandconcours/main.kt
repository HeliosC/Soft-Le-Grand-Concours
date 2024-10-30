package org.helios.quizlegrandconcours

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Text
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPlacement
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.application
import androidx.compose.ui.window.rememberWindowState
import io.ktor.client.HttpClient
import io.ktor.client.engine.cio.CIO
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import korlibs.audio.sound.playAndWait
import korlibs.audio.sound.readAudioStream
import korlibs.io.file.std.toVfs
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import org.helios.quizlegrandconcours.api.PlayerInfoAPI
import org.helios.quizlegrandconcours.api.QuestionResponseAPI
import org.helios.quizlegrandconcours.api.ResultCall
import org.helios.quizlegrandconcours.api.toResource
import org.helios.quizlegrandconcours.component.AdminPanel
import org.helios.quizlegrandconcours.component.App
import org.helios.quizlegrandconcours.component.AppFINAL
import org.helios.quizlegrandconcours.component.AppM3
import org.helios.quizlegrandconcours.component.DeskState
import org.helios.quizlegrandconcours.model.DataServerSaved
import org.helios.quizlegrandconcours.model.PlayerDataServerSaved
import org.helios.quizlegrandconcours.model.PlayerRoundDataServerSaved
import org.helios.quizlegrandconcours.model.QuestionGameData
import org.helios.quizlegrandconcours.model.QuestionJsonData
import org.helios.quizlegrandconcours.model.QuizQuestionState
import org.helios.quizlegrandconcours.model.RoundGameState
import org.helios.quizlegrandconcours.model.TimerStateM3
import org.helios.quizlegrandconcours.util.DataFileManager
import java.io.File
import kotlin.collections.set

fun main() = application {
    val coroutineScope = rememberCoroutineScope()

    val client by remember {
        mutableStateOf(
            HttpClient(CIO) {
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
        )
    }

    //var players = remember { mutableStateListOf<PlayerInfoAPI>() }
    var players by remember { mutableStateOf(listOf<PlayerInfoAPI>()) }
    var playersM3 by remember { mutableStateOf(listOf<Pair<Int, PlayerInfoAPI>>()) }
    var playersFINAL by remember { mutableStateOf(listOf<Pair<Int, PlayerInfoAPI>>()) }

    if (players.isEmpty()) {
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
                    println("GET PLAYERS SUCCESS " + playersResponse.data)

                    val testData = mutableListOf<PlayerInfoAPI>()
                    for (i in 1..10)
                        testData.addAll(playersResponse.data.mapIndexed { index, playerInfoAPI ->
                            playerInfoAPI.copy(nickname = playerInfoAPI.nickname.split(" ")[0] + i)
                        })
                    players = testData//.toMutableStateList()

                    //players

                    //players = playersResponse.data
                }
            }
        }
    }

    var currentQuestion by remember { mutableStateOf<QuestionGameData?>(null) }
    var questions: Iterator<QuestionGameData> by remember { mutableStateOf(listOf<QuestionGameData>().iterator()) }
    if (currentQuestion == null && !questions.hasNext()) {
        coroutineScope.launch {
            println("GET QUESTIONS")
            questions =
                DataFileManager.loadList<QuestionJsonData>("files/questions.json")
                    .mapIndexed { index, questionJsonData ->
                        QuestionGameData(questionJsonData, index + 1)
                    }.iterator()
        }
    }

    var answers by remember { mutableStateOf<List<Char?>>(listOf()) }
    val state = remember { mutableStateOf(QuizQuestionState.SCORES) }
    val roundState = remember { mutableStateOf(RoundGameState.M1) }
    println("STATE ${state.value}")

    val nPlayers = 20
    var scores by remember { mutableStateOf(listOf<Int>()) }
    var scoresM2 by remember { mutableStateOf(listOf<Int>()) }
    if (scores.isEmpty()) {
        for (i in 0 until nPlayers) {
            scores += listOf(0)
            scoresM2 += listOf(0)
        }
    }

    var scoresM3 = remember { mutableStateMapOf<Int, Int>() }
    var scoresFINAL = remember { mutableStateMapOf<Int, Int>() }

    val correctAnswer = remember { mutableStateOf('X')} //nullable?

    var themes by remember { mutableStateOf<List<Pair<String, Boolean>>>(listOf()) }
    if (themes.isEmpty()) {
        coroutineScope.launch {
            themes = DataFileManager.loadList<String>("files/themes.json").map {
                Pair(it, false)
            }
        }
    }

    val sound by remember { mutableStateOf(File("src/commonMain/composeResources/files/questionCD.mp3").toVfs()) }

    val iChangeUsername = object: IChangeUserName {
        override fun newUsername(id: Int, username: String) {
            players = players.let {
                val newList = it.toMutableList()
                newList[id] = newList[id].copy(nickname = username)
                newList
            }
        }
    }

    var pointsToAdd by remember { mutableStateOf(1) }
    val desksState = remember { mutableStateListOf<DeskState>() }
    if (desksState.isEmpty()) {
        for (i in 0 until nPlayers) desksState.add(DeskState.IDLE)
    }

    var timerStateM3 by remember { mutableStateOf(TimerStateM3.IDLE) }

    val adminAction: IAdminAction = object: IAdminAction {
        override fun saveDataToServer() {
            val data = players.mapIndexed { id, player ->
                PlayerDataServerSaved(player.nickname, scores[id], desksState[id] == DeskState.ELIMINATED)
            }
            val dataM3 = playersM3.map { (id, _) ->
                PlayerRoundDataServerSaved(id, scoresM3[id] ?: 0)
            }
            val dataFINAL = playersFINAL.map { (id, _) ->
                PlayerRoundDataServerSaved(id, scoresFINAL[id] ?: 0)
            }

            coroutineScope.launch {
                val response: ResultCall<Unit> = try {
                    client.post("http://localhost:3000/save") {
                        contentType(ContentType.Application.Json)
                        setBody(
                            DataServerSaved(
                                nCurrentQuestion = currentQuestion?.n?.toInt(),
                                playersData = data,
                                playersM3Data = dataM3,
                                playersFINALData = dataFINAL,
                                themes
                            )
                        )
                    }.toResource()
                } catch (e: Exception) {
                    ResultCall.Error(Exception("Failed to save data: $e"))
                }

                println("response: $response")

                when (response) {
                    is ResultCall.Error -> {
                        println("SAVE DATA FAILED " + response.exception)
                    }
                    is ResultCall.Success -> {
                        println("DATA SAVED")
                    }
                }
            }
        }

        override fun retrieveDataFromServer() {
            coroutineScope.launch {
                val response: ResultCall<DataServerSaved> = try {
                    client.get("http://localhost:3000/retrieve") {
                        contentType(ContentType.Application.Json)
                    }.toResource()
                } catch (e: Exception) {
                    ResultCall.Error(Exception("Failed to retrieve data: $e"))
                }

                println("response: $response")

                when (response) {
                    is ResultCall.Error -> {
                        println("RETRIEVE DATA FAILED " + response.exception)
                    }
                    is ResultCall.Success -> {
                        println("RETRIEVE currentQuestion $currentQuestion --- response ${response.data.nCurrentQuestion}")
                        for (k in (currentQuestion?.n?.toInt() ?: 0) until (response.data.nCurrentQuestion ?: 0) - 1) {
                            questions.next()
                        }
                        currentQuestion = questions.next()

                        val data = response.data.playersData
                        println("DATA RETRIEVED")
                        players = players.mapIndexed { id, player ->
                            player.copy(nickname = data[id].customName)
                        }

                        scores = data.map {
                            it.score
                        }.toMutableStateList()

                        data.forEachIndexed { id, playerDataServerSaved ->
                            desksState[id] = if(playerDataServerSaved.isEliminated) DeskState.ELIMINATED else DeskState.IDLE
                        }

                        val dataM3 = response.data.playersM3Data
                        playersM3 = dataM3.map { (id, _) ->
                            id to players[id]
                        }
                        dataM3.forEach { (id, score) ->
                            scoresM3[id] = score
                        }

                        val dataFINAL = response.data.playersFINALData
                        playersFINAL = dataFINAL.map { (id, _) ->
                            id to players[id]
                        }
                        dataFINAL.forEach { (id, score) ->
                            scoresFINAL[id] = score
                        }

                        response.data.themes.forEachIndexed { id, (_, isSelected) ->
                            themes = themes.toMutableList().also {
                                it[id] = it[id].copy(second = isSelected)
                            }
                        }
                    }
                }
            }
        }

        override fun displayQuestion() {
            if (state.value == QuizQuestionState.SCORES && questions.hasNext()) {
                currentQuestion = questions.next()
                state.value = QuizQuestionState.QUESTION_DISPLAYED
            }
        }

        override fun sendQuestionToDiscordAndStartCountdown() {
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
                            state.value = QuizQuestionState.ANSWER_CD_END
                        }
                    }
                }
            }
        }

        override fun displayAnswers() {
            if (state.value == QuizQuestionState.ANSWER_CD_END) {
                state.value = QuizQuestionState.ANSWER_DISPLAYED
            }
        }

        override fun onAnswerRevealed(answer: Char) {
            if (state.value == QuizQuestionState.ANSWER_DISPLAYED || state.value == QuizQuestionState.CORRECT_ANSWERS_DISPLAYED) {
                state.value = QuizQuestionState.CORRECT_ANSWERS_DISPLAYED
                correctAnswer.value = answer

                answers.forEachIndexed { id, playerAnswer ->
                    if (desksState[id] != DeskState.ELIMINATED) {
                        desksState[id] =
                            if (playerAnswer == correctAnswer.value) DeskState.CORRECT_ANSWER else DeskState.WRONG_ANSWER
                    }
                }
            }
        }

        override fun closeQuestion() {
            if (state.value == QuizQuestionState.CORRECT_ANSWERS_DISPLAYED) {
                answers.forEachIndexed { id, answer ->
                    if (answer == correctAnswer.value) {
                        increasePlayerScore(id, 1)
                    }
                }

                state.value = QuizQuestionState.SCORES
                answers = mutableStateListOf()

                desksState.forEachIndexed { id, deskState ->
                    if (deskState != DeskState.ELIMINATED) desksState[id] = DeskState.IDLE
                }

                saveDataToServer()
            }
        }

        override fun getPointsToAdd(): Int {
            return pointsToAdd
        }

        override fun increasePointsToAdd() {
            pointsToAdd++
        }

        override fun decreasePointsToAdd() {
            pointsToAdd--
        }

        override fun increasePlayerScore(id: Int, points: Int?) {
            if (roundState.value == RoundGameState.M1) {
                scores = scores.toMutableList().let {
                    it[id] += (points ?: pointsToAdd)
                    it
                }
            }
            if (roundState.value == RoundGameState.M2) {
                scoresM2 = scoresM2.toMutableList().let {
                    it[id] += (points ?: pointsToAdd)
                    it
                }
            }
        }

        override fun decreasePlayerScore(id: Int, points: Int?) {
            if (roundState.value == RoundGameState.M1) {
                scores = scores.toMutableList().let {
                    it[id] -= (points ?: pointsToAdd)
                    it
                }
            }
            if (roundState.value == RoundGameState.M2) {
                scoresM2 = scoresM2.toMutableList().let {
                    it[id] -= (points ?: pointsToAdd)
                    it
                }
            }
        }

        override fun eliminatePlayer(id: Int, isEliminated: Boolean) {
            desksState[id] = if (isEliminated) DeskState.ELIMINATED else DeskState.IDLE
        }

        override fun setPlayersM3(players: List<Pair<Int, PlayerInfoAPI>>) {
            playersM3 = players
        }

        override fun setPlayersFINAL(players: List<Pair<Int, PlayerInfoAPI>>) {
            playersFINAL = players
        }

        override fun increasePlayerScoreM3(id: Int) {
            scoresM3[id] = (scoresM3[id] ?: 0) + 1
        }

        override fun decreasePlayerScoreM3(id: Int) {
            scoresM3[id] = (scoresM3[id] ?: 0) - 1
        }

        override fun increasePlayerScoreFINAL(id: Int, points: Int) {
            scoresFINAL[id] = (scoresFINAL[id] ?: 0) + points
        }

        override fun decreasePlayerScoreFINAL(id: Int, points: Int) {
            scoresFINAL[id] = (scoresFINAL[id] ?: 0) - points
        }

        override fun selectTheme(id: Int, isSelected: Boolean) {
            themes = themes.toMutableList().also {
                it[id] = it[id].copy(second = isSelected)
            }
        }

        override fun startTimer() {
            timerStateM3 = TimerStateM3.START
        }

        override fun pauseTimer() {
            if (timerStateM3 == TimerStateM3.PAUSE) {
                timerStateM3 = TimerStateM3.START
            } else if (timerStateM3 == TimerStateM3.START) {
                timerStateM3 = TimerStateM3.PAUSE
            }
        }

        override fun resetTimer() {
            timerStateM3 = TimerStateM3.IDLE
        }
    }

    val mainWindowState = rememberWindowState(
        placement = WindowPlacement.Maximized,
        size = DpSize(1920.dp, 1080.dp)
    )
    Window(
        onCloseRequest = ::exitApplication,
        title = "QuizLeGrandConcours",
        state = mainWindowState,
        //resizable = false,
    ) {
        Box {
            //ROUND TITLE TODO: Handle in components
            Text(
                modifier = Modifier.align(Alignment.BottomCenter).background(Color.LightGray).padding(5.dp),
                text = roundState.value.title,
                textAlign = TextAlign.Center,
                style = TextStyle(
                    fontSize = TextUnit(80f, TextUnitType.Sp)
                )
            )

            when(roundState.value) {
                RoundGameState.M1, RoundGameState.M2 ->
                    App(currentQuestion, state, answers, correctAnswer, scores, scoresM2, players, adminAction, desksState, roundState.value, iChangeUsername)
                RoundGameState.M3 ->
                    AppM3(scoresM3, playersM3, adminAction, desksState, iChangeUsername, themes, timerStateM3)
                RoundGameState.FINAL ->
                    AppFINAL(scoresFINAL, playersFINAL, adminAction, iChangeUsername)
            }
        }
    }

    val adminPanelsState = rememberWindowState(
        size = DpSize(500.dp, 1000.dp),
        position = WindowPosition(Alignment.CenterEnd)
    )
    Window(
        state = adminPanelsState,
        onCloseRequest = {},
        title = "Admin",
        alwaysOnTop = true
    ) {
        AdminPanel(adminAction, players, state.value, currentQuestion, roundState, desksState, themes, playersM3, playersFINAL)
    }
}




