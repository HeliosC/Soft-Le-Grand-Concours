package org.helios.quizlegrandconcours

import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.runtime.toMutableStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.unit.DpSize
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
import org.helios.quizlegrandconcours.component.Home
import org.helios.quizlegrandconcours.model.DataServerSaved
import org.helios.quizlegrandconcours.model.PlayerDataServerSaved
import org.helios.quizlegrandconcours.model.PlayerRoundDataServerSaved
import org.helios.quizlegrandconcours.model.QuestionGameData
import org.helios.quizlegrandconcours.model.QuestionJsonData
import org.helios.quizlegrandconcours.model.QuizQuestionState
import org.helios.quizlegrandconcours.model.RoundGameState
import org.helios.quizlegrandconcours.model.TimerStateM3
import org.helios.quizlegrandconcours.util.Buzzer
import org.helios.quizlegrandconcours.util.DataFileManager
import org.helios.quizlegrandconcours.util.NewBuzzData
import org.helios.quizlegrandconcours.util.RemoveAllBuzzData
import org.helios.quizlegrandconcours.util.RemoveBuzzData
import quizlegrandconcours.composeapp.generated.resources.Res
import quizlegrandconcours.composeapp.generated.resources.fond
import quizlegrandconcours.composeapp.generated.resources.titre_manche_1
import quizlegrandconcours.composeapp.generated.resources.titre_manche_2
import quizlegrandconcours.composeapp.generated.resources.titre_manche_3
import quizlegrandconcours.composeapp.generated.resources.titre_manche_finale
import java.io.File
import kotlin.collections.set
import kotlin.math.min

