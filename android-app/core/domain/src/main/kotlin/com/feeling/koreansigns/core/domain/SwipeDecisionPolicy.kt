package com.feeling.koreansigns.core.domain

import kotlin.math.abs

object SwipeDecisionPolicy {
    private const val THRESHOLD = .36f

    fun resolve(
        displacement: Float,
        width: Float,
        cancelled: Boolean = false,
    ): RecallAnswer? {
        val valid = width.isFinite() && width > 0 && displacement.isFinite()
        return when {
            cancelled || !valid -> null
            abs(displacement) < width * THRESHOLD -> null
            displacement < 0 -> RecallAnswer.I_KNOW
            else -> RecallAnswer.NOT_YET
        }
    }
}
