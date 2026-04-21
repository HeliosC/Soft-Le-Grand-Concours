package org.helios.quizlegrandconcours

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.input.key.*
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.*
import androidx.compose.ui.zIndex
import coil3.compose.AsyncImage
import io.ktor.client.*
import io.ktor.client.engine.cio.*
import io.ktor.client.plugins.contentnegotiation.*
import io.ktor.client.request.*
import io.ktor.http.*
import io.ktor.serialization.kotlinx.json.*
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import org.helios.quizlegrandconcours.api.PlayerInfoAPI
import org.helios.quizlegrandconcours.api.ResultCall
import org.helios.quizlegrandconcours.api.server.*
import org.helios.quizlegrandconcours.api.toResource
import org.helios.quizlegrandconcours.component.DeskState
import org.helios.quizlegrandconcours.component.admin.AdminPanel
import org.helios.quizlegrandconcours.component.stopwatch.StopWatch
import org.helios.quizlegrandconcours.model.*
import org.helios.quizlegrandconcours.rounds.*
import org.helios.quizlegrandconcours.rounds.M3.AppM3
import org.helios.quizlegrandconcours.rounds.M3.StateM3
import org.helios.quizlegrandconcours.rounds.Minute.AppMinute
import org.helios.quizlegrandconcours.rounds.final.AppFINAL
import org.helios.quizlegrandconcours.rounds.qcm.App
import org.helios.quizlegrandconcours.rounds.theFloor.AppTheFloor
import org.helios.quizlegrandconcours.viewmodel.QCMViewModel
import org.helios.quizlegrandconcours.util.*
import org.helios.quizlegrandconcours.viewmodel.FinalViewModel
import org.helios.quizlegrandconcours.viewmodel.HomeViewModel
import org.helios.quizlegrandconcours.viewmodel.IChangeQuestion
import org.helios.quizlegrandconcours.viewmodel.M3ViewModel
import org.helios.quizlegrandconcours.viewmodel.MinuteViewModel
import org.helios.quizlegrandconcours.viewmodel.PodiumViewModel
import org.helios.quizlegrandconcours.viewmodel.RoundViewModel
import org.helios.quizlegrandconcours.viewmodel.TheFloorViewModel
import org.helios.quizlegrandconcours.viewmodel.feature.IBuzzerRound
import org.helios.quizlegrandconcours.viewmodel.feature.IUpdatePlayerScore
import org.helios.quizlegrandconcours.viewmodel.feature.IValidatePlayerAnswer
import org.helios.quizlegrandconcours.viewmodel.feature.TimerManager
import org.jetbrains.compose.resources.painterResource
import quizlegrandconcours.composeapp.generated.resources.*
import java.awt.*
import kotlin.collections.set

const val TEST_DATA = true
const val ERROR_IN_DIALOG = false
const val N_QUESTIONS_M2 = 30

fun main() {
    if (ERROR_IN_DIALOG) {
        Thread.setDefaultUncaughtExceptionHandler { _, e ->
            Dialog(Frame(), e.message ?: "Error").apply {
                layout = FlowLayout()
                val label = Label(e.message)
                add(label)
                val button = Button("OK").apply {
                    addActionListener { dispose() }
                }
                add(button)
                setSize(300,300)
                isVisible = true
            }
        }
    }

    return application {
        MainScreen(exitApplication = ::exitApplication)
    }
}

