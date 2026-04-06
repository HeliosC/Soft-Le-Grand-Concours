package org.helios.quizlegrandconcours.component.admin

import androidx.compose.foundation.layout.RowScope
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import org.helios.quizlegrandconcours.component.SmallButton

@Composable
fun RowScope.AdminButton(
    text: String,
    onClick: () -> Unit
) {
    SmallButton(
        modifier = adminButtonStyle.weight(1f),
        onClick = onClick
    ) {
        Text(text)
    }
}
