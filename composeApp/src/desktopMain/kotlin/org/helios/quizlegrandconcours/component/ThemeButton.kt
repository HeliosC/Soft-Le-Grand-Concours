package org.helios.quizlegrandconcours.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.Text
import androidx.compose.material.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.helios.quizlegrandconcours.IAdminAction
import org.helios.quizlegrandconcours.icons.getThemeButtonImage
import org.helios.quizlegrandconcours.model.ThemeWithQuestionsData
import quizlegrandconcours.composeapp.generated.resources.Raleway_Bold
import quizlegrandconcours.composeapp.generated.resources.Res

enum class ThemeStatus(val color: Color, val blackTint: Boolean = false) {
    IDLE(Color.White),
    SELECTED(Color(0xFF00CE7A)),
    DISABLED(Color(0xFFFFD200), true)
}

@Composable
fun RowScope.ThemeButton(
    theme: ThemeWithQuestionsData,
    themes: List<ThemeWithQuestionsData>,
    adminAction: IAdminAction,
    modifier: Modifier = Modifier
) {
    Box(modifier.weight(1f)
        //.fillMaxHeight(1f)
        .aspectRatio(385.74f/125.78f, true)
        .align(Alignment.CenterVertically).border(1.dp, Color.Transparent)) {

        Image(
            modifier = Modifier.fillMaxSize(),
            imageVector = getThemeButtonImage(theme.status),
            contentDescription = null
        )

        val fontTheme = FontFamily(org.jetbrains.compose.resources.Font(Res.font.Raleway_Bold))
        Column {
            Box(Modifier.weight(30f))
            Row(Modifier.weight(84.42f)) {
                Box(Modifier.weight(27.16f))
                Button(
                    modifier = Modifier.weight(348.48f).fillMaxSize().border(1.dp, Color.Transparent),
                    colors = ButtonDefaults.textButtonColors(Color.Transparent),
                    contentPadding = PaddingValues(vertical = 0.dp),
                    elevation = null,
                    onClick = { adminAction.selectTheme(themes.indexOf(theme)) }
                ) {
                    Text(
                        theme.theme,
                        modifier = Modifier.border(1.dp, Color.Transparent),
                        color = Color.Black,
                        fontFamily = fontTheme,
                        textAlign = TextAlign.Center,
                        fontSize = TextUnit(34f, TextUnitType.Sp),
                        fontWeight = FontWeight.Bold,
                        lineHeight = 34.sp,
                        maxLines = 2
                    )
                }
                Box(Modifier.weight(385.74f - 348.48f - 27.16f))
            }
            Box(Modifier.weight(125.78f - 84.42f - 30f))
        }

    }
}