@OptIn(ExperimentalAnimationApi::class)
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
                    for (i in 1..4)
                        testData.addAll(playersResponse.data.mapIndexed { index, playerInfoAPI ->
                            playerInfoAPI.copy(nickname = playerInfoAPI.nickname.split(" ")[0] + i)
                        })
                    players = testData//.toMutableStateList()

                    playersFINAL = testData.subList(0,3).mapIndexed { index, playerInfoAPI -> index to playerInfoAPI }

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
    val roundState = remember { mutableStateOf(RoundGameState.Home) }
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



    var playerBuzzerId = remember { mutableStateMapOf<String, String>() } //Playername in app, Id from buzzer site
    var playerBuzzerOrder = remember { mutableStateListOf<Int>() }
    var playerBuzzerCurrent by remember { mutableStateOf(0) }

    //Select current buzzed desk
    println("PLAYER BUZZ TURN $playerBuzzerCurrent")
    println(playerBuzzerOrder.toList())
    playerBuzzerOrder.getOrNull(playerBuzzerCurrent)?.let { id ->
        desksState[id] = DeskState.BUZZED
    }

    if (playerBuzzerCurrent >= 0) {
        playerBuzzerOrder.subList(0, min(playerBuzzerCurrent, playerBuzzerOrder.size)).let { subList ->
            subList.forEach { id ->
                println("BUZZ USED $id")
                if (roundState.value != RoundGameState.FINAL || subList.count { it == id } == 2 && id != playerBuzzerOrder.getOrNull(playerBuzzerCurrent))
                    desksState[id] = DeskState.BUZZ_USED
            }
        }
    }

    val clearBuzzStatesByAdmin: () -> Unit = {
        desksState.forEachIndexed { id, state ->
            if (state == DeskState.BUZZED || state == DeskState.BUZZ_USED) {
                desksState[id] = DeskState.IDLE
            }
        }
    }

    val clearBuzzersByAdmin: () -> Unit = {
        playerBuzzerOrder.removeAll(playerBuzzerOrder)
        playerBuzzerCurrent = 0
        clearBuzzStatesByAdmin()
    }

    /*val clearBuzzerByAdmin: (id: Int) -> Unit = {

    }*/

    val buzzerWS by remember { mutableStateOf(
        Buzzer.initWebSocket { buzzEvent ->
            println(buzzEvent)
            when (buzzEvent) {
                is NewBuzzData -> {
                    //playerBuzzerId[buzzEvent.user] = buzzEvent.name
                    playerBuzzerId[buzzEvent.name] = buzzEvent.user

                    val player = buzzEvent.name
                    val id = players.indexOfFirst { it.nickname.equals(player, ignoreCase = true) }
                    print("ID BUZZED $id")

                    if (desksState[id] != DeskState.ELIMINATED) {
                        playerBuzzerOrder.add(id)
                    }
                }

                RemoveAllBuzzData -> {
                    clearBuzzStatesByAdmin()
                }

                is RemoveBuzzData -> {
                    //val player = playerBuzzerId.getOrDefault(buzzEvent.user, "")
                    val player = playerBuzzerId.entries.find { it.value == buzzEvent.user }?.key
                    val id = players.indexOfFirst { it.nickname.equals(player, ignoreCase = true) }
                    if (id != -1) {
                        desksState[id] = DeskState.IDLE
                    }
                }
            }
        }
    ) }

    var transitioningOutRound by remember { mutableStateOf(RoundGameState.Home) }
    var isTransitioning by remember { mutableStateOf(false) }
    var isPreviousQuestionDisplayed by remember { mutableStateOf(false) }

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

        override fun nextBuzzer() {
            println("NEXT BUZZ")
            println("playerBuzzerId ${playerBuzzerId.toList()}")
            if (playerBuzzerOrder.count { it == playerBuzzerCurrent } < 2) {
                println("CLEAR BUZZ $playerBuzzerCurrent")

                //val playerBuzzId = playerBuzzerId.entries.find { it.value == players[playerBuzzerCurrent].nickname }?.key
                val playerBuzzId = playerBuzzerId.getOrDefault(players.getOrNull(playerBuzzerCurrent)?.nickname, "")
                //buzzerWS.send("42[\"remove_buzz\",{\"user\":\"$playerBuzzId\"}]")
                buzzerWS.send("42[\"deletebuzz\",{\"id\":\"$playerBuzzId\",\"room\":\"helios\"}]")
                //clearBuzzerByAdmin(playerBuzzerCurrent)
            }



            clearBuzzStatesByAdmin()
            playerBuzzerCurrent++
        }

        override fun previousBuzzer() {
            clearBuzzStatesByAdmin()
            if (playerBuzzerCurrent > 0)
                playerBuzzerCurrent--
        }

        override fun clearBuzzers() {
            buzzerWS.send("42[\"allcleared\",{\"room\":\"helios\"}]")
            clearBuzzersByAdmin()
        }

        override fun displayNextQuestion() {
            if (state.value == QuizQuestionState.SCORES && questions.hasNext() && !isPreviousQuestionDisplayed) {
                currentQuestion = questions.next()
                state.value = QuizQuestionState.QUESTION_DISPLAYED
            }
        }

        override fun displayQuestion() {
            if (state.value == QuizQuestionState.PLAYER_ANSWERS_DISPLAYED || state.value == QuizQuestionState.SCORES) {
                isPreviousQuestionDisplayed = !isPreviousQuestionDisplayed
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
            if (state.value == QuizQuestionState.CORRECT_ANSWER_DISPLAYED) {
                state.value = QuizQuestionState.PLAYER_ANSWERS_DISPLAYED
            }
        }

        override fun onAnswerRevealed(answer: Char) {
            if (state.value == QuizQuestionState.ANSWER_CD_END || state.value == QuizQuestionState.CORRECT_ANSWER_DISPLAYED) {
                state.value = QuizQuestionState.CORRECT_ANSWER_DISPLAYED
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
            if (state.value == QuizQuestionState.PLAYER_ANSWERS_DISPLAYED && !isPreviousQuestionDisplayed) {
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

        override fun changeRound(round: RoundGameState) {
            println("CHANGE ROUND")
            transitioningOutRound = roundState.value
            roundState.value = round

            isTransitioning = true


            /*coroutineScope.launch {
                delay(3000)
                isTransitioning = false
                transitioningOutRound = round
            }*/
        }
    }



    val transitionProgress by animateFloatAsState(
        targetValue = if (isTransitioning) 1f else 0f,
        animationSpec = tween(durationMillis = if (isTransitioning) 1000 else 0, easing = LinearEasing)
    )

    if (transitionProgress == 1f) {
        isTransitioning = false
        transitioningOutRound = roundState.value

    }

    //println("transitioningOutRound $transitioningOutRound - roundState ${roundState.value} - transitionProgress $transitionProgress")

    val mainWindowState = rememberWindowState(
        placement = WindowPlacement.Floating,
        size = DpSize(1920.dp, (1080 * 250 / (250 - 7.3)).dp)
    )
    Window(
        onCloseRequest = ::exitApplication,
        title = "QuizLeGrandConcours",
        state = mainWindowState,
        //resizable = false,
    ) {
        Image(
            modifier = Modifier.fillMaxSize(),
            painter = org.jetbrains.compose.resources.painterResource(Res.drawable.fond),
            contentDescription = ""
        )

        Box {
            displayManche(
                transitioningOutRound,

                currentQuestion, state, answers, correctAnswer, scores, scoresM2, players, adminAction, desksState, iChangeUsername, isPreviousQuestionDisplayed,
                scoresM3, playersM3, themes, timerStateM3,
                scoresFINAL, playersFINAL, playerBuzzerOrder.subList(0, min(playerBuzzerCurrent + 1, playerBuzzerOrder.size)),

                Modifier.drawWithCache {
                    val path = Path().apply {
                        val radius = transitionProgress * size.maxDimension
                        addOval(
                            androidx.compose.ui.geometry.Rect(
                                center = Offset(size.width / 2, size.height / 2),
                                radius = radius
                            )
                        )
                    }
                    onDrawWithContent {
                        clipPath(path, clipOp = ClipOp.Difference) {
                            this@onDrawWithContent.drawContent()
                        }
                    }
                }
            )

            if (transitionProgress > 0.01f)
            displayManche(
                roundState.value,

                currentQuestion, state, answers, correctAnswer, scores, scoresM2, players, adminAction, desksState, iChangeUsername, isPreviousQuestionDisplayed,
                scoresM3, playersM3, themes, timerStateM3,
                scoresFINAL, playersFINAL, playerBuzzerOrder.subList(0, min(playerBuzzerCurrent + 1, playerBuzzerOrder.size)),

                Modifier.drawWithCache {
                    val path = Path().apply {
                        val radius = transitionProgress * size.maxDimension
                        addOval(
                            androidx.compose.ui.geometry.Rect(
                                center = Offset(size.width / 2, size.height / 2),
                                radius = radius
                            )
                        )
                    }
                    onDrawWithContent {
                        clipPath(path) {
                            this@onDrawWithContent.drawContent()
                        }
                    }
                })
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
        AdminPanel(adminAction, players, state.value, currentQuestion, roundState, desksState, themes, playersM3, playersFINAL, playerBuzzerCurrent, playerBuzzerOrder, timerStateM3, isPreviousQuestionDisplayed)
    }
}

@Composable
fun BoxScope.displayManche(
    roundState: RoundGameState,
    currentQuestion: QuestionGameData?,
    state: MutableState<QuizQuestionState>,
    answers: List<Char?>,
    correctAnswer: MutableState<Char>,
    scores: List<Int>, //Inter only getScore
    scoresM2: List<Int>,
    players: List<PlayerInfoAPI>,
    adminAction: IAdminAction,
    desksState: SnapshotStateList<DeskState>,
    iChangeUsername: IChangeUserName,
    isPreviousQuestionDisplayed: Boolean,

    scoresM3: SnapshotStateMap<Int, Int>, //Inter only getScore
    playersM3: List<Pair<Int, PlayerInfoAPI>>,
    themes: List<Pair<String, Boolean>>,
    timerStateM3: TimerStateM3,

    scoresFINAL: SnapshotStateMap<Int, Int>, //Inter only getScore
    playersFINAL: List<Pair<Int, PlayerInfoAPI>>,
    playerBuzzerOrder: List<Int>,

    modifier: Modifier
) {
    Box(modifier.fillMaxSize()) {
        //if (roundState == RoundGameState.M2)
        /*Image(
            modifier = Modifier.fillMaxSize(),
            painter = org.jetbrains.compose.resources.painterResource(Res.drawable.fond),
            contentDescription = ""
        )*/

        when (roundState) {
            RoundGameState.Home -> null
            RoundGameState.M1 -> Res.drawable.titre_manche_1
            RoundGameState.M2 -> Res.drawable.titre_manche_2
            RoundGameState.M3 -> Res.drawable.titre_manche_3
            RoundGameState.FINAL -> Res.drawable.titre_manche_finale
        }?.let {
            Image(
                modifier = Modifier.fillMaxSize(),
                painter = org.jetbrains.compose.resources.painterResource(it),
                contentDescription = ""
            )
        }


        when(roundState) {
            RoundGameState.Home -> Home()
            RoundGameState.M1, RoundGameState.M2 ->
                App(currentQuestion, state, answers, correctAnswer, scores, scoresM2, players, adminAction, desksState, roundState, iChangeUsername, isPreviousQuestionDisplayed)
            RoundGameState.M3 ->
                AppM3(scoresM3, playersM3, adminAction, desksState, iChangeUsername, themes, timerStateM3)
            RoundGameState.FINAL ->
                AppFINAL(scoresFINAL, playersFINAL, adminAction, desksState, iChangeUsername, playerBuzzerOrder)
        }
    }

}