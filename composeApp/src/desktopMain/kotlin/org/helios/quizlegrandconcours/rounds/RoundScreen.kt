package org.helios.quizlegrandconcours.rounds

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import org.helios.quizlegrandconcours.IAdminAction
import org.helios.quizlegrandconcours.IChangeUserName
import org.helios.quizlegrandconcours.IDeskButtonHeightChange
import org.helios.quizlegrandconcours.model.GameUIState
import org.helios.quizlegrandconcours.model.Round
import org.helios.quizlegrandconcours.model.RoundState
import org.helios.quizlegrandconcours.viewmodel.HomeViewModel
import org.helios.quizlegrandconcours.viewmodel.PodiumViewModel
import org.helios.quizlegrandconcours.viewmodel.QCMViewModel
import org.helios.quizlegrandconcours.viewmodel.RoundViewModel
import org.helios.quizlegrandconcours.model.RoundsUIState
import org.helios.quizlegrandconcours.rounds.final.AppFINAL
import org.helios.quizlegrandconcours.rounds.qcm.App
import org.helios.quizlegrandconcours.rounds.theFloor.AppTheFloor
import org.helios.quizlegrandconcours.viewmodel.FinalViewModel
import org.helios.quizlegrandconcours.viewmodel.TheFloorViewModel

@Composable
fun ShowRoundScreen(
    roundsState: RoundsUIState,// = RoundsViewModel(),
    gameState: GameUIState,
    deskButtonHeight: Int,
    deskButtonHeightChange: IDeskButtonHeightChange,
    deskHeightUpdate: Boolean,
    adminAction: IAdminAction,
    iChangeUsername: IChangeUserName
) {
    //val uiState by roundsViewModel.uiState.collectAsStateWithLifecycle()
    val currentRoundIndex by roundsState.currentRoundIndex.collectAsState()
    val roundWithTag = roundsState.roundsVM[currentRoundIndex]

    RoundScreen(
        roundVM = roundWithTag.second,
        currentRoundIndex = roundsState.currentRoundIndex.value,
        //roundsViewModel = roundsViewModel,
        gameState = gameState,
        deskButtonHeight = deskButtonHeight,
        deskButtonHeightChange = deskButtonHeightChange,
        deskHeightUpdate = deskHeightUpdate,
        adminAction = adminAction,
        iChangeUsername = iChangeUsername
    )
}

@Composable
fun RoundScreen(
    roundVM: RoundViewModel<out Round, out RoundState>,
    currentRoundIndex: Int,
    //roundsViewModel: RoundsViewModel,
    gameState: GameUIState,
    deskButtonHeight: Int,
    deskButtonHeightChange: IDeskButtonHeightChange,
    deskHeightUpdate: Boolean,
    adminAction: IAdminAction,
    iChangeUsername: IChangeUserName
) {
    when (roundVM) {
        is HomeViewModel -> Home()
        is QCMViewModel -> App(
            /*players = roundVM.state.players,
            desksState = roundVM.state.desksState,
            answers = roundVM.state.answers,
            scores = roundVM.state.scores,
            currentQuestion = roundVM.state.questions.getOrNull(roundVM.state.currentQuestion),
            questionState = roundVM.state.questionState,
            correctAnswer = roundVM.state.correctAnswer,
            isPreviousQuestionDisplayed = roundVM.state.isPreviousQuestionDisplayed,*/

            viewModel = roundVM,
            tieBreakData = gameState.tieBreakData,
            playerVoiceState = gameState.playerVoiceState,
            deskButtonHeight = deskButtonHeight,
            deskButtonHeightChange = deskButtonHeightChange,
            deskHeightUpdate = deskHeightUpdate,
            //adminAction = adminAction,
            iChangeUsername = iChangeUsername
        )
        is TheFloorViewModel ->
            AppTheFloor(
                viewModel = roundVM,
                playerVoiceState = gameState.playerVoiceState,
                deskButtonHeight = deskButtonHeight,
                deskButtonHeightChange = deskButtonHeightChange,
                deskHeightUpdate = deskHeightUpdate,
                iChangeUsername = iChangeUsername
            )
        is FinalViewModel -> AppFINAL(
            viewModel = roundVM,
            playerVoiceState = gameState.playerVoiceState,
            deskButtonHeight = deskButtonHeight,
            deskButtonHeightChange = deskButtonHeightChange,
            deskHeightUpdate = deskHeightUpdate,
            iChangeUsername = iChangeUsername
        )
        is PodiumViewModel -> Podium(
            viewModel = roundVM,
            /*orderedPlayers = roundVM.state.players,
            scores = roundVM.state.scores,*/
            playerVoiceState = gameState.playerVoiceState
        )
    }
}
