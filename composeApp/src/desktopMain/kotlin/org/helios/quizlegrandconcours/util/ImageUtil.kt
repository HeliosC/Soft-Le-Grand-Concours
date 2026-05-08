package org.helios.quizlegrandconcours.util

import quizlegrandconcours.composeapp.generated.resources.Res

object ImageUtil {
    suspend fun findImageResourceWithoutExtension(pathWithoutExtension: String): ByteArray? {
        val extensions = listOf("jpg", "png", "jpeg", "webp")

        for (ext in extensions) {
            val pathWithExtension = "$pathWithoutExtension.$ext"
            try {
                return Res.readBytes(pathWithExtension)
            } catch (e: Exception) {
                //println(pathWithExtension)
                //println(e)
            }
        }

        return null
    }
}