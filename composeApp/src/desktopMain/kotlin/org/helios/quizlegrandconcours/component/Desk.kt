package org.helios.quizlegrandconcours.component

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.*
import androidx.compose.ui.input.pointer.PointerButton
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import coil3.compose.AsyncImage
import org.helios.quizlegrandconcours.IChangeUserName
import org.helios.quizlegrandconcours.api.PlayerInfoAPI
import org.helios.quizlegrandconcours.icons.getPupitreSvg
import org.helios.quizlegrandconcours.model.QuizQuestionState
import org.jetbrains.compose.resources.InternalResourceApi
import quizlegrandconcours.composeapp.generated.resources.BD_Cartoon_Shout
import quizlegrandconcours.composeapp.generated.resources.Raleway_Bold
import quizlegrandconcours.composeapp.generated.resources.Res
import kotlin.math.pow

interface OnScoreChangeOnDesk {
    fun onScoreIncrease(id: Int)
    fun onScoreDecrease(id: Int)
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalMaterialApi::class, InternalResourceApi::class)
@Composable
@Preview
fun Desk(
    modifier: Modifier,
    id: Int,
    score: Int,
    answer: Char?,
    onScoreChangedOnDesk: OnScoreChangeOnDesk,
    correctAnswer: Char,
    gameState: QuizQuestionState,
    player: PlayerInfoAPI?,
    deskState: DeskState,
    visibleBuzzRemaining: Int = 0,
    iChangeUsername: IChangeUserName,
) {
    val fontName = FontFamily(org.jetbrains.compose.resources.Font(Res.font.Raleway_Bold))
    val fontScore = FontFamily(org.jetbrains.compose.resources.Font(Res.font.BD_Cartoon_Shout))

    if (player?.nickname == "Helios1") {
        println("DESK HELIOS $deskState")
    }
    //val painter = rememberVectorPainter(PupitreSvg)

    //var deskState by remember { mutableStateOf(DeskState.IDLE) } //Todo: handle higher?

    /*deskState = if (gameState == QuizQuestionState.CORRECT_ANSWERS_DISPLAYED) {
        if (answer == correctAnswer) DeskState.CORRECT_ANSWER else DeskState.WRONG_ANSWER
    } else {
        DeskState.IDLE //todo: HANDLE ELIMINATED
    }*/

    val animatedDeskColor by animateColorAsState(
        deskState.color,
        animationSpec = tween(if (deskState == DeskState.BUZZED) 0 else 1000, easing = LinearEasing),
        label = "color"
    )


    Column(modifier.fillMaxSize().background(Color.Transparent)) {
        Column(Modifier.height(IntrinsicSize.Min)) {


            Box(Modifier
                .padding(bottom = 0.dp)
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
                .border(color = Color.Transparent, width = 1.dp)/*.weight(0.33f)*/) {
                //Box(Modifier/*.border(width = 5.dp, color = Color.LightGray)*/.fillMaxSize(1f))

                /*Image(
                    modifier = Modifier
                        .border(color = Color.Transparent, width = 1.dp)
                        .fillMaxWidth().wrapContentWidth(Alignment.CenterHorizontally)
                        .size((180/ RATIO_TO_1080).dp),
                    painter = org.jetbrains.compose.resources.painterResource(Res.drawable.one_person_crop),
                    contentDescription = "Player avatar placeholder",
                    alignment = Alignment.BottomCenter
                )*/

                /*AsyncImage(
                    modifier = Modifier.border(color = Color.Transparent, width = 1.dp)
                        //.padding(2.dp)
                        .scale(1.1f)
                        .offset(x = 1.dp, y = (14.5).dp)
                        .fillMaxWidth()
                        .wrapContentWidth(Alignment.CenterHorizontally)
                        //.height(if (player?.avatarURL == null) IntrinsicSize.Min else IntrinsicSize.Max)
                        .clip(CircleShape),
                    //.weight(2f),
                    //.fillMaxSize(),
                    //clipToBounds = true,
                    contentScale = ContentScale.Crop,
                    model = player?.avatarURL,
                    contentDescription = "Player avatar",
                    filterQuality = FilterQuality.High
                )*/
            }

            Box(
                //Modifier.border(color = Color.Transparent, width = 1.dp).aspectRatio(0.65f).weight(1f).border(color = Color.Transparent, width = 1.dp).height(IntrinsicSize.Min)
            ) {

                Image(
                    modifier = Modifier
                        .fillMaxSize(),
                        //.size(250.dp)
                        //.padding(16.dp),
                    imageVector = getPupitreSvg(animatedDeskColor),
                    //colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface),
                    contentDescription = null
                )

                /*Canvas(
                    Modifier.fillMaxSize()
                ) {
                    with(painter) {
                        //draw(painter.intrinsicSize)
                        return@Canvas

                        draw(painter.intrinsicSize.let {
                            Size(it.width/2, it.height/2)
                        })
                    }


                    return@Canvas

                    drawIntoCanvas { canvas ->
                        canvas.drawDeskLayer(size, 1f, animatedDeskColor)
                        canvas.drawDeskLayer(size, 0.995f, Color.White)
                        canvas.drawDeskLayer(size, 0.98f, animatedDeskColor)
                        canvas.drawDeskLayer(size, 0.94f, Color.White)

                        val lineHeightOffsetRatio = 0.14f
                        val lineWidthOffset = lineHeightOffsetRatio * 0.65f
                        canvas.drawLine(
                            Offset(size.width * lineWidthOffset, size.height * lineHeightOffsetRatio),
                            Offset(size.width * (1-lineWidthOffset), size.height * lineHeightOffsetRatio),
                            paint = Paint().apply {
                                style = PaintingStyle.Fill
                                color = animatedDeskColor
                                strokeWidth = size.height * 0.04f /2
                            }
                        )
                    }
                }*/

                Column(Modifier.align(Alignment.TopCenter)) {
                    //Box(Modifier.weight(1/30f))

                    Column(
                        Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Top
                    ) {
                        val focusManager = LocalFocusManager.current

                        //println("player?.nickname ${player?.nickname}")

                        //var playerName by remember { mutableStateOf("") }
                        //if (playerName == "" && player?.nickname != null) {
                        //    playerName = player.nickname//.uppercase()
                        //}

                        //println("playerName $playerName")


                        Box(Modifier.weight(1.5f)) {  }
                        Row(Modifier.weight(161.6f).fillMaxSize()
                            .aspectRatio(1f, matchHeightConstraintsFirst = true)
                                .border(color = Color.Transparent, width = 1.dp)) {

                            //Box(Modifier.weight(93.79f))

                            Box(Modifier.weight(80.8f * 2).fillMaxSize().border(color = Color.Transparent, width = 1.dp)) {
                                AsyncImage(
                                    modifier = Modifier.border(color = Color.Transparent, width = 1.dp)
                                        //.padding(2.dp)
                                        //.scale(1.1f)
                                        //.offset(x = 1.dp, y = (14.5).dp)
                                        //.fillMaxHeight()
                                        .wrapContentHeight(Alignment.CenterVertically)
                                        //.height(if (player?.avatarURL == null) IntrinsicSize.Min else IntrinsicSize.Max)
                                        .clip(CircleShape),
                                    //.weight(2f),
                                    //.fillMaxSize(),
                                    //clipToBounds = true,
                                    contentScale = ContentScale.Crop,
                                    model = player?.avatarURL,
                                    contentDescription = "Player avatar",
                                    filterQuality = FilterQuality.High
                                )
                            }

                            //Box(Modifier.weight(100.91f))
                        }

                        Box(Modifier.weight(43.38f-10))

                        //Box(Modifier.weight(206.48f-5)) {  }

                        BasicTextField(
                            modifier = Modifier.weight(36.39f+20).background(Color.Transparent).wrapContentHeight(align = Alignment.CenterVertically),
                            value = player?.nickname ?: "", //playerName,
                            /*colors = TextFieldDefaults.textFieldColors(
                                backgroundColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                            ),*/
                            maxLines = 1,
                            textStyle = TextStyle(
                                fontFamily = fontName,
                                fontSize = TextUnit(16f, TextUnitType.Sp),
                                textAlign = TextAlign.Center,
                                //fontWeight = FontWeight.SemiBold
                            ),
                            onValueChange = { nickname: String ->
                                iChangeUsername.newUsername(id, nickname)
                                //playerName = it
                            },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions {
                                focusManager.clearFocus()
                            }
                        )

                        Box(Modifier.weight(68.96f-10)) {
                            Row(Modifier.align(Alignment.BottomCenter)) {
                                Box(Modifier.weight(3f))

                                if (visibleBuzzRemaining == 2)
                                Box(Modifier.weight(1f).aspectRatio(1f).background(Color.Green, CircleShape))
                                Box(Modifier.weight(4f))

                                if (visibleBuzzRemaining > 0)
                                Box(Modifier.weight(1f).aspectRatio(1f).background(Color.Green, CircleShape))
                                Box(Modifier.weight(3f))
                            }
                        }

                        Button(
                            modifier = Modifier
                                .weight(165.36f)
                                .background(color = Color.Transparent)
                                .onClick(
                                    matcher = PointerMatcher.mouse(PointerButton.Secondary),
                                    onClick = {
                                        onScoreChangedOnDesk.onScoreDecrease(id)
                                    }
                                ).padding(top = 0.dp),
                            colors = ButtonDefaults.textButtonColors(Color.Transparent),
                            elevation = null,
                            onClick = {
                                onScoreChangedOnDesk.onScoreIncrease(id)
                            }
                        ) {

                            Column {
                                Box(Modifier.weight(0.15f))

                                Text(
                                    modifier = Modifier.weight(0.85f).background(color = Color.Transparent),
                                    text = (if (gameState == QuizQuestionState.PLAYER_ANSWERS_DISPLAYED || gameState == QuizQuestionState.CORRECT_ANSWER_DISPLAYED) {
                                        answer ?: ""
                                    } else {
                                        score
                                    }).toString(),
                                    color = Color.Black,
                                    fontSize = TextUnit(45f, TextUnitType.Sp),
                                    fontFamily = fontScore,
                                    textAlign = TextAlign.Center
                                )

                            }

                        }

                        Box(Modifier.weight(108.36f)) {  }
                    }
                }
            }
        }

    }
}

