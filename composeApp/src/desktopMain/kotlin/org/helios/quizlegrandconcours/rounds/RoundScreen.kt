package org.helios.quizlegrandconcours.rounds

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.window.WindowState
import org.helios.quizlegrandconcours.adminactions.IChangeUserName
import org.helios.quizlegrandconcours.adminactions.IDeskButtonHeightChange
import org.helios.quizlegrandconcours.viewmodel.GameViewModel
import org.helios.quizlegrandconcours.model.round.Round
import org.helios.quizlegrandconcours.model.round.RoundState
import org.helios.quizlegrandconcours.viewmodel.HomeViewModel
import org.helios.quizlegrandconcours.viewmodel.PodiumViewModel
import org.helios.quizlegrandconcours.viewmodel.QCMViewModel
import org.helios.quizlegrandconcours.viewmodel.RoundViewModel
import org.helios.quizlegrandconcours.model.round.RoundsUIState
import org.helios.quizlegrandconcours.rounds.themeRush.ThemeRushRoundScreen
import org.helios.quizlegrandconcours.rounds.minute.AppMinute
import org.helios.quizlegrandconcours.rounds.winningPoints.WinningPointsRoundScreen
import org.helios.quizlegrandconcours.rounds.home.Home
import org.helios.quizlegrandconcours.rounds.podium.Podium
import org.helios.quizlegrandconcours.rounds.qcm.App
import org.helios.quizlegrandconcours.rounds.theFloor.AppTheFloor
import org.helios.quizlegrandconcours.util.SoundPlayer
import org.helios.quizlegrandconcours.viewmodel.WinningPointsViewModel
import org.helios.quizlegrandconcours.viewmodel.ThemeRushViewModel
import org.helios.quizlegrandconcours.viewmodel.MinuteViewModel
import org.helios.quizlegrandconcours.viewmodel.TheFloorViewModel

@Composable
fun ShowRoundScreen(
    roundsState: RoundsUIState,// = RoundsViewModel(),
    gameState: GameViewModel.GameUIState,
    soundPlayer: SoundPlayer,
    mainWindowState: WindowState,
    deskButtonHeight: Int,
    deskButtonHeightChange: IDeskButtonHeightChange,
    deskHeightUpdate: Boolean,
    iChangeUsername: IChangeUserName
) {
    val currentRoundIndex by roundsState.currentRoundIndex.collectAsState()
    val roundWithTag = roundsState.roundsVM[currentRoundIndex]

    RoundScreen(
        roundVM = roundWithTag.second,
        gameState = gameState,
        soundPlayer = soundPlayer,
        mainWindowState = mainWindowState,
        deskButtonHeight = deskButtonHeight,
        deskButtonHeightChange = deskButtonHeightChange,
        deskHeightUpdate = deskHeightUpdate,
        iChangeUsername = iChangeUsername
    )
}

@Composable
fun RoundScreen(
    roundVM: RoundViewModel<out Round, out RoundState>,
    gameState: GameViewModel.GameUIState,
    soundPlayer: SoundPlayer,
    mainWindowState: WindowState,
    deskButtonHeight: Int,
    deskButtonHeightChange: IDeskButtonHeightChange,
    deskHeightUpdate: Boolean,
    iChangeUsername: IChangeUserName
) {
    when (roundVM) {
        is HomeViewModel -> Home()
        is QCMViewModel -> App(
            viewModel = roundVM,
            tieBreakData = gameState.tieBreakData,
            playerVoiceState = gameState.playerVoiceState,
            deskButtonHeight = deskButtonHeight,
            deskButtonHeightChange = deskButtonHeightChange,
            deskHeightUpdate = deskHeightUpdate,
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

        is MinuteViewModel -> AppMinute(
            viewModel = roundVM,
            playerVoiceState = gameState.playerVoiceState,
            deskButtonHeightChange = deskButtonHeightChange,
            deskButtonHeight = deskButtonHeight,
            deskHeightUpdate = deskHeightUpdate,
            iChangeUsername = iChangeUsername
        )

        is ThemeRushViewModel -> ThemeRushRoundScreen(
            viewModel = roundVM,
            soundPlayer = soundPlayer,
            mainWindowState = mainWindowState,
            tieBreakData = gameState.tieBreakData,
            playerVoiceState = gameState.playerVoiceState,
            deskButtonHeightChange = deskButtonHeightChange,
            deskButtonHeight = deskButtonHeight,
            deskHeightUpdate = deskHeightUpdate,
            iChangeUsername = iChangeUsername
        )

        is WinningPointsViewModel -> WinningPointsRoundScreen(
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
