package org.helios.quizlegrandconcours.rounds.theFloor

import org.helios.quizlegrandconcours.util.GlobalConst

object TheFloorConst {
    val FORMAT: TheFloorFormat = TheFloorFormat.CUP
    const val MAX_DUELS_PER_PLAYER = 2
    const val CAN_ELIMINATE_IN_ROUND = false

    const val ANIM_DURATION = 1000

    object Sound {
        const val CORRECT = "files/sound/the_floor_correct.wav"
        const val INCORRECT = "files/sound/the_floor_incorrect.wav"
        const val COUNTDOWN = "files/sound/the_floor_countdown.wav"
        const val TIMEOUT = GlobalConst.Sound.TIMEOUT
    }

    enum class TheFloorFormat {
        /** [MAX_DUELS_PER_PLAYER] duels for everyone, Top N qualified */
        CHAMPIONSHIP,
        /** 1 duel lose = eliminate, 2 rounds */
        CUP
    }
}
