package org.helios.quizlegrandconcours.util

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

@Composable
fun RowScope.repeatElementHorizontally(elementsToDisplay: Int, totalElement: Int = elementsToDisplay, element: @Composable RowScope.(index: Int) -> Unit) {
    val paddingWeight = (totalElement - elementsToDisplay) / 2f

    if (paddingWeight > 0)
        Box(Modifier.weight(paddingWeight))

    repeat(elementsToDisplay) { index ->
        element.invoke(this, index)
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

@Composable
fun verticalGrid3Layers(position: Int, element: @Composable RowScope.() -> Unit) {
    Box(Modifier.fillMaxSize()) {
        Column {
            if (position > 0)
                Box(Modifier.weight(if(position == 1) 0.3f else 0.60f))

            Row(Modifier.weight(0.40f).background(Color.Transparent)) {
                element.invoke(this)
            }

            if (position < 2)
                Box(Modifier.weight(if(position == 1) 0.3f else 0.60f))
        }
    }
}

@Composable
fun verticalGrid2Layers(position: Int, element: @Composable RowScope.() -> Unit) {
    Box(Modifier.fillMaxSize()) {
        val elementWeight = 0.5f
        val offset = 0.001f
        Column {
            Box(Modifier.weight(if(position == 0) offset else elementWeight - offset))

            Row(Modifier.weight(elementWeight).background(Color.Transparent)) {
                element.invoke(this)
            }

            Box(Modifier.weight(if(position == 0) elementWeight - offset else offset))
        }
    }
}

@Composable
fun verticalGrid1Layer(element: @Composable RowScope.() -> Unit) {
    Box(Modifier.fillMaxSize()) {
        val elementWeight = 0.5f
        Column {
            Box(Modifier.weight((1-elementWeight)/2))

            Row(Modifier.weight(elementWeight).background(Color.Transparent)) {
                element.invoke(this)
            }

            Box(Modifier.weight((1-elementWeight)/2))
        }
    }
}