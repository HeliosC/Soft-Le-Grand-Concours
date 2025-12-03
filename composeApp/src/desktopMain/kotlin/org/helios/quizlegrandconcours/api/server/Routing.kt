package org.helios.quizlegrandconcours.api.server

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import korlibs.io.async.launch
import kotlinx.serialization.Serializable
import java.util.Calendar
import java.util.Timer
import kotlin.concurrent.timerTask

interface IServer {
    fun onPostVoiceState(data: PlayerVoiceStateAPI)
}

fun Application.configureRouting(callback: IServer) {

    val lastEndVoice = mutableMapOf<String, Long>()

    routing {
        post("/voiceState") {
            suspend fun RoutingCall.onPostVoiceState(data: PlayerVoiceStateAPI) {
                callback.onPostVoiceState(data)
                this.respond(HttpStatusCode.OK, "POST /voiceState : ${data.id}, ${data.isSpeaking}")
            }

            try {
                val data = call.receive<PlayerVoiceStateAPI>()

                val currentTime = Calendar.getInstance().timeInMillis
                val lastEndVoicePlayer = lastEndVoice[data.id] ?: 0

                if (data.isSpeaking) {
                    //activate
                    if ((currentTime - lastEndVoicePlayer) > 300) {
                        call.onPostVoiceState(data)

                        //wait if it deactivates too fast
                    } else {
                        Timer().schedule(timerTask {
                            this@configureRouting.launch {
                                if (Calendar.getInstance().timeInMillis - (lastEndVoice[data.id] ?: 0) > 200) {
                                    call.onPostVoiceState(data)
                                } else {
                                    call.respond(HttpStatusCode.Locked, "POST /voiceState too soon")
                                }
                            }
                        }, 200)
                    }
                } else {
                    lastEndVoice[data.id] = currentTime
                    call.onPostVoiceState(data)
                }
            } catch (e: Exception) {
                println(e)
            }
        }
    }
}

@Serializable
data class PlayerVoiceStateAPI(
    val id: String,
    val isSpeaking: Boolean
)

@Serializable
data class PlayerVoiceStateUI(
    val id: String,
    val isSpeaking: Boolean
)
