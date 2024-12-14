package org.helios.quizlegrandconcours.rounds

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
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
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.zIndex
import korlibs.audio.sound.playAndWait
import korlibs.audio.sound.readAudioStream
import korlibs.io.file.std.toVfs
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import org.helios.quizlegrandconcours.IAdminAction
import org.helios.quizlegrandconcours.IChangeUserName
import org.helios.quizlegrandconcours.TEST_DATA
import org.helios.quizlegrandconcours.api.PlayerInfoAPI
import org.helios.quizlegrandconcours.component.CircularCountdown
import org.helios.quizlegrandconcours.component.Desk
import org.helios.quizlegrandconcours.component.DeskState
import org.helios.quizlegrandconcours.component.OnScoreChangeOnDesk
import org.helios.quizlegrandconcours.component.ThemeButton
import org.helios.quizlegrandconcours.component.ThemeStatus
import org.helios.quizlegrandconcours.component.deskModifier
import org.helios.quizlegrandconcours.model.QuizQuestionState
import org.helios.quizlegrandconcours.model.TimerStateM3
import org.helios.quizlegrandconcours.util.repeatElementHorizontally
import org.jetbrains.compose.ui.tooling.preview.Preview
import java.io.File
import kotlin.time.Duration.Companion.seconds

enum class StateM3 {
    OVERVIEW,
    QUESTIONS
}

