package org.helios.quizlegrandconcours.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.helios.quizlegrandconcours.icons.TheFloorDuelLayout
import org.helios.quizlegrandconcours.icons.getThemeButtonImage
import org.helios.quizlegrandconcours.model.ITheme
import quizlegrandconcours.composeapp.generated.resources.Raleway_Bold
import quizlegrandconcours.composeapp.generated.resources.Res

enum class ThemeStatus(val color: Color, val blackTint: Boolean = false) {
    IDLE(Color.White),
    SELECTED(Color(0xFF00CE7A)),
    DISABLED(Color(0xFFFFD200), true)
}

@Composable
fun ThemeButton(
    theme: ITheme,
    widthRatio: Float? = null,
    textUnit: TextUnit? = null,
    onClick: (ITheme) -> Unit,
    displayText: Boolean = true,
    modifier: Modifier = Modifier,
    content: @Composable (BoxScope.() -> Unit)? = null
) {
    Box(modifier
        .aspectRatio(widthRatio ?: (385.74f / 125.78f), true)
        //.weight(1f)
        //.align(Alignment.CenterVertically).border(1.dp, Color.Transparent)
    ) {

        Image(
            modifier = Modifier.fillMaxSize(),
            imageVector = getThemeButtonImage(theme.status, customWidthRatio = widthRatio),
            contentDescription = null
        )

        val fontTheme = FontFamily(org.jetbrains.compose.resources.Font(Res.font.Raleway_Bold))
        Column {
            Spacer(Modifier.weight(30f))
            Row(Modifier.weight(84.42f)) {
                Box(Modifier.weight(27.16f))
                Button(
                    modifier = Modifier.weight(348.48f).fillMaxSize().border(1.dp, Color.Transparent),
                    colors = ButtonDefaults.textButtonColors(Color.Transparent),
                    contentPadding = PaddingValues(vertical = 0.dp),
                    elevation = null,
                    onClick = { onClick.invoke(theme) }
                ) {
                    if (!displayText) return@Button

                    Text(
                        theme.theme,
                        modifier = Modifier.border(1.dp, Color.Transparent),
                        color = Color.Black,
                        fontFamily = fontTheme,
                        textAlign = TextAlign.Center,
                        fontSize = textUnit ?: TextUnit(34f, TextUnitType.Sp),
                        fontWeight = FontWeight.Bold,
                        lineHeight = 34.sp,
                        maxLines = 2
                    )
                }
                Box(Modifier.weight(385.74f - 348.48f - 27.16f))
            }
            Spacer(Modifier.weight(125.78f - 84.42f - 30f))
        }

        content?.invoke(this)
    }
}
