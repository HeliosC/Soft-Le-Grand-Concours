package org.helios.quizlegrandconcours.rounds

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyHorizontalGrid
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import korlibs.memory.toInt
import kotlinx.serialization.Serializable
import org.helios.quizlegrandconcours.IAdminAction
import org.helios.quizlegrandconcours.IChangeUserName
import org.helios.quizlegrandconcours.api.PlayerInfoAPI
import org.helios.quizlegrandconcours.component.*
import org.helios.quizlegrandconcours.component.stopwatch.StopWatch
import org.helios.quizlegrandconcours.component.stopwatch.stopwatchPlayer
import org.helios.quizlegrandconcours.icons.getTheFloorDuelClueLayout
import org.helios.quizlegrandconcours.icons.getTheFloorDuelLayout
import org.helios.quizlegrandconcours.model.*
import org.helios.quizlegrandconcours.rounds.TheFloorScore.Companion.getScore
import org.helios.quizlegrandconcours.util.ColorUtil
import org.helios.quizlegrandconcours.util.repeatElementHorizontally
import org.helios.quizlegrandconcours.util.verticalGrid2Layers
import org.jetbrains.compose.ui.tooling.preview.Preview
import quizlegrandconcours.composeapp.generated.resources.BD_Cartoon_Shout
import quizlegrandconcours.composeapp.generated.resources.Raleway_Bold
import quizlegrandconcours.composeapp.generated.resources.Res

object TheFloorConst {
    const val ANIM_DURATION = 1000
}

enum class StateTheFloor {
    OVERVIEW,
    DUEL
}

@Serializable
data class TheFloorScore(
    val player1: Int,
    val player2: Int,
    /** In seconds */
    val timeDiff: Float,
    val theme: Int
) {

    companion object {
        fun List<TheFloorScore>.getResultAsPlayer(player: Int): Pair<TheFloorScore?, TheFloorScore?> {
            return this.firstOrNull { it.player1 == player } to this.firstOrNull { it.player2 == player }
        }

        fun List<TheFloorScore>.getScore(player: Int): Int {
            return this.getResultAsPlayer(player).let {
                ((it.first?.timeDiff ?: 0f) > 0).toInt() + ((it.second?.timeDiff ?: 0f) < 0).toInt()
            }
        }

        fun List<TheFloorScore>.isLocked(player: Int): Boolean {
            return this.getResultAsPlayer(player).let { it.first != null && it.second != null }
        }

        /** Pair<Id, Pair<Wins, TimeDiff>>*/
        fun List<TheFloorScore>.getPlayerScores(players: List<Int>) = players.map { id ->
            id to (this.singleOrNull { it.player1 == id } to this.singleOrNull { it.player2 == id })
        }.map { (id, scores) -> id to
                (((scores.first?.timeDiff?.compareTo(0) ?: 0) - (scores.second?.timeDiff?.compareTo(0) ?: 0)) to
                        ((scores.first?.timeDiff ?: 0f) - (scores.second?.timeDiff ?: 0f)))
        }.sortedWith(compareBy ({ -it.second.first }, { -it.second.second }))
    }
}

