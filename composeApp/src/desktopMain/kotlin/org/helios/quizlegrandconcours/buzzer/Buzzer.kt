package org.helios.quizlegrandconcours.buzzer
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.*
import okio.ByteString
import java.util.concurrent.TimeUnit

object Buzzer {
    fun initWebSocket(onMessage: (IBuzzData) -> Unit): WebSocket {
        val client = OkHttpClient.Builder()
            .readTimeout(0, TimeUnit.MILLISECONDS) // pour garder la connexion active
            .build()

        val request = Request.Builder()
            .url("wss://justbuzz.in/socket.io/?EIO=4&transport=websocket")
            .build()

        val webSocketListener = object : WebSocketListener() {
            override fun onOpen(webSocket: WebSocket, response: Response) {
                println("WS: Connected to WebSocket!")
                // Envoie un message initial pour établir la connexion Socket.IO
                webSocket.send("40")
            }

            override fun onMessage(webSocket: WebSocket, text: String) {
                if (text != "2") {
                    println("WS: Received text message: $text")
                }

                // Répond au ping avec un pong ("3") pour garder la connexion active
                if (text == "2") {
                    webSocket.send("3")
                }
                // Souscrit à l'evenement
                else if (text.startsWith("40")) {
                    webSocket.send("42[\"joinroomhost\",{\"id\":\"heliosquiz\"}]")
                }
                else if (text.startsWith("42")) {
                    if (text.length > 2) {
                        val textFormatted = text
                            .substring(3, text.lastIndex)
                            .split(",", limit = 2)

                        val event = textFormatted.first().removePrefix("\"").removeSuffix("\"")

                        when(event) {
                            "newbuzz" -> {
                                if (textFormatted.size == 2) {
                                    val data = Json.decodeFromString(NewBuzzData.serializer(), textFormatted.last())
                                    onMessage(data)
                                }
                            }
                            "remove_buzz" -> {
                                if (textFormatted.size == 2) {
                                    val data = Json.decodeFromString(RemoveBuzzData.serializer(), textFormatted.last())
                                    onMessage(data)
                                }
                            }
                            "remove_all" -> {
                                onMessage(RemoveAllBuzzData)
                            }
                        }
                    }
                }
            }

            override fun onMessage(webSocket: WebSocket, bytes: ByteString) {
                println("WS: Received binary message: ${bytes.hex()}")
            }

            override fun onClosing(webSocket: WebSocket, code: Int, reason: String) {
                println("WS: Closing WebSocket: $code / $reason")
                webSocket.close(1000, null)
            }

            override fun onClosed(webSocket: WebSocket, code: Int, reason: String) {
                println("WS: WebSocket closed: $code / $reason")
            }

            override fun onFailure(webSocket: WebSocket, t: Throwable, response: Response?) {
                println("WS: WebSocket error: ${t.message}")
            }
        }

        val webSocket = client.newWebSocket(request, webSocketListener)
        return webSocket
    }
}

data class BuzzEvent(
    val event: String,
    val data: IBuzzData
)

sealed interface IBuzzData

@Serializable
data class NewBuzzData (
    val name: String,
    val room: String,
    val user: String? = null
): IBuzzData

@Serializable
data object RemoveAllBuzzData: IBuzzData

@Serializable
data class RemoveBuzzData (
    val user: String
): IBuzzData
