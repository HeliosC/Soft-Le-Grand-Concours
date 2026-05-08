package org.helios.quizlegrandconcours.rounds.theFloor

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.helios.quizlegrandconcours.adminactions.IChangeUserName
import org.helios.quizlegrandconcours.adminactions.IDeskButtonHeightChange
import org.helios.quizlegrandconcours.api.PlayerInfoAPI
import org.helios.quizlegrandconcours.component.*
import org.helios.quizlegrandconcours.component.stopwatch.StopWatch
import org.helios.quizlegrandconcours.component.stopwatch.stopwatchPlayer
import org.helios.quizlegrandconcours.icons.TheFloorDuelLayout
import org.helios.quizlegrandconcours.icons.getTheFloorDuelClueLayout
import org.helios.quizlegrandconcours.icons.getTheFloorDuelLayout
import org.helios.quizlegrandconcours.model.*
import org.helios.quizlegrandconcours.model.round.RoundGameState
import org.helios.quizlegrandconcours.rounds.qcm.QCMQuestionState
import org.helios.quizlegrandconcours.rounds.theFloor.TheFloorScore.getPlayerTotal
import org.helios.quizlegrandconcours.util.ColorUtil
import org.helios.quizlegrandconcours.util.ListUtil.splitIndexed
import org.helios.quizlegrandconcours.util.repeatElementHorizontally
import org.helios.quizlegrandconcours.util.verticalGrid2Layers
import org.helios.quizlegrandconcours.viewmodel.TheFloorViewModel
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.ui.tooling.preview.Preview
import quizlegrandconcours.composeapp.generated.resources.BD_Cartoon_Shout
import quizlegrandconcours.composeapp.generated.resources.Raleway_Bold
import quizlegrandconcours.composeapp.generated.resources.Res
import kotlin.collections.get