@Composable
@Preview
fun AppTheFloor(
    players: List<Pair<Int, PlayerInfoAPI>>,
    desksState: SnapshotStateList<DeskState>,
    scores: List<TheFloorScore>,
    themes: List<ThemeTheFloor>,
    playerStates: MutableState<TheFloorPlayerStates>,
    timerState: TimerStateM3,
    playerStopWatches: Pair<StopWatch, StopWatch>,
    state: StateTheFloor,
    adminAction: IAdminAction,
    deskButtonHeight: MutableState<Int>,
    deskHeightUpdate: Boolean
) {
    val currentThemeIndex = themes.singleOrNull { it.status == ThemeStatus.SELECTED }?.let {
        themes.indexOf(it)
    }
    val currentTheme = currentThemeIndex?.let { themes[currentThemeIndex] }

    val currentQuestion = currentTheme?.currentQuestion

    var isTransitioning by remember { mutableStateOf(false) }
    isTransitioning = state == StateTheFloor.DUEL

    val duelTransitionProgress by animateFloatAsState(
        targetValue = if (isTransitioning) 1f else 0f,
        animationSpec = tween(durationMillis = TheFloorConst.ANIM_DURATION, easing = LinearEasing)
    )

    val getDesk: @Composable (nDesk: Int, modifier: Modifier) -> Unit = { nDesk, modifier ->
        if (nDesk <= players.lastIndex) {
            val id = players[nDesk].first

            Desk(
                modifier = modifier.wrapContentHeight(),
                id = id,
                score = scores.getScore(id),
                answer = null,
                onScoreChangedOnDesk = object : OnScoreChangeOnDesk {
                    override fun onScoreIncrease(id: Int) {}
                    override fun onScoreDecrease(id: Int) {}
                },
                correctAnswer = 'X',
                gameState = QuizQuestionState.SCORES,
                player = players[nDesk].second,
                deskState = desksState[id],
                iChangeUsername = object : IChangeUserName {
                    override fun newUsername(id: Int, username: String) {}
                },
                deskButtonHeight = deskButtonHeight,
                deskHeightUpdate = deskHeightUpdate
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
            ) {
                Spacer(Modifier.weight(0.23f))

                LazyHorizontalGrid(
                    modifier = Modifier.weight(0.23f).fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalArrangement = Arrangement.SpaceEvenly,
                    rows = GridCells.Fixed(themes.size / 4)
                ) {
                    val themesMirrored = mutableListOf<ThemeTheFloor>().also {
                        for (column in 0 until (themes.size/3)) {
                            for (row in 0 until (themes.size/4)) {
                                it.add(themes[column + row * themes.size/3])
                            }
                        }
                    }
                    themesMirrored.forEach { theme ->
                        item {
                            ThemeButton(
                                theme = theme,
                                widthRatio = 4.7f,
                                textUnit = 18.sp,
                                onClick = { adminAction.selectTheme(themes.indexOf(theme)) },
                                modifier = Modifier
                            )
                        }
                    }
                }

                Box(Modifier.weight(0.52f)) {
                    val deskOnLine1 = 6
                    val deskOnLine2 = 6
                    val maxDeskOnLine = 7

                    val elementWeight = 0.55f
                    val offset = 0.449f


                    verticalGrid2Layers(0, elementWeight = elementWeight, offset = offset) {
                        repeatElementHorizontally(deskOnLine1, maxDeskOnLine) { index ->
                            getDesk(index, deskModifier.weight(1f))
                        }
                    }

                    //empty space in the middle
                    verticalGrid2Layers(1, elementWeight = elementWeight, offset = offset) {
                        repeatElementHorizontally(deskOnLine2 + 1, maxDeskOnLine) { index ->
                            if (index == (deskOnLine1 / 2)) {
                                Spacer(Modifier.weight(1f))
                            } else if (index > deskOnLine1 / 2) {
                                getDesk(index + deskOnLine1 - 1, deskModifier.weight(1f))
                            } else {
                                getDesk(index + deskOnLine1, deskModifier.weight(1f))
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
                }
            ) {

                //Pupitres
                Column(Modifier.fillMaxSize()) {
                    Row(Modifier.weight(975.01f + 75.96f).fillMaxWidth()) {
                        Box(Modifier.weight(306.86f).fillMaxSize().border(color = Color.Transparent, width = 1.dp)) {
                            players.indexOfFirst { it.first == playerStates.value.player1 }.takeIf { it != -1 }
                                ?.let { getDesk(it, Modifier.fillMaxHeight(0.29f * (975.01f + 75.96f)/1080).align(Alignment.BottomCenter)) }
                        }

                        Spacer(Modifier.weight(1920 - 2 * 306.86f))

                        Box(Modifier.weight(306.86f).fillMaxSize().border(color = Color.Transparent, width = 1.dp)){
                            players.indexOfFirst { it.first == playerStates.value.player2 }.takeIf { it != -1 }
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
                    imageVector = getTheFloorDuelLayout(playerTextBackgroundColor(playerStates.value.player1state), playerTextBackgroundColor(playerStates.value.player2state)),
                    contentDescription = null
                )

                val textFont = FontFamily(org.jetbrains.compose.resources.Font(Res.font.Raleway_Bold))
                val scoreFont = FontFamily(org.jetbrains.compose.resources.Font(Res.font.BD_Cartoon_Shout))

                val textStyle = TextStyle(
                    fontFamily = textFont,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center,
                    color = Color.Black
                )

                val imageToDisplay: TheFloorQuestionType? = when(timerState) {
                    TimerStateM3.IDLE, TimerStateM3.PAUSE -> null
                    TimerStateM3.START, TimerStateM3.END ->
                        if (playerStates.value.shouldDisplayAnswer) {
                            currentQuestion?.imageAnswer?.let { TheFloorQuestionType.Image(it) } ?: currentQuestion?.imageQuestion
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
                        Box(Modifier.aspectRatio(16/9f, matchHeightConstraintsFirst = false).fillMaxSize().align(Alignment.TopCenter).padding(8.dp)
                            .border(color = Color.Transparent, width = 1.dp)) {

                            imageToDisplay?.let {
                                when (imageToDisplay) {
                                    is TheFloorQuestionType.Image -> {
                                        Image(
                                            modifier = Modifier.fillMaxSize(),
                                            painter = BitmapPainter(imageToDisplay.question),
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
                    Column(Modifier.weight(975.01f - 898.8f + 75.96f).fillMaxWidth(1 - 2*306.86f/1920).border(color = Color.Transparent, width = 1.dp)) {

                        //Players / Theme
                        Row(
                            Modifier.weight(975.01f - 898.8f).fillMaxSize().border(color = Color.Transparent, width = 1.dp),
                            verticalAlignment = Alignment.Bottom
                        ) {
                            //Player 1
                            Box(Modifier.weight(236f).fillMaxHeight(54.4f/75.96f).border(color = Color.Transparent, width = 1.dp)) {
                                Text(
                                    modifier = Modifier.fillMaxWidth().align(Alignment.Center),
                                    text = players.toMap()[playerStates.value.player1]?.nickname ?: "",
                                    color = playerTextColor(playerStates.value.player1state),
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
                                    text = players.toMap()[playerStates.value.player2]?.nickname ?: "",
                                    color = playerTextColor(playerStates.value.player2state),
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
                                    state = when (timerState) {
                                        TimerStateM3.IDLE -> timerState
                                        TimerStateM3.START ->
                                            if (playerState in listOf(
                                                    TheFloorPlayerState.ANSWERING,
                                                    TheFloorPlayerState.BLOCKED
                                                )
                                            )
                                                TimerStateM3.START
                                            else
                                                TimerStateM3.PAUSE

                                        TimerStateM3.PAUSE -> timerState
                                        TimerStateM3.END -> timerState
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
                                getPlayerStopwatch(playerStates.value.player1state, playerStopWatches.first)
                            }

                            //Answer
                            Box(Modifier.weight(1139f).fillMaxSize().border(color = Color.Transparent, width = 1.dp)) {
                                Text(
                                    modifier = Modifier.fillMaxWidth().align(Alignment.Center),
                                    text = if (playerStates.value.shouldDisplayAnswer) currentQuestion?.answer ?: "" else "",
                                    style = textStyle,
                                    fontSize = 45.sp
                                )
                            }

                            //Time player 2
                            Box(Modifier.weight(94f).fillMaxSize().border(color = Color.Transparent, width = 1.dp)) {
                                getPlayerStopwatch(playerStates.value.player2state, playerStopWatches.second)
                            }
                        }
                    }

                    Spacer(Modifier.weight(1080f - 975.01f - 75.96f))
                }
            }
        }
    }
}

enum class TheFloorPlayerState {
    IDLE, //before start
    ANSWERING,
    ANSWERED,
    BLOCKED,
    WAITING //waiting opponent to answer
}

@Serializable
data class TheFloorPlayerStates(
    val states: List<TheFloorPlayerState> = listOf(TheFloorPlayerState.IDLE, TheFloorPlayerState.IDLE),
    val players: List<Int?> = listOf(null, null)
) {
    val player1 = players[0]
    val player2 = players[1]

    val player1state = states[0]
    val player2state = states[1]

    val shouldDisplayAnswer = states.any { it in listOf(TheFloorPlayerState.ANSWERED, TheFloorPlayerState.BLOCKED) }

    val currentPlayer = states.singleOrNull {
        when(it) {
            TheFloorPlayerState.ANSWERING,
            TheFloorPlayerState.ANSWERED,
            TheFloorPlayerState.BLOCKED -> true

            TheFloorPlayerState.WAITING,
            TheFloorPlayerState.IDLE -> false
        }
    }?.let { states.indexOf(it) }

    val currentAnsweringPlayer = states
        .singleOrNull { it == TheFloorPlayerState.ANSWERING }
        ?.let { states.indexOf(it) }
}
