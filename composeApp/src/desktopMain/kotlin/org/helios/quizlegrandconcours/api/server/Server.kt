package org.helios.quizlegrandconcours.api.server

import io.ktor.serialization.kotlinx.json.*
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import io.ktor.server.plugins.contentnegotiation.*
import kotlinx.serialization.json.Json

object Server {
    fun getServer(callback: IServer): EmbeddedServer<NettyApplicationEngine, NettyApplicationEngine.Configuration> {
        return embeddedServer(Netty, port = 8080) {
            install(ContentNegotiation) {
                json(Json {
                    prettyPrint = true
                    coerceInputValues = true
                    ignoreUnknownKeys = true
                })
            }
            configureRouting(callback)
        }
    }
}
