package org.helios.quizlegrandconcours.component

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.TextUnitType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import org.helios.quizlegrandconcours.api.PlayerInfoAPI
import org.helios.quizlegrandconcours.icons.getPupitreBuzzerSvg
import org.helios.quizlegrandconcours.icons.getPupitreSvg
import org.jetbrains.compose.ui.tooling.preview.Preview
import quizlegrandconcours.composeapp.generated.resources.BD_Cartoon_Shout
import quizlegrandconcours.composeapp.generated.resources.BD_Cartoon_Shout2
import quizlegrandconcours.composeapp.generated.resources.Raleway_Bold
import quizlegrandconcours.composeapp.generated.resources.Res

@Composable
@Preview
fun PodiumPlayer(
    modifier: Modifier,
    player: PlayerInfoAPI,
    points: Int,
    isSpeaking: Boolean
) {
    val fontPodium = FontFamily(org.jetbrains.compose.resources.Font(Res.font.BD_Cartoon_Shout2))

    Column(modifier.width(IntrinsicSize.Max).border(1.dp, Color.Transparent)) {
        Box(Modifier.align(Alignment.CenterHorizontally).border(1.dp, Color.Transparent)) {
            AsyncImage(
                modifier = Modifier
                    .size(115.dp)
                    .clip(CircleShape)
                    .border(
                        width = if (isSpeaking) 8.dp else 3.dp,
                        color = if (isSpeaking) Color.Green else DeskState.IDLE.color,
                        shape = CircleShape
                    )
                    .background(Color.White),
                contentScale = ContentScale.Crop,
                model = player.avatarURL,
                contentDescription = "Player avatar",
                filterQuality = FilterQuality.High
            )
        }

        Text(
            player.nickname,
            modifier = Modifier.padding(top = 16.dp).align(Alignment.CenterHorizontally),
            color = DeskState.IDLE.color,
            fontFamily = fontPodium,
            fontSize = 24.sp,
            fontWeight = FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Clip,
            style = TextStyle(
                shadow = Shadow(
                    color = Color.Black,
                    offset = Offset(x = 2f, y = 4f)
                )
            )
        )

        Row(Modifier.padding(top = 8.dp, start = 1.dp).align(Alignment.CenterHorizontally).border(1.dp, Color.Transparent)) {
            val scoreShadow = TextStyle(
                shadow = Shadow(
                    color = DeskState.IDLE.color,
                    offset = Offset(x = 2f, y = 4f)
                )
            )

            Text(
                points.toString(),
                color = Color.Black,
                fontFamily = fontPodium,
                fontSize = 34.sp,
                fontWeight = FontWeight.Normal,
                style = scoreShadow
            )

            Text(
                " PTS",
                modifier = Modifier.align(Alignment.Bottom),
                color = Color.Black,
                fontFamily = fontPodium,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold,
                style = scoreShadow
            )
        }
    }
}
