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
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.Json
import okhttp3.WebSocket
import org.helios.quizlegrandconcours.api.PlayerInfoAPI
import org.helios.quizlegrandconcours.api.ResultCall
import org.helios.quizlegrandconcours.api.server.*
import org.helios.quizlegrandconcours.api.toResource
import org.helios.quizlegrandconcours.component.DeskState
import org.helios.quizlegrandconcours.component.ThemeStatus
import org.helios.quizlegrandconcours.component.admin.AdminPanel
import org.helios.quizlegrandconcours.component.stopwatch.StopWatch
import org.helios.quizlegrandconcours.model.*
import org.helios.quizlegrandconcours.rounds.*
import org.helios.quizlegrandconcours.rounds.qcm.App
import org.helios.quizlegrandconcours.viewmodel.QCMViewModel
import org.helios.quizlegrandconcours.util.*
import org.helios.quizlegrandconcours.viewmodel.HomeViewModel
import org.helios.quizlegrandconcours.viewmodel.IChangeQuestion
import org.helios.quizlegrandconcours.viewmodel.PodiumViewModel
import org.helios.quizlegrandconcours.viewmodel.RoundViewModel
import org.jetbrains.compose.resources.painterResource
import quizlegrandconcours.composeapp.generated.resources.*
import java.awt.*
import kotlin.collections.set
import kotlin.math.min

