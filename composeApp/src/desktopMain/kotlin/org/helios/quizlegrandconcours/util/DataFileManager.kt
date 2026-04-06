package org.helios.quizlegrandconcours.util

import kotlinx.serialization.json.Json

object DataFileManager {
    inline fun <reified T> loadList(fileByteArray: ByteArray): List<T> {
        val jsonString = fileByteArray.decodeToString()
        return try {
            Json.decodeFromString(jsonString)
        } catch (e: Exception) {
            println("FAILED TO PARSE: loadList<${T::class}> - $e")
            listOf()
        }
    }
}
