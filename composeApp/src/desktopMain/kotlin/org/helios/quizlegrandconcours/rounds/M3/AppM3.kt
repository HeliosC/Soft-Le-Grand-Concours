package org.helios.quizlegrandconcours.rounds.M3

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.runtime.snapshots.SnapshotStateMap
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.zIndex
import kotlinx.coroutines.launch
import org.helios.quizlegrandconcours.IAdminAction
import org.helios.quizlegrandconcours.IChangeUserName
import org.helios.quizlegrandconcours.IDeskButtonHeightChange
import org.helios.quizlegrandconcours.TEST_DATA
import org.helios.quizlegrandconcours.api.PlayerInfoAPI
import org.helios.quizlegrandconcours.component.CircularCountdown
import org.helios.quizlegrandconcours.component.Desk
import org.helios.quizlegrandconcours.component.DeskState
import org.helios.quizlegrandconcours.component.OnScoreChangeOnDesk
import org.helios.quizlegrandconcours.component.ThemeButton
import org.helios.quizlegrandconcours.component.ThemeStatus
import org.helios.quizlegrandconcours.component.deskModifier
import org.helios.quizlegrandconcours.icons.getQuestionM3
import org.helios.quizlegrandconcours.model.*
import org.helios.quizlegrandconcours.util.SoundPlayer
import org.helios.quizlegrandconcours.util.repeatElementHorizontally
import org.helios.quizlegrandconcours.viewmodel.FinalViewModel
import org.helios.quizlegrandconcours.viewmodel.M3ViewModel
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.ui.tooling.preview.Preview
import quizlegrandconcours.composeapp.generated.resources.Raleway_Bold
import quizlegrandconcours.composeapp.generated.resources.Res

enum class StateM3 {
    OVERVIEW,
    QUESTIONS
}

object ConstM3 {
    object Sound {
        const val END_TIMER = "files/sound/m3_end_timer.wav"
    }
}