@Composable
fun MainScreen(
    roundsState: RoundsUIState = remember { RoundsUIState(ROUNDS) },
    exitApplication: () -> Unit
) {
    //AFTER
    //val gameState = MutableStateFlow(GameUIState())

    val currentRoundIndex by roundsState.currentRoundIndex.collectAsState()
    val roundWithTag by derivedStateOf { roundsState.roundsVM[currentRoundIndex] }
    val roundState: RoundViewModel<out Round, out RoundState> by derivedStateOf { roundWithTag.second }

    val coroutineScope = rememberCoroutineScope()

    var playersData by remember { mutableStateOf(mapOf<Int, PlayerInfoAPI>()) }
    val soundPlayer = remember { SoundPlayer() }
    var displayedInfoImage: String? by remember { mutableStateOf(null) }

    val playerVoiceState = remember { mutableStateListOf<Boolean>() }
    if (playerVoiceState.isEmpty()) {
        for (i in 0 until RoundGameState.M1.players) playerVoiceState.add(false)
    }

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

    val server by remember {
        mutableStateOf(
            Server.getServer(object : IServer {
                override fun onPostVoiceState(data: PlayerVoiceStateAPI) {
                    val playerUiId = playersData.entries.indexOfFirst { it.value.discordId == data.id }.takeIf { it != -1 } ?: return
                    playerVoiceState[playerUiId] = data.isSpeaking
                }
            }).start(wait = false)
        )
    }

    //******************** TIE BREAK *******************/
    val tieBreakData = remember { mutableStateOf(TieBreakData()) }
    var questionsBonus by remember { mutableStateOf(listOf<QuestionClassicData>()) }
    //**************************************************/

    //Get Players from api
    LaunchedEffect(currentRoundIndex) {
        if (roundsState.getVMByTag<HomeViewModel>("HOME")?.state?.value?.players?.isEmpty() == true) {
            println("GETTING PLAYERS...")

            coroutineScope.launch {
                val playersResponse: ResultCall<List<PlayerInfoAPI>> =
                    try {
                        client.get("http://localhost:3000/players") {
                            contentType(ContentType.Application.Json)
                        }.toResource()
                    } catch (e: Exception) {
                        ResultCall.Error(Exception("CALL FAILED $e"))
                    }

                val mockedPlayers =
                    listOf(
                        0 to PlayerInfoAPI("Aodrenn", null, "243477125653463040"),
                        1 to PlayerInfoAPI("Blaw", null, "0"),
                        2 to PlayerInfoAPI("Helios", null, "1386709746559619244"),
                        3 to PlayerInfoAPI("Tat", null, "0"),
                        4 to PlayerInfoAPI("Poui", null, "0"),
                        5 to PlayerInfoAPI("TheIpple", null, "0"),
                        6 to PlayerInfoAPI("Antho", null, "0"),
                        7 to PlayerInfoAPI("Helios2", null, "0"),
                        8 to PlayerInfoAPI("Tat2", null, "0"),
                        9 to PlayerInfoAPI("Poui2", null, "0"),
                        10 to PlayerInfoAPI("Blaw2", null, "0"),
                        11 to PlayerInfoAPI("Antho2", null, "0"),
                        12 to PlayerInfoAPI("Tat3", null, "0"),
                        13 to PlayerInfoAPI("Poui3", null, "0"),
                        14 to PlayerInfoAPI("Blaw3", null, "0"),
                        15 to PlayerInfoAPI("Antho3", null, "0")
                    )

                when (playersResponse) {
                    is ResultCall.Error -> {
                        println("GET PLAYERS ERROR " + playersResponse.exception)

                        if (TEST_DATA) {
                            playersData = mockedPlayers.toMap()
                            roundsState.getVMByTag<HomeViewModel>("HOME")?.updateState { copy(players = mockedPlayers) }
                        }
                    }
                    is ResultCall.Success -> {
                        println("GET PLAYERS SUCCESS " + playersResponse.data.map { it.nickname })

                        if (TEST_DATA) {
                            val testData = mutableListOf<Pair<Int, PlayerInfoAPI>>()

                            for (i in 1..4)
                                testData.addAll(playersResponse.data.mapIndexed { id, playerInfoAPI ->
                                    id to playerInfoAPI.copy(nickname = playerInfoAPI.nickname.split(" ")[0] + i)
                                })

                            playersData = mockedPlayers.toMap()
                            roundsState.getVMByTag<HomeViewModel>("HOME")?.updateState { copy(players = mockedPlayers) }
                        } else {
                            val players = playersResponse.data.mapIndexed { id, player -> id to player }
                            playersData = players.toMap()

                            roundsState.getVMByTag<HomeViewModel>("HOME")?.updateState {
                                copy(players = players.sortedBy { (id, player) -> id })
                            }
                        }
                    }
                }
            }
        }
    }

    var questionsLoaded by remember { mutableStateOf(false) }
    LaunchedEffect(questionsLoaded) {
        if (questionsLoaded) return@LaunchedEffect

        coroutineScope.launch {
            println("GET QUESTIONS...")

            val questionFileSuffix = if (TEST_DATA) "-test" else ""

            val questionsQCM = DataFileManager.loadList<QuestionQCMJsonData>(Res.readBytes("files/questions/questions-QCM$questionFileSuffix.json"))
                .mapIndexed { index, questionJsonData ->
                    QuestionM1Data.from(questionJsonData, index + 1)
                }
            roundsState.getVMByTag<QCMViewModel>("QCM")?.updateState {
                copy(
                    questions = questionsQCM,
                    currentQuestionIndex = -1
                )
            }

            val themesTheFloor = DataFileManager.loadList<ThemeTheFloorJson>(Res.readBytes("files/TheFloor/theFloor$questionFileSuffix.json")).mapIndexed { index, theme ->
                ThemeTheFloor.fromJson(theme)
            }
            roundsState.getVMByTag<TheFloorViewModel>("THE_FLOOR")?.updateState {
                copy(themes = themesTheFloor)
            }

            val questionsMinute = DataFileManager.loadList<QuestionClassicJson>(Res.readBytes("files/questions/questions-Minute$questionFileSuffix.json")).mapIndexed { index, question ->
                QuestionClassicData(index + 1, question)
            }
            roundsState.getVMByTag<MinuteViewModel>("MINUTE")?.updateState {
                copy(questions = questionsMinute)
            }

            val themesM3 = DataFileManager.loadList<ThemeWithQuestionsJson>(Res.readBytes("files/questions/questions-Theme$questionFileSuffix.json")).map {
                ThemeWithQuestionsData(it)
            }
            roundsState.getVMByTag<M3ViewModel>("M3")?.updateState {
                copy(themes = themesM3)
            }

            val questionsFINAL = DataFileManager.loadList<QuestionClassicJson>(Res.readBytes("files/questions/questions-Final$questionFileSuffix.json")).mapIndexed { index, question ->
                QuestionClassicData(index + 1, question)
            }
            roundsState.getVMByTag<FinalViewModel>("FINAL")?.updateState {
                copy(questions = questionsFINAL)
            }

            /*questionsQCM =
                DataFileManager.loadList<QuestionQCMJsonData>(Res.readBytes("files/questions/questions-QCM$questionFileSuffix.json"))
                    .mapIndexed { index, questionJsonData ->
                        QuestionM1Data.from(questionJsonData, index + 1)
                    }.iterator()*/

            /*questionsM2 = DataFileManager.loadList<String>("files/questions/questionsM2$questionFileSuffix.json").mapIndexed { index, question ->
                QuestionClassicData(index + 1, question, null, null)
            }*/

            /*themes = DataFileManager.loadList<ThemeWithQuestionsJson>(Res.readBytes("files/questions/questions-Theme$questionFileSuffix.json")).map {
                ThemeWithQuestionsData(it)
            }

            questionsMinute = DataFileManager.loadList<QuestionClassicJson>(Res.readBytes("files/questions/questions-Minute$questionFileSuffix.json")).mapIndexed { index, question ->
                QuestionClassicData(index + 1, question)
            }

            questionsFINAL = DataFileManager.loadList<QuestionClassicJson>(Res.readBytes("files/questions/questions-Final$questionFileSuffix.json")).mapIndexed { index, question ->
                QuestionClassicData(index + 1, question)
            }

            themesTheFloor = DataFileManager.loadList<ThemeTheFloorJson>(Res.readBytes("files/TheFloor/theFloor$questionFileSuffix.json")).mapIndexed { index, theme ->
                ThemeTheFloor.fromJson(theme)
            }

            questionsBonus = DataFileManager.loadList<QuestionClassicJson>(Res.readBytes("files/questions/questions-Bonus$questionFileSuffix.json")).mapIndexed { index, question ->
                QuestionClassicData(index + 1, question)
            }*/

            questionsLoaded = true
        }
    }

    val iChangeUsername = object: IChangeUserName {
        override fun newUsername(id: Int, username: String) {
            playersData = playersData.let {
                val newMap = it.toMutableMap()
                newMap[id] = newMap[id]?.copy(nickname = username) ?: return
                newMap
            }
            //TODO: handle PlayerInfoAPI only in game state, not round state
        }
    }

    val buzzerManager = remember { BuzzerManager(
        getPlayerData = { playersData },
        getCurrentInterface = { roundState as? IBuzzerRound },
        hasBuzzersRemaining = { id ->
            roundState.state.value.desksState.getOrDefault(id, DeskState.IDLE).hasBuzzersRemaining(roundState.roundData.legacyState, tieBreakData.value, id)
        },
        updateCurrentBuzzerState = { id, buzzNumber ->
            if (tieBreakData.value.isTieBreakOn) {
                roundState.updateDeskState { desksState ->
                    desksState.toMutableMap().also {
                        it[id] = DeskState.LAST_BUZZING
                    }
                }
            } else {
                (roundState as? IBuzzerRound)?.selectCurrentBuzzingPlayer(id, buzzNumber)
            }
        },
        updatePreviousBuzzerState = { previousBuzzes ->
            if (tieBreakData.value.isTieBreakOn) {
                roundState.updateDeskState { desksState ->
                    desksState.toMutableMap().also { it.forEach { (id, _) ->
                        it[id] = DeskState.ALL_BUZZ_USED
                    }}
                }
            } else {
                (roundState as? IBuzzerRound)?.updatePlayerWhoBuzzed(previousBuzzes)
            }
        },
        onNewBuzz = { },
        onRemoveBuzz = { id ->
            roundState.updateDeskState { it.toMutableMap().also { desksState ->
                desksState[id] = DeskState.IDLE
            } }
        },
        onRemoveAllBuzz = { }
    ) }


    var transitioningOutRound by remember { mutableStateOf(roundsState.roundsVM.first().second) }
    var isTransitioning by remember { mutableStateOf(false) }

    val adminAction: IAdminAction = object: IAdminAction {
        override fun saveDataToServer() {
            /*
        }
            val data = players.mapIndexed { id, player ->
                PlayerDataServerSaved(player.nickname, scoresM1[id], desksState[id])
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
                                nCurrentQuestion = currentQuestion?.n,
                                playersData = data,
                                theFloor = TheFloorDataServerSaved(
                                    players = playersTheFloor.map { it.first },
                                    scores = scoresTheFloor.toList(),
                                    themes = themesTheFloor.map {
                                        ThemeDataServerSaved(status = it.status, n = it.n)
                                    },
                                    playerStates = playerStatesTheFloor.value,
                                    playerStopWatches = theFloorStopWatches.first.timeMillis to theFloorStopWatches.second.timeMillis,
                                    state = theFloorState.value
                                ),
                                minute = MinuteDataServerSaved(
                                    players = playersMinute.map {
                                        MinutePlayerDataServerSaved(it.first, minuteStopWatches[it.first]?.timeMillis  ?: 0)
                                    },
                                    currentPlayer = currentPlayerMinute.value
                                )
                                ,
                                playersM3Data = dataM3,
                                playersFINALData = dataFINAL,
                                desksState = desksState,
                                themes = themes.map {
                                    ThemeDataServerSaved(status = it.status, n = it.n)
                                }
                            )
                        )
                    }.toResource()
                } catch (e: Exception) {
                    ResultCall.Error(Exception("Failed to save data: $e"))
                }

                when (response) {
                    is ResultCall.Error -> {
                        println("SAVE DATA FAILED " + response.exception)
                    }
                    is ResultCall.Success -> {
                        println("DATA SAVED")
                    }
                }
            }*/
        }

        override fun retrieveDataFromServer() {
            /*coroutineScope.launch {
                val response: ResultCall<DataServerSaved> = try {
                    client.get("http://localhost:3000/retrieve") {
                        contentType(ContentType.Application.Json)
                    }.toResource()
                } catch (e: Exception) {
                    ResultCall.Error(Exception("Failed to retrieve data: $e"))
                }

                when (response) {
                    is ResultCall.Error -> {
                        println("RETRIEVE DATA FAILED " + response.exception)
                    }
                    is ResultCall.Success -> {
                        println("DATA RETRIEVED")

                        for (k in (currentQuestion?.n ?: 0) until (response.data.nCurrentQuestion ?: 0) - 1) {
                            questionsQCM.next()
                        }
                        currentQuestion = questionsQCM.next()

                        val data = response.data.playersData
                        players = players.mapIndexed { id, player ->
                            player.copy(nickname = data[id].customName)
                        }

                        scoresM1 = data.map {
                            it.score
                        }.toMutableStateList()

                        for(i in scoresM1.size until RoundGameState.M1.players)
                            scoresM1 += listOf(0) //fill all desks

                        data.forEachIndexed { id, playerDataServerSaved ->
                            desksState[id] = playerDataServerSaved.state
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

                        response.data.themes.forEachIndexed { id, theme ->
                            themes = themes.toMutableList().also {
                                it[id] = it[id].copy(status = theme.status, n = theme.n)
                            }
                        }

                        //the floor
                        response.data.theFloor.let { savedData ->
                            playersTheFloor = savedData.players.map { it to players[it] }
                            scoresTheFloor.clear()
                            savedData.scores.toMutableStateList().forEach {
                                scoresTheFloor.add(it)
                            }
                            themesTheFloor = themesTheFloor.mapIndexed { index, themeTheFloor ->
                                themeTheFloor.copy(
                                    n = savedData.themes[index].n,
                                    status = savedData.themes[index].status
                                )
                            }
                            playerStatesTheFloor.value = savedData.playerStates
                            theFloorStopWatches.first.setTime(savedData.playerStopWatches.first)
                            theFloorStopWatches.second.setTime(savedData.playerStopWatches.second)
                            theFloorState.value = savedData.state
                        }

                        //minute
                        response.data.minute.let { savedData ->
                            playersMinute = savedData.players.map { it.player to players[it.player] }

                            savedData.players.forEach { playerData ->
                                minuteStopWatches[playerData.player] = getMinutePlayerStopwatch(playerData.player)
                                minuteStopWatches[playerData.player]?.setTime (playerData.stopWatch)
                            }
                            currentPlayerMinute.value = savedData.currentPlayer
                        }
                    }
                }*/
        }

        override fun displayInfoImage(url: String) {
            if (displayedInfoImage == url) {
                displayedInfoImage = null
            } else {
                displayedInfoImage = url
            }
        }

        override fun changeRound(roundTag: String) {
            tieBreakData.value = tieBreakData.value.copy(isTieBreakOn = false)

            transitioningOutRound = roundState//.roundData.legacyState// roundState.value
            val nextRound = roundsState.setRound(roundTag)

            when (val nextRound = nextRound) {
                is HomeViewModel -> {}
                is QCMViewModel -> {}
                is TheFloorViewModel -> { nextRound.initStopWatches(soundPlayer) }
                is MinuteViewModel -> { nextRound.initVM(this, soundPlayer) }
                is M3ViewModel -> { }
                is FinalViewModel -> { nextRound.setBuzzerManager(buzzerManager) }
                is PodiumViewModel -> {}
            }

            isTransitioning = true
        }

        override fun nextQuestion() {
            if (tieBreakData.value.isTieBreakOn) {
                tieBreakData.value = tieBreakData.value.copy(currentQuestion = tieBreakData.value.currentQuestion + 1)
            } else {
                (roundState as? IChangeQuestion)?.nextQuestion()
            }
        }

        override fun previousQuestion() {
            if (tieBreakData.value.isTieBreakOn) {
                tieBreakData.value = tieBreakData.value.copy(currentQuestion = tieBreakData.value.currentQuestion - 1)
            } else {
                (roundState as? IChangeQuestion)?.previousQuestion()
            }
        }

        override fun correctAnswer() {
            if (tieBreakData.value.isTieBreakOn) {
                buzzerManager.clearBuzzers()
            } else {
                (roundState as? IValidatePlayerAnswer)?.let { roundVM ->
                    coroutineScope.launch {
                        roundVM.onCorrectAnswer(soundPlayer)
                    }
                }
            }
        }

        override fun rejectAnswer() {
            if (tieBreakData.value.isTieBreakOn) {
                buzzerManager.nextBuzzer()
            } else {
                (roundState as? IValidatePlayerAnswer)?.let { roundVM ->
                    coroutineScope.launch {
                        roundVM.onRejectAnswer(soundPlayer)
                    }
                }
            }
        }

        override fun pauseTimer() {
            (roundState as? TimerManager)?.let { roundVM ->
                coroutineScope.launch {
                    when (roundVM.timerState) {
                        TimerStateM3.IDLE -> roundVM.startTimer(soundPlayer)
                        TimerStateM3.START -> roundVM.pauseTimer(soundPlayer)
                        TimerStateM3.PAUSE -> roundVM.pauseTimer(soundPlayer)
                        TimerStateM3.END -> roundVM.startTimer(soundPlayer)
                    }
                }
            }
        }
    }

    val deskButtonHeight = remember { mutableStateOf(0) }
    var previousDeskButtonHeight by remember { mutableStateOf(0) }

    val transitionProgress by animateFloatAsState(
        targetValue = if (isTransitioning) 1f else 0f,
        animationSpec = tween(durationMillis = if (isTransitioning) 1500 else 0, easing = LinearEasing)
    )

    if (transitionProgress == 1f) {
        previousDeskButtonHeight = deskButtonHeight.value
        transitioningOutRound = roundState
    }

    val onKeyEvent: (KeyEvent) -> Boolean =  {
        if (it.type == KeyEventType.KeyDown) {
            when(it.key) {
                //Correct answer
                Key.One -> {
                    adminAction.correctAnswer()
                    true
                }

                //Wrong answer
                Key.Two -> {
                    adminAction.rejectAnswer()
                    true
                }

                //Previous Question
                Key.Three -> {
                    adminAction.previousQuestion()
                    true
                }

                //Next question (THE_FLOOR, MINUTE)
                Key.Four -> {
                    adminAction.nextQuestion()
                    true
                }

                //Remove point (M3)
                Key.A -> {
                    (roundState as? IUpdatePlayerScore)?.decreasePlayerScore(points = 1)
                    true
                }

                //Timer
                Key.Spacebar -> {
                    adminAction.pauseTimer()
                    true
                }
                else -> {
                    false
                }
            }
        } else {
            false
        }
    }

    val deskButtonHeightChange = object : IDeskButtonHeightChange {
        override fun onChange(height: Int) {
            deskButtonHeight.value = height
        }
    }

    val mainWindowState = rememberWindowState(
        placement = WindowPlacement.Floating,
        size = DpSize(1920.dp, (1080 * 250 / (250 - 7.3)).dp)
    )
    Window(
        onCloseRequest = exitApplication,
        title = "QuizLeGrandConcours",
        state = mainWindowState,
        onKeyEvent = onKeyEvent
    ) {
        Image(
            modifier = Modifier.fillMaxSize(),
            painter = painterResource(Res.drawable.fond),
            contentDescription = ""
        )

        Box {
            displayManche(
                roundState = transitioningOutRound,
                soundPlayer = soundPlayer,
                mainWindowState = mainWindowState,
                deskButtonHeight = previousDeskButtonHeight,
                deskButtonHeightChange = deskButtonHeightChange,
                deskHeightUpdate = transitionProgress == 1f,
                tieBreakData = tieBreakData.value,
                displayedInfoImage = displayedInfoImage,
                iChangeUsername = iChangeUsername,
                playerVoiceState = playerVoiceState.mapIndexed { id, player -> id to player }.toMap(),
                modifier = Modifier.drawWithCache {
                    val path = Path().apply {
                        val radius = transitionProgress * size.maxDimension
                        addOval(
                            Rect(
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

            //let 1 recompose to cancel animations
            if (transitionProgress == 1f) {
                isTransitioning = false
            }

            if (transitionProgress > 0.01f)
                displayManche(
                    roundState = roundState,
                    soundPlayer = soundPlayer,
                    mainWindowState = mainWindowState,
                    deskButtonHeight = deskButtonHeight.value,
                    deskButtonHeightChange = deskButtonHeightChange,
                    deskHeightUpdate = true,
                    tieBreakData = tieBreakData.value,
                    displayedInfoImage = displayedInfoImage,
                    iChangeUsername = iChangeUsername,
                    playerVoiceState = playerVoiceState.mapIndexed { id, player -> id to player }.toMap(),
                    Modifier.drawWithCache {
                        val path = Path().apply {
                            val radius = transitionProgress * size.maxDimension
                            addOval(
                                Rect(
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
        alwaysOnTop = true,
        onKeyEvent = onKeyEvent
    ) {
        AdminPanel(
            iAdminPanel = adminAction,
            roundsState = roundsState,
            buzzerManager = buzzerManager,
            tieBreakData,
            soundPlayer,
            client
        )
    }
}

@Composable
fun displayManche(
    roundState: RoundViewModel<out Round, out RoundState>,
    soundPlayer: SoundPlayer,
    mainWindowState: WindowState,
    deskButtonHeight: Int,
    deskButtonHeightChange: IDeskButtonHeightChange,
    deskHeightUpdate: Boolean,
    tieBreakData: TieBreakData,
    displayedInfoImage: String?,
    iChangeUsername: IChangeUserName,
    playerVoiceState: Map<Int, Boolean>,
    modifier: Modifier
) {
    Box(
        modifier.fillMaxSize(),
        contentAlignment = Alignment.TopCenter
    ) {
        //TODO: Dans la manche
        when (roundState.roundData.legacyState) {
            RoundGameState.Home, RoundGameState.PODIUM -> null
            RoundGameState.M1 -> Res.drawable.titre_manche_warmup
            RoundGameState.THE_FLOOR -> Res.drawable.titre_manche_duels
            RoundGameState.MINUTE -> Res.drawable.titre_manche_repechages
            RoundGameState.M3 -> Res.drawable.titre_manche_demifinale
            RoundGameState.FINAL -> Res.drawable.titre_manche_finale
        }?.let {
            Image(
                modifier = Modifier.padding(top = 16.dp, start = 16.dp).fillMaxHeight(0.22f),
                painter = painterResource(it),
                contentDescription = ""
            )
        }

        displayedInfoImage?.let {
            Box(Modifier.zIndex(1f).padding(64.dp).fillMaxSize(0.78f).align(Alignment.BottomCenter)) {
                AsyncImage(
                    modifier = Modifier.fillMaxSize().align(Alignment.Center),
                    model = it,
                    contentDescription = "Info image",
                    filterQuality = FilterQuality.High
                )
            }
        }

        when(roundState) {
            is HomeViewModel -> Home()

            is QCMViewModel ->
                App(
                    viewModel = roundState,
                    tieBreakData = tieBreakData,
                    playerVoiceState = playerVoiceState,
                    deskButtonHeightChange = deskButtonHeightChange,
                    deskButtonHeight = deskButtonHeight,
                    deskHeightUpdate = deskHeightUpdate,
                    iChangeUsername = iChangeUsername
                )

            is TheFloorViewModel -> AppTheFloor(
                viewModel = roundState,
                playerVoiceState = playerVoiceState,
                deskButtonHeightChange = deskButtonHeightChange,
                deskButtonHeight = deskButtonHeight,
                deskHeightUpdate = deskHeightUpdate,
                iChangeUsername = iChangeUsername
            )

            is MinuteViewModel -> AppMinute(
                viewModel = roundState,
                playerVoiceState = playerVoiceState,
                deskButtonHeightChange = deskButtonHeightChange,
                deskButtonHeight = deskButtonHeight,
                deskHeightUpdate = deskHeightUpdate,
                iChangeUsername = iChangeUsername
            )

            is M3ViewModel -> AppM3(
                viewModel = roundState,
                soundPlayer = soundPlayer,
                mainWindowState = mainWindowState,
                tieBreakData = tieBreakData,
                playerVoiceState = playerVoiceState,
                deskButtonHeightChange = deskButtonHeightChange,
                deskButtonHeight = deskButtonHeight,
                deskHeightUpdate = deskHeightUpdate,
                iChangeUsername = iChangeUsername

            )

            is FinalViewModel -> AppFINAL(
                viewModel = roundState,
                playerVoiceState = playerVoiceState,
                deskButtonHeightChange = deskButtonHeightChange,
                deskButtonHeight = deskButtonHeight,
                deskHeightUpdate = deskHeightUpdate,
                iChangeUsername = iChangeUsername
            )

            is PodiumViewModel ->
                Podium(
                    viewModel = roundState,
                    playerVoiceState = playerVoiceState
                )
        }
    }
}
