package org.helios.quizlegrandconcours.component

import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.*
import androidx.compose.material.MaterialTheme.colors
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.input.pointer.PointerButton
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import coil3.compose.AsyncImage
import org.helios.quizlegrandconcours.PlayerInfoAPI
import org.helios.quizlegrandconcours.QuizQuestionState
import quizlegrandconcours.composeapp.generated.resources.Res
import quizlegrandconcours.composeapp.generated.resources.one_person
import java.awt.SystemColor.text

interface OnScoreChange {
    fun onScoreIncrease(id: Int)
    fun onScoreDecrease(id: Int)
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
@Preview
fun Desk(
    modifier: Modifier,
    id: Int,
    score: Int,
    answer: Char?,
    onScoreChanged: OnScoreChange,
    correctAnswer: Char,
    state: QuizQuestionState,
    player: PlayerInfoAPI?
) {
    var deskState by remember { mutableStateOf(DeskState.IDLE) }

    Column(modifier) {
        Column(Modifier.height(IntrinsicSize.Min)) {

            Box(Modifier.padding(bottom = 8.dp).border(color = Color.Green, width = 1.dp)) {
                //Box(Modifier/*.border(width = 5.dp, color = Color.LightGray)*/.fillMaxSize(1f))
                /*AsyncImage(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentWidth(Alignment.CenterHorizontally)
                        .clip(CircleShape),
                        //.fillMaxSize(),
                    clipToBounds = true,
                    contentScale = ContentScale.Crop,
                    model = player?.avatarURL,
                    contentDescription = "Player avatar",
                    filterQuality = FilterQuality.High
                )*/


                Image(
                    modifier = Modifier.border(color = Color.Black, width = 1.dp),
                    painter = org.jetbrains.compose.resources.painterResource(Res.drawable.one_person),
                    contentDescription = "Player avatar placeholder"
                )
            }
            Box(
                Modifier.border(color = Color.Red, width = 1.dp).aspectRatio(0.8f).weight(1f).border(color = Color.Blue, width = 1.dp).height(IntrinsicSize.Min)
            ) {

                Canvas(
                    Modifier.fillMaxSize()
                ) {
                    val rect = Rect(Offset.Zero, size)
                    val bottomOffset = rect.width/20
                    val trianglePath = Path().apply {
                        moveTo(rect.topLeft.x, rect.topLeft.y)
                        lineTo(rect.topRight.x, rect.topRight.y)
                        lineTo(rect.bottomCenter.x + bottomOffset, rect.bottomCenter.y)
                        lineTo(rect.bottomCenter.x - bottomOffset, rect.bottomCenter.y)
                        close()
                    }


                    // Adding a path effect of rounded corners
                    drawIntoCanvas { canvas ->
                        canvas.drawOutline(
                            outline = Outline.Generic(trianglePath),
                            paint = Paint().apply {
                                style = PaintingStyle.Fill
                                color = deskState.color
                                pathEffect = PathEffect.cornerPathEffect(rect.width / 20)
                            }
                        )

                        val strokeOffsetRatio = 1f-(1/30f)
                        val translateRatio = (1-strokeOffsetRatio)/(2*strokeOffsetRatio)

                        val ratioOffsetY = strokeOffsetRatio
                        val translateRatioY = (1-ratioOffsetY)/(2*ratioOffsetY)

                        canvas.scale(ratioOffsetY, strokeOffsetRatio)
                        canvas.translate(rect.width*translateRatioY, rect.height*translateRatio)
                        canvas.drawOutline(
                            outline = Outline.Generic(trianglePath),
                            paint = Paint().apply {
                                style = PaintingStyle.Fill
                                color = Color.White
                                pathEffect = PathEffect.cornerPathEffect(rect.width / 20)
                                strokeWidth = rect.width / 400
                            }
                        )
                    }
                }

                Column(Modifier.align(Alignment.TopCenter)) {
                    Box(Modifier.weight(1/20f))

                    Column(
                        Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Top
                    ) {
                        TextField(
                            modifier = Modifier,
                            value = player?.nickname ?: "",
                            colors = TextFieldDefaults.textFieldColors(
                                backgroundColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                            ),
                            textStyle = TextStyle(
                                fontSize = TextUnit(25f, TextUnitType.Sp),
                                textAlign = TextAlign.Center
                            ),
                            onValueChange = {}
                        )

                        //fontSize = 25.sp


                        Button(
                            modifier = Modifier
                                .background(color = if (state == QuizQuestionState.CORRECT_ANSWERS_DISPLAYED) {
                                    if (answer == correctAnswer) Color.Green else Color.Red
                                } else {
                                    Color.Transparent
                                })
                                .onClick(
                                    matcher = PointerMatcher.mouse(PointerButton.Secondary),
                                    onClick = {
                                        onScoreChanged.onScoreDecrease(id)
                                    }
                                ).padding(top = 0.dp),
                            colors = ButtonDefaults.textButtonColors(Color.Transparent),
                            elevation = null,
                            onClick = {
                                onScoreChanged.onScoreIncrease(id)
                            }
                        ) {
                            Text(
                                text = (if (state == QuizQuestionState.ANSWER_DISPLAYED || state == QuizQuestionState.CORRECT_ANSWERS_DISPLAYED) {
                                    answer ?: ""
                                } else {
                                    score
                               }).toString(),
                                fontSize = 80.sp
                            )
                        }
                    }
                }
            }
        }

    }

}

enum class DeskState(val color: Color) {
    IDLE(Color.Blue),
    ELIMINATED(Color.Gray),
    CORRECT_ANSWER(Color.Green),
    WRONG_ANSWER(Color.Red)
}

val deskModifier = Modifier.height(IntrinsicSize.Min).padding(8.dp)