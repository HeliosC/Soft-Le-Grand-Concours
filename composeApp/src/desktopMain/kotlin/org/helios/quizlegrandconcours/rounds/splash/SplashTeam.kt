package org.helios.quizlegrandconcours.rounds.splash

import androidx.compose.ui.graphics.Color
import kotlinx.serialization.Serializable
import org.helios.quizlegrandconcours.api.PlayerInfoAPI

@Serializable
data class SplashTeam(
    val player1: Int,
    val player2: Int,
    val type: Type
) {
    val players
        get() = listOf(player1, player2)

    enum class Type(
        val color: Color
    ) {
        A(Color.Companion.Blue),
        B(Color.Companion.Green),
        C(Color.Companion.Red),
    }
}
