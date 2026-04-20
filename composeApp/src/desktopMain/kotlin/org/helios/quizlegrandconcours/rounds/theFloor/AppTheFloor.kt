package org.helios.quizlegrandconcours.rounds.theFloor

import androidx.annotation.IntRange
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
import androidx.compose.runtime.snapshots.SnapshotStateList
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
import korlibs.datastructure.sumOfFloat
import kotlinx.serialization.Serializable
import org.helios.quizlegrandconcours.IAdminAction
import org.helios.quizlegrandconcours.IChangeUserName
import org.helios.quizlegrandconcours.IDeskButtonHeightChange
import org.helios.quizlegrandconcours.api.PlayerInfoAPI
import org.helios.quizlegrandconcours.component.*
import org.helios.quizlegrandconcours.component.stopwatch.StopWatch
import org.helios.quizlegrandconcours.component.stopwatch.stopwatchPlayer
import org.helios.quizlegrandconcours.icons.TheFloorDuelLayout
import org.helios.quizlegrandconcours.icons.getTheFloorDuelClueLayout
import org.helios.quizlegrandconcours.icons.getTheFloorDuelLayout
import org.helios.quizlegrandconcours.model.*
import org.helios.quizlegrandconcours.rounds.theFloor.TheFloorScore.getPlayerTotal
import org.helios.quizlegrandconcours.util.ColorUtil
import org.helios.quizlegrandconcours.util.GlobalConst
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

object TheFloorConst {
    val FORMAT: TheFloorFormat = TheFloorFormat.CUP
    const val MAX_DUELS_PER_PLAYER = 2
    const val CAN_ELIMINATE_IN_ROUND = false

    const val ANIM_DURATION = 1000

    object Sound {
        const val CORRECT = "files/sound/the_floor_correct.wav"
        const val INCORRECT = "files/sound/the_floor_incorrect.wav"
        const val COUNTDOWN = "files/sound/the_floor_countdown.wav"
        const val TIMEOUT = GlobalConst.Sound.TIMEOUT
    }

    enum class TheFloorFormat {
        /** [MAX_DUELS_PER_PLAYER] duels for everyone, Top N qualified */
        CHAMPIONSHIP,
        /** 1 duel lose = eliminate, 2 rounds */
        CUP
    }
}

enum class StateTheFloor {
    OVERVIEW,
    DUEL
}

object TheFloorScore {

    @Serializable
    data class Duel(
        val player1: Int,
        val player2: Int,
        /** In seconds */
        val timeDiff: Float,
        val theme: Int,
        val scorePlayer1: Int,
        val scorePlayer2: Int
    )

    data class PlayerWithScores(
        val player: Int,
        val scores: List<PlayerItem>
    )

    data class PlayerItem(
        val opponent: Int,
        @IntRange(0, 1) val asPlayer: Int,
        val theme: Int,
        val timeDiff: Float,
        val score: Int
    ) {
        val won: Boolean
            get() = timeDiff >= 0
    }

    data class PlayerTotal(
        val id: Int,
        val wins: Int,
        val timeDiff: Float,
        val score: Int
    )

    private fun List<Duel>.getPlayerDuels(playerId: Int): List<Duel> =
        this.filter {
            it.player1 == playerId || it.player2 == playerId
        }

    /** Pair<Id, Pair<Wins, TimeDiff>>*/
    fun List<Duel>.getPlayerScores(playerId: Int): PlayerWithScores =
        PlayerWithScores(
            playerId,
            this.getPlayerDuels(playerId).mapNotNull {
                when {
                    it.player1 == playerId -> PlayerItem(it.player2, 0, it.theme, it.timeDiff, it.scorePlayer1)
                    it.player2 == playerId -> PlayerItem(it.player1, 1, it.theme, -it.timeDiff, it.scorePlayer2)
                    else -> null
                }
            }
        )

    fun List<Duel>.getPlayerTotal(playerId: Int): PlayerTotal =
        this.getPlayerScores(playerId).let {playerWithScores ->
            PlayerTotal(
                playerWithScores.player,
                playerWithScores.scores.count { it.won },
                playerWithScores.scores.sumOfFloat { it.timeDiff },
                playerWithScores.scores.sumOf { it.score }
            )
        }

    fun List<Duel>.getSortedPlayersTotal(playersId: List<Int>): List<PlayerTotal> =
        playersId.map { id ->
            this.getPlayerTotal(id)
        }.sortedWith(compareBy ({ -it.wins }, { -it.timeDiff }))

