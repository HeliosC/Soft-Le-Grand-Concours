package org.helios.quizlegrandconcours.util

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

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
fun verticalGrid3Layers(position: Int, withBuzzer: Boolean = false, element: @Composable RowScope.() -> Unit) {
    Box(Modifier.fillMaxSize()) {
        Column {
            val withBuzzerOffset = if (withBuzzer) 0.02f else 0f
            
            if (position > 0)
                Box(Modifier.weight(if(position == 1) 0.3f else 0.60f - withBuzzerOffset))
            else if (withBuzzer)
                Box(Modifier.weight(withBuzzerOffset))

            Row(Modifier.weight(0.40f).border(1.dp, Color.Transparent)) {
                element.invoke(this)
            }

            if (position < 2)
                Box(Modifier.weight(if(position == 1) 0.3f else 0.60f - withBuzzerOffset))
            else if (withBuzzer)
                Box(Modifier.weight(withBuzzerOffset))
        }
    }
}

@Composable
fun verticalGrid2Layers(position: Int, withBuzzer: Boolean = false, element: @Composable RowScope.() -> Unit) {
    Box(Modifier.fillMaxSize()) {
        Column {
            val withBuzzerOffset = if (withBuzzer) 0.02f else 0f

            val elementWeight = 0.45f
            val offset = 0.5f

            Column {
                Box(Modifier.weight(if (position == 0) 1 - elementWeight - offset else offset))

                Row(Modifier.weight(elementWeight).background(Color.Transparent)) {
                    element.invoke(this)
                }

                Box(Modifier.weight(if (position == 0) offset else 1 - elementWeight - offset))
            }
        }
    }
}

/*@Composable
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
}*/

@Composable
fun verticalGrid1Layer(modifier: Modifier = Modifier, element: @Composable RowScope.() -> Unit) {
    Box(modifier.fillMaxSize()) {
        val elementWeight = 0.5f
        Column {
            //Box(Modifier.weight((1-elementWeight)/2))
            Box(Modifier.weight(25f))

            //Row(Modifier.weight(elementWeight).background(Color.Transparent)) {
            Row(Modifier.weight(65f).background(Color.Transparent)) {
                element.invoke(this)
            }

            //Box(Modifier.weight((1-elementWeight)/2))
            Box(Modifier.weight(10f))
        }
    }
}