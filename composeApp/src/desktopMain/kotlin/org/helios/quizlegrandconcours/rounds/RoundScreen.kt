package org.helios.quizlegrandconcours.rounds

import androidx.compose.runtime.Composable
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
import org.helios.quizlegrandconcours.rounds.themeRush.ThemeRushRoundScreen
import org.helios.quizlegrandconcours.rounds.minute.MinuteRoundScreen
import org.helios.quizlegrandconcours.rounds.winningPoints.WinningPointsRoundScreen
import org.helios.quizlegrandconcours.rounds.home.Home
import org.helios.quizlegrandconcours.rounds.losingPoints.LosingPointsRoundScreen
import org.helios.quizlegrandconcours.rounds.podium.Podium
import org.helios.quizlegrandconcours.rounds.qcm.QCMRoundScreen
import org.helios.quizlegrandconcours.rounds.splash.SplashRoundScreen
import org.helios.quizlegrandconcours.rounds.theFloor.TheFloorRoundScreen
import org.helios.quizlegrandconcours.util.SoundPlayer
import org.helios.quizlegrandconcours.viewmodel.LosingPointsViewModel
import org.helios.quizlegrandconcours.viewmodel.WinningPointsViewModel
import org.helios.quizlegrandconcours.viewmodel.ThemeRushViewModel
import org.helios.quizlegrandconcours.viewmodel.MinuteViewModel
import org.helios.quizlegrandconcours.viewmodel.SplashViewModel
import org.helios.quizlegrandconcours.viewmodel.TheFloorViewModel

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
        is QCMViewModel -> QCMRoundScreen(
            viewModel = roundVM,
            playersData = gameState.playersData,
            tieBreakData = gameState.tieBreakData,
            playerVoiceState = gameState.playerVoiceState,
            deskButtonHeight = deskButtonHeight,
            deskButtonHeightChange = deskButtonHeightChange,
            deskHeightUpdate = deskHeightUpdate,
            iChangeUsername = iChangeUsername
        )

        is TheFloorViewModel ->
            TheFloorRoundScreen(
                viewModel = roundVM,
                playersData = gameState.playersData,
                playerVoiceState = gameState.playerVoiceState,
                deskButtonHeight = deskButtonHeight,
                deskButtonHeightChange = deskButtonHeightChange,
                deskHeightUpdate = deskHeightUpdate,
                iChangeUsername = iChangeUsername
            )

        is SplashViewModel -> SplashRoundScreen(
            viewModel = roundVM,
            playersData = gameState.playersData,
            tieBreakData = gameState.tieBreakData,
            playerVoiceState = gameState.playerVoiceState,
            deskButtonHeightChange = deskButtonHeightChange,
            deskButtonHeight = deskButtonHeight,
            deskHeightUpdate = deskHeightUpdate,
            iChangeUsername = iChangeUsername
        )

        is MinuteViewModel -> MinuteRoundScreen(
            viewModel = roundVM,
            playersData = gameState.playersData,
            playerVoiceState = gameState.playerVoiceState,
            deskButtonHeightChange = deskButtonHeightChange,
            deskButtonHeight = deskButtonHeight,
            deskHeightUpdate = deskHeightUpdate,
            iChangeUsername = iChangeUsername
        )

        is ThemeRushViewModel -> ThemeRushRoundScreen(
            viewModel = roundVM,
            playersData = gameState.playersData,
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
            playersData = gameState.playersData,
            playerVoiceState = gameState.playerVoiceState,
            deskButtonHeight = deskButtonHeight,
            deskButtonHeightChange = deskButtonHeightChange,
            deskHeightUpdate = deskHeightUpdate,
            iChangeUsername = iChangeUsername
        )

        is LosingPointsViewModel -> LosingPointsRoundScreen(
            viewModel = roundVM,
            playersData = gameState.playersData,
            playerVoiceState = gameState.playerVoiceState,
            deskButtonHeight = deskButtonHeight,
            deskButtonHeightChange = deskButtonHeightChange,
            deskHeightUpdate = deskHeightUpdate,
            iChangeUsername = iChangeUsername
        )

        is PodiumViewModel -> Podium(
            viewModel = roundVM,
            playersData = gameState.playersData,
            /*orderedPlayers = roundVM.state.players,
                        scores = roundVM.state.scores,*/
            playerVoiceState = gameState.playerVoiceState
        )
    }
}
