package org.helios.quizlegrandconcours.util

import korlibs.io.lang.parseInt

object ApiClient {
    fun clientIdToPlayerId(clientId: String): Int =
        clientId.takeLast(9).parseInt()
}
