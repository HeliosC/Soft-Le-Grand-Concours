package org.helios.quizlegrandconcours.util

import quizlegrandconcours.composeapp.generated.resources.Res

object ImageUtil {
    suspend fun findImageResourceWithoutExtension(pathWithoutExtension: String): ByteArray? {
        val extensions = listOf("jpg", "png", "jpeg", "webp")

        for (ext in extensions) {
            val pathWithExtension = "$pathWithoutExtension.$ext"
            try {
                return Res.readBytes(pathWithExtension)
            } catch (_: Exception) { }
        }

        return null
    }

    fun findImagePathWithoutExtension(pathWithoutExtension: String): String? {
        val extensions = listOf("jpg", "png", "jpeg", "webp")

        for (ext in extensions) {
            val pathWithExtension = "$pathWithoutExtension.$ext"
            try {
                Res.getUri(pathWithExtension)
                return pathWithExtension
            } catch (_: Exception) { }
        }

        return null
    }
}