    fun List<Duel>.isLocked(playerId: Int): Boolean =
        when (TheFloorConst.FORMAT) {
            TheFloorConst.TheFloorFormat.CHAMPIONSHIP -> this.getPlayerDuels(playerId).count() >= TheFloorConst.MAX_DUELS_PER_PLAYER
            TheFloorConst.TheFloorFormat.CUP -> this.getPlayerScores(playerId).scores.any { !it.won }
        }
}


@Composable
@Preview
fun AppTheFloor(
    viewModel: TheFloorViewModel,
    /*: List<Pair<Int, PlayerInfoAPI>>,
    desksState: SnapshotStateList<DeskState>,
    scores: List<TheFloorScore.Duel>,
    themes: List<ThemeTheFloor>,
    playerStates: MutableState<TheFloorPlayerStates>,
    timerState: TimerStateM3,
    playerStopWatches: Pair<StopWatch, StopWatch>,
    state: StateTheFloor,*/
    //adminAction: IAdminAction,
    //playerVoiceState : List<Boolean>,
    //deskButtonHeight: MutableState<Int>,
    //deskHeightUpdate: Boolean,

    playerVoiceState: Map<Int, Boolean>,

    deskButtonHeight: Int,
    deskButtonHeightChange: IDeskButtonHeightChange,
    deskHeightUpdate: Boolean,

    //adminAction: IAdminAction,
    iChangeUsername: IChangeUserName,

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
            val (id, player) = uiState.players[nDesk]

            Desk(
                modifier = modifier.wrapContentHeight(),
                id = id,
                score = uiState.scores.getPlayerTotal(id).wins,
                answer = null,
                onScoreChangedOnDesk = object : OnScoreChangeOnDesk {
                    override fun onScoreIncrease(id: Int) {}
                    override fun onScoreDecrease(id: Int) {}
                },
                gameState = QuizQuestionState.SCORES,
                player = player,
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
                    rows = GridCells.Fixed(uiState.themes.size / 4)
                ) {
                    val themesMirrored = mutableListOf<ThemeTheFloor>().also {
                        for (column in 0 until (uiState.themes.size/3)) {
                            for (row in 0 until (uiState.themes.size/4)) {
                                it.add(uiState.themes[column + row * uiState.themes.size/3])
                            }
                        }
                    }
                    themesMirrored.forEach { theme ->
                        item {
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
                                        text = uiState.players.toMap()[player1]?.nickname ?: "",
                                        style = stylePlayers
                                    )
                                }

                                theme.players.getOrNull(1)?.let { player2 ->
                                    Text(
                                        modifier = Modifier.modifierPlayers().align(Alignment.BottomEnd),
                                        text = uiState.players.toMap()[player2]?.nickname ?: "",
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
                            uiState.players.indexOfFirst { it.first == uiState.playerStates.player1 }.takeIf { it != -1 }
                                ?.let { getDesk(it, Modifier.fillMaxHeight(0.29f * (975.01f + 75.96f)/1080).align(Alignment.BottomCenter)) }
                        }

                        Spacer(Modifier.weight(1920 - 2 * 296.3f))

                        Box(Modifier.weight(296.3f).fillMaxSize().border(color = Color.Transparent, width = 1.dp)){
                            uiState.players.indexOfFirst { it.first == uiState.playerStates.player2 }.takeIf { it != -1 }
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
                    TimerStateM3.IDLE, TimerStateM3.PAUSE -> null
                    TimerStateM3.START, TimerStateM3.END ->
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
                                    text = uiState.players.toMap()[uiState.playerStates.player1]?.nickname ?: "",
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
                                    text = uiState.players.toMap()[uiState.playerStates.player2]?.nickname ?: "",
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
                                        TimerStateM3.IDLE -> uiState.timerState
                                        TimerStateM3.START ->
                                            if (playerState in listOf(
                                                    TheFloorPlayerState.ANSWERING,
                                                    TheFloorPlayerState.BLOCKED
                                                )
                                            )
                                                TimerStateM3.START
                                            else
                                                TimerStateM3.PAUSE

                                        TimerStateM3.PAUSE -> uiState.timerState
                                        TimerStateM3.END -> uiState.timerState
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

enum class TheFloorPlayerState {
    IDLE, //before start
    ANSWERING,
    ANSWERED,
    BLOCKED,
    WAITING //waiting opponent to answer
}

//TODO: use array instead of list?
@Serializable
data class TheFloorPlayerStates(
    val states: List<TheFloorPlayerState> = listOf(TheFloorPlayerState.IDLE, TheFloorPlayerState.IDLE),
    val players: List<Int?> = listOf(null, null),
    val scores: List<Int> = listOf(0, 0)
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
