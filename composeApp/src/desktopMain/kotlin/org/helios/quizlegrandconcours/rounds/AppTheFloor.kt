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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.painter.BitmapPainter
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
import org.helios.quizlegrandconcours.model.*
import org.helios.quizlegrandconcours.rounds.TheFloorScore.Companion.getScore
import org.helios.quizlegrandconcours.util.repeatElementHorizontally
import org.helios.quizlegrandconcours.util.verticalGrid2Layers
import org.jetbrains.compose.ui.tooling.preview.Preview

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
        animationSpec = tween(durationMillis = 1000, easing = LinearEasing)
    )

    MaterialTheme {
        Box(Modifier.fillMaxSize()) {
            //if (state == StateTheFloor.OVERVIEW) {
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
                        val getDesk: @Composable RowScope.(nDesk: Int, isVisible: Boolean) -> Unit = { nDesk, isVisible ->
                            if (nDesk <= players.lastIndex) {
                                val id = players[nDesk].first

                                Desk(
                                    modifier = deskModifier.weight(1f).wrapContentHeight().alpha(isVisible.toInt().toFloat()),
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


                        val deskOnLine1 = 6
                        val deskOnLine2 = 6
                        val maxDeskOnLine = 7

                        val elementWeight: Float = 0.55f
                        val offset: Float = 0.449f


                        verticalGrid2Layers(0, elementWeight = elementWeight, offset = offset) {
                            repeatElementHorizontally(deskOnLine1, maxDeskOnLine) { index ->
                                getDesk(index, true)
                            }
                        }

                        verticalGrid2Layers(1, elementWeight = elementWeight, offset = offset) {
                            repeatElementHorizontally(deskOnLine2 + 1, maxDeskOnLine) { index ->
                                if (index == (deskOnLine1 / 2)) {
                                    getDesk(index + deskOnLine1 - 1, false) //middle offset
                                } else if (index > deskOnLine1 / 2) {
                                    getDesk(index + deskOnLine1 - 1, true)
                                } else {
                                    getDesk(index + deskOnLine1, true)
                                }
                            }
                        }
                    }

                    Spacer(Modifier.weight(0.02f))
                }
            //}
            //else if (state == StateTheFloor.DUEL) {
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
                            clipPath(path) {
                                this@onDrawWithContent.drawContent()
                            }
                        }
                    }
                ) {
                    //image
                    Column(Modifier.weight(0.66f)) {
                        Spacer(Modifier.weight(0.33f))

                        val imageToDisplay: TheFloorQuestionType? = when(timerState) {
                            TimerStateM3.IDLE, TimerStateM3.PAUSE -> null
                            TimerStateM3.START, TimerStateM3.END ->
                                if (playerStates.value.shouldDisplayAnswer) {
                                    currentQuestion?.imageAnswer?.let { TheFloorQuestionType.Image(it) } ?: currentQuestion?.imageQuestion
                                } else {
                                    currentQuestion?.imageQuestion
                                }
                        }
                        imageToDisplay?.let {
                            when (imageToDisplay) {
                                is TheFloorQuestionType.Image -> {
                                    Image(
                                        modifier = Modifier.fillMaxSize().weight(0.33f),
                                        painter = BitmapPainter(imageToDisplay.question),
                                        contentDescription = ""
                                    )
                                }

                                is TheFloorQuestionType.Text -> {
                                    Text(
                                        modifier = Modifier.fillMaxWidth(),
                                        text = imageToDisplay.question,
                                        fontSize = 75.sp,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }

                            Text(
                                modifier = Modifier.fillMaxWidth(),
                                text = currentQuestion?.clue ?: "",
                                fontSize = 42.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    //Player info
                    Row(Modifier.weight(0.34f).border(width = 2.dp, color = Color.Transparent)) {
                        //Player 1
                        TheFloorPlayerDesk(
                            Modifier.weight(1f).align(Alignment.CenterVertically),
                            players.toMap()[playerStates.value.player1]?.nickname ?: "",
                            playerStates.value.player1state,
                            timerState,
                            playerStopWatches.first
                        )

                        Column(Modifier.weight(1f).align(Alignment.CenterVertically)) {
                            Text(
                                text = currentTheme?.theme ?: "",
                                fontSize = 50.sp,
                                modifier = Modifier.align(Alignment.CenterHorizontally),
                                textAlign = TextAlign.Center
                            )
                            Text(
                                text = if (playerStates.value.shouldDisplayAnswer) currentQuestion?.answer ?: "" else "",
                                fontSize = 40.sp,
                                modifier = Modifier.align(Alignment.CenterHorizontally),
                                textAlign = TextAlign.Center
                            )
                        }

                        //Player 2
                        TheFloorPlayerDesk(
                            Modifier.weight(1f).align(Alignment.CenterVertically),
                            players.toMap()[playerStates.value.player2]?.nickname ?: "",
                            playerStates.value.player2state,
                            timerState,
                            playerStopWatches.second
                        )
                    }
                }
            //}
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
