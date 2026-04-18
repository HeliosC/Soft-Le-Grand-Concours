package org.helios.quizlegrandconcours.rounds.qcm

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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import org.helios.quizlegrandconcours.IChangeUserName
import org.helios.quizlegrandconcours.IDeskButtonHeightChange
import org.helios.quizlegrandconcours.component.Answer2
import org.helios.quizlegrandconcours.component.AnswerEnum
import org.helios.quizlegrandconcours.component.AnswerIdPositionEnum
import org.helios.quizlegrandconcours.component.CircularCountdown
import org.helios.quizlegrandconcours.component.Desk
import org.helios.quizlegrandconcours.component.DeskState
import org.helios.quizlegrandconcours.component.OnScoreChangeOnDesk
import org.helios.quizlegrandconcours.component.answerModifier
import org.helios.quizlegrandconcours.component.deskModifier
import org.helios.quizlegrandconcours.icons.getQuestion
import org.helios.quizlegrandconcours.model.*
import org.helios.quizlegrandconcours.util.ListUtil.splitIndexed
import org.helios.quizlegrandconcours.util.repeatElementHorizontally
import org.helios.quizlegrandconcours.util.verticalGrid3Layers
import org.helios.quizlegrandconcours.viewmodel.QCMViewModel
import org.jetbrains.compose.resources.Font
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import quizlegrandconcours.composeapp.generated.resources.Raleway_Bold
import quizlegrandconcours.composeapp.generated.resources.Res
import quizlegrandconcours.composeapp.generated.resources.fond

const val RATIO_TO_1080 = 1.33f

object ConstQCM {
    object Sound {
        const val COUNTDOWN = "files/sound/QCM_question_countdown.wav"
    }
}