//const val RATIO_TO_1080 = 1.33f
@Composable
@Preview
fun AppM3(
    scores: SnapshotStateMap<Int, Int>, //Inter only getScore
    players: List<Pair<Int, PlayerInfoAPI>>,
    adminAction: IAdminAction,
    desksState: SnapshotStateList<DeskState>,
    iChangeUsername: IChangeUserName,
    themes: List<Pair<String, ThemeStatus>>,
    timerState: TimerStateM3,
    mainWindowState: WindowState,
    stateM3: StateM3,
    currentPlayerM3: Int,
    deskButtonHeight: MutableState<Int>,
    deskHeightUpdate: Boolean
) {
    val soundEndTimerM3 by remember { mutableStateOf(File("src/commonMain/composeResources/files/m3_end_timer.mp3").toVfs()) }
    val coroutineScope = rememberCoroutineScope()

    var currentTheme by remember { mutableStateOf<Int?>(null) }
    themes.singleOrNull { it.second == ThemeStatus.SELECTED }?.let {
        currentTheme = themes.indexOf(it)
    }
    //println("WINDOWS STAAAAAATE ${mainWindowState.size.height}")
    val onScoreChangeOnDesk = object : OnScoreChangeOnDesk {
        override fun onScoreDecrease(id: Int) {
            adminAction.decreasePlayerScoreM3(id)
        }

        override fun onScoreIncrease(id: Int) {
            adminAction.increasePlayerScoreM3(id)
        }
    }

    MaterialTheme {
        Box(Modifier.fillMaxSize().background(Color.Transparent).padding(horizontal = 16.dp)) {
            val themeOffsetsX = (0..2).map {
                val anim by animateFloatAsState(
                    targetValue = if (stateM3 == StateM3.QUESTIONS)
                        mainWindowState.size.width.value * (0.48f - it * 0.88f / 3f)
                    else
                        0f,
                    animationSpec = tween(durationMillis = 1000, easing = LinearEasing)
                )
                anim
            }

            val themeOffsetsY = (0..1).map {
                val anim by animateFloatAsState(
                    targetValue = if (stateM3 == StateM3.QUESTIONS)
                        mainWindowState.size.height.value * (0.48f - it * 0.28f / 2)
                    else
                        0f,
                    animationSpec = tween(durationMillis = 1000, easing = LinearEasing)
                )
                anim
            }

            val themeScaleAnim by animateFloatAsState(
                targetValue = if (stateM3 == StateM3.QUESTIONS) 1.4f else 1f,
                animationSpec = tween(durationMillis = 1000, easing = LinearEasing)
            )

            val fadeAnim by animateFloatAsState(
                targetValue = if (stateM3 == StateM3.QUESTIONS) 0f else 1f,
                animationSpec = tween(durationMillis = 1000, easing = LinearEasing)
            )

            val deskOffsetsX = (0..4).map {
                val anim by animateFloatAsState(
                    targetValue = if (stateM3 == StateM3.QUESTIONS)
                        mainWindowState.size.width.value * (0.13f - it * 0.88f / 5)
                    else
                        0f,
                    animationSpec = tween(durationMillis = 1000, easing = LinearEasing)
                )
                anim
            }

            val deskOffsetsY = (0..4).map {
                val anim by animateFloatAsState(
                    targetValue = if (stateM3 == StateM3.QUESTIONS)
                        mainWindowState.size.height.value * -0.17f
                    else
                        0f,
                    animationSpec = tween(durationMillis = 1000, easing = LinearEasing)
                )
                anim
            }

            val deskScaleAnim by animateFloatAsState(
                targetValue = if (stateM3 == StateM3.QUESTIONS) 1.6f else 1f,
                animationSpec = tween(durationMillis = 1000, easing = LinearEasing)
            )


            CircularCountdown(
                timerState,
                totalTime = if (TEST_DATA) 5 else 90,
                modifier = Modifier.offset(x = mainWindowState.size.width * 0.19f).alpha(1f - fadeAnim),
                scale = 1.60f
            ) {
                coroutineScope.launch {
                    soundEndTimerM3.readAudioStream().playAndWait()
                }
            }

            Column(Modifier.fillMaxSize()) {
                Box(Modifier.weight(0.27f))
                Box(Modifier.weight(0.26f).fillMaxSize().border(1.dp, Color.Transparent).zIndex(1f)) {
                    Column(Modifier.border(1.dp, Color.Transparent).fillMaxWidth(0.9f).align(Alignment.Center)) {
                        val getThemeCompose: @Composable RowScope.(
                            theme: Pair<String, ThemeStatus>, id:  Int, row: Int, column: Int) -> Unit = { theme, id, row, column ->
                            val offset = if (id == currentTheme) {
                                DpOffset(
                                    themeOffsetsX[column].dp,
                                    themeOffsetsY[row].dp
                                )
                            } else {
                                DpOffset(0.dp, 0.dp)
                            }

                            ThemeButton(theme, themes, adminAction,
                                Modifier
                                    .offset(offset.x, offset.y)
                                    .scale(if (id == currentTheme) themeScaleAnim else 1f)
                                    .alpha(if (id == currentTheme) 1f else fadeAnim)
                                    .zIndex(if (id == currentTheme) 1f else 0f)
                            )
                        }

                        val bottomRowHeight = 0.43f
                        Row(Modifier.weight(bottomRowHeight).border(1.dp, Color.Transparent)
                            .zIndex(if ((currentTheme ?: 0) < 3) 1f else 0f)) {
                            for ((i, theme) in themes.subList(0, themes.size/2).withIndex()) {
                                getThemeCompose(theme, i, 0, i)
                            }
                        }

                        Box(Modifier.weight(1f - 2 * bottomRowHeight))

                        Row(Modifier.weight(bottomRowHeight).border(1.dp, Color.Transparent)
                            .zIndex(if ((currentTheme ?: 0) >= 3) 1f else 0f)) {
                            for ((i, theme) in themes.subList(themes.size/2, themes.size).withIndex()) {
                                getThemeCompose(theme, i + 3, 1, i)
                            }
                        }
                    }
                }
                Box(Modifier.weight(0.07f))

                Row(Modifier.weight(0.38f).fillMaxSize().zIndex(0f)) {
                    val getDesk: @Composable RowScope.(nDesk: Int) -> Unit = { nDesk ->
                        if (nDesk <= players.lastIndex) {
                            val offset = if (nDesk == currentPlayerM3) {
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
                                    .scale(if (nDesk == currentPlayerM3) deskScaleAnim else 1f)
                                    .alpha(if (nDesk == currentPlayerM3) 1f else fadeAnim)
                                    .zIndex(if (nDesk == currentPlayerM3) 1f else 0f),
                                id = players[nDesk].first,
                                score = scores[players[nDesk].first] ?: 0,
                                answer = null,
                                onScoreChangedOnDesk = onScoreChangeOnDesk,
                                correctAnswer = 'X',
                                gameState = QuizQuestionState.SCORES,
                                player = players[nDesk].second,
                                deskState = desksState[players[nDesk].first],
                                iChangeUsername = iChangeUsername,
                                deskButtonHeight = deskButtonHeight,
                                deskHeightUpdate = deskHeightUpdate
                            )
                        }
                    }

                    val horizontalOffset = 0.05f
                    Box(Modifier.weight(horizontalOffset))
                    Row(Modifier.weight(1f - 2 * horizontalOffset).border(1.dp, Color.Transparent)) {
                        repeatElementHorizontally(5, 5) { index ->
                            getDesk(index)
                        }
                    }
                    Box(Modifier.weight(horizontalOffset))
                }
                Box(Modifier.weight(0.02f))
            }
        }
    }
}

