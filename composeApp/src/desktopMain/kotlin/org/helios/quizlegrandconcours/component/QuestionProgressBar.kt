package org.helios.quizlegrandconcours.component

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.LinearProgressIndicator
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun QuestionProgressBar(
    modifier: Modifier,
    startLoading: Boolean
) {
    var isLoading by remember { mutableStateOf(false) }

    val progressAnimDuration = 13_000
    val progressAnimation by animateFloatAsState(
        targetValue = if (isLoading && startLoading) 1f else 0f,
        animationSpec = tween(durationMillis = if (isLoading && startLoading) progressAnimDuration else 0, easing = LinearEasing),
    )

    if (startLoading && !isLoading) {
        LaunchedEffect(key1 = true) {
            isLoading = true
        }
    }

    LinearProgressIndicator(
        progress = progressAnimation,
        modifier = modifier
            .fillMaxWidth()
            .height(16.dp)
            .clip(RoundedCornerShape(8.dp)),
    )
}