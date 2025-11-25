package org.helios.quizlegrandconcours.util

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import quizlegrandconcours.composeapp.generated.resources.Res
import java.io.ByteArrayInputStream
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.Clip

class SoundPlayer {
    private val cachedSound = mutableMapOf<String, ByteArray>()

    suspend fun play(path: String) {
        val audioData = cachedSound.getOrPut(path) {
            Res.readBytes(path)
        }

         withContext(Dispatchers.IO) {
            val audioInputStream = AudioSystem.getAudioInputStream(ByteArrayInputStream(audioData))
            val clip: Clip = AudioSystem.getClip()
            clip.open(audioInputStream)
            clip.start()
        }
    }
}