@Composable
@Preview
fun TheFloorRoundScreen(
    viewModel: TheFloorViewModel,
    playersData: Map<Int, PlayerInfoAPI>,
    playerVoiceState: Map<Int, Boolean>,
    deskButtonHeight: Int,
    deskButtonHeightChange: IDeskButtonHeightChange,
    deskHeightUpdate: Boolean,
    iChangeUsername: IChangeUserName
) {
    val uiState by viewModel.state.collectAsState()

    val currentThemeIndex = uiState.themes.singleOrNull { it.status == ThemeStatus.SELECTED }?.let {
        uiState.themes.indexOf(it)
    }
    val currentTheme = currentThemeIndex?.let { uiState.themes[currentThemeIndex] }

    val currentQuestion = currentTheme?.currentQuestion

    var isTransitioning by remember { mutableStateOf(false) }
    isTransitioning = uiState.state == StateTheFloor.DUEL

    val duelTransitionProgress by animateFloatAsState(
        targetValue = if (isTransitioning) 1f else 0f,
        animationSpec = tween(durationMillis = TheFloorConst.ANIM_DURATION, easing = LinearEasing)
    )

    val getDesk: @Composable (nDesk: Int, modifier: Modifier) -> Unit = { nDesk, modifier ->
        if (nDesk <= uiState.players.lastIndex) {
            val id = uiState.players[nDesk]

            Desk(
                modifier = modifier.wrapContentHeight(),
                id = id,
                score = uiState.scores.getPlayerTotal(id).wins,
                answer = null,
                onScoreChangedOnDesk = object : OnScoreChangeOnDesk {
                    override fun onScoreIncrease(id: Int) {}
                    override fun onScoreDecrease(id: Int) {}
                },
                gameState = QCMQuestionState.SCORES,
                player = playersData[id],
                deskState = uiState.desksState[id] ?: DeskState.IDLE,
                iChangeUsername = iChangeUsername,
                deskButtonHeight = deskButtonHeight,
                deskButtonHeightChange = deskButtonHeightChange,
                deskHeightUpdate = deskHeightUpdate,
                isSpeaking = playerVoiceState[nDesk] ?: false
            )
        }
    }

    MaterialTheme {
        Box(Modifier.fillMaxSize()) {
            /** OVERVIEW */
            Column(Modifier.fillMaxSize()
                .drawWithCache {
                    val path = Path().apply {
                        val radius = duelTransitionProgress * size.maxDimension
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
            ) {
                Spacer(Modifier.weight(0.23f))

                LazyHorizontalGrid(
                    modifier = Modifier.weight(0.23f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalArrangement = Arrangement.SpaceEvenly,
                    rows = GridCells.Fixed(3)//uiState.themes.size / 4)
                ) {
                    val themes: MutableList<ThemeTheFloor?> = uiState.themes.toMutableList().map { it }.toMutableList() //).also { it.add(8, null) }
                    themes.add(8, null)
                    val themesMirrored = mutableListOf<ThemeTheFloor?>().also {
                        for (column in 0 until 4) {
                            for (row in 0 until 3) {
                                it.add(themes.getOrNull(column + row * 4))
                            }
                        }
                    }
                    themesMirrored.forEach { theme ->
                        item {
                            if (theme == null) {
                                Box(Modifier)
                                return@item
                            }
                            ThemeButton(
                                theme = theme,
                                widthRatio = 4.7f,
                                textUnit = 18.sp,
                                onClick = { viewModel.selectTheme(uiState.themes.indexOf(theme)) },
                                modifier = Modifier
                            ) {
                                val fontPlayers = FontFamily(Font(Res.font.Raleway_Bold))
                                val stylePlayers = TextStyle(
                                    fontFamily = fontPlayers,
                                    fontSize = 14.sp,
                                    color = Color.Black
                                )
                                val modifierPlayers: Modifier.() -> Modifier = {
                                    this then Modifier.background(color = TheFloorDuelLayout.theFloorBackground, CircleShape)
                                        .border(1.dp, Color.Black, CircleShape)
                                        .padding(4.dp)
                                }

                                theme.players.getOrNull(0)?.let { player1 ->
                                    Text(
                                        modifier = Modifier.modifierPlayers().align(Alignment.BottomStart),
                                        text = playersData[player1]?.nickname ?: "",
                                        style = stylePlayers
                                    )
                                }

                                theme.players.getOrNull(1)?.let { player2 ->
                                    Text(
                                        modifier = Modifier.modifierPlayers().align(Alignment.BottomEnd),
                                        text = playersData[player2]?.nickname ?: "",
                                        style = stylePlayers
                                    )
                                }
                            }
                        }
                    }
                }

                Box(Modifier.weight(0.52f)) {
                    val elementWeight = 0.55f
                    val offset = 0.449f

                    uiState.players.splitIndexed(*RoundGameState.THE_FLOOR.playerRows).forEachIndexed { rowIndex, playersRow ->
                        verticalGrid2Layers(rowIndex, elementWeight = elementWeight, offset = offset) {
                            repeatElementHorizontally(playersRow.size + if (rowIndex == 1) 1 else 0, RoundGameState.THE_FLOOR.playerRows.max() + 1) { indexInRow ->
                                //empty space in the middle of the bottom line
                                if (rowIndex == 1 && indexInRow == (playersRow.size / 2)) {
                                    Spacer(Modifier.weight(1f))
                                }

                                if (indexInRow < playersRow.size) {
                                    getDesk(playersRow[indexInRow].index, deskModifier.weight(1f))
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.weight(0.02f))
            }


            /** DUEL */
            Box(Modifier.fillMaxSize()
                .drawWithCache {
                    val path = Path().apply {
                        val radius = duelTransitionProgress * size.maxDimension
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
                }
            ) {

                //Pupitres
                Column(Modifier.fillMaxSize()) {
                    Row(Modifier.weight(975.01f + 75.96f).fillMaxWidth()) {
                        Box(Modifier.weight(296.3f).fillMaxSize().border(color = Color.Transparent, width = 1.dp)) {
                            uiState.players.indexOfFirst { it == uiState.playerStates.player1 }.takeIf { it != -1 }
                                ?.let { getDesk(it, Modifier.fillMaxHeight(0.29f * (975.01f + 75.96f)/1080).align(Alignment.BottomCenter)) }
                        }

                        Spacer(Modifier.weight(1920 - 2 * 296.3f))

                        Box(Modifier.weight(296.3f).fillMaxSize().border(color = Color.Transparent, width = 1.dp)){
                            uiState.players.indexOfFirst { it == uiState.playerStates.player2 }.takeIf { it != -1 }
                                ?.let { getDesk(it, Modifier.fillMaxHeight(0.29f * (975.01f + 75.96f)/1080).align(Alignment.BottomCenter)) }
                        }
                    }

                    Spacer(Modifier.weight(1080f - 975.01f - 75.96f))
                }

                fun playerTextColor(playerState: TheFloorPlayerState) = when (playerState) {
                    TheFloorPlayerState.IDLE -> Color.Black
                    TheFloorPlayerState.ANSWERING -> Color.Black
                    TheFloorPlayerState.ANSWERED -> Color.White
                    TheFloorPlayerState.BLOCKED -> Color.White
                    TheFloorPlayerState.WAITING -> ColorUtil.applyBlackFilter(Color.White, 0.6f)
                }

                fun playerTextBackgroundColor(playerState: TheFloorPlayerState) = when (playerState) {
                    TheFloorPlayerState.IDLE -> Color.White
                    TheFloorPlayerState.ANSWERING -> Color.White
                    TheFloorPlayerState.ANSWERED -> DeskState.CORRECT_ANSWER.color
                    TheFloorPlayerState.BLOCKED -> DeskState.WRONG_ANSWER.color
                    TheFloorPlayerState.WAITING -> ColorUtil.applyBlackFilter(Color.White, 0.4f)
                }

                Image(
                    modifier = Modifier.fillMaxSize(),
                    imageVector = getTheFloorDuelLayout(playerTextBackgroundColor(uiState.playerStates.player1state), playerTextBackgroundColor(uiState.playerStates.player2state)),
                    contentDescription = null
                )

                val textFont = FontFamily(Font(Res.font.Raleway_Bold))
                val scoreFont = FontFamily(Font(Res.font.BD_Cartoon_Shout))

                val textStyle = TextStyle(
                    fontFamily = textFont,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = Color.Black
                )

                val imageToDisplay: TheFloorQuestionType? = when(uiState.timerState) {
                    TimerState.IDLE, TimerState.PAUSE -> null
                    TimerState.START, TimerState.END ->
                        if (uiState.playerStates.shouldDisplayAnswer) {
                            currentQuestion?.imageAnswer ?: currentQuestion?.imageQuestion
                        } else {
                            currentQuestion?.imageQuestion
                        }
                }

                Column(
                    Modifier.fillMaxSize(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Spacer(Modifier.weight(261.78f))

                    //Image + Clue (floating)
                    Box(Modifier.weight(873.9f - 261.8f).fillMaxWidth(1024.47f/1920).border(color = Color.Transparent, width = 1.dp)) {
                        //Image
                        Box(Modifier.aspectRatio(16/9f, matchHeightConstraintsFirst = false).padding(8.dp).fillMaxSize().align(Alignment.TopCenter)
                            .border(color = Color.Transparent, width = 1.dp)) {

                            imageToDisplay?.let {
                                when (imageToDisplay) {
                                    is TheFloorQuestionType.Image -> {
                                        Image(
                                            modifier = Modifier.fillMaxSize(),
                                            painter = BitmapPainter(imageToDisplay.bitmap),
                                            contentDescription = ""
                                        )
                                    }

                                    is TheFloorQuestionType.Text -> {
                                        Text(
                                            modifier = Modifier.fillMaxWidth().align(Alignment.Center),
                                            text = imageToDisplay.question,
                                            style = textStyle,
                                            fontSize = 75.sp
                                        )
                                    }
                                }
                            }
                        }

                        //Clue
                        currentQuestion?.takeIf { imageToDisplay != null }?.clue?.let { clue ->
                            Box(Modifier.fillMaxHeight(79.96f / (873.9f - 261.8f)).fillMaxWidth(842f/1024.47f).align(Alignment.BottomCenter).border(color = Color.Transparent, width = 1.dp)) {
                                Image(
                                    modifier = Modifier.fillMaxSize(1f).align(Alignment.Center),
                                    imageVector = getTheFloorDuelClueLayout(),
                                    contentDescription = null
                                )

                                Text(
                                    modifier = Modifier.fillMaxWidth().align(Alignment.Center),
                                    text = clue,
                                    style = textStyle,
                                    fontSize = 40.sp
                                )
                            }
                        }
                    }

                    Spacer(Modifier.weight(898.8f - 261.78f - (873.9f - 261.8f)))

                    //Players / timers / answers
                    Column(Modifier.weight(975.01f - 898.8f + 75.96f).fillMaxWidth(1 - 2*296.3f/1920).border(color = Color.Transparent, width = 1.dp)) {

                        //Players / Theme
                        Row(
                            Modifier.weight(975.01f - 898.8f).fillMaxSize().border(color = Color.Transparent, width = 1.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            //Player 1
                            Box(Modifier.weight(236f).fillMaxHeight(54.4f/75.96f).border(color = Color.Transparent, width = 1.dp)) {
                                Text(
                                    modifier = Modifier.fillMaxWidth().align(Alignment.Center),
                                    text = playersData[uiState.playerStates.player1]?.nickname ?: "",
                                    color = playerTextColor(uiState.playerStates.player1state),
                                    style = textStyle,
                                    fontSize = 30.sp
                                )
                            }

                            //Theme
                            Box(Modifier.weight(855f).fillMaxSize().border(color = Color.Transparent, width = 1.dp)) {
                                Text(
                                    modifier = Modifier.fillMaxWidth().align(Alignment.Center),
                                    text = currentTheme?.theme ?: "",
                                    style = textStyle,
                                    fontSize = 45.sp
                                )
                            }

                            //Player2
                            Box(Modifier.weight(236f).fillMaxHeight(54.4f/75.96f).border(color = Color.Transparent, width = 1.dp)) {
                                Text(
                                    modifier = Modifier.fillMaxWidth().align(Alignment.Center),
                                    text = playersData[uiState.playerStates.player2]?.nickname ?: "",
                                    color = playerTextColor(uiState.playerStates.player2state),
                                    style = textStyle,
                                    fontSize = 30.sp
                                )
                            }
                        }

                        //Timers / answer
                        Row(Modifier.weight(75.96f).fillMaxSize().border(color = Color.Transparent, width = 1.dp)) {
                            val getPlayerStopwatch: @Composable BoxScope.(
                                playerState: TheFloorPlayerState,
                                stopwatch: StopWatch
                            ) -> Unit = { playerState, stopwatch ->
                                stopwatchPlayer(
                                    modifier = Modifier.align(Alignment.Center),
                                    stopwatch = stopwatch,
                                    state = when (uiState.timerState) {
                                        TimerState.IDLE -> uiState.timerState
                                        TimerState.START ->
                                            if (playerState in listOf(
                                                    TheFloorPlayerState.ANSWERING,
                                                    TheFloorPlayerState.BLOCKED
                                                )
                                            )
                                                TimerState.START
                                            else
                                                TimerState.PAUSE

                                        TimerState.PAUSE -> uiState.timerState
                                        TimerState.END -> uiState.timerState
                                    }
                                ) {
                                    Text(
                                        text = stopwatch.formattedTime,
                                        color = playerTextColor(playerState),
                                        textAlign = TextAlign.Center,
                                        fontFamily = scoreFont,
                                        fontSize = 46.sp
                                    )
                                }
                            }

                            //Time player 1
                            Box(Modifier.weight(94f).fillMaxSize().border(color = Color.Transparent, width = 1.dp)) {
                                getPlayerStopwatch(uiState.playerStates.player1state, viewModel.stopWatches.first)
                            }

                            //Answer
                            Box(Modifier.weight(1139f).fillMaxSize().border(color = Color.Transparent, width = 1.dp)) {
                                Text(
                                    modifier = Modifier.fillMaxWidth().align(Alignment.Center),
                                    text = if (uiState.playerStates.shouldDisplayAnswer) currentQuestion?.answer ?: "" else "",
                                    style = textStyle,
                                    fontSize = 45.sp
                                )
                            }

                            //Time player 2
                            Box(Modifier.weight(94f).fillMaxSize().border(color = Color.Transparent, width = 1.dp)) {
                                getPlayerStopwatch(uiState.playerStates.player2state, viewModel.stopWatches.second)
                            }
                        }
                    }

                    Spacer(Modifier.weight(1080f - 975.01f - 75.96f))
                }
            }
        }
    }
}
