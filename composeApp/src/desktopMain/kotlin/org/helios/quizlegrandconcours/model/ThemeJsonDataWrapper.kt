package org.helios.quizlegrandconcours.model

import kotlinx.serialization.Serializable

@Serializable
data class ThemeJsonDataWrapper(
    val themes: List<String>
)