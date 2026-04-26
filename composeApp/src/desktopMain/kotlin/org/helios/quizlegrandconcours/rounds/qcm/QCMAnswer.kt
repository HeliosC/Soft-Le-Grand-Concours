package org.helios.quizlegrandconcours.rounds.qcm

import kotlinx.serialization.Serializable

@Serializable
data class QCMPlayerAnswer(
    val answer: Char?,
    val time: Int
)
