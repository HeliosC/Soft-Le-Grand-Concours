package org.helios.quizlegrandconcours.component.theFloor

import androidx.annotation.IntRange
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.helios.quizlegrandconcours.component.admin.AdminButton

@Composable
fun RowScope.TheFloorAddAndRemoveButton(
    @IntRange(0, 1) theFloorPlayer:  Int,
    baseScore: Int,
    getText: (Int) -> String,
    onClick: (Int, Int) -> Unit
) {
    AdminButton("+${getText(baseScore)}") { onClick(theFloorPlayer, baseScore) }
    AdminButton("-${getText(baseScore)}") { onClick(theFloorPlayer, -baseScore) }
}

@Composable
fun TheFloorAddAndRemoveButtonPlayers(
    modifier: Modifier,
    baseScore: Int,
    getText: (Int, Int) -> String,
    onClick: (Int, Int) -> Unit
) {
    Row(modifier) {
        TheFloorAddAndRemoveButton(theFloorPlayer = 0, baseScore = baseScore, getText = { getText(0, baseScore) }, onClick = onClick)
        TheFloorAddAndRemoveButton(theFloorPlayer = 1, baseScore = baseScore, getText = { getText(1, baseScore) }, onClick = onClick)
    }
}
