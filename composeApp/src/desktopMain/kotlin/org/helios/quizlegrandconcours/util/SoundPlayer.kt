package org.helios.quizlegrandconcours.util

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import quizlegrandconcours.composeapp.generated.resources.Res
import java.io.ByteArrayInputStream
import javax.sound.sampled.AudioSystem
import javax.sound.sampled.Clip

class SoundPlayer {
    private val cachedSound = mutableMapOf<String, ByteArray>()

    //private val soundPlayer = SoundPlayer()
    private var ambientMusic: Clip? = null

    suspend fun playSound(clipPath: String, stopAmbientSound: Boolean = false, action: Clip.() -> Unit) {
        if (stopAmbientSound) {
            stopAmbientSound()
        }
        getClip(clipPath).action()
    }

    suspend fun playAmbientSound(clipPath: String, action: Clip.() -> Unit) {
        stopAmbientSound()
        ambientMusic = getClip(clipPath)
        ambientMusic?.action()
    }

    fun getAmbientSound(action: Clip.() -> Unit) {
        ambientMusic?.action()
    }

    fun stopAmbientSound() {
        ambientMusic?.stop()
        ambientMusic = null
    }

    private suspend fun getClip(path: String): Clip {
        val audioData = cachedSound.getOrPut(path) {
            Res.readBytes(path)
        }

        return withContext(Dispatchers.IO) {
            val audioInputStream = AudioSystem.getAudioInputStream(ByteArrayInputStream(audioData))
            AudioSystem.getClip().also { clip ->
                clip.open(audioInputStream)
            }
        }
    }
}