const val TEST_DATA = false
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
    //val roundsState: RoundsUIState = remember { RoundsUIState(ROUNDS) }

    //AFTER
    //val gameState = MutableStateFlow(GameUIState())
    //val roundsState by roundsViewModel.uiState.collectAsStateWithLifecycle()
    //val roundIndex by derivedStateOf { roundsState.currentRoundIndex }

    val currentRoundIndex by roundsState.currentRoundIndex.collectAsState()
    val roundWithTag = roundsState.roundsVM[currentRoundIndex]

    // UPDATE???
    /*val roundWithTag by derivedStateOf(object : SnapshotMutationPolicy<Pair<String, RoundViewModel<out Round, out RoundState>>> {
        override fun equivalent(a: Pair<String, RoundViewModel<out Round, out RoundState>>, b: Pair<String, RoundViewModel<out Round, out RoundState>>): Boolean =
            a.first == b.first
    }) { roundsState.currentRound }*/

    val roundState: RoundViewModel<out Round, out RoundState> by derivedStateOf { roundWithTag.second }

    val uiState by roundState.state.collectAsState() // roundVM.state.map { it to roundVM }.collectAsState(roundVM.state.value to roundVM)

    //println("MAIN $currentRoundIndex ${roundWithTag.first}")
    //println("PLAYERS ${roundState.state.value.players}")
    //val roundState = roundsState.currentRound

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





        val soundPlayer = remember { SoundPlayer() }
        //var ambientMusic: Clip? by remember { mutableStateOf(null) }



        //val roundState = remember { mutableStateOf(RoundGameState.Home) }
        var timerStateM3 by remember { mutableStateOf(TimerStateM3.IDLE) } //AFTER

        var displayedInfoImage: String? by remember { mutableStateOf(null) }

        //******************** TIE BREAK *******************/
        val tieBreakData = remember { mutableStateOf(TieBreakData()) }
        var questionsBonus by remember { mutableStateOf(listOf<QuestionClassicData>()) }

        //******************** THE FLOOR *******************/
        val playerStatesTheFloor = remember { mutableStateOf(TheFloorPlayerStates()) }

        var themesTheFloor by remember { mutableStateOf<List<ThemeTheFloor>>(listOf()) }

        val theFloorStopWatches = remember {
            StopWatch(
                maxTime = if (TEST_DATA) 5_000 else 45_000,
                //timePattern = "ss",
                format = { seconds, ns -> StopWatch.formatNumber(seconds + if (ns > 0) 1 else 0, 2, 2) },
                onTimerEnd = {
                    playerStatesTheFloor.value = playerStatesTheFloor.value.copy(
                        states = listOf(TheFloorPlayerState.BLOCKED, TheFloorPlayerState.ANSWERED)
                    )
                    timerStateM3 = TimerStateM3.END

                    coroutineScope.launch {
                        soundPlayer.playSound(
                            TheFloorConst.Sound.TIMEOUT,
                            stopAmbientSound = true
                        ) { start() }
                    }

                    /*
                    ambientMusic?.stop()
                    ambientMusic = null
                    coroutineScope.launch {
                        soundPlayer.getClip(TheFloorConst.Sound.TIMEOUT).start()
                    }
                     */
                }
            ) to StopWatch(
                maxTime = if (TEST_DATA) 5_000 else 45_000,
                //timePattern = "ss",
                format = { seconds, ns -> StopWatch.formatNumber(seconds + if (ns > 0) 1 else 0, 2, 2) },
                onTimerEnd = {
                    playerStatesTheFloor.value = playerStatesTheFloor.value.copy(
                        states = listOf(TheFloorPlayerState.ANSWERED, TheFloorPlayerState.BLOCKED)
                    )
                    timerStateM3 = TimerStateM3.END

                    coroutineScope.launch {
                        soundPlayer.playSound(
                            TheFloorConst.Sound.TIMEOUT,
                            stopAmbientSound = true
                        ) { start() }
                    }

                    /*ambientMusic?.stop()
                    ambientMusic = null
                    coroutineScope.launch {
                        soundPlayer.getClip(TheFloorConst.Sound.TIMEOUT).start()
                    }*/
                }
            )
        }

        val theFloorState = remember { mutableStateOf(StateTheFloor.OVERVIEW) }


        //******************** MINUTE *******************/
        //id to timers + state
        val minuteStopWatches = remember {
            mutableStateMapOf<Int, StopWatch>()
        }
        val currentPlayerMinute = remember { mutableStateOf(0) }

        var questionsMinute by remember { mutableStateOf(listOf<QuestionClassicData>()) }
        var currentQuestionMinute by remember { mutableStateOf(0) }


        //********


    var playersData by remember { mutableStateOf(mapOf<Int, PlayerInfoAPI>()) }

    //var players by remember { mutableStateOf(listOf<PlayerInfoAPI>()) }
        var playersTheFloor by remember { mutableStateOf(listOf<Pair<Int, PlayerInfoAPI>>()) }
        var playersMinute by remember { mutableStateOf(listOf<Pair<Int, PlayerInfoAPI>>()) }
        var playersM3 by remember { mutableStateOf(listOf<Pair<Int, PlayerInfoAPI>>()) }
        var playersFINAL by remember { mutableStateOf(listOf<Pair<Int, PlayerInfoAPI>>()) }

        //Get Players from api
        LaunchedEffect(currentRoundIndex) { //TODO: test if cprrecty
            println(roundsState.getVMByTag<HomeViewModel>("HOME"))
            println(roundsState.getVMByTag<HomeViewModel>("HOME")?.state?.value)
            if (roundsState.getVMByTag<HomeViewModel>("HOME")?.state?.value?.players?.isEmpty() == true) {
                println("get players effect")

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
                                roundsState.getVMByTag<QCMViewModel>("QCM")?.updateState { copy(players = mockedPlayers) }
                                roundsState.getVMByTag<PodiumViewModel>("PODIUM")?.updateState { copy(players = mockedPlayers) }

                                //players = mockedPlayers.map { it.second }
                                //playersM3 = mockedPlayers.subList(0,5)
                                //playersFINAL = mockedPlayers.subList(0,3)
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
                                roundsState.getVMByTag<QCMViewModel>("QCM")?.updateState { copy(players = mockedPlayers) }
                                roundsState.getVMByTag<PodiumViewModel>("PODIUM")?.updateState { copy(players = mockedPlayers) }

                                //players = testData.map { it.second }
                                //playersM3 = testData.subList(0,5)
                                //playersFINAL = testData.subList(0,3)
                            } else {
                                val players = playersResponse.data.mapIndexed { id, player -> id to player }
                                playersData = players.toMap()

                                roundsState.getVMByTag<HomeViewModel>("HOME")?.updateState {
                                    copy(players = players.sortedBy { (id, player) -> id })
                                }

                                //players = playersResponse.data
                            }
                        }
                    }
                }
            }
        }

        val playerVoiceState = remember { mutableStateListOf<Boolean>() }
        if (playerVoiceState.isEmpty()) {
            for (i in 0 until RoundGameState.M1.players) playerVoiceState.add(false)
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


        //var questionsQCM: Iterator<QuestionM1Data> by remember { mutableStateOf(listOf<QuestionM1Data>().iterator()) }
        //var currentQuestion by remember { mutableStateOf<QuestionM1Data?>(null) }

        val questionsM2 by remember { mutableStateOf(listOf<QuestionClassicData>()) }
        var currentQuestionM2 by remember { mutableStateOf(0) }

        var themes by remember { mutableStateOf<List<ThemeWithQuestionsData>>(listOf()) }

        var questionsFINAL by remember { mutableStateOf(listOf<QuestionClassicData>()) }
        var currentQuestionFINAL by remember { mutableStateOf(0) }


        var questionsLoaded by remember { mutableStateOf(false) }
        //val qcmState = roundsState.getRound<Round.QCM>("QCM").state.currentQuestion
        //if (currentQuestion == null && !questionsQCM.hasNext()) {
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

        //var answers by remember { mutableStateOf<List<Char?>>(listOf()) }
        //val state = remember { mutableStateOf(QuizQuestionState.SCORES) }

        //var scoresM1 by remember { mutableStateOf(listOf<Int>()) }
        var scoresM2 by remember { mutableStateOf(listOf<Int>()) }
        /*if (scoresM1.isEmpty()) {
            for (i in 0 until RoundGameState.M1.players) {
                scoresM1 += listOf(0)
                scoresM2 += listOf(0)
            }
        }*/

        val scoresTheFloor = remember { mutableStateListOf<TheFloorScore.Duel>() }
        val scoresM3 = remember { mutableStateMapOf<Int, Int>() }
        val scoresFINAL = remember { mutableStateMapOf<Int, Int>() }

        val stateM3 = remember { mutableStateOf(StateM3.OVERVIEW) }
        val currentPlayerM3 = remember { mutableStateOf(0) }

        val correctAnswer = remember { mutableStateOf('X')} //nullable?

        val iChangeUsername = object: IChangeUserName {
            override fun newUsername(id: Int, username: String) {
                playersData = playersData.let {
                    val newMap = it.toMutableMap()
                    newMap[id] = newMap[id]?.copy(nickname = username) ?: return
                    newMap
                }
                //TODO: handle PlayerInfoAPI only in game state, not round state

                /*
                playersM3 = playersM3.let { list ->
                    val newList = list.toMutableList()
                    newList.indexOfFirst { it.first == id }.takeIf { it != -1 }?.let { index ->
                        newList[index] = newList[index].copy(second = newList[index].second.copy(nickname = username))
                    }
                    newList
                }

                playersFINAL = playersFINAL.let { list ->
                    val newList = list.toMutableList()
                    newList.indexOfFirst { it.first == id }.takeIf { it != -1 }?.let { index ->
                        newList[index] = newList[index].copy(second = newList[index].second.copy(nickname = username))
                    }
                    newList
                }
                */
            }
        }

        var pointsToAdd by remember { mutableStateOf(1) }
        val desksState = remember { mutableStateListOf<DeskState>() }
        if (desksState.isEmpty()) {
            for (i in 0 until RoundGameState.M1.players) desksState.add(DeskState.IDLE)
        }


        val playerBuzzerWebsiteId = remember { mutableStateMapOf<String, String>() } //Playername in app, Id from buzzer site
        val playerBuzzerOrder = remember { mutableStateListOf<Int>() }
        var playerBuzzerCurrentPosition by remember { mutableStateOf(0) }

        val getPlayerBuzzerCurrentID = {
            playerBuzzerOrder.getOrNull(playerBuzzerCurrentPosition)
        }

        //Select current buzzed desk
        getPlayerBuzzerCurrentID()?.let { id ->
            val buzzNumber = playerBuzzerOrder.subList(0, playerBuzzerCurrentPosition + 1).count { it == id }
            if (tieBreakData.value.isTieBreakOn) {
                desksState[id] = DeskState.LAST_BUZZING
            } else {
                when (roundState.roundData.legacyState) {
                    RoundGameState.M2 -> desksState[id] = DeskState.LAST_BUZZING
                    RoundGameState.FINAL -> desksState[id] = if (buzzNumber < FinalConst.MAX_BUZZER_PER_PLAYER) DeskState.FIRST_BUZZING else DeskState.LAST_BUZZING
                    else -> {}
                }
            }
        }

        //Edit DeskState depending on buzzers
        if (playerBuzzerCurrentPosition >= 0) {
            playerBuzzerOrder.subList(0, min(playerBuzzerCurrentPosition, playerBuzzerOrder.size)).let { subList ->
                subList.forEach { id ->
                    //player is not currently buzzing
                    if (id != getPlayerBuzzerCurrentID()) {
                        if (tieBreakData.value.isTieBreakOn) {
                            desksState[id] = DeskState.ALL_BUZZ_USED
                        } else if (roundState.roundData.legacyState == RoundGameState.M2) {
                            desksState[id] = DeskState.ALL_BUZZ_USED
                        } else if (roundState.roundData.legacyState == RoundGameState.FINAL) {
                            if (subList.count { it == id } < FinalConst.MAX_BUZZER_PER_PLAYER) {
                                desksState[id] = DeskState.FIRST_BUZZ_USED
                            } else {
                                desksState[id] = DeskState.ALL_BUZZ_USED
                            }
                        }
                    }
                }
            }
        }

        val clearBuzzStatesByAdmin: () -> Unit = {
            desksState.forEachIndexed { id, state ->
                if (state.isInABuzzingOrientedState()) {
                    desksState[id] = DeskState.IDLE
                }
            }
        }

        val clearBuzzersByAdmin: () -> Unit = {
            playerBuzzerOrder.removeAll(playerBuzzerOrder)
            playerBuzzerCurrentPosition = 0
            clearBuzzStatesByAdmin()
        }

        /*val clearBuzzerByAdmin: (id: Int) -> Unit = {

        }*/

        var buzzerWS: WebSocket? by remember { mutableStateOf(null) }

        fun initWS() {
            buzzerWS?.cancel()

            buzzerWS = Buzzer.initWebSocket { buzzEvent ->
                when (buzzEvent) {
                    is NewBuzzData -> {
                        //playerBuzzerId[buzzEvent.user] = buzzEvent.name
                        buzzEvent.user?.let {
                            playerBuzzerWebsiteId[buzzEvent.name] = buzzEvent.user
                        }

                        val player = buzzEvent.name
                        val id = playersData.entries.indexOfFirst { it.value.nickname.equals(player, ignoreCase = true) }
                        if (id == -1) return@initWebSocket

                        if (desksState[id].hasBuzzersRemaining(roundState.roundData.legacyState, tieBreakData.value, id)) {
                            playerBuzzerOrder.add(id)
                        }
                    }

                    RemoveAllBuzzData -> {
                        clearBuzzStatesByAdmin()
                    }

                    is RemoveBuzzData -> {
                        //val player = playerBuzzerId.getOrDefault(buzzEvent.user, "")
                        val player = playerBuzzerWebsiteId.entries.find { it.value == buzzEvent.user }?.key
                        val id = playersData.entries.indexOfFirst { it.value.nickname.equals(player, ignoreCase = true) }
                        if (id != -1) {
                            desksState[id] = DeskState.IDLE
                        }
                    }
                }
            }
        }

        //var transitioningOutRound by remember { mutableStateOf(RoundGameState.Home) }
        var transitioningOutRound by remember { mutableStateOf<RoundViewModel<out Round, out RoundState>>(roundsState.roundsVM.first().second) }
        var isTransitioning by remember { mutableStateOf(false) }
        var isPreviousQuestionDisplayed by remember { mutableStateOf(false) }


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


            //Clear buzzers if needed and increase playerBuzzerCurrent
            override fun nextBuzzer() {
                if (roundState.roundData.legacyState == RoundGameState.FINAL && playerBuzzerOrder.count { it == getPlayerBuzzerCurrentID() } < FinalConst.MAX_BUZZER_PER_PLAYER) {
                    //val playerBuzzId = playerBuzzerId.entries.find { it.value == players[playerBuzzerCurrent].nickname }?.key
                    val playerNickname = playersData[getPlayerBuzzerCurrentID() ?: -1]?.nickname
                    val playerBuzzId = playerBuzzerWebsiteId.firstNotNullOfOrNull { (name, wsID) -> wsID.takeIf { name.equals(playerNickname,true) } }

                    //buzzerWS.send("42[\"remove_buzz\",{\"user\":\"$playerBuzzId\"}]")
                    buzzerWS?.send("42[\"deletebuzz\",{\"id\":\"$playerBuzzId\",\"room\":\"heliosquiz\"}]")
                    //clearBuzzerByAdmin(playerBuzzerCurrent)
                }


                clearBuzzStatesByAdmin()
                playerBuzzerCurrentPosition++
            }

            override fun previousBuzzer() {
                clearBuzzStatesByAdmin()
                if (playerBuzzerCurrentPosition > 0)
                    playerBuzzerCurrentPosition--
            }

            override fun clearBuzzers() {
                buzzerWS?.send("42[\"allcleared\",{\"room\":\"heliosquiz\"}]")
                clearBuzzersByAdmin()
            }

            override fun resetWS() {
                initWS()
            }

            override fun displayInfoImage(url: String) {
                if (displayedInfoImage == url) {
                    displayedInfoImage = null
                } else {
                    displayedInfoImage = url
                }
            }





            /*override fun getPointsToAdd(): Int {
                return pointsToAdd
            }

            override fun increasePointsToAdd() {
                pointsToAdd++
            }

            override fun decreasePointsToAdd() {
                pointsToAdd--
            }*/

            /*
            override fun increasePlayerScore(id: Int, points: Int?) {
                if (roundState.value == RoundGameState.M1) {
                    scoresM1 = scoresM1.toMutableList().let {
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
                    scoresM1 = scoresM1.toMutableList().let {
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
            */

            /*override fun eliminatePlayer(id: Int, isEliminated: Boolean) {
                desksState[id] = if (isEliminated) DeskState.ELIMINATED else DeskState.IDLE
            }

            override fun setPlayersAfterM2(players: List<Pair<Int, PlayerInfoAPI>>, seeding: Map<Int, Int>) {
                playersM3 = players.compareWithSeeding(
                    scoresM1.mapIndexed { index, scoreM1 -> index to scoreM1 + scoresM2.getOrElse(index) { 0 } }.toMap(),
                    seeding
                )
            }*/

            /*override fun increasePlayerScoreM3(id: Int) {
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

            override fun selectTheme(id: Int, preselect: Boolean) {
                when (roundState.value) {
                    RoundGameState.THE_FLOOR -> {
                        if (preselect) {
                            playerStatesTheFloor.value.player1?.let { player1 ->
                                val themePlayers = themesTheFloor[id].players.toMutableList()

                                val indexOfPlayer = themePlayers.indexOf(player1)
                                if (indexOfPlayer == -1) {
                                    themePlayers.indexOf(null).takeIf { it != -1 }?.let { indexOfNull ->
                                        themePlayers[indexOfNull] = player1
                                    }
                                } else {
                                    themePlayers[indexOfPlayer] = null
                                }

                                themesTheFloor = themesTheFloor.toMutableList().also { it[id] = it[id].copy(players = themePlayers) }
                            }
                        } else {
                            themesTheFloor = themesTheFloor.changeSelectedTheme(id)

                            val themePlayers = themesTheFloor[id].players
                            when(themesTheFloor[id].status) {
                                ThemeStatus.IDLE -> {}
                                ThemeStatus.SELECTED -> {
                                    themePlayers.getOrNull(0)?.let { onTheFloorSelectPlayer(0, it, true) }
                                    themePlayers.getOrNull(1)?.let { onTheFloorSelectPlayer(1, it, true) }
                                }
                                ThemeStatus.DISABLED -> {}
                            }



                            //playerStatesTheFloor.value = playerStatesTheFloor.value.copy(players = themesTheFloor[id].players)
                        }
                    }

                    RoundGameState.M3 -> {
                        themes = themes.changeSelectedTheme(id)
                    }
                    else -> {}
                }
            }*/

            /*override fun startTimer() {
                ambientMusic?.stop()
                ambientMusic = null
                timerStateM3 = TimerStateM3.START

                if (roundState.value == RoundGameState.THE_FLOOR) {
                    coroutineScope.launch {
                        ambientMusic = soundPlayer.getClip(TheFloorConst.Sound.COUNTDOWN)
                        ambientMusic?.loop(2)
                    }
                    //Player 2 begins
                    playerStatesTheFloor.value = playerStatesTheFloor.value.copy(
                        states = listOf(TheFloorPlayerState.WAITING, TheFloorPlayerState.ANSWERING)
                    )
                }
            }

            override fun pauseTimer() {
                if (timerStateM3 == TimerStateM3.PAUSE) {
                    timerStateM3 = TimerStateM3.START
                    ambientMusic?.start()
                } else if (timerStateM3 == TimerStateM3.START) {
                    timerStateM3 = TimerStateM3.PAUSE
                    ambientMusic?.stop()
                }
            }

            override fun resetTimer() {
                timerStateM3 = TimerStateM3.IDLE
                ambientMusic = null

                if (roundState.value == RoundGameState.THE_FLOOR) {
                    theFloorStopWatches.first.reset()
                    theFloorStopWatches.second.reset()

                    playerStatesTheFloor.value = playerStatesTheFloor.value.copy(
                        states = listOf(TheFloorPlayerState.IDLE, TheFloorPlayerState.IDLE),
                        scores = listOf(0, 0)
                    )
                }
            }*/

            /*override fun playerPlayedM3(id: Int) {
                desksState[id] = if(desksState[id] == DeskState.ALL_BUZZ_USED) {
                    DeskState.IDLE
                } else {
                    DeskState.ALL_BUZZ_USED
                }
            }

            override fun switchStateM3(playerM3: Int) {
                stateM3.value = when (stateM3.value) {
                    StateM3.OVERVIEW -> {
                        currentPlayerM3.value = playerM3
                        timerStateM3 = TimerStateM3.IDLE
                        StateM3.QUESTIONS
                    }
                    StateM3.QUESTIONS -> {
                        themes = themes.toMutableList().also {
                            for ((i, theme) in it.withIndex()) {
                                if (theme.status == ThemeStatus.SELECTED) {
                                    it[i] = it[i].copy(status = ThemeStatus.DISABLED)
                                }
                            }
                        }
                        desksState[currentPlayerM3.value] = DeskState.ALL_BUZZ_USED

                        saveDataToServer()
                        StateM3.OVERVIEW
                    }
                }
            }

            override fun setPlayersAfterM3(players: List<Pair<Int, PlayerInfoAPI>>, seeding: Map<Int, Int>) {
                playersFINAL = players.compareWithSeeding(scoresM3, seeding).take(RoundGameState.M3.qualified)
            }*/

            override fun changeRound(roundTag: String) {
                println("CHANGE ROUND $roundTag")
                tieBreakData.value = tieBreakData.value.copy(isTieBreakOn = false)

                transitioningOutRound = roundState//.roundData.legacyState// roundState.value
                roundsState.setRound(roundTag)
                //roundState.value = round

                isTransitioning = true

                //useless because deskstate in each round
                /*when (round) {
                    RoundGameState.M1 -> {
                        players.filterIndexed { id, _ -> desksState[id] != DeskState.ELIMINATED }.forEachIndexed { id, _ ->
                            desksState[id] = DeskState.IDLE
                        }
                    }
                    RoundGameState.THE_FLOOR -> {
                        playersTheFloor.filter { desksState[it.first] != DeskState.ELIMINATED }.forEach { (id, _) ->
                            desksState[id] = DeskState.IDLE
                        }
                    }
                    RoundGameState.MINUTE -> {
                        playersMinute.filter { desksState[it.first] != DeskState.ELIMINATED }.forEach { (id, _) ->
                            desksState[id] = DeskState.IDLE
                        }
                    }
                    RoundGameState.M3 -> {
                        playersM3.filter { desksState[it.first] != DeskState.ELIMINATED && desksState[it.first] != DeskState.ALL_BUZZ_USED }.forEach { (id, _) ->
                            desksState[id] = DeskState.IDLE
                        }
                    }
                    RoundGameState.FINAL -> { //why ?
                        playersFINAL.filter { desksState[it.first] != DeskState.ELIMINATED }.forEach { (id, _) ->
                            desksState[id] = DeskState.IDLE
                        }

                        //why ?
                        /*for((id, _) in playersM3) {
                            desksState[id] = DeskState.IDLE
                        }*/
                    }
                    else -> {}
                }*/

                /*coroutineScope.launch {
                    delay(3000)
                    isTransitioning = false
                    transitioningOutRound = round
                }*/
            }

            override fun nextQuestion() {
                if (tieBreakData.value.isTieBreakOn) {
                    tieBreakData.value = tieBreakData.value.copy(currentQuestion = tieBreakData.value.currentQuestion + 1)
                } else {
                    (roundState as? IChangeQuestion)?.nextQuestion()

                    /*when(roundState.value) {
                        RoundGameState.Home, RoundGameState.PODIUM -> {}
                        RoundGameState.M1 -> {}
                        RoundGameState.M2 -> currentQuestionM2++
                        RoundGameState.THE_FLOOR -> {
                            setTheFloorNextQuestion {}
                        }
                        RoundGameState.MINUTE -> {
                            currentQuestionMinute++
                        }
                        RoundGameState.M3 -> {
                            themes.indexOfFirst { it.status == ThemeStatus.SELECTED }.takeIf { it != -1 }?.let { index ->
                                themes = themes.toMutableList().also { themes ->
                                    themes[index] = themes[index].copy(n = themes[index].n + 1)
                                }
                            }
                        }
                        RoundGameState.FINAL -> currentQuestionFINAL++
                    }*/
                }
            }

            override fun previousQuestion() {
                if (tieBreakData.value.isTieBreakOn) {
                    tieBreakData.value = tieBreakData.value.copy(currentQuestion = tieBreakData.value.currentQuestion - 1)
                } else {
                    (roundState as? IChangeQuestion)?.previousQuestion()

                    /*when(roundState.value) {
                        RoundGameState.Home, RoundGameState.PODIUM -> {}
                        RoundGameState.M1 -> {}
                        RoundGameState.M2 -> currentQuestionM2--
                        RoundGameState.THE_FLOOR -> {
                            themesTheFloor.indexOfFirst { it.status == ThemeStatus.SELECTED }.takeIf { it != -1 }?.let { index ->
                                themesTheFloor = themesTheFloor.toMutableList().also { themes ->
                                    themes[index] = themes[index].copy(n = themes[index].n - 1)
                                }
                            }
                        }
                        RoundGameState.MINUTE -> {
                            currentQuestionMinute--
                        }
                        RoundGameState.M3 -> {
                            themes.indexOfFirst { it.status == ThemeStatus.SELECTED }.takeIf { it != -1 }?.let { index ->
                                themes = themes.toMutableList().also { themes ->
                                    themes[index] = themes[index].copy(n = themes[index].n - 1)
                                }
                            }
                        }
                        RoundGameState.FINAL -> currentQuestionFINAL--
                    }*/
                }
            }

            //THE FLOOR

            /*override fun onTheFloorSelectPlayer(theFloorPlayer: Int, id: Int, isChecked: Boolean) {
                playerStatesTheFloor.value = playerStatesTheFloor.value.copy(
                    players = playerStatesTheFloor.value.players.toMutableList().also {
                        it[theFloorPlayer] = if (isChecked) id else null
                    }
                )

                when(theFloorPlayer) {
                    0 -> {
                        if (isChecked) {
                            playersTheFloor.filter {
                                desksState[it.first] != DeskState.ELIMINATED &&
                                        desksState[it.first] != DeskState.LOCKED
                            }.forEach { (id, _) ->
                                desksState[id] = DeskState.NOT_PLAYING
                            }
                            desksState[id] = DeskState.IDLE
                        } else {
                            playersTheFloor.filter {
                                desksState[it.first] != DeskState.ELIMINATED &&
                                        desksState[it.first] != DeskState.LOCKED
                            }.forEach { (id, _) ->
                                desksState[id] = DeskState.IDLE
                            }
                        }
                    }
                    1 -> {
                        desksState[id] = if (isChecked) DeskState.IDLE else DeskState.NOT_PLAYING
                    }
                }
            }

            override fun onTheFloorCorrectAnswer() {
                coroutineScope.launch {
                    soundPlayer.getClip(TheFloorConst.Sound.CORRECT).start()
                }

                val currentPlayer = playerStatesTheFloor.value.currentAnsweringPlayer ?: return

                playerStatesTheFloor.value = playerStatesTheFloor.value.copy(
                    states = playerStatesTheFloor.value.states.toMutableList().also {
                        it[currentPlayer] = TheFloorPlayerState.ANSWERED
                    },
                    scores = playerStatesTheFloor.value.scores.toMutableList().also {
                        it[currentPlayer] += 1
                    }
                )

                coroutineScope.launch {
                    Timer().schedule(timerTask {
                        if (timerStateM3 == TimerStateM3.END) return@timerTask

                        setTheFloorNextQuestion {
                            playerStatesTheFloor.value = playerStatesTheFloor.value.copy(
                                states = playerStatesTheFloor.value.states.toMutableList().also {
                                    it[currentPlayer] = TheFloorPlayerState.WAITING
                                    it[1-currentPlayer] = TheFloorPlayerState.ANSWERING
                                }
                            )
                        }
                    }, 2000)
                }
            }

            override fun onTheFloorSkip() {
                coroutineScope.launch {
                    soundPlayer.getClip(TheFloorConst.Sound.INCORRECT).start()
                }

                val currentPlayer = playerStatesTheFloor.value.currentAnsweringPlayer ?: return

                playerStatesTheFloor.value = playerStatesTheFloor.value.copy(
                    states = playerStatesTheFloor.value.states.toMutableList().also {
                        it[currentPlayer] = TheFloorPlayerState.BLOCKED
                    }
                )

                coroutineScope.launch {
                    Timer().schedule(timerTask {
                        if (timerStateM3 == TimerStateM3.END) return@timerTask

                        setTheFloorNextQuestion {
                            playerStatesTheFloor.value = playerStatesTheFloor.value.copy(
                                states = playerStatesTheFloor.value.states.toMutableList().also {
                                    it[currentPlayer] = TheFloorPlayerState.ANSWERING
                                }
                            )
                        }
                    }, 3000)
                }
            }

            fun setTheFloorNextQuestion(onHasNextQuestion: () -> Unit) {
                themesTheFloor.indexOfFirst { it.status == ThemeStatus.SELECTED }.takeIf { it != -1 }?.let { index ->
                    themesTheFloor = themesTheFloor.toMutableList().also { themes ->
                        themes[index] = themes[index].copy(n = themes[index].n + 1)
                    }

                    //Si plus d'images dispo
                    if (themesTheFloor[index].n >= themesTheFloor[index].questions.size) {
                        timerStateM3 = TimerStateM3.END

                        playerStatesTheFloor.value = playerStatesTheFloor.value.copy(
                            states = if (theFloorStopWatches.first.timeMillis > theFloorStopWatches.second.timeMillis) {
                                listOf(TheFloorPlayerState.ANSWERED, TheFloorPlayerState.BLOCKED)
                            } else {
                                listOf(TheFloorPlayerState.BLOCKED, TheFloorPlayerState.ANSWERED)
                            }
                        )

                        //timerStateM3 = TimerStateM3.PAUSE

                    } else {
                        onHasNextQuestion.invoke()
                    }
                }
            }

            override fun theFloorSwitchToDuel() {
                theFloorState.value = StateTheFloor.DUEL
            }

            override fun theFloorSwitchState() {
                theFloorState.value = when (theFloorState.value) {
                    StateTheFloor.OVERVIEW -> StateTheFloor.DUEL
                    StateTheFloor.DUEL -> StateTheFloor.OVERVIEW
                }
            }

            override fun onTheFloorAddScore(player1: Int, player2: Int) {
                ambientMusic?.stop()
                ambientMusic = null

                themesTheFloor.indexOfFirst { it.status == ThemeStatus.SELECTED }.takeIf { it != -1 }?.let { theme ->
                    //to override a score
                    val currentDuelIndexIfExist = scoresTheFloor.indexOfFirst { it.player1 == player1 && it.player2 == player2 && it.theme == theme }.takeIf { it != -1 }

                    val score = TheFloorScore.Duel(
                        player1,
                        player2,
                        (theFloorStopWatches.first.timeMillis - theFloorStopWatches.second.timeMillis) / 1000f,
                        theme,
                        playerStatesTheFloor.value.scores[0],
                        playerStatesTheFloor.value.scores[1]
                    )

                    if (currentDuelIndexIfExist != null) {
                        themesTheFloor = themesTheFloor.toMutableList().also { themes ->
                            themes[scoresTheFloor[currentDuelIndexIfExist].theme] = themes[scoresTheFloor[currentDuelIndexIfExist].theme].copy(status = ThemeStatus.IDLE)
                        }
                        scoresTheFloor[currentDuelIndexIfExist] = score
                    } else {
                        scoresTheFloor.add(score)
                    }


                    coroutineScope.launch {
                        Timer().schedule(timerTask {
                            playerStatesTheFloor.value = playerStatesTheFloor.value.copy(
                                players = listOf(null, null),
                                states = listOf(TheFloorPlayerState.IDLE, TheFloorPlayerState.IDLE),
                                scores = listOf(0, 0)
                            )

                            resetTimer()
                        }, TheFloorConst.ANIM_DURATION.toLong())
                    }

                    themesTheFloor = themesTheFloor.toMutableList().also { themes ->
                        themes[theme] = themes[theme].copy(status = ThemeStatus.DISABLED)
                    }

                    if (scoresTheFloor.isLocked(player1)) {
                        desksState[player1] = DeskState.LOCKED
                    }
                    if (scoresTheFloor.isLocked(player2)) {
                        desksState[player2] = DeskState.LOCKED
                    }

                    playersTheFloor.filter {
                        desksState[it.first] != DeskState.ELIMINATED &&
                                desksState[it.first] != DeskState.LOCKED
                    }.forEach { (id, _) ->
                        desksState[id] = DeskState.IDLE
                    }

                    theFloorState.value = StateTheFloor.OVERVIEW
                }

                saveDataToServer()
            }

            override fun onTheFloorEditPlayerScoreInDuel(theFloorPlayer: Int, scoreDiff: Int) {
                playerStatesTheFloor.value = playerStatesTheFloor.value.copy(
                    scores = playerStatesTheFloor.value.scores.toMutableList().also {
                        it[theFloorPlayer] += scoreDiff
                    }
                )
            }

            override fun onTheFloorDeleteDuel(player1: Int, player2: Int) {
                themesTheFloor.indexOfFirst { it.status == ThemeStatus.SELECTED }.takeIf { it != -1 }?.let { theme ->
                    scoresTheFloor.indexOfFirst { it.player1 == player1 && it.player2 == player2 && it.theme == theme }.takeIf { it != -1 }?.let { scoreIndex ->

                        themesTheFloor = themesTheFloor.toMutableList().also { themes ->
                            themes[scoresTheFloor[scoreIndex].theme] = themes[scoresTheFloor[scoreIndex].theme].copy(status = ThemeStatus.IDLE)
                        }

                        scoresTheFloor.removeAt(scoreIndex)
                    }
                }
            }

            /** [sortedPlayers] must be sorted for this round */
            override fun setPlayersAfterTheFloor(sortedPlayers: List<Pair<Int, PlayerInfoAPI>>) {
                if (sortedPlayers.isEmpty()) return

                playersM3 = sortedPlayers.take(RoundGameState.THE_FLOOR.qualified)
                playersMinute = playersMinute.take((players.size - RoundGameState.M1.qualified).coerceAtLeast(0)) +
                        sortedPlayers.takeLast((sortedPlayers.size - RoundGameState.THE_FLOOR.qualified).coerceAtLeast(0)).reversed()
                initMinutePlayersAndRound()
            }*/


            //MINUTE
            /*fun initMinutePlayersAndRound() {
                playersMinute.forEach { (id, _) ->
                    minuteStopWatches[id] = getMinutePlayerStopwatch(id)
                }

                currentPlayerMinute.value = playersMinute.firstOrNull()?.first ?: 0

                timerStateM3 = TimerStateM3.IDLE
            }

            fun getMinutePlayerStopwatch(id: Int): StopWatch {
                return StopWatch(
                    maxTime = if (TEST_DATA) 5_000 else MinuteConst.MAX_TIME,
                    //timePattern = "ss:SS",
                    format = { seconds, nanoseconds -> "${StopWatch.formatNumber(seconds, 2, 2)}:${StopWatch.formatNumber(nanoseconds, 9, 2)}" },
                    onTimerEnd = {
                        onMinutePlayerEliminated(id)
                    }
                )
            }

            fun onMinutePlayerEliminated(id: Int) {
                minuteSkipToNextPlayer()
                desksState[id] = DeskState.ELIMINATED

                ambientMusic?.stop()
                ambientMusic = null
                coroutineScope.launch {
                    soundPlayer.getClip(MinuteConst.Sound.TIMEOUT).start()
                }
            }

            fun minuteSkipToNextPlayer() {
                timerStateM3 = TimerStateM3.PAUSE

                val playerNotEliminated = playersMinute.filterNot { desksState[it.first] == DeskState.ELIMINATED }

                if (playerNotEliminated.size <= 1) return

                playerNotEliminated.filter { desksState[it.first] == DeskState.CORRECT_ANSWER }.forEach { (id, _) ->
                    desksState[id] = DeskState.NOT_PLAYING
                }

                //desksState[currentPlayerMinute.value] = DeskState.CORRECT_ANSWER

                val currentPlayerIndex = playerNotEliminated.indexOfFirst { it.first == currentPlayerMinute.value }
                val nextPlayerId = playerNotEliminated[(currentPlayerIndex + 1) % playerNotEliminated.size].first
                currentPlayerMinute.value = nextPlayerId
                desksState[nextPlayerId] = DeskState.IDLE
            }

            override fun onMinuteSelectPlayer(id: Int) {
                if (desksState[id] != DeskState.ELIMINATED) {
                    playersMinute.filter { desksState[it.first] != DeskState.ELIMINATED }.forEach { (id, _) ->
                        desksState[id] = DeskState.NOT_PLAYING
                    }

                    currentPlayerMinute.value = id
                    desksState[id] = DeskState.IDLE
                }
            }

            override fun onMinuteCorrectAnswer() {
                if (timerStateM3 == TimerStateM3.START) {
                    val currentPlayer = currentPlayerMinute.value
                    minuteSkipToNextPlayer()
                    desksState[currentPlayer] = DeskState.CORRECT_ANSWER

                    nextQuestion()

                    saveDataToServer()
                }
            }

            override fun setPlayersAfterMinute(players: List<Pair<Int, PlayerInfoAPI>>) {
                playersM3 = playersM3.take(RoundGameState.THE_FLOOR.qualified) + players.sortedByDescending { minuteStopWatches[it.first]?.timeMillis ?: 0 }.take(RoundGameState.MINUTE.qualified)
            }*/


            //TODO
            /*override fun onTimerAdd(player: Int, seconds: Int) {
                when (roundState.value) {
                    RoundGameState.THE_FLOOR -> {
                        when (player) {
                            0 -> { theFloorStopWatches.first.addTime(seconds) }
                            1 -> { theFloorStopWatches.second.addTime(seconds) }
                        }
                    }

                    RoundGameState.MINUTE -> {
                        minuteStopWatches[player]?.addTime(seconds)

                        if ((minuteStopWatches[player]?.timeMillis ?: 0) > 0 && desksState[player] == DeskState.ELIMINATED) {
                            desksState[player] = DeskState.NOT_PLAYING
                        }
                    }
                    else -> {}
                }
            }*/
        }



        val deskButtonHeight = remember { mutableStateOf(0) }
        var previousDeskButtonHeight by remember { mutableStateOf(0) }

        val transitionProgress by animateFloatAsState(
            targetValue = if (isTransitioning) 1f else 0f,
            animationSpec = tween(durationMillis = if (isTransitioning) 1500 else 0, easing = LinearEasing)
        )

        //println("MAIN transitioningOutRound $isTransitioning $transitionProgress ${transitioningOutRound::class.simpleName} -> ${roundState::class.simpleName}")

        if (transitionProgress == 1f) {
            previousDeskButtonHeight = deskButtonHeight.value
            transitioningOutRound = roundState
        }

        val onKeyEvent: (KeyEvent) -> Boolean =  {
            //TODO
            false
            /*if (it.type == KeyEventType.KeyDown) {
                when(it.key) {
                    //Correct answer
                    Key.One -> {
                        if (tieBreakData.value.isTieBreakOn) {
                            adminAction.clearBuzzers()
                        } else {
                            when (roundState.roundData.legacyState) {
                                RoundGameState.THE_FLOOR -> adminAction.onTheFloorCorrectAnswer()
                                RoundGameState.MINUTE -> adminAction.onMinuteCorrectAnswer()
                                RoundGameState.M3 -> {
                                    adminAction.increasePlayerScoreM3(currentPlayerM3.value)
                                    adminAction.nextQuestion()
                                }
                                RoundGameState.FINAL -> {
                                    getPlayerBuzzerCurrentID()?.let { buzzerId ->
                                        val buzzNumber = playerBuzzerOrder.subList(0, playerBuzzerCurrentPosition + 1).count { id -> id == buzzerId }
                                        adminAction.increasePlayerScoreFINAL(buzzerId, if (buzzNumber < FinalConst.MAX_BUZZER_PER_PLAYER) 2 else 1)

                                        adminAction.clearBuzzers()
                                    }
                                }
                                else -> {}
                            }
                        }
                        true
                    }

                    //Wrong answer
                    Key.Two -> {
                        if (tieBreakData.value.isTieBreakOn) {
                            adminAction.nextBuzzer()
                        } else {
                            when (roundState.value) {
                                RoundGameState.THE_FLOOR -> adminAction.onTheFloorSkip()
                                RoundGameState.MINUTE -> adminAction.nextQuestion()
                                RoundGameState.M3 -> adminAction.nextQuestion()
                                RoundGameState.FINAL -> adminAction.nextBuzzer()
                                else -> {}
                            }
                        }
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
                        when (roundState.value) {
                            RoundGameState.M3 -> adminAction.decreasePlayerScoreM3(currentPlayerM3.value)
                            else -> {}
                        }
                        true
                    }

                    //Timer
                    Key.Spacebar -> {
                        when (roundState.value) {
                            RoundGameState.Home, RoundGameState.M1, RoundGameState.M2, RoundGameState.FINAL, RoundGameState.PODIUM -> TODO()
                            RoundGameState.THE_FLOOR,RoundGameState.MINUTE,RoundGameState.M3 -> {
                                when (timerStateM3) {
                                    TimerStateM3.IDLE -> adminAction.startTimer()
                                    TimerStateM3.START -> adminAction.pauseTimer()
                                    TimerStateM3.PAUSE -> adminAction.pauseTimer()
                                    TimerStateM3.END -> adminAction.startTimer()
                                }
                            }
                        }
                        true
                    }
                    else -> false
                }
            } else {
                false
            }*/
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
            //resizable = false,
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
                    mainWindowState = mainWindowState,
                    deskButtonHeight = previousDeskButtonHeight,
                    deskButtonHeightChange = deskButtonHeightChange,
                    deskHeightUpdate = transitionProgress == 1f,
                    tieBreakData = tieBreakData.value,
                    displayedInfoImage = displayedInfoImage,
                    iChangeUsername = iChangeUsername,
                    playerBuzzerOrder = playerBuzzerOrder,
                    playerVoiceState = playerVoiceState.mapIndexed { id, player -> id to player }.toMap(),

                    /*
                    transitioningOutRound,
                    mainWindowState,
                    mutableStateOf(previousDeskButtonHeight),
                    transitionProgress == 1f, //false
                    tieBreakData.value,
                    currentQuestionOfRound,
                    displayedInfoImage,
                    state,
                    answers,
                    correctAnswer,
                    scoresM1,
                    scoresM2,
                    players,
                    adminAction,
                    desksState,
                    iChangeUsername,
                    isPreviousQuestionDisplayed,
                    playersTheFloor,
                    scoresTheFloor,
                    themesTheFloor,
                    playerStatesTheFloor,
                    theFloorStopWatches,
                    theFloorState.value,
                    playersMinute,
                    minuteStopWatches,
                    currentPlayerMinute.value,
                    scoresM3,
                    playersM3,
                    themes,
                    timerStateM3,
                    stateM3.value,
                    currentPlayerM3.value,
                    scoresFINAL,
                    playersFINAL,
                    playerBuzzerOrder.subList(0, min(playerBuzzerCurrentPosition + 1, playerBuzzerOrder.size)),
                    playerVoiceState.toList(),
                    */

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
                        mainWindowState = mainWindowState,
                        deskButtonHeight = deskButtonHeight.value,
                        deskButtonHeightChange = deskButtonHeightChange,
                        deskHeightUpdate = true,
                        tieBreakData = tieBreakData.value,
                        displayedInfoImage = displayedInfoImage,
                        iChangeUsername = iChangeUsername,
                        playerBuzzerOrder = playerBuzzerOrder,
                        playerVoiceState = playerVoiceState.mapIndexed { id, player -> id to player }.toMap(),

                        /*
                        roundState.value,
                        mainWindowState,

                        deskButtonHeight,
                        true,

                        tieBreakData.value,
                        currentQuestionOfRound,
                        displayedInfoImage,
                        state,
                        answers,
                        correctAnswer,
                        scoresM1,
                        scoresM2,
                        players,
                        adminAction,
                        desksState,
                        iChangeUsername,
                        isPreviousQuestionDisplayed,
                        playersTheFloor,
                        scoresTheFloor,
                        themesTheFloor,
                        playerStatesTheFloor,
                        theFloorStopWatches,
                        theFloorState.value,
                        playersMinute,
                        minuteStopWatches,
                        currentPlayerMinute.value,
                        scoresM3,
                        playersM3,
                        themes,
                        timerStateM3,
                        stateM3.value,
                        currentPlayerM3.value,
                        scoresFINAL,
                        playersFINAL,
                        playerBuzzerOrder.subList(0, min(playerBuzzerCurrentPosition + 1, playerBuzzerOrder.size)),
                        playerVoiceState.toList(),
                         */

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
                //currentQuestion = currentQuestionOfRound,
                roundsState = roundsState,
                playerBuzzerCurrentPosition,
                playerBuzzerOrder,
                tieBreakData,
                soundPlayer,
                client
            )

            /*(adminAction,
                players,
                state.value,
                currentQuestionOfRound,
                roundState,
                desksState,
                themesTheFloor,
                themes,
                playersTheFloor,
                playersMinute,
                playersM3,
                playersFINAL,
                playerBuzzerCurrentPosition,
                playerBuzzerOrder,
                playerStatesTheFloor.value,
                scoresTheFloor,
                timerStateM3,
                currentPlayerM3.value,
                isPreviousQuestionDisplayed,
                answers,
                correctAnswer.value,
                tieBreakData
            )*/
        }
}

