package org.helios.quizlegrandconcours.api

import kotlinx.serialization.Serializable

@Serializable
data class PlayerInfoAPI(
    var nickname: String,
    val avatarURL: String?,
    val discordId: String
)
