package org.helios.quizlegrandconcours.rounds.home

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.ui.tooling.preview.Preview
import quizlegrandconcours.composeapp.generated.resources.Accueil_v2
import quizlegrandconcours.composeapp.generated.resources.Res

@Composable
@Preview
fun Home() {
    Box(Modifier.fillMaxSize()) {
        Image(
            modifier = Modifier.fillMaxSize(),
            painter = painterResource(Res.drawable.Accueil_v2),
            contentDescription = ""
        )
    }
}