@Composable
fun displayManche(
    roundState: RoundViewModel<out Round, out RoundState>,
    //roundState: RoundGameState,
    mainWindowState: WindowState,

    deskButtonHeight: Int,
    deskButtonHeightChange: IDeskButtonHeightChange,
    deskHeightUpdate: Boolean,

    tieBreakData: TieBreakData,

    //currentQuestionOfRound: IQuestionData?,

    displayedInfoImage: String?,
    //state: MutableState<QuizQuestionState>,

    /*answers: List<Char?>,
    correctAnswer: MutableState<Char>,
    scores: List<Int>, //Inter only getScore
    scoresM2: List<Int>,
    players: List<PlayerInfoAPI>,
    isPreviousQuestionDisplayed: Boolean,*/

    //adminAction: IAdminAction,
    //desksState: SnapshotStateList<DeskState>,
    iChangeUsername: IChangeUserName,

    //the floor
    /*playersTheFloor: List<Pair<Int, PlayerInfoAPI>>,
    scoresTheFloor: List<TheFloorScore.Duel>,
    themesTheFloor: List<ThemeTheFloor>,
    playerStatesTheFloor: MutableState<TheFloorPlayerStates>,
    theFloorStopWatches: Pair<StopWatch, StopWatch>,
    theFloorState: StateTheFloor,*/

    //Minute
    /*playersMinute: List<Pair<Int, PlayerInfoAPI>>,
    minuteStopWatches: SnapshotStateMap<Int, StopWatch>,
    currentPlayerMinute: Int,*/

    /*scoresM3: SnapshotStateMap<Int, Int>, //Inter only getScore
    playersM3: List<Pair<Int, PlayerInfoAPI>>,
    themes: List<ThemeWithQuestionsData>,
    timerStateM3: TimerStateM3,
    stateM3: StateM3,
    currentPlayerM3: Int,*/

    /*scoresFINAL: SnapshotStateMap<Int, Int>, //Inter only getScore
    playersFINAL: List<Pair<Int, PlayerInfoAPI>>,*/

    playerBuzzerOrder: List<Int>,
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
            RoundGameState.M2 -> Res.drawable.titre_manche_2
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
                    /*currentQuestionOfRound as? QuestionM1Data,
                    state,
                    answers,
                    correctAnswer,
                    scores,
                    scoresM2,
                    players,
                    adminAction,
                    desksState,
                    roundState,
                    iChangeUsername,
                    isPreviousQuestionDisplayed,
                    tieBreakData,
                    playerVoiceState,
                    deskButtonHeight,
                    deskHeightUpdate*/

            //RoundGameState.THE_FLOOR ->
            //    AppTheFloor(playersTheFloor, desksState, scoresTheFloor, themesTheFloor, playerStatesTheFloor, timerStateM3, theFloorStopWatches, theFloorState, adminAction, playerVoiceState, deskButtonHeight, deskHeightUpdate)
            //RoundGameState.MINUTE ->
            //    AppMinute(playersMinute, currentPlayerMinute, desksState, minuteStopWatches, timerStateM3, playerVoiceState, deskButtonHeight, deskHeightUpdate)
            //RoundGameState.M3 ->
            //    AppM3(scoresM3, playersM3, adminAction, desksState, iChangeUsername, themes, timerStateM3, mainWindowState, stateM3, currentPlayerM3, tieBreakData, playerVoiceState, deskButtonHeight, deskHeightUpdate, currentQuestionOfRound)
            //RoundGameState.FINAL ->
            //    AppFINAL(scoresFINAL, playersFINAL, adminAction, desksState, iChangeUsername, playerBuzzerOrder, playerVoiceState, deskButtonHeight, deskHeightUpdate)
            is PodiumViewModel ->
                Podium(
                    viewModel = roundState,
                    playerVoiceState = playerVoiceState
                )
            //(players,playersTheFloor, playersM3, playersFINAL, scores, scoresM2, scoresTheFloor, scoresM3, scoresFINAL, playerVoiceState)
        }
    }
}
