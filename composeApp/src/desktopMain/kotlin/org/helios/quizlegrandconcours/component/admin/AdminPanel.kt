package org.helios.quizlegrandconcours.component.admin

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.*
import androidx.compose.runtime.*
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
import korlibs.time.milliseconds
import org.helios.quizlegrandconcours.buzzer.BuzzerManager
import org.helios.quizlegrandconcours.adminactions.IAdminAction
import org.helios.quizlegrandconcours.component.AnswerEnum
import org.helios.quizlegrandconcours.component.DeskState
import org.helios.quizlegrandconcours.component.SmallButton
import org.helios.quizlegrandconcours.component.ThemeStatus
import org.helios.quizlegrandconcours.component.conditionalColors
import org.helios.quizlegrandconcours.component.theFloor.TheFloorAddAndRemoveButtonPlayers
import org.helios.quizlegrandconcours.model.*
import org.helios.quizlegrandconcours.model.round.Round
import org.helios.quizlegrandconcours.model.round.RoundState
import org.helios.quizlegrandconcours.model.round.RoundsUIState
import org.helios.quizlegrandconcours.rounds.qcm.QCMQuestionState
import org.helios.quizlegrandconcours.rounds.splash.SplashConst
import org.helios.quizlegrandconcours.rounds.theFloor.TheFloorScore.getPlayerScores
import org.helios.quizlegrandconcours.rounds.theFloor.TheFloorScore.getPlayerTotal
import org.helios.quizlegrandconcours.util.GlobalConst
import org.helios.quizlegrandconcours.util.SoundPlayer
import org.helios.quizlegrandconcours.viewmodel.WinningPointsViewModel
import org.helios.quizlegrandconcours.viewmodel.GameViewModel
import org.helios.quizlegrandconcours.viewmodel.ThemeRushViewModel
import org.helios.quizlegrandconcours.viewmodel.MinuteViewModel
import org.helios.quizlegrandconcours.viewmodel.feature.IRoundSeeding
import org.helios.quizlegrandconcours.viewmodel.feature.IUpdatePlayerScore
import org.helios.quizlegrandconcours.viewmodel.QCMViewModel
import org.helios.quizlegrandconcours.viewmodel.RoundViewModel
import org.helios.quizlegrandconcours.viewmodel.SplashViewModel
import org.helios.quizlegrandconcours.viewmodel.TheFloorViewModel
import org.helios.quizlegrandconcours.viewmodel.feature.IBuzzerRound
import org.helios.quizlegrandconcours.viewmodel.feature.ICanEliminate
import org.helios.quizlegrandconcours.viewmodel.feature.IChangeQuestion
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
    roundsState: RoundsUIState,
    gameViewModel : GameViewModel,
    buzzerManager: BuzzerManager,
    soundPlayer: SoundPlayer,
    apiClient: HttpClient
) {
    val coroutineScope = rememberCoroutineScope()

    val currentRoundIndex by roundsState.currentRoundIndex.collectAsState()
    val roundWithTag by derivedStateOf { roundsState.roundsVM[currentRoundIndex] }
    val roundVM: RoundViewModel<out Round, out RoundState> by derivedStateOf { roundWithTag.second }

    var showEliminated by remember { mutableStateOf(true) }
    var showBuzzer by remember { mutableStateOf(true) }

    val uiState by roundVM.state.collectAsState()
    val gameState by gameViewModel.uiState.collectAsState()
    val playersData by derivedStateOf { gameState.playersData }
    val buzzersState by buzzerManager.state.collectAsState()

    val currentQuestion: IQuestionData? = if (gameState.tieBreakData.isTieBreakOn) {
        gameState.questionsBonus.getOrNull(gameState.tieBreakData.currentQuestion)
    } else {
        when (val uiState = uiState) {
            is RoundState.Home, is RoundState.Podium -> null
            is RoundState.QCM -> if (uiState.questionState == QCMQuestionState.SCORES) {
                uiState.questions.getOrNull(uiState.currentQuestionIndex + 1)
            } else {
                uiState.currentQuestion
            }

            is RoundState.TheFloor -> uiState.currentQuestion
            is RoundState.Splash -> uiState.currentQuestion
            is RoundState.Minute -> uiState.currentQuestion
            is RoundState.ThemeRush -> uiState.currentQuestion
            is RoundState.WinningPoints -> uiState.currentQuestion
            is RoundState.LosingPoints -> uiState.currentQuestion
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
            for ((roundTag, _) in roundsState.roundsVM) {
                SmallButton(
                    modifier = adminButtonStyle.weight(1f),
                    onClick = {
                        when ((roundVM as? QCMViewModel)?.state?.value?.questionState) {
                            QCMQuestionState.SCORES,
                            QCMQuestionState.PLAYER_ANSWERS_DISPLAYED,
                            QCMQuestionState.QUESTION_DISPLAYED,
                            null -> {
                                if (roundVM is TimerManager && (roundVM as TimerManager).timerState == TimerState.START) {
                                    return@SmallButton
                                }
                                iAdminPanel.changeRound(roundTag)
                            }

                            QCMQuestionState.QUESTION_CD,
                            QCMQuestionState.ANSWER_CD_END,
                            QCMQuestionState.CORRECT_ANSWER_DISPLAYED -> {}
                        }
                    },
                    colors = ButtonDefaults.conditionalColors(roundWithTag.first == roundTag),
                ) {
                    Text(roundTag)
                }
            }
        }

        (roundVM as? TimerManager)?.let {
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

        (roundVM as? IThemeRound)?.let { roundVM ->
            val themesToDisplay: List<ITheme> = roundVM.getThemes()

            LazyVerticalGrid(
                columns = GridCells.Fixed(4)
            ) {
                for (theme in themesToDisplay) {
                    item {
                        SmallButton(
                            modifier = adminButtonStyle.weight(1f),
                            onClick = { roundVM.selectTheme(themesToDisplay.indexOf(theme)) },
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

            SmallButton(
                modifier = adminButtonStyle,
                colors = ButtonDefaults.buttonColors(
                    backgroundColor = if (roundVM.areThemesRevealed) Color.Gray else Color.Green
                ),
                onClick = { roundVM.revealThemes() }
            ) {
                Text("Show themes")
            }
        }

        if (roundVM is IChangeQuestion || gameState.tieBreakData.isTieBreakOn) {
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
            currentQuestion?.questionRes?.let { file ->
                SmallButton(
                    modifier = adminButtonStyle.weight(1f),
                    onClick = {
                        gameViewModel.setDisplayFile(file)
                    }
                ) {
                    Text("IMAGE")
                }
            }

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
            val currentQuestion = currentQuestion as? QuestionQCMData ?: return@withState

            Row {
                SmallButton(
                    modifier = adminButtonStyle.weight(1f),
                    onClick = qcmVM::displayNextQuestion,
                    colors = ButtonDefaults.conditionalColors(state.questionState == QCMQuestionState.SCORES && !state.isPreviousQuestionDisplayed)
                ) {
                    Text("Next (${(currentQuestion.n) + (state.questionState != QCMQuestionState.SCORES).toInt()})")
                }

                SmallButton(
                    modifier = adminButtonStyle.weight(1f),
                    onClick = { coroutineScope.launch { qcmVM.sendQuestionToDiscordAndStartCountdown(apiClient, soundPlayer, iAdminPanel::saveDataToServer) } },
                    colors = ButtonDefaults.conditionalColors(state.questionState == QCMQuestionState.QUESTION_DISPLAYED)
                ) {
                    Text("Start")
                }

                SmallButton(
                    modifier = adminButtonStyle.weight(1f),
                    onClick = qcmVM::displayAnswers,
                    colors = ButtonDefaults.conditionalColors(state.questionState == QCMQuestionState.CORRECT_ANSWER_DISPLAYED)
                ) {
                    Text("Answers")
                }

                SmallButton(
                    modifier = adminButtonStyle.weight(1f),
                    onClick = { qcmVM.closeQCMQuestion(iAdminPanel::saveDataToServer) },
                    colors = ButtonDefaults.conditionalColors(state.questionState == QCMQuestionState.PLAYER_ANSWERS_DISPLAYED && !state.isPreviousQuestionDisplayed)
                ) {
                    Text("Close")
                }

                SmallButton(
                    modifier = adminButtonStyle.weight(1f),
                    onClick = qcmVM::displayQuestion,
                    colors = ButtonDefaults.conditionalColors(state.questionState == QCMQuestionState.SCORES || state.questionState == QCMQuestionState.PLAYER_ANSWERS_DISPLAYED || qcmVM.state.value.isPreviousQuestionDisplayed)
                ) {
                    Text("Display (${(currentQuestion.n) - (state.questionState == QCMQuestionState.SCORES).toInt()}")
                }
            }

            Row {
                for (answer in AnswerEnum.entries) {
                    SmallButton(
                        modifier = adminButtonStyle.weight(1f),
                        onClick = { qcmVM.onAnswerRevealed(answer.answer) },
                        border = BorderStroke(5.dp, if (state.questionState == QCMQuestionState.ANSWER_CD_END || state.questionState == QCMQuestionState.CORRECT_ANSWER_DISPLAYED) Color.Green else Color.Blue)
                    ) {
                        Text(
                            """${answer.answer} (${state.answers.count { it.value.answer == answer.answer }})${" - " + answer.getAnswerFromData(currentQuestion)}"""
                        )
                    }
                }
            }
        }

        val roundPlayersList = uiState.players

        val playersNotEliminated = roundPlayersList.filterIndexed { id, _ ->
            uiState.desksState[id] != DeskState.ELIMINATED
        }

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
            Row {
                SmallButton(
                    modifier = adminButtonStyle.weight(1f),
                    onClick = {
                        coroutineScope.launch {
                            it.onCorrectAnswer(soundPlayer, iAdminPanel::saveDataToServer)
                        }
                    }
                ) {
                    Text("Correct {1}")
                }

                SmallButton(
                    modifier = adminButtonStyle.weight(1f),
                    onClick = {
                        coroutineScope.launch {
                            it.onRejectAnswer(soundPlayer, iAdminPanel::saveDataToServer)
                        }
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

        (roundVM as? SplashViewModel)?.withState { splashVM, state ->
            var splashResetModeOn by remember { mutableStateOf(false) }

            Row {
                state.teams.forEach { team ->
                    SmallButton(
                        modifier = adminButtonStyle.weight(1f),
                        colors = ButtonDefaults.conditionalColors(team.type == state.currentTeam),
                        onClick = { splashVM.selectTeam(team) }
                    ) {
                        Text("Team ${team.type.name}")
                    }
                }
                SmallButton(
                    modifier = adminButtonStyle.weight(1f),
                    colors = ButtonDefaults.conditionalColors(state.currentTeam == null),
                    onClick = { splashVM.selectTeam(null) }
                ) {
                    Text("NONE")
                }
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(SplashConst.GRID_SIZE)
            ) {
                itemsIndexed(state.questions) { index, question ->
                    SmallButton(
                        modifier = adminButtonStyle.weight(1f),
                        colors = ButtonDefaults.conditionalColors( question.n == state.currentQuestion?.n),
                        onClick = {
                            if (splashResetModeOn) {
                                splashVM.resetQuestion(index)
                            } else {
                                splashVM.selectQuestion(index)
                            }
                        }
                    ) {
                        Text(question.theme)
                    }
                }
            }

            Row {
                SmallButton(
                    modifier = adminButtonStyle.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        backgroundColor = if (splashResetModeOn) Color.Red else Color.Gray
                    ),
                    onClick = { splashResetModeOn = !splashResetModeOn }
                ) {
                    Text("Reset")
                }

                SmallButton(
                    modifier = adminButtonStyle.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        backgroundColor = if (state.areTeamsRevealed) Color.Gray else Color.Green
                    ),
                    onClick = { splashVM.revealTeams() }
                ) {
                    Text("Show teams")
                }

                SmallButton(
                    modifier = adminButtonStyle.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        backgroundColor = if (state.areThemesRevealed) Color.Gray else Color.Green
                    ),
                    onClick = { splashVM.revealThemes() }
                ) {
                    Text("Show themes")
                }
            }
        }

        Row {
            //generate round
            if (!roundsState.isLastRound) {
                val nextRound = roundsState.roundsVM[roundsState.currentRoundIndex.value + 1]

                SmallButton(
                    modifier = adminButtonStyle,
                    onClick = {
                        iAdminPanel.initNextRound(nextRound.second)
                        //roundVM.initNextRound(roundsState.roundsVM)
                    }
                ) {
                    Text(
                        text = "Generate Round ${nextRound.first}"
                    )
                }
            }

            //TieBreak
            if (roundVM.roundData.legacyState.isTieBreakable) {
                SmallButton(
                    modifier = adminButtonStyle,
                    colors = ButtonDefaults.buttonColors(backgroundColor = if (gameState.tieBreakData.isTieBreakOn) Color.Green else Color.Gray, contentColor = Color.White),
                    onClick = {
                        gameViewModel.setTieBreak(!gameState.tieBreakData.isTieBreakOn)
                    }
                ) {
                    Text("TieBreak ${if (gameState.tieBreakData.isTieBreakOn) "ON" else "Off" }")
                }
            }
        }

        //Buzzers
        if (gameState.tieBreakData.isTieBreakOn || roundVM is IBuzzerRound) {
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
                                Text(playersData[id]?.nickname ?: "")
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

            itemsIndexed(playersToShow) { index, id ->
                Row(Modifier.background(if (index % 2 == 1) Color.White else Color.LightGray)) {
                    AdminPlayerTableCell(weight1, modifier = Modifier.wrapContentHeight()) {
                        Text(
                            text = playersData[id]?.nickname +
                                    ((uiState as? RoundState.QCM)?.let { qcmState ->
                                        val answer = qcmState.answers[id]
                                        " (${answer?.answer ?: '-'})" +
                                                "\n(${answer?.time?.milliseconds?.seconds ?: '-'} / ${qcmState.times[id]?.milliseconds?.seconds ?: '-'})"
                                    } ?: ""),
                            maxLines = 2,
                            modifier = Modifier.weight(weight1).fillMaxHeight().align(Alignment.CenterVertically),
                            color = when {
                                buzzersState.playerBuzzerOrder.getOrNull(buzzersState.playerBuzzerCurrentPosition) == id -> Color.Green
                                uiState is RoundState.QCM -> {
                                    val qcmState = (uiState as RoundState.QCM)
                                    val answer = qcmState.answers[id]
                                    if(qcmState.correctAnswer != null && answer?.answer == qcmState.correctAnswer) {
                                        if (answer.time == qcmState.answers.minOf { it.value.time }) {
                                            Color.Blue
                                        } else {
                                            Color.Green
                                        }
                                    } else {
                                        Color.Red
                                    }
                                }
                                else -> Color.Black
                            },
                            textAlign = TextAlign.Center
                        )
                    }
                    AdminPlayerTableCell(weight2) {
                        (roundVM as? WinningPointsViewModel)?.withState { winningPointsVM, state ->
                            SmallButton(
                                modifier = adminButtonStyle.weight(1f).border(5.dp, if (state.desksState[id] == DeskState.FIRST_BUZZING) Color.Green else Color.Transparent),
                                onClick = {
                                    winningPointsVM.increasePlayerScore(id, 2)
                                }
                            ) {
                                Text("+2")
                            }
                        }

                        (roundVM as? IUpdatePlayerScore)?.let {
                            SmallButton(
                                modifier = adminButtonStyle.weight(1f).border(5.dp, if (uiState.desksState[id]?.isLastBuzzing(roundVM.roundData.legacyState) == true) Color.Green else Color.Transparent),
                                onClick = {
                                    it.increasePlayerScore(id, 1)
                                }
                            ) {
                                Text("+1")
                            }

                            SmallButton(
                                modifier = adminButtonStyle.weight(1f),
                                onClick = {
                                    it.decreasePlayerScore(id, 1)
                                }
                            ) {
                                Text("-1")
                            }
                        }


                        (roundVM as? WinningPointsViewModel)?.withState { winningPointsVM, _ ->
                            SmallButton(
                                modifier = adminButtonStyle.weight(1f),
                                onClick = {
                                    winningPointsVM.decreasePlayerScore(id, 2)
                                }
                            ) {
                                Text("-2")
                            }
                        }

                        (roundVM as? ICanEliminate)?.let {
                            if (!it.canEliminate()) return@let

                            CompositionLocalProvider(
                                LocalMinimumInteractiveComponentEnforcement provides false,
                            ) {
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

                        (roundVM as? ThemeRushViewModel)?.withState { themeRushVM, state ->
                            SmallButton(
                                modifier = adminButtonStyle.weight(1f),
                                onClick = {
                                    themeRushVM.switchState(id, iAdminPanel::saveDataToServer)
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
                                        themeRushVM.playerPlayed(id)
                                    }
                                )
                            }
                        }

                        //TieBreak
                        if (roundVM.roundData.legacyState.isTieBreakable && gameState.tieBreakData.isTieBreakOn) {
                            CompositionLocalProvider(
                                LocalMinimumInteractiveComponentEnforcement provides false,
                            ) {
                                Checkbox(
                                    modifier = adminCheckboxStyle.fillMaxHeight().align(Alignment.CenterVertically).weight(1f),
                                    colors = CheckboxDefaults.colors(uncheckedColor = Color.Green),
                                    checked = id in gameState.tieBreakData.players,
                                    onCheckedChange = { isChecked ->
                                        if (isChecked) {
                                            gameViewModel.addTieBreakPlayer(id)
                                        } else {
                                            gameViewModel.removeTieBreakPlayer(id)
                                        }
                                    }
                                )
                            }
                        }

                        //seeding
                        (roundVM as? IRoundSeeding)?.let {
                            BasicTextField(
                                value = (it.seeding[id] ?: 0).toString(),
                                onValueChange = { newSeed: String ->
                                    newSeed.toIntOrNull()?.let { newSeedInt ->
                                        it.setPlayerSeeding(id, newSeedInt)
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
                                            text = playersData[playerScore.opponent]?.nickname +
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

                        (roundVM as? MinuteViewModel)?.let {
                            Row {
                                SmallButton(
                                    modifier = adminButtonStyle.weight(1f),
                                    onClick = { it.onTimerAdd(id, 1) }
                                ) {
                                    Text("+ 1s")
                                }

                                SmallButton(
                                    modifier = adminButtonStyle.weight(1f),
                                    onClick = { it.onTimerAdd(id, -1) }
                                ) {
                                    Text("- 1 s")
                                }

                                SmallButton(
                                    modifier = adminButtonStyle.weight(1f),
                                    onClick = { it.onMinuteSelectPlayer(id) }
                                ) {
                                    Text("Select")
                                }
                            }
                        }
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
