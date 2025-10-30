package org.helios.quizlegrandconcours.util

import kotlinx.serialization.json.Json
import java.io.File

object DataFileManager {
    inline fun <reified T> loadList(filePath: String): List<T> {
        val jsonString = File("src/commonMain/composeResources/$filePath").readText()
        return try {
            Json.decodeFromString(jsonString)
        } catch (e: Exception) {
            println("FAILED TO PARSE $filePath - $e")
            listOf()
        }
    }
}