//const val RATIO_TO_1080 = 1.33f
@Composable
@Preview
fun AppM3(
    viewModel: M3ViewModel,
    soundPlayer: SoundPlayer,
    mainWindowState: WindowState,
    tieBreakData: TieBreakData,

    playerVoiceState: Map<Int, Boolean>,
    deskButtonHeight: Int,
    deskButtonHeightChange: IDeskButtonHeightChange,
    deskHeightUpdate: Boolean,
    iChangeUsername: IChangeUserName

    //scores: SnapshotStateMap<Int, Int>, //Inter only getScore
    //players: List<Pair<Int, PlayerInfoAPI>>,
    //adminAction: IAdminAction,
    //desksState: SnapshotStateList<DeskState>,
    //iChangeUsername: IChangeUserName,
    //themes: List<ThemeWithQuestionsData>,
    //timerState: TimerStateM3,
    //mainWindowState: WindowState,
    //stateM3: StateM3,
    //currentPlayerM3: Int,
    //tieBreakData: TieBreakData,
    //playerVoiceState : List<Boolean>,
    //deskButtonHeight: MutableState<Int>,
    //deskHeightUpdate: Boolean,
    //currentQuestionOfRound: IQuestionData?
) {
    val uiState by viewModel.state.collectAsState()

    //val soundPlayer = remember { SoundPlayer() }
    val coroutineScope = rememberCoroutineScope()

    var currentTheme by remember { mutableStateOf<Int?>(null) }
    uiState.themes.singleOrNull { it.status == ThemeStatus.SELECTED }?.let {
        currentTheme = uiState.themes.indexOf(it)
    }

    val onScoreChangeOnDesk = object : OnScoreChangeOnDesk {
        override fun onScoreDecrease(id: Int) {
            viewModel.decreasePlayerScore(id, 1)
        }

        override fun onScoreIncrease(id: Int) {
            viewModel.increasePlayerScore(id, 1)
        }
    }

    val baseDeskRowWeight = 0.38f // pour 5 joueurs
    val deskWeightOffset = 0.08f //pour 8 joueurs plutot que 5
    val deskWeightRatio = baseDeskRowWeight/(baseDeskRowWeight - deskWeightOffset)

    //essai pour plus de joueurs
    val xOffsetByDeskNumber = 0.12f*(deskWeightRatio-1)
    val yOffsetByDeskNumber = 0.01f*(deskWeightRatio-1)

    MaterialTheme {
        Box(Modifier.fillMaxSize().background(Color.Transparent).padding(horizontal = 16.dp)) {
            val themeOffsetsX = (0 until (uiState.themes.size/2)).map {
                val anim by animateFloatAsState(
                    targetValue = if (uiState.state == StateM3.QUESTIONS)
                        mainWindowState.size.width.value * (0.67f - it * 0.88f / (uiState.themes.size/2) + xOffsetByDeskNumber) //old = 0.48f - it * 0.88f / 3f
                    else
                        0f,
                    animationSpec = tween(durationMillis = 1000, easing = LinearEasing)
                )
                anim
            }

            val themeOffsetsY = (0..1).map {
                val anim by animateFloatAsState(
                    targetValue = if (uiState.state == StateM3.QUESTIONS)
                        mainWindowState.size.height.value * (0.48f - it * 0.28f / 2) //old = 0.48f - it * 0.28f / 2
                    else
                        0f,
                    animationSpec = tween(durationMillis = 1000, easing = LinearEasing)
                )
                anim
            }

            val themeScaleAnim by animateFloatAsState(
                targetValue = if (uiState.state == StateM3.QUESTIONS) 0.85f * (uiState.themes.size/2/3) else 1f, //old = 1.4f
                animationSpec = tween(durationMillis = 1000, easing = LinearEasing)
            )

            val fadeAnim by animateFloatAsState(
                targetValue = if (uiState.state == StateM3.QUESTIONS) 0f else 1f,
                animationSpec = tween(durationMillis = 1000, easing = LinearEasing)
            )

            val deskOffsetsX = uiState.players.indices.map {
                val anim by animateFloatAsState(
                    targetValue = if (uiState.state == StateM3.QUESTIONS)
                        mainWindowState.size.width.value * (-0.01f - it * 0.88f / uiState.players.size + xOffsetByDeskNumber) //                       old 0.13f - it * 0.88f / 5
                    else
                        0f,
                    animationSpec = tween(durationMillis = 1000, easing = LinearEasing)
                )
                anim
            }

            val deskOffsetsY = uiState.players.indices.map {
                val anim by animateFloatAsState(
                    targetValue = if (uiState.state == StateM3.QUESTIONS)
                        mainWindowState.size.height.value * (-0.14f + yOffsetByDeskNumber) //old = -0.17f
                    else
                        0f,
                    animationSpec = tween(durationMillis = 1000, easing = LinearEasing)
                )
                anim
            }

            val deskScaleAnim by animateFloatAsState(
                targetValue = if (uiState.state == StateM3.QUESTIONS) 1.3f * deskWeightRatio else 1f, //old 1.6f
                animationSpec = tween(durationMillis = 1000, easing = LinearEasing)
            )


            CircularCountdown(
                uiState.timerState,
                totalTime = if (TEST_DATA) 5 else 90,
                modifier = Modifier.offset(x = mainWindowState.size.width * 0.00f).alpha(1f - fadeAnim), //old = 0.19f
                scale = 1.10f //old = 0.60f
            ) {
                coroutineScope.launch {
                    soundPlayer.playSound(ConstM3.Sound.END_TIMER, stopAmbientSound = true) { start() }
                }
            }

            //Questions
            Row(Modifier.aspectRatio(909.98f / 174.73f)
                .offset(
                    y = mainWindowState.size.height * 0.685f
                )
                .alpha(1f - fadeAnim)
            ) {
                val yPadding = 0.26f
                Box(Modifier.weight(yPadding))
                Box(Modifier.weight(1 - 2 * yPadding).aspectRatio(909.98f / 174.73f).border(1.dp, Color.Transparent)) {
                    Image(
                        modifier = Modifier.fillMaxSize(),
                        imageVector = getQuestionM3(),
                        contentDescription = null
                    )

                    Row(Modifier) {
                        val fontQuestion = FontFamily(Font(Res.font.Raleway_Bold))

                        Column { 
                            Row(Modifier.weight(162.02f)) {
                                //Text centered on shadow
                                Row(Modifier.weight(900.69f).border(2.dp, Color.Transparent)) {
                                    Box(Modifier.weight(0.05f))
                                    Text(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .wrapContentHeight(Alignment.CenterVertically)
                                            .weight(0.9f),
                                        color = Color.Black,
                                        text =
                                            if (uiState.timerState == TimerStateM3.START || uiState.timerState == TimerStateM3.END) {
                                                uiState.currentQuestion?.let { "${it.n}) ${it.question}" }
                                            } else {
                                                null
                                            }
                                            ?: currentTheme?.let { uiState.themes.getOrNull(it)?.theme }
                                            ?: "",
                                        textAlign = TextAlign.Center,
                                        fontFamily = fontQuestion,
                                        fontWeight = FontWeight.Normal,
                                        fontSize = TextUnit(35f, TextUnitType.Sp),
                                        lineHeight = TextUnit(50f, TextUnitType.Sp)
                                    )
                                    Box(Modifier.weight(0.05f))
                                }
                                Box(Modifier.weight(9.29f))
                            }
                            Box(Modifier.weight(12.71f))
                        }
                    }
                }
                Box(Modifier.weight(yPadding))
            }

            //Overview
            Column(Modifier.fillMaxSize()) {
                Box(Modifier.weight(0.27f))

                //theme
                Box(Modifier.weight(0.26f).fillMaxSize().border(1.dp, Color.Transparent).zIndex(1f)) {
                    val getThemeCompose: @Composable RowScope.(theme: ThemeWithQuestionsData, id:  Int, row: Int, column: Int) -> Unit = { theme, id, row, column ->
                        val offset = if (id == currentTheme) {
                            DpOffset(
                                themeOffsetsX[column].dp,
                                themeOffsetsY[row].dp
                            )
                        } else {
                            DpOffset(0.dp, 0.dp)
                        }

                        ThemeButton(
                            theme = theme,
                            onClick = { viewModel.selectTheme(uiState.themes.indexOf(theme)) },
                            modifier = Modifier
                                .weight(1f)
                                .align(Alignment.CenterVertically).border(1.dp, Color.Transparent)
                                .offset(offset.x, offset.y)
                                .scale(if (id == currentTheme) themeScaleAnim else 1f)
                                .alpha(if (id == currentTheme) 1f else fadeAnim)
                                .zIndex(if (id == currentTheme) 1f else 0f)
                        )
                    }

                    Column(Modifier.border(1.dp, Color.Transparent).fillMaxWidth(0.9f).align(Alignment.Center).alpha(1f)) {

                        val bottomRowHeight = 0.43f
                        Row(Modifier.weight(bottomRowHeight).border(1.dp, Color.Transparent)
                            .zIndex(if ((currentTheme ?: 0) < uiState.themes.size/2) 1f else 0f)) {
                            for ((i, theme) in uiState.themes.subList(0, uiState.themes.size/2).withIndex()) {
                                getThemeCompose(theme, i, 0, i)
                            }
                        }

                        Box(Modifier.weight(1f - 2 * bottomRowHeight))

                        Row(Modifier.weight(bottomRowHeight).border(1.dp, Color.Transparent)
                            .zIndex(if ((currentTheme ?: 0) >= uiState.themes.size/2) 1f else 0f)) {
                            for ((i, theme) in uiState.themes.subList(uiState.themes.size/2, uiState.themes.size).withIndex()) {
                                getThemeCompose(theme, i + uiState.themes.size/2, 1, i)
                            }
                        }
                    }
                }

                Box(Modifier.weight(0.05f + deskWeightOffset/2))

                //desks
                Row(Modifier.weight(baseDeskRowWeight - deskWeightOffset).fillMaxSize().zIndex(0f)) {
                    val getDesk: @Composable RowScope.(nDesk: Int) -> Unit = { nDesk ->
                        if (nDesk <= uiState.players.lastIndex) {
                            val (id, player) = uiState.players[nDesk]
                            val offset = if (id == uiState.currentPlayer) {
                                DpOffset(
                                    deskOffsetsX[nDesk].dp,
                                    deskOffsetsY[nDesk].dp
                                )
                            } else {
                                DpOffset(0.dp, 0.dp)
                            }

                            Desk(
                                modifier = deskModifier.weight(1f).wrapContentHeight()
                                    .offset(offset.x, offset.y)
                                    .scale(if (id == uiState.currentPlayer) deskScaleAnim else 1f)
                                    .alpha(if (id == uiState.currentPlayer) 1f else fadeAnim)
                                    .zIndex(if (id == uiState.currentPlayer) 1f else 0f),
                                id = id,
                                score = uiState.scores[id] ?: 0,
                                answer = null,
                                onScoreChangedOnDesk = onScoreChangeOnDesk,
                                gameState = QuizQuestionState.SCORES,
                                player = player,
                                deskState = uiState.desksState[id] ?: DeskState.IDLE,
                                iChangeUsername = iChangeUsername,
                                deskButtonHeight = deskButtonHeight,
                                deskButtonHeightChange = deskButtonHeightChange,
                                deskHeightUpdate = deskHeightUpdate,
                                withBuzzer = tieBreakData.isTieBreakOn && id in tieBreakData.players,
                                isOnePlayerBuzzing = uiState.desksState.any { it.value.isBuzzing() },
                                hasBuzzersRemaining = uiState.desksState[nDesk]?.hasBuzzersRemaining(RoundGameState.M3, tieBreakData, id) ?: true,
                                isSpeaking = playerVoiceState[nDesk] ?: false
                            )
                        }
                    }

                    val horizontalOffset = 0.005f
                    Box(Modifier.weight(horizontalOffset))
                    Row(Modifier.weight(1f - 2 * horizontalOffset).border(1.dp, Color.Transparent)) {
                        repeatElementHorizontally(uiState.players.size, uiState.players.size) { index ->
                            getDesk(index)
                        }
                    }
                    Box(Modifier.weight(horizontalOffset))
                }
                Box(Modifier.weight(0.04f + deskWeightOffset/2))
            }
        }
    }
}
