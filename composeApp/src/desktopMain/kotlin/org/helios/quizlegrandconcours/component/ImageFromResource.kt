package org.helios.quizlegrandconcours.component

import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.decodeToImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import coil3.compose.AsyncImage
import org.helios.quizlegrandconcours.model.QuestionResourceType
import quizlegrandconcours.composeapp.generated.resources.Res

@Composable
fun ImageFromResource(modifier: Modifier, resource: QuestionResourceType) {
    var bitmap: ByteArray? by remember { mutableStateOf(null) }

    LaunchedEffect(resource) {
        if (resource is QuestionResourceType.File) {
            bitmap = try {
                Res.readBytes(resource.file)
            } catch (e: Exception) {
                println(e)
                Res.readBytes("files/image_placeholder.png")
            }
        }
    }

    when (resource) {
        is QuestionResourceType.File -> bitmap?.decodeToImageBitmap()?.let { bitmap ->
            Image(
                modifier = modifier,
                painter =  BitmapPainter(bitmap),
                contentDescription = "Info image"
            )
        }
        is QuestionResourceType.Url -> AsyncImage(
            modifier = modifier,
            model = resource.url,
            contentDescription = "Info file",
            filterQuality = FilterQuality.High
        )
    }
}