fun getDeskLayer(rect: Rect, yRatio: Float = 1f): Path {
    val bottomOffset = rect.width/20f * yRatio.pow(12) //experimental
    val trianglePath = Path().apply {
        moveTo(rect.topLeft.x, rect.topLeft.y)
        lineTo(rect.topRight.x, rect.topRight.y)
        lineTo(rect.bottomCenter.x + bottomOffset, rect.bottomCenter.y)
        lineTo(rect.bottomCenter.x - bottomOffset, rect.bottomCenter.y)
        //lineTo(rect.bottomCenter.x, rect.bottomCenter.y * yRatio)
        close()
    }

    return trianglePath
}

fun Canvas.drawDeskLayer(size: Size, xRatio: Float, color: Color) {
    val yRatio = xRatio * xRatio
    val rect = Rect(Offset(size.width * (1-yRatio)/2, size.height * (1-xRatio)/2), Size(size.width * yRatio, size.height * xRatio))
    this.drawOutline(
        outline = Outline.Generic(getDeskLayer(rect, xRatio)),
        paint = Paint().apply {
            style = PaintingStyle.Fill
            this.color = color
            //pathEffect = PathEffect.cornerPathEffect(rect.width / 20)
        }
    )
}

enum class DeskState(val color: Color) {
    IDLE(Color(0xFFFFD200)),
    ELIMINATED(Color.DarkGray),
    CORRECT_ANSWER(Color(0xFF00CE7A)),
    WRONG_ANSWER(Color(0xFFB70009)),
    BUZZED(Color.Magenta),
    BUZZ_USED(Color.Gray)
}

val deskModifier = Modifier.height(IntrinsicSize.Min).padding(16.dp)