@Composable
@Preview
fun App(
    /*players: List<Pair<Int, PlayerInfoAPI>>,
    desksState: Map<Int, DeskState>,
    answers: Map<Int, Char?>,
    scores: Map<Int, Int>,
    currentQuestion: QuestionM1Data?,
    questionState: QuizQuestionState,
    correctAnswer: Char?,
    isPreviousQuestionDisplayed: Boolean,*/
    viewModel: QCMViewModel,

    tieBreakData: TieBreakData,
    playerVoiceState: Map<Int, Boolean>,

    deskButtonHeight: Int,
    deskButtonHeightChange: IDeskButtonHeightChange,
    deskHeightUpdate: Boolean,

    //adminAction: IAdminAction,
    iChangeUsername: IChangeUserName,


    /*
    currentQuestion: QuestionM1Data?,
    state: MutableState<QuizQuestionState>,
    answers: List<Char?>,
    correctAnswer: MutableState<Char>,
    scores: List<Int>, //Inter only getScore
    scoresM2: List<Int>,
    players: List<PlayerInfoAPI>,
    adminAction: IAdminAction,
    desksState: SnapshotStateList<DeskState>,
    roundState: RoundGameState,
    iChangeUsername: IChangeUserName,
    isPreviousQuestionDisplayed: Boolean,
    tieBreakData: TieBreakData,
    playerVoiceState : List<Boolean>,
    deskButtonHeight: MutableState<Int>,
    deskHeightUpdate: Boolean
    */
) {
    //TODO: temp for handle only M1
    val roundState = RoundGameState.M1

    val uiState by viewModel.state.collectAsState()


    var isTransitioning by remember { mutableStateOf(false) }
    isTransitioning = uiState.questionState != QuizQuestionState.SCORES && uiState.questionState != QuizQuestionState.PLAYER_ANSWERS_DISPLAYED || uiState.isPreviousQuestionDisplayed

    val onScoreChangeOnDesk = object : OnScoreChangeOnDesk {
        override fun onScoreDecrease(id: Int) {
            viewModel.decreasePlayerScore(id, 1)
            //adminAction.decreasePlayerScore(id, if (roundState == RoundGameState.M1) 1 else null)
        }

        override fun onScoreIncrease(id: Int) {
            viewModel.increasePlayerScore(id, 1)
            //adminAction.increasePlayerScore(id, if (roundState == RoundGameState.M1) 1 else null)
        }
    }

    val questionTransitionProgress by animateFloatAsState(
        targetValue = if (isTransitioning) 1f else 0f,
        animationSpec = tween(durationMillis = 1000, easing = LinearEasing)
    )

    MaterialTheme {
        //Desks
        Box(Modifier.fillMaxSize()
            .drawWithCache {
                val path = Path().apply {
                    val radius = if (roundState == RoundGameState.M1) questionTransitionProgress * size.maxDimension else 0f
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
            }) {

            Box(Modifier.fillMaxSize()) {
                /*Image(
                    modifier = Modifier.fillMaxSize(),
                    painter = org.jetbrains.compose.resources.painterResource(
                        if (roundState == RoundGameState.M1) {
                            Res.drawable.Manche1full
                        } else {
                            Res.drawable.titre_manche_2
                        }
                    ),
                    contentDescription = ""
                )*/

                Column(Modifier.background(Color.Transparent).padding(16.dp).fillMaxSize()) {

                    Box(Modifier.weight(1f).fillMaxSize().background(Color.Transparent)) {
                        /*if (roundState == RoundGameState.M1) {
                        Image(
                            modifier = Modifier.fillMaxSize().padding(top = 25.dp),
                            painter = org.jetbrains.compose.resources.painterResource(Res.drawable.titre),
                            contentDescription = ""
                        )
                    }*/

                        /*Image(
                        modifier = Modifier
                            .fillMaxSize(),
                            //.size(250.dp)
                            //.padding(16.dp),
                        imageVector = TitleBackground,
                        //colorFilter = ColorFilter.tint(MaterialTheme.colorScheme.onSurface),
                        contentDescription = null
                    )*/

                        /*Text(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(top = 40.dp),
                        style = TextStyle(fontSize = 100.sp, fontWeight = FontWeight.Bold),
                        color = Color.White,
                        text = "MANCHE 1",
                        textAlign = TextAlign.Center
                    )*/
                    }

                    Box(Modifier.weight(4f).background(Color.Transparent)) {
                        //var nDesk = -1

                        val getDesk: @Composable RowScope.(nDesk: Int) -> Unit = { nDesk ->
                            if (nDesk <= uiState.players.lastIndex) {
                                val (id, player) = uiState.players[nDesk]

                                Desk(
                                    modifier = deskModifier.weight(1f).wrapContentHeight(),
                                    id = id,
                                    score = uiState.scores[id] ?: 0, // + (if (roundState == RoundGameState.M2) scoresM2[nDesk] else 0),
                                    answer = uiState.answers[id],
                                    onScoreChangedOnDesk = onScoreChangeOnDesk,
                                    //correctAnswer = 'X', //TODO: USELESS
                                    gameState = uiState.questionState,
                                    player = player,
                                    deskState = uiState.desksState[id] ?: DeskState.IDLE,
                                        /*if (roundState == RoundGameState.M1 && uiState.desksState[id] == DeskState.ELIMINATED)
                                            DeskState.IDLE
                                        else
                                            uiState.desksState[id] ?: DeskState.ELIMINATED,*/
                                    iChangeUsername = iChangeUsername,
                                    deskButtonHeight = deskButtonHeight,
                                    deskButtonHeightChange = deskButtonHeightChange,
                                    deskHeightUpdate = deskHeightUpdate,
                                    withBuzzer = (tieBreakData.isTieBreakOn && id in tieBreakData.players) || roundState == RoundGameState.M2,
                                    isOnePlayerBuzzing = uiState.desksState.any { it.value.isBuzzing() },
                                    hasBuzzersRemaining = uiState.desksState[id]?.hasBuzzersRemaining(roundState, tieBreakData, id) ?: false,
                                    isSpeaking = playerVoiceState[id] ?: false
                                )
                            }
                        }

                        uiState.players.splitIndexed(*RoundGameState.M1.playerRows).forEachIndexed { rowIndex, playersRow ->
                            verticalGrid3Layers(rowIndex, roundState == RoundGameState.M2) {
                                repeatElementHorizontally(playersRow.size, RoundGameState.M1.playerRows.max()) { indexInRow ->
                                    getDesk(playersRow[indexInRow].index)
                                }
                            }
                        }

                        //Question Section
                        /*AnimatedVisibility(
                        visible = state.value != QuizQuestionState.SCORES,
                        enter = slideInVertically(initialOffsetY = { fullHeight -> fullHeight/2 }),
                        exit = slideOutVertically(targetOffsetY = { fullHeight -> fullHeight/2 }),
                    ) {
                        if (currentQuestion != null) {
                            Column {
                                verticalPercentageOffset(0.75f) {
                                    Box(Modifier.weight(1f))
                                    Column(Modifier.weight(5f)) {
                                        QuestionProgressBar(
                                            modifier = Modifier.padding(horizontal = 16.dp),
                                            state.value == QuizQuestionState.QUESTION_CD || state.value == QuizQuestionState.ANSWER_CD_END || state.value == QuizQuestionState.ANSWER_DISPLAYED || state.value == QuizQuestionState.CORRECT_ANSWERS_DISPLAYED
                                        )
                                        Row {
                                            //Image
                                            if (currentQuestion.url != null) {
                                                Box(Modifier.padding(16.dp).aspectRatio(16/9f).fillMaxHeight().background(Color.Transparent)) {
                                                    AsyncImage(
                                                        modifier = Modifier.fillMaxSize(),
                                                        model = currentQuestion.url,
                                                        contentDescription = "Question illustration",
                                                        filterQuality = FilterQuality.High
                                                    )
                                                }
                                            }
                                            //Question
                                            Column(Modifier.fillMaxSize()) {
                                                Text(
                                                    modifier = Modifier
                                                        .fillMaxSize()
                                                        .padding(8.dp)
                                                        //.padding(16.dp)
                                                        .weight(2f)
                                                        .background(Color.Blue, CircleShape)
                                                        .wrapContentHeight(align = Alignment.CenterVertically),
                                                    color = Color.White,
                                                    text = "${currentQuestion.n}) ${currentQuestion.question}",
                                                    textAlign = TextAlign.Center
                                                )
                                                Row(rawAnswerModifier.weight(1f)) {
                                                    Answer(
                                                        modifier = answerModifier.weight(1f),
                                                        question = currentQuestion,
                                                        answer = AnswerEnum.A,
                                                        idPosition = AnswerIdPositionEnum.RIGHT,
                                                        correctAnswer = correctAnswer.value,
                                                        state = state.value,
                                                        adminAction::onAnswerRevealed
                                                    )
                                                    Answer(
                                                        modifier = answerModifier.weight(1f),
                                                        question = currentQuestion,
                                                        answer = AnswerEnum.B,
                                                        idPosition = AnswerIdPositionEnum.LEFT,
                                                        correctAnswer.value,
                                                        state.value,
                                                        adminAction::onAnswerRevealed
                                                    )
                                                }
                                                Row(rawAnswerModifier.weight(1f)) {
                                                    Answer(
                                                        modifier = answerModifier.weight(1f),
                                                        question = currentQuestion,
                                                        answer = AnswerEnum.C,
                                                        idPosition = AnswerIdPositionEnum.RIGHT,
                                                        correctAnswer.value,
                                                        state.value,
                                                        adminAction::onAnswerRevealed
                                                    )
                                                    Answer(
                                                        modifier = answerModifier.weight(1f),
                                                        question = currentQuestion,
                                                        answer = AnswerEnum.D,
                                                        idPosition = AnswerIdPositionEnum.LEFT,
                                                        correctAnswer.value,
                                                        state.value,
                                                        adminAction::onAnswerRevealed
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    Box(Modifier.weight(1f))
                                }
                            }
                        }
                    }*/
                    }
                }
            }
        }

        //QUESTION
            //val questionType = QuestionImageType.NONE

        val currentQuestion = uiState.currentQuestion

        if (roundState == RoundGameState.M1 && currentQuestion != null) {
            Box(Modifier.fillMaxSize()
                .drawWithCache {
                    val path = Path().apply {
                        val radius = questionTransitionProgress * size.maxDimension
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
                Image(
                    modifier = Modifier.fillMaxSize(),
                    painter = painterResource(Res.drawable.fond),
                    contentDescription = ""
                )

                /** If horizontal image */
                val verticalOffset = when (currentQuestion.imageType) {
                    QuestionImageType.HORIZONTAL -> 0.07f
                    QuestionImageType.VERTICAL,
                    QuestionImageType.NONE -> 0f
                }

                /** If vertical image */
                val horizontalOffset = when (currentQuestion.imageType) {
                    QuestionImageType.VERTICAL -> 0.16f
                    QuestionImageType.HORIZONTAL,
                    QuestionImageType.NONE -> 0f
                }

                //CD
                Column {
                    Row(Modifier.weight(0.40f + verticalOffset)) {
                        when (currentQuestion.imageType) {
                            QuestionImageType.NONE -> null
                            QuestionImageType.VERTICAL -> 0.19f + horizontalOffset
                            QuestionImageType.HORIZONTAL -> 0.70f
                        }?.let {
                            Box(Modifier.weight(it))
                        }

                        Box(Modifier.weight(
                            when (currentQuestion.imageType) {
                                QuestionImageType.NONE -> 1f
                                QuestionImageType.VERTICAL -> 0.62f
                                QuestionImageType.HORIZONTAL -> 0.3f
                            }
                        ).fillMaxSize().border(1.dp, Color.Transparent)) {
                            CircularCountdown(
                                when (uiState.questionState) {
                                    QuizQuestionState.QUESTION_CD -> TimerStateM3.START

                                    QuizQuestionState.ANSWER_CD_END,
                                    QuizQuestionState.PLAYER_ANSWERS_DISPLAYED,
                                    QuizQuestionState.CORRECT_ANSWER_DISPLAYED,
                                    QuizQuestionState.SCORES-> TimerStateM3.END

                                    QuizQuestionState.QUESTION_DISPLAYED -> TimerStateM3.IDLE
                                },
                                10
                                //state.value == QuizQuestionState.QUESTION_CD || state.value == QuizQuestionState.ANSWER_CD_END || state.value == QuizQuestionState.PLAYER_ANSWERS_DISPLAYED || state.value == QuizQuestionState.CORRECT_ANSWER_DISPLAYED
                            )
                        }

                        when (currentQuestion.imageType) {
                            QuestionImageType.NONE -> null
                            QuestionImageType.VERTICAL -> 0.19f - horizontalOffset
                            QuestionImageType.HORIZONTAL -> null
                        }?.let {
                            Box(Modifier.weight(it))
                        }

                    }
                    Box(Modifier.weight(0.60f - verticalOffset))

                }

                val imageComponent: @Composable (modifier: Modifier) -> Unit = @Composable { modifier ->
                    AsyncImage(
                        modifier = modifier,
                        model = currentQuestion.url,
                        contentDescription = "Question illustration",
                        filterQuality = FilterQuality.High
                    )
                }

                Row(Modifier.fillMaxSize().padding(16.dp)) {
                    //Image vertical
                    Box(Modifier.weight(0.19f + horizontalOffset).fillMaxSize().border(1.dp, Color.Transparent)) {
                        if (currentQuestion.imageType == QuestionImageType.VERTICAL) {
                            imageComponent.invoke(Modifier.fillMaxSize().wrapContentHeight(Alignment.CenterVertically).align(Alignment.Center).padding(64.dp).border(1.dp, Color.Transparent))
                        }
                    }

                    Column(Modifier.weight(0.62f)) {
                        Column(Modifier.weight(0.40f + verticalOffset).border(1.dp, Color.Transparent)) {
                            Box(Modifier.weight(0.1f))

                            //Image horizontal
                            Box(Modifier.weight(0.8f).fillMaxSize().border(1.dp, Color.Transparent)) {
                                if (currentQuestion.imageType == QuestionImageType.HORIZONTAL) {
                                    imageComponent.invoke(Modifier.fillMaxSize().wrapContentWidth(Alignment.CenterHorizontally).align(Alignment.Center).border(1.dp, Color.Transparent))
                                }
                            }

                            Box(Modifier.weight(0.1f))
                        }

                        Box(Modifier.weight(0.50f)) {
                            Image(
                                modifier = Modifier.fillMaxSize(),
                                imageVector = getQuestion(
                                    uiState.correctAnswer.takeIf {
                                        uiState.questionState == QuizQuestionState.CORRECT_ANSWER_DISPLAYED
                                                || uiState.questionState == QuizQuestionState.PLAYER_ANSWERS_DISPLAYED
                                                || uiState.questionState == QuizQuestionState.SCORES
                                    },
                                    uiState.questionState
                                ),
                                contentDescription = null
                            )

                            //Question svg
                            Column(Modifier.fillMaxSize().aspectRatio(1207.9f/529.5f).border(color = Color.Transparent, width = 1.dp)) {
                                //Question
                                Row(Modifier.weight(182.77f).fillMaxSize().border(color = Color.Transparent, width = 1.dp)) {
                                    val fontQuestion = FontFamily(Font(Res.font.Raleway_Bold))

                                    Box(Modifier.weight(0.1f))
                                    Text(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .wrapContentHeight(Alignment.CenterVertically)
                                            //.padding(8.dp)
                                            //.padding(16.dp)
                                            .weight(0.8f),
                                        //.background(Color.Blue, CircleShape)
                                        //.wrapContentHeight(align = Alignment.CenterVertically),
                                        color = Color.Black,
                                        text = "${currentQuestion.n}) ${currentQuestion.question}",
                                        textAlign = TextAlign.Center,
                                        fontFamily = fontQuestion,
                                        fontWeight = FontWeight.Normal,
                                        fontSize = TextUnit(35f, TextUnitType.Sp),
                                        lineHeight = TextUnit(50f, TextUnitType.Sp)
                                    )
                                    Box(Modifier.weight(0.1f))

                                }
                                Box(Modifier.weight(271.49f - 182.77f))
                                Row(Modifier.weight(94.97f).fillMaxSize().border(color = Color.Transparent, width = 1.dp)) {
                                    Box(Modifier.weight(56.19f))
                                    //A
                                    Box(Modifier.weight(458.47f).fillMaxSize().border(color = Color.Transparent, width = 1.dp)) {
                                        Answer2(
                                            modifier = answerModifier,
                                            question = currentQuestion,
                                            answer = AnswerEnum.A,
                                            idPosition = AnswerIdPositionEnum.RIGHT,
                                            correctAnswer = uiState.correctAnswer,
                                            state = uiState.questionState,
                                            viewModel::onAnswerRevealed
                                        )
                                    }
                                    Box(Modifier.weight(678.48f - 56.19f - 458.47f))
                                    //B
                                    Box(Modifier.weight(458.47f).fillMaxSize().border(color = Color.Transparent, width = 1.dp)) {
                                        Answer2(
                                            modifier = answerModifier,
                                            question = currentQuestion,
                                            answer = AnswerEnum.B,
                                            idPosition = AnswerIdPositionEnum.RIGHT,
                                            correctAnswer = uiState.correctAnswer,
                                            state = uiState.questionState,
                                            viewModel::onAnswerRevealed
                                        )
                                    }
                                    Box(Modifier.weight(1207.9f - 678.48f - 458.47f))
                                }
                                Box(Modifier.weight(421.77f - 271.49f - 94.97f))
                                Row(Modifier.weight(94.97f).fillMaxSize().border(color = Color.Transparent, width = 1.dp)) {
                                    Box(Modifier.weight(56.19f))
                                    //C
                                    Box(Modifier.weight(458.47f).fillMaxSize().border(color = Color.Transparent, width = 1.dp)) {
                                        Answer2(
                                            modifier = answerModifier,
                                            question = currentQuestion,
                                            answer = AnswerEnum.C,
                                            idPosition = AnswerIdPositionEnum.RIGHT,
                                            correctAnswer = uiState.correctAnswer,
                                            state = uiState.questionState,
                                            viewModel::onAnswerRevealed
                                        )
                                    }
                                    Box(Modifier.weight(678.48f - 56.19f - 458.47f))
                                    //D
                                    Box(Modifier.weight(458.47f).fillMaxSize().border(color = Color.Transparent, width = 1.dp)) {
                                        Answer2(
                                            modifier = answerModifier,
                                            question = currentQuestion,
                                            answer = AnswerEnum.D,
                                            idPosition = AnswerIdPositionEnum.RIGHT,
                                            correctAnswer = uiState.correctAnswer,
                                            state = uiState.questionState,
                                            viewModel::onAnswerRevealed
                                        )
                                    }
                                    Box(Modifier.weight(1207.9f - 678.48f - 458.47f))
                                }
                                Box(Modifier.weight(529.5f - 421.77f - 94.97f))
                            }
                        }

                        Box(Modifier.weight(0.10f - verticalOffset))


                    }

                    Box(Modifier.weight(0.19f - horizontalOffset))
                }



                    /*Column {
                    Box(Modifier.weight(0.40f).border(1.dp, Color.Transparent)) {
                        CircularCountdown(
                            when (state.value) {
                                QuizQuestionState.QUESTION_CD -> TimerStateM3.START

                                QuizQuestionState.ANSWER_CD_END,
                                QuizQuestionState.PLAYER_ANSWERS_DISPLAYED,
                                QuizQuestionState.CORRECT_ANSWER_DISPLAYED,
                                QuizQuestionState.SCORES-> TimerStateM3.END

                                QuizQuestionState.QUESTION_DISPLAYED -> TimerStateM3.IDLE
                            }
                            //state.value == QuizQuestionState.QUESTION_CD || state.value == QuizQuestionState.ANSWER_CD_END || state.value == QuizQuestionState.PLAYER_ANSWERS_DISPLAYED || state.value == QuizQuestionState.CORRECT_ANSWER_DISPLAYED
                        )
                    }

                    Row(Modifier.weight(0.50f)) {
                        /** If vertical image */
                        val horizontalOffset = when(questionType) {
                            QuestionImageType.VERTICAL -> 0.16f
                            QuestionImageType.HORIZONTAL,
                            QuestionImageType.NONE -> 0f
                        }
                        Box(Modifier.weight(0.19f + horizontalOffset))

                        Box(Modifier.weight(0.62f)) {
                            Image(
                                modifier = Modifier.fillMaxSize(),
                                imageVector = getQuestion(
                                    correctAnswer.value.takeIf {
                                        state.value == QuizQuestionState.CORRECT_ANSWER_DISPLAYED
                                                || state.value == QuizQuestionState.PLAYER_ANSWERS_DISPLAYED
                                                || state.value == QuizQuestionState.SCORES
                                        },
                                    state.value
                                    ),
                                contentDescription = null
                            )

                            Column(Modifier.fillMaxSize().aspectRatio(1207.9f/529.5f).border(color = Color.Transparent, width = 1.dp)) {
                                //Question
                                Row(Modifier.weight(182.77f).fillMaxSize().border(color = Color.Transparent, width = 1.dp)) {
                                    val fontQuestion = FontFamily(org.jetbrains.compose.resources.Font(Res.font.Raleway_Bold))

                                    Box(Modifier.weight(0.1f))
                                    Text(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .wrapContentHeight(Alignment.CenterVertically)
                                            //.padding(8.dp)
                                            //.padding(16.dp)
                                            .weight(0.8f),
                                        //.background(Color.Blue, CircleShape)
                                        //.wrapContentHeight(align = Alignment.CenterVertically),
                                        color = Color.Black,
                                        text = "${currentQuestion.n}) ${currentQuestion.question}",
                                        textAlign = TextAlign.Center,
                                        fontFamily = fontQuestion,
                                        fontWeight = FontWeight.Normal,
                                        fontSize = TextUnit(35f, TextUnitType.Sp),
                                        lineHeight = TextUnit(50f, TextUnitType.Sp)
                                    )
                                    Box(Modifier.weight(0.1f))

                                }
                                Box(Modifier.weight(271.49f - 182.77f))
                                Row(Modifier.weight(94.97f).fillMaxSize().border(color = Color.Transparent, width = 1.dp)) {
                                    Box(Modifier.weight(56.19f))
                                    //A
                                    Box(Modifier.weight(458.47f).fillMaxSize().border(color = Color.Transparent, width = 1.dp)) {
                                        Answer2(
                                            modifier = answerModifier,
                                            question = currentQuestion,
                                            answer = AnswerEnum.A,
                                            idPosition = AnswerIdPositionEnum.RIGHT,
                                            correctAnswer = correctAnswer.value,
                                            state = state.value,
                                            adminAction::onAnswerRevealed
                                        )
                                    }
                                    Box(Modifier.weight(678.48f - 56.19f - 458.47f))
                                    //B
                                    Box(Modifier.weight(458.47f).fillMaxSize().border(color = Color.Transparent, width = 1.dp)) {
                                        Answer2(
                                            modifier = answerModifier,
                                            question = currentQuestion,
                                            answer = AnswerEnum.B,
                                            idPosition = AnswerIdPositionEnum.RIGHT,
                                            correctAnswer = correctAnswer.value,
                                            state = state.value,
                                            adminAction::onAnswerRevealed
                                        )
                                    }
                                    Box(Modifier.weight(1207.9f - 678.48f - 458.47f))
                                }
                                Box(Modifier.weight(421.77f - 271.49f - 94.97f))
                                Row(Modifier.weight(94.97f).fillMaxSize().border(color = Color.Transparent, width = 1.dp)) {
                                    Box(Modifier.weight(56.19f))
                                    //C
                                    Box(Modifier.weight(458.47f).fillMaxSize().border(color = Color.Transparent, width = 1.dp)) {
                                        Answer2(
                                            modifier = answerModifier,
                                            question = currentQuestion,
                                            answer = AnswerEnum.C,
                                            idPosition = AnswerIdPositionEnum.RIGHT,
                                            correctAnswer = correctAnswer.value,
                                            state = state.value,
                                            adminAction::onAnswerRevealed
                                        )
                                    }
                                    Box(Modifier.weight(678.48f - 56.19f - 458.47f))
                                    //D
                                    Box(Modifier.weight(458.47f).fillMaxSize().border(color = Color.Transparent, width = 1.dp)) {
                                        Answer2(
                                            modifier = answerModifier,
                                            question = currentQuestion,
                                            answer = AnswerEnum.D,
                                            idPosition = AnswerIdPositionEnum.RIGHT,
                                            correctAnswer = correctAnswer.value,
                                            state = state.value,
                                            adminAction::onAnswerRevealed
                                        )
                                    }
                                    Box(Modifier.weight(1207.9f - 678.48f - 458.47f))
                                }
                                Box(Modifier.weight(529.5f - 421.77f - 94.97f))
                            }
                        }




                        Box(Modifier.weight(0.19f - horizontalOffset))
                    }

                    Box(Modifier.weight(0.10f))
                }*/
            }
        }
    }
}
