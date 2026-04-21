package org.helios.quizlegrandconcours.component.admin

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerButton
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.ktor.client.HttpClient
import korlibs.io.async.launch
import korlibs.math.roundDecimalPlaces
import korlibs.memory.toInt
import org.helios.quizlegrandconcours.BuzzerManager
import org.helios.quizlegrandconcours.IAdminAction
import org.helios.quizlegrandconcours.component.AnswerEnum
import org.helios.quizlegrandconcours.component.DeskState
import org.helios.quizlegrandconcours.component.SmallButton
import org.helios.quizlegrandconcours.component.ThemeStatus
import org.helios.quizlegrandconcours.component.theFloor.TheFloorAddAndRemoveButtonPlayers
import org.helios.quizlegrandconcours.model.*
import org.helios.quizlegrandconcours.rounds.theFloor.TheFloorScore.getPlayerScores
import org.helios.quizlegrandconcours.rounds.theFloor.TheFloorScore.getPlayerTotal
import org.helios.quizlegrandconcours.util.GlobalConst
import org.helios.quizlegrandconcours.util.SoundPlayer
import org.helios.quizlegrandconcours.viewmodel.FinalViewModel
import org.helios.quizlegrandconcours.viewmodel.HomeViewModel
import org.helios.quizlegrandconcours.viewmodel.M3ViewModel
import org.helios.quizlegrandconcours.viewmodel.PodiumViewModel
import org.helios.quizlegrandconcours.viewmodel.feature.IRoundSeeding
import org.helios.quizlegrandconcours.viewmodel.feature.IUpdatePlayerScore
import org.helios.quizlegrandconcours.viewmodel.QCMViewModel
import org.helios.quizlegrandconcours.viewmodel.RoundViewModel
import org.helios.quizlegrandconcours.viewmodel.TheFloorViewModel
import org.helios.quizlegrandconcours.viewmodel.feature.ICanEliminate
import org.helios.quizlegrandconcours.viewmodel.feature.IThemeRound
import org.helios.quizlegrandconcours.viewmodel.feature.IValidatePlayerAnswer
import org.helios.quizlegrandconcours.viewmodel.feature.TimerManager
import org.helios.quizlegrandconcours.viewmodel.withState
import java.awt.Desktop
import java.net.URI

val adminButtonStyle = Modifier.padding(2.dp).focusProperties { canFocus = false }
val adminCheckboxStyle = Modifier.focusProperties { canFocus = false }

@OptIn(ExperimentalMaterialApi::class, ExperimentalFoundationApi::class)
@Composable
fun AdminPanel(
    iAdminPanel: IAdminAction,

    //players: List<PlayerInfoAPI>,
    //stateM1: QuizQuestionState,
    //currentQuestion: IQuestionData?,
    roundsState: RoundsUIState,
    buzzerManager: BuzzerManager,
    //desksState: SnapshotStateList<DeskState>,
    //themesTheFloor: List<ThemeTheFloor>,
    //themesM3: List<ThemeWithQuestionsData>,
    //playersTheFloor: List<Pair<Int, PlayerInfoAPI>>,
    //playersMinute: List<Pair<Int, PlayerInfoAPI>>,
    //playersM3: List<Pair<Int, PlayerInfoAPI>>,
    //playersFINAL: List<Pair<Int, PlayerInfoAPI>>,
    //playerBuzzerCurrent: Int,
    //playerBuzzerOrder: SnapshotStateList<Int>,
    //playerStatesTheFloor: TheFloorPlayerStates,
    //scoresTheFloor: List<TheFloorScore.Duel>,
    //timerStateM3: TimerStateM3,
    //currentPlayerM3: Int,
    //isPreviousQuestionDisplayed: Boolean,
    //mAnswers: List<Char?>,
    //correctAnswer: Char,
    tieBreakData: MutableState<TieBreakData>,
    soundPlayer: SoundPlayer,
    apiClient: HttpClient
) {
    val coroutineScope = rememberCoroutineScope()

    //val roundState = roundWithTag.second
    val currentRoundIndex by roundsState.currentRoundIndex.collectAsState()
    val roundWithTag by derivedStateOf { roundsState.roundsVM[currentRoundIndex] }
    val roundVM: RoundViewModel<out Round, out RoundState> by derivedStateOf { roundWithTag.second }

    var showEliminated by remember { mutableStateOf(true) }
    var showBuzzer by remember { mutableStateOf(true) }

    //only for update ui?
    val uiState by roundVM.state.collectAsState() // roundVM.state.map { it to roundVM }.collectAsState(roundVM.state.value to roundVM)
    //val stateWithVM = uiState to roundVM

    val buzzersState by buzzerManager.state.collectAsState()

    //val players by derivedStateOf { uiState.players }

    /*
    var answers by remember { mutableStateOf(listOf<Char?>()) }
    if (mAnswers.isNotEmpty() || stateM1 == QuizQuestionState.QUESTION_DISPLAYED) {
        answers = mAnswers.toMutableList()
    }
     */

    //val playerScoresTheFloor: List<TheFloorScore.PlayerTotal> = scoresTheFloor.getSortedPlayersTotal(playersTheFloor.map { it.first })
    //var isPreselectingTheFloorThemes by remember { mutableStateOf(true) }

    val currentQuestion: IQuestionData? = if (tieBreakData.value.isTieBreakOn) {
        null //questionsBonus.getOrNull(tieBreakData.value.currentQuestion)
    } else {
        when (val uiState = uiState) {
            is RoundState.Home, is RoundState.Podium -> null
            is RoundState.QCM -> if (uiState.questionState == QuizQuestionState.SCORES) {
                uiState.questions.getOrNull(uiState.currentQuestionIndex + 1)
            } else {
                uiState.currentQuestion
            }

            //RoundGameState.M2 -> questionsM2.getOrNull(currentQuestionM2)
            is RoundState.TheFloor -> {
                uiState.currentQuestion
            }

            //RoundGameState.MINUTE -> questionsMinute.getOrNull(currentQuestionMinute)
            is RoundState.M3 -> uiState.currentQuestion
            is RoundState.Final -> uiState.currentQuestion
        }
    }

    Column(Modifier) {
        Row {
            SmallButton(
                modifier = adminButtonStyle.weight(1f),
                onClick = iAdminPanel::saveDataToServer
            ) {
                Text("Save")
            }

            SmallButton(
                modifier = adminButtonStyle.weight(1f),
                onClick = iAdminPanel::retrieveDataFromServer
            ) {
                Text("Retrieve")
            }

            SmallButton(
                modifier = adminButtonStyle.weight(1f),
                onClick = buzzerManager::resetWS
            ) {
                Text("Reset WS")
            }
        }

        Row {
            for ((roundTag, _) in roundsState.roundsVM) { //RoundGameState.entries.filterNot { it == RoundGameState.M2 }) {
                SmallButton(
                    modifier = adminButtonStyle.weight(1f),
                    onClick = {
                        when ((roundVM as? QCMViewModel)?.state?.value?.questionState) {
                            QuizQuestionState.SCORES,
                            QuizQuestionState.PLAYER_ANSWERS_DISPLAYED,
                            QuizQuestionState.QUESTION_DISPLAYED,
                            null -> {
                                if (roundVM is TimerManager && (roundVM as TimerManager).timerState == TimerStateM3.START) {
                                    return@SmallButton
                                }
                                iAdminPanel.changeRound(roundTag)
                            }

                            QuizQuestionState.QUESTION_CD,
                            QuizQuestionState.ANSWER_CD_END,
                            QuizQuestionState.CORRECT_ANSWER_DISPLAYED -> {}
                        }

                        //round.value = round
                    },
                    colors = ButtonDefaults.buttonColors(
                        backgroundColor = if (roundWithTag.first == roundTag) Color.Green else Color.Blue,
                        contentColor = Color.White
                    )
                ) {
                    Text(roundTag)
                }
            }
        }

        (roundVM as? TimerManager)?.let {
            //if (roundState.value == RoundGameState.THE_FLOOR || roundState.value == RoundGameState.MINUTE || roundState.value == RoundGameState.M3) {
            Row {
                SmallButton(
                    modifier = adminButtonStyle.weight(1f),
                    onClick = { coroutineScope.launch { it.startTimer(soundPlayer) } }
                ) {
                    Text("Start")
                }
                SmallButton(
                    modifier = adminButtonStyle.weight(1f),
                    onClick = { it.pauseTimer(soundPlayer) }
                ) {
                    Text("Pause / Resume")
                }
                SmallButton(
                    modifier = adminButtonStyle.weight(1f),
                    onClick = { it.resetTimer(soundPlayer) }
                ) {
                    Text("Stop")
                }
            }
        }

        (roundVM as? IThemeRound)?.let {
            val themesToDisplay: List<ITheme> = it.getThemes()

            LazyVerticalGrid(
                columns = GridCells.Fixed(4)
            ) {
                for (theme in themesToDisplay) {
                    item {
                        SmallButton(
                            modifier = adminButtonStyle.weight(1f),
                            onClick = { it.selectTheme(themesToDisplay.indexOf(theme)) },
                            colors = ButtonDefaults.buttonColors(
                                backgroundColor = when(theme.status) {
                                    ThemeStatus.IDLE -> Color.Blue
                                    ThemeStatus.SELECTED -> Color.Green
                                    ThemeStatus.DISABLED -> Color.Gray
                                },
                                contentColor = Color.White
                            )
                        ) {
                            Text(
                                text = theme.theme,
                                maxLines = 4
                            )
                        }
                    }
                }
            }
        }

        if (roundVM !is QCMViewModel || tieBreakData.value.isTieBreakOn) {
            Row {
                SmallButton(
                    modifier = adminButtonStyle.weight(1f),
                    onClick = iAdminPanel::previousQuestion
                ) {
                    Text("Previous {3}")
                }

                SmallButton(
                    modifier = adminButtonStyle.weight(1f),
                    onClick = iAdminPanel::nextQuestion
                ) {
                    Text("Next {4}")
                }
            }
        }

        var questionDisplayed = currentQuestion?.toAdminPanelDisplay() ?: "Question"
            /*remove: when (val uiState = uiState) {
            is RoundState.QCM -> if (uiState.questionState == QuizQuestionState.SCORES) {
                    uiState.questions.getOrNull(uiState.currentQuestionIndex + 1)
                } else {
                    currentQuestion
                    //uiState.questions.getOrNull(uiState.currentQuestionIndex.coerceAtLeast(0))
                }
            else -> currentQuestion
        }?.toAdminPanelDisplay() ?: "Question"*/

        /** List<ImageName, Url> */
        val urlDisplayable: MutableList<Pair<String, String>> = mutableListOf()

        Regex(GlobalConst.QUESTION_INFO_URL_REGEX).findAll(questionDisplayed).forEach { matchResult ->
            if (matchResult.groupValues.size == 3) {
                val (match, name, url) = matchResult.groupValues
                urlDisplayable.add(name to url)
                questionDisplayed = questionDisplayed.replace(match, "[${name.takeIf { it.isNotBlank() } ?: "Image"}]")
            }
        }


        Text(
            text = questionDisplayed,
            modifier = Modifier.fillMaxWidth().padding(2.dp).background(Color.Blue).padding(5.dp),
            textAlign = TextAlign.Center,
            color = Color.White,
            fontSize = 21.sp
        )

        Row {
            urlDisplayable.forEach { urlData ->
                SmallButton(
                    modifier = adminButtonStyle.weight(1f).onClick(
                        matcher = PointerMatcher.mouse(PointerButton.Secondary),
                        onClick = {
                            val desktop = Desktop.getDesktop()
                            if (Desktop.isDesktopSupported() && desktop.isSupported(Desktop.Action.BROWSE)) {
                                desktop.browse(URI(urlData.second))
                            }
                        }
                    ),
                    onClick = { iAdminPanel.displayInfoImage(urlData.second) }
                ) {
                    Text(urlData.first.takeIf { it.isNotBlank() } ?: "Image")
                }
            }
        }

        (roundVM as? QCMViewModel)?.withState { qcmVM, state ->
            val currentQuestion = currentQuestion as? QuestionM1Data ?: return@withState

            //val state = qcmVM.state.value
            Row {
                SmallButton(
                    modifier = adminButtonStyle.weight(1f),
                    onClick = qcmVM::displayNextM1Question,
                    colors = ButtonDefaults.buttonColors(
                        backgroundColor = if (state.questionState == QuizQuestionState.SCORES && !state.isPreviousQuestionDisplayed) Color.Green else Color.Blue,
                        contentColor = Color.White
                    )
                ) {
                    Text("Next (${currentQuestion?.let {(it.n) + (state.questionState != QuizQuestionState.SCORES).toInt()} ?: "-"})")
                }

                SmallButton(
                    modifier = adminButtonStyle.weight(1f),
                    onClick = { coroutineScope.launch { qcmVM.sendM1QuestionToDiscordAndStartCountdown(apiClient, soundPlayer) } },
                    colors = ButtonDefaults.buttonColors(
                        backgroundColor = if (state.questionState == QuizQuestionState.QUESTION_DISPLAYED) Color.Green else Color.Blue,
                        contentColor = Color.White
                    )
                ) {
                    Text("Start")
                }

                SmallButton(
                    modifier = adminButtonStyle.weight(1f),
                    onClick = qcmVM::displayAnswers,
                    colors = ButtonDefaults.buttonColors(
                        backgroundColor = if (state.questionState == QuizQuestionState.CORRECT_ANSWER_DISPLAYED) Color.Green else Color.Blue,
                        contentColor = Color.White
                    )
                ) {
                    Text("Answers")
                }

                SmallButton(
                    modifier = adminButtonStyle.weight(1f),
                    onClick = { qcmVM.closeM1Question(iAdminPanel::saveDataToServer) },
                    colors = ButtonDefaults.buttonColors(
                        backgroundColor = if (state.questionState == QuizQuestionState.PLAYER_ANSWERS_DISPLAYED && !state.isPreviousQuestionDisplayed) Color.Green else Color.Blue,
                        contentColor = Color.White
                    )
                ) {
                    Text("Close")
                }

                SmallButton(
                    modifier = adminButtonStyle.weight(1f),
                    onClick = qcmVM::displayM1Question,
                    colors = ButtonDefaults.buttonColors(
                        backgroundColor = if (state.questionState == QuizQuestionState.SCORES || state.questionState == QuizQuestionState.PLAYER_ANSWERS_DISPLAYED || qcmVM.state.value.isPreviousQuestionDisplayed) Color.Green else Color.Blue,
                        contentColor = Color.White
                    )
                ) {
                    Text("Display (${currentQuestion?.let {(it.n) - (state.questionState == QuizQuestionState.SCORES).toInt()} ?: "-"})")
                }
            }

            //if (currentQuestion is QuestionM1Data) {
                Row {
                    for (answer in AnswerEnum.entries) {
                        SmallButton(
                            modifier = adminButtonStyle.weight(1f),
                            onClick = { qcmVM.onAnswerRevealed(answer.answer) },
                            border = BorderStroke(5.dp, if (state.questionState == QuizQuestionState.ANSWER_CD_END || state.questionState == QuizQuestionState.CORRECT_ANSWER_DISPLAYED) Color.Green else Color.Blue),
                            colors = ButtonDefaults.buttonColors(
                                backgroundColor = Color.Blue,
                                contentColor = Color.White
                            )
                        ) {
                            Text(
                                """${answer.answer} (${state.answers.count { it.value == answer.answer }})${currentQuestion?.let { " - " + answer.getAnswerFromData(it) }}"""
                            )
                        }
                    }
                }
            //}
        }

        /*var seedingM1 by remember { mutableStateOf(listOf<Int>()) }
        if (seedingM1.isEmpty()) {
            val mSeeding = mutableListOf<Int>()
            for (k in players.indices) {
                mSeeding.add(0)
            }
            seedingM1 = mSeeding
        }*/

        //val seedingM3 = remember { mutableStateMapOf<Int, Int>() }

        val roundPlayersList = uiState.players
        val roundPlayersMap = roundPlayersList.toMap()
        /*players.mapIndexed { id, playerInfoAPI ->
            id to playerInfoAPI
        }*/

        val playersNotEliminated = roundPlayersList.filterIndexed { id, _ ->
            uiState.desksState[id] != DeskState.ELIMINATED
        }

        /*if (roundState.value == RoundGameState.M2) {
            Row {
                Text(
                    modifier = Modifier.weight(1f).align(Alignment.CenterVertically),
                    text = "Points",
                    textAlign = TextAlign.Center
                )

                SmallButton(
                    onClick = {
                        iAdminPanel.increasePointsToAdd()
                    },
                    modifier = adminButtonStyle.weight(1f)
                )  {
                    Text("+")
                }

                Text(
                    modifier = Modifier.weight(1f).align(Alignment.CenterVertically),
                    text = iAdminPanel.getPointsToAdd().toString(),
                    textAlign = TextAlign.Center
                )

                SmallButton(
                    modifier = adminButtonStyle.weight(1f),
                    onClick = {
                        iAdminPanel.decreasePointsToAdd()
                    }
                ) {
                    Text("-")
                }
            }
        }*/

        (roundVM as? ICanEliminate)?.let {
            if (!it.canEliminate()) return@let

            Row {
                SmallButton(
                    modifier = adminButtonStyle,
                    onClick = {
                        showEliminated = !showEliminated
                    }
                ) {
                    Text((if(showEliminated) "Hide" else "Show") + " eliminated")
                }

                SmallButton(
                    modifier = adminButtonStyle,
                    onClick = {
                        showBuzzer = !showBuzzer
                    }
                ) {
                    Text((if(showBuzzer) "Hide" else "Show") + " buzzes")
                }
            }
        }

        (roundVM as? IValidatePlayerAnswer)?.let {
        //if (roundState.value == RoundGameState.THE_FLOOR || roundState.value == RoundGameState.MINUTE || roundState.value == RoundGameState.M3) {
            Row {
                SmallButton(
                    modifier = adminButtonStyle.weight(1f),
                    onClick = {
                        coroutineScope.launch {
                            it.onCorrectAnswer(soundPlayer)
                        }
                        /*when (roundState) {
                            RoundGameState.THE_FLOOR -> iAdminPanel.onTheFloorCorrectAnswer()
                            RoundGameState.MINUTE -> iAdminPanel.onMinuteCorrectAnswer()
                            RoundGameState.M3 -> {
                                iAdminPanel.increasePlayerScoreM3(currentPlayerM3)
                                iAdminPanel.nextQuestion()
                            }
                            else -> {}
                        }*/
                    }
                ) {
                    Text("Correct {1}")
                }

                SmallButton(
                    modifier = adminButtonStyle.weight(1f),
                    onClick = {
                        coroutineScope.launch {
                            it.onRejectAnswer(soundPlayer)
                        }
                        /*when(roundState.value) {
                        RoundGameState.THE_FLOOR -> iAdminPanel::onTheFloorSkip
                        RoundGameState.MINUTE -> iAdminPanel::nextQuestion
                        RoundGameState.M3 -> iAdminPanel::nextQuestion
                        else -> return*/
                    }
                ) {
                    Text("Passe {2}")
                }
            }
        }

        (roundVM as? TheFloorViewModel)?.withState { theFloorVM, state ->
            TheFloorAddAndRemoveButtonPlayers(
                modifier = Modifier,
                baseScore = 1,
                getText = { _, seconds ->  "$seconds s" },
                onClick = { theFloorPlayer, seconds ->
                    coroutineScope.launch { theFloorVM.onTimerAdd(theFloorPlayer, seconds) }
                }
            )

            TheFloorAddAndRemoveButtonPlayers(
                modifier = Modifier,
                baseScore = 1,
                getText = { theFloorPlayer, score ->  "$score (=${state.playerStates.scores[theFloorPlayer]})" },
                onClick = { theFloorPlayer, score -> theFloorVM.onTheFloorEditPlayerScoreInDuel(theFloorPlayer, score) }
            )
        }

        Row {
            //seedings

            if (!roundsState.isLastRound) {
            /*if (roundState.value == RoundGameState.M1 ||
                roundState.value == RoundGameState.M2 ||
                roundState.value == RoundGameState.THE_FLOOR ||
                roundState.value == RoundGameState.MINUTE ||
                roundState.value == RoundGameState.M3) {*/
                SmallButton(
                    modifier = adminButtonStyle,
                    onClick = {
                        roundVM.initNextRound(roundsState.roundsVM)
                        /*when(roundState.value) {
                            RoundGameState.M1 -> {
                                iAdminPanel.setPlayersAfterM1(
                                    players.mapIndexed { player, data -> player to data },
                                    seedingM1.mapIndexed { player, seed -> player to seed }.toMap()
                                )
                            }
                            RoundGameState.M2 -> {
                                iAdminPanel.setPlayersAfterM2(
                                    playersNotEliminated,
                                    seedingM1.mapIndexed { player, seed -> player to seed }.toMap()
                                )
                            }
                            RoundGameState.THE_FLOOR -> {
                                playersWithId.toMap().also { playersWithId ->
                                    iAdminPanel.setPlayersAfterTheFloor(
                                        playerScoresTheFloor.map { playerTotal ->
                                            playerTotal.id to playersWithId[playerTotal.id]
                                        }.filterIsInstance<Pair<Int, PlayerInfoAPI>>() //safe case if playersWithId[it.first] == null (shouldn't happen)
                                    )
                                }
                            }
                            RoundGameState.MINUTE -> {
                                iAdminPanel.setPlayersAfterMinute(playersMinute.filterNot { desksState[it.first] == DeskState.ELIMINATED })
                            }
                            RoundGameState.M3 -> {
                                iAdminPanel.setPlayersAfterM3(playersM3, seedingM3)
                            }
                            else -> {}
                        }*/
                    }
                ) {
                    Text(
                        text = "Generate Round ${roundsState.roundsVM[roundsState.currentRoundIndex.value + 1].first}"

                            /*when(roundState.value) {
                            RoundGameState.M1 -> "Generate The Floor seeding"
                            RoundGameState.M2 -> "Generate M3 seeding"
                            RoundGameState.THE_FLOOR -> "Génerer qualifiés / repéchage"
                            RoundGameState.MINUTE -> "Ajouter les repéchés"
                            RoundGameState.M3 -> "Generate FINAL seeding"
                            else -> ""
                        }*/
                    )
                }
            }

            //TieBreak
            if (roundVM.roundData.legacyState.isTieBreakable) {
                SmallButton(
                    modifier = adminButtonStyle,
                    colors = ButtonDefaults.buttonColors(backgroundColor = if (tieBreakData.value.isTieBreakOn) Color.Green else Color.Gray, contentColor = Color.White),
                    onClick = {
                        tieBreakData.value = tieBreakData.value.copy(isTieBreakOn = !tieBreakData.value.isTieBreakOn)
                    }
                ) {
                    Text("TieBreak ${if (tieBreakData.value.isTieBreakOn) "ON" else "Off" }")
                }
            }
        }

        //Buzzers
        if (tieBreakData.value.isTieBreakOn || roundVM.roundData.legacyState == RoundGameState.M2 || roundVM.roundData.legacyState == RoundGameState.FINAL) {
            Column(Modifier.padding(4.dp).border(width = 2.dp, color = Color.Gray).padding(4.dp)) {
                Row {
                    Text(
                        modifier = Modifier.align(Alignment.CenterVertically),
                        text = "BUZZERS: "
                    )

                    Button(
                        modifier = adminButtonStyle,
                        onClick = buzzerManager::nextBuzzer
                    ) {
                        Text("NEXT")
                    }

                    Text(
                        modifier = Modifier.align(Alignment.CenterVertically),
                        text = buzzersState.playerBuzzerCurrentPosition.toString()
                    )

                    Button(
                        modifier = adminButtonStyle,
                        onClick = buzzerManager::previousBuzzer
                    ) {
                        Text("PREVIOUS")
                    }

                    Button(
                        modifier = adminButtonStyle,
                        onClick = buzzerManager::clearBuzzers
                    ) {
                        Text("CLEAR")
                    }
                }

                Column {
                    buzzersState.playerBuzzerOrder.forEach { id ->
                        if (showBuzzer || buzzersState.playerBuzzerOrder.getOrNull(buzzersState.playerBuzzerCurrentPosition) == id) {
                            Row(
                                Modifier.border(2.dp, if (buzzersState.playerBuzzerOrder.getOrNull(buzzersState.playerBuzzerCurrentPosition) == id) Color.Green else Color.Transparent)
                            ) {
                                Text(roundPlayersMap[id]?.nickname ?: "")
                            }
                        }
                    }
                }
            }
        }

        LazyColumn(
            modifier = Modifier.padding(top = 20.dp)
        ) {
            val weight1 = 0.3f
            val weight2 = 0.7f

            val playersToShow = if (roundVM !is ICanEliminate || showEliminated) {
                    roundPlayersList
                } else {
                    playersNotEliminated
            }

            /*when(roundState.value) {
                RoundGameState.Home, RoundGameState.PODIUM -> emptyList()
                RoundGameState.M1 -> playersWithId
                RoundGameState.M2 -> {
                    if (showEliminated) {
                        playersWithId
                    } else {
                        playersNotEliminated
                    }
                }
                RoundGameState.THE_FLOOR -> playersTheFloor
                RoundGameState.MINUTE -> playersMinute
                RoundGameState.M3 -> {
                    playersM3
                }
                RoundGameState.FINAL -> playersFINAL
            }*/



            itemsIndexed(playersToShow) { index, (id, player) ->
                Row(Modifier.background(if (index % 2 == 1) Color.White else Color.LightGray)) {
                    AdminPlayerTableCell(weight1, modifier = Modifier.wrapContentHeight()) {
                        Text(
                            text = player.nickname
                                + ((uiState as? RoundState.QCM)?.answers[id]?.let { " ($it)" } ?: ""),
                            maxLines = 1,
                            modifier = Modifier.weight(weight1).fillMaxHeight().align(Alignment.CenterVertically),
                            color = if(buzzersState.playerBuzzerOrder.getOrNull(buzzersState.playerBuzzerCurrentPosition) == id ||
                                (uiState as? RoundState.QCM)?.let { it.correctAnswer != null && it.answers[id] == it.correctAnswer } == true)
                                //(roundState.value == RoundGameState.M1 && answers.getOrNull(id) == correctAnswer))
                                Color.Green
                            else
                                Color.Black,
                            textAlign = TextAlign.Center
                        )
                    }
                    AdminPlayerTableCell(weight2) {
                        (roundVM as? FinalViewModel)?.withState { finalVM, state ->
                        //if (roundVM.roundData.legacyState == RoundGameState.FINAL) {
                            SmallButton(
                                modifier = adminButtonStyle.weight(1f).border(5.dp, if (state.desksState[id] == DeskState.FIRST_BUZZING) Color.Green else Color.Transparent),
                                onClick = {
                                    finalVM.increasePlayerScore(id, 2)
                                }
                            ) {
                                Text("+2")
                            }
                        }

                        (roundVM as? IUpdatePlayerScore)?.let {
                        //if (roundState.value in listOf(RoundGameState.M1, RoundGameState.M2, RoundGameState.FINAL)) {
                            SmallButton(
                                modifier = adminButtonStyle.weight(1f).border(5.dp, if (uiState.desksState[id]?.isLastBuzzing(roundVM.roundData.legacyState) == true) Color.Green else Color.Transparent),
                                onClick = {
                                    it.increasePlayerScore(id, 1)
                                    /*when (roundState.value) {
                                        RoundGameState.Home, RoundGameState.PODIUM -> {}
                                        RoundGameState.M1 -> if (stateM1 == QuizQuestionState.SCORES && !isPreviousQuestionDisplayed) iAdminPanel.increasePlayerScore(id, 1)
                                        RoundGameState.M2 -> iAdminPanel.increasePlayerScore(id)
                                        RoundGameState.THE_FLOOR, RoundGameState.MINUTE -> {}
                                        RoundGameState.M3 -> iAdminPanel.increasePlayerScoreM3(id)
                                        RoundGameState.FINAL -> iAdminPanel.increasePlayerScoreFINAL(id, 1)
                                    }*/
                                }
                            ) {
                                //Text("+${if (roundState.value == RoundGameState.M2) iAdminPanel.getPointsToAdd() else 1}")
                                Text("+1")
                            }

                            SmallButton(
                                modifier = adminButtonStyle.weight(1f),
                                onClick = {
                                    it.decreasePlayerScore(id, 1)
                                    /*when (roundState.value) {
                                        RoundGameState.Home, RoundGameState.PODIUM -> {}
                                        RoundGameState.M1 -> if (stateM1 == QuizQuestionState.SCORES && !isPreviousQuestionDisplayed) iAdminPanel.decreasePlayerScore(id, 1)
                                        RoundGameState.M2 -> iAdminPanel.decreasePlayerScore(id)
                                        RoundGameState.THE_FLOOR, RoundGameState.MINUTE -> {}
                                        RoundGameState.M3 -> iAdminPanel.decreasePlayerScoreM3(id)
                                        RoundGameState.FINAL -> iAdminPanel.decreasePlayerScoreFINAL(id, 1)
                                    }*/
                                }
                            ) {
                                //Text("-${if (roundState.value == RoundGameState.M2) iAdminPanel.getPointsToAdd() else 1}")
                                Text("-1")
                            }
                        }


                        (roundVM as? FinalViewModel)?.withState { finalVM, state ->
                            SmallButton(
                                modifier = adminButtonStyle.weight(1f),
                                onClick = {
                                    finalVM.decreasePlayerScore(id, 2)
                                }
                            ) {
                                Text("-2")
                            }
                        }

                        //ICanEliminate??
                        //if (roundState.value == RoundGameState.M2 || (TheFloorConst.CAN_ELIMINATE_IN_ROUND && roundState.value == RoundGameState.THE_FLOOR)) {

                        (roundVM as? ICanEliminate)?.let {
                            if (!it.canEliminate()) return@let

                            CompositionLocalProvider(
                                LocalMinimumInteractiveComponentEnforcement provides false,
                            ) {
                                //var checked by remember { mutableStateOf(true) }
                                Checkbox(
                                    modifier = adminCheckboxStyle.fillMaxHeight().align(Alignment.CenterVertically).weight(1f),
                                    checked = !it.isEliminate(id),
                                    colors = CheckboxDefaults.colors(checkedColor = Color.Red, uncheckedColor = Color.Red) ,
                                    onCheckedChange = { isChecked ->
                                        it.eliminatePlayer(id, !isChecked)
                                    }
                                )
                            }
                        }

                        (roundVM as? M3ViewModel)?.withState { m3VM, state ->
                            SmallButton(
                                modifier = adminButtonStyle.weight(1f),
                                onClick = {
                                    m3VM.switchState(id, iAdminPanel::saveDataToServer)
                                }
                            ) {
                                Text("GO")
                            }

                            CompositionLocalProvider(
                                LocalMinimumInteractiveComponentEnforcement provides false,
                            ) {
                                Checkbox(
                                    modifier = adminCheckboxStyle.fillMaxHeight().align(Alignment.CenterVertically).weight(1f),
                                    checked = state.desksState[id] == DeskState.ALL_BUZZ_USED,
                                    onCheckedChange = { _ ->
                                        m3VM.playerPlayed(id)
                                    }
                                )
                            }
                        }

                        //TieBreak
                        if (roundVM.roundData.legacyState.isTieBreakable && tieBreakData.value.isTieBreakOn) {
                            CompositionLocalProvider(
                                LocalMinimumInteractiveComponentEnforcement provides false,
                            ) {
                                Checkbox(
                                    modifier = adminCheckboxStyle.fillMaxHeight().align(Alignment.CenterVertically).weight(1f),
                                    colors = CheckboxDefaults.colors(uncheckedColor = Color.Green),
                                    checked = id in tieBreakData.value.players,
                                    onCheckedChange = { isChecked ->
                                        if (isChecked) {
                                            tieBreakData.value = tieBreakData.value.copy(players = tieBreakData.value.players.toMutableSet().also { it.add(id) })
                                        } else {
                                            tieBreakData.value = tieBreakData.value.copy(players = tieBreakData.value.players.toMutableSet().also { it.remove(id) })
                                        }
                                    }
                                )
                            }
                        }

                        //seeding
                        //if (roundState.value == RoundGameState.M1 || roundState.value == RoundGameState.M2 || roundState.value == RoundGameState.M3) {
                        (roundVM as? IRoundSeeding)?.let {
                            BasicTextField(
                                value = (it.seeding[id] ?: 0).toString()
                                    /*when(roundState.value) {
                                    RoundGameState.M1 -> seedingM1.getOrElse(id) { 0 }.toString()
                                    RoundGameState.M2 -> seedingM1.getOrElse(id) { 0 }.toString()
                                    RoundGameState.M3 -> seedingM3.getOrElse(id) { 0 }.toString()
                                    else -> ""
                                }*/,
                                onValueChange = { newSeed: String ->
                                    newSeed.toIntOrNull()?.let { newSeedInt ->
                                        it.setPlayerSeeding(id, newSeedInt)
                                        /*when(roundState.value) {
                                            RoundGameState.M1 -> {
                                                seedingM1 = seedingM1.toMutableList().also {
                                                    it[id] = newSeedInt
                                                }
                                            }
                                            RoundGameState.M2 -> {
                                                seedingM1 = seedingM1.toMutableList().also {
                                                    it[id] = newSeedInt
                                                }
                                            }
                                            RoundGameState.M3 -> {
                                                seedingM3[id] = newSeedInt
                                            }
                                            else -> {}
                                        }*/
                                    }
                                }
                            )
                        }

                        (roundVM as? TheFloorViewModel)?.withState { theFloorVM, state ->
                            Row(Modifier.fillMaxHeight().align(Alignment.CenterVertically).weight(1f)) {
                                Checkbox(
                                    modifier = adminCheckboxStyle.fillMaxHeight().align(Alignment.CenterVertically).weight(1f),
                                    checked = state.playerStates.player1 == id,
                                    onCheckedChange = { isChecked ->
                                        theFloorVM.onTheFloorSelectPlayer(0, id, isChecked)
                                    }
                                )

                                Checkbox(
                                    modifier = adminCheckboxStyle.fillMaxHeight().align(Alignment.CenterVertically).weight(1f),
                                    checked = state.playerStates.player2 == id,
                                    enabled = !state.isPreselectingThemes,
                                    onCheckedChange = { isChecked ->
                                        theFloorVM.onTheFloorSelectPlayer(1, id, isChecked)
                                    }
                                )
                            }

                            state.playerScores.indexOfFirst { it.id == id }.takeIf { it != -1 }?.let { playerTotalIndex ->
                                Row(Modifier.fillMaxHeight().align(Alignment.CenterVertically).weight(3f)) {
                                    state.scores.getPlayerScores(id).scores.forEach { playerScore ->
                                        Text(
                                            modifier = Modifier.fillMaxHeight().align(Alignment.CenterVertically).weight(1f),
                                            textAlign = TextAlign.Start,
                                            text = state.players.toMap()[playerScore.opponent]?.nickname +
                                                    "\n" + "theme " + (playerScore.theme + 1) +
                                                    "\n" + playerScore.timeDiff.roundDecimalPlaces(2).toString() + " p" + (playerScore.asPlayer + 1)
                                        )
                                    }
                                }

                                Text(
                                    modifier = Modifier.fillMaxHeight().align(Alignment.CenterVertically).weight(1f),
                                    textAlign = TextAlign.Center,
                                    text = (playerTotalIndex + 1).toString() +
                                            "\n" + state.scores.getPlayerScores(id).scores.joinToString(separator = " / ") { if (it.won) "W" else "L" } +
                                            "\n" + state.scores.getPlayerTotal(id).timeDiff.roundDecimalPlaces(2).toString()
                                )
                            }
                        }

                        /*if (roundState.value == RoundGameState.MINUTE) {
                            Row {
                                SmallButton(
                                    modifier = adminButtonStyle.weight(1f),
                                    onClick = { iAdminPanel.onTimerAdd(id, 1) }
                                ) {
                                    Text("+ 1s")
                                }

                                SmallButton(
                                    modifier = adminButtonStyle.weight(1f),
                                    onClick = { iAdminPanel.onTimerAdd(id, -1) }
                                ) {
                                    Text("- 1 s")
                                }

                                SmallButton(
                                    modifier = adminButtonStyle.weight(1f),
                                    onClick = { iAdminPanel.onMinuteSelectPlayer(id) }
                                ) {
                                    Text("Select")
                                }
                            }
                        }*/
                    }
                }
            }


            (roundVM as? TheFloorViewModel)?.let {
                item { it.withState { theFloorVM, state ->
                    Row {
                        Row(
                            Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = "Preselect?")

                            Checkbox(
                                modifier = adminCheckboxStyle,
                                checked = state.isPreselectingThemes,
                                onCheckedChange = { isChecked ->
                                    theFloorVM.setPreselectingMode(isChecked)
                                }
                            )
                        }
                        SmallButton(
                            modifier = adminButtonStyle.weight(1f),
                            onClick = theFloorVM::theFloorSwitchToDuel
                        ) {
                            Text("GO DUEL")
                        }

                        SmallButton(
                            modifier = adminButtonStyle.weight(1f),
                            onClick = theFloorVM::theFloorSwitchState
                        ) {
                            Text("SWITCH")
                        }

                        SmallButton(
                            modifier = adminButtonStyle.weight(1f),
                            onClick = {
                                if (state.playerStates.player1 != null && state.playerStates.player2 != null) {
                                    theFloorVM.onTheFloorAddScore(
                                        state.playerStates.player1,
                                        state.playerStates.player2,
                                        soundPlayer,
                                        iAdminPanel::saveDataToServer
                                    )
                                }
                            }
                        ) {
                            Text("SAVE ROUND")
                        }

                        SmallButton(
                            modifier = adminButtonStyle.weight(1f),
                            onClick = {
                                if (state.playerStates.player1 != null && state.playerStates.player2 != null) {
                                    theFloorVM.onTheFloorDeleteDuel(
                                        state.playerStates.player1,
                                        state.playerStates.player2
                                    )
                                }
                            }
                        ) {
                            Text("DEL ROUND")
                        }
                    }
                }}
            }
        }
    }
}

@Composable
fun RowScope.AdminPlayerTableCell(weight: Float, modifier: Modifier = Modifier, function: @Composable RowScope.() -> Unit) {
    Row(modifier = modifier.weight(weight)) {
        function()
    }
}
