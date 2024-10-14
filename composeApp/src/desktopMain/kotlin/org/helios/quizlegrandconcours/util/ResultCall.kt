package org.helios.quizlegrandconcours.util

import io.ktor.client.call.*
import io.ktor.client.statement.*


sealed class ResultCall<out T> {
    data class Success<out T>(val data: T, val status: Int): ResultCall<T>()
    data class Error<out T>(val exception: Exception): ResultCall<T>()
}

suspend inline fun <reified T> HttpResponse.toResource(): ResultCall<T> {
    return try {
        println("${this.status.value} ${this.status.description}")
        return ResultCall.Success(this.body(), this.status.value)
    } catch (e: Exception) {
        ResultCall.Error(e)
    }
}