package org.helios.quizlegrandconcours.util

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

@Composable
fun RowScope.repeatElementHorizontally(elementsToDisplay: Int, totalElement: Int = elementsToDisplay, element: @Composable RowScope.() -> Unit) {
    val paddingWeight = (totalElement - elementsToDisplay) / 2f

    if (paddingWeight > 0)
        Box(Modifier.weight(paddingWeight))

    repeat(elementsToDisplay) {
        element.invoke(this)
    }

    if (paddingWeight > 0)
        Box(Modifier.weight(paddingWeight))
}

@Composable
fun verticalPercentageOffset(offset: Float, element: @Composable RowScope.() -> Unit) {
    Column {
        if (offset > 0)
            Box(Modifier.weight(offset))

        Row(Modifier.weight(1f-offset)) {
            element.invoke(this)
        }
    }
}