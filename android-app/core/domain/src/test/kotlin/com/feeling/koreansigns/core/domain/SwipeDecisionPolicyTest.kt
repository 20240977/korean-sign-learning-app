package com.feeling.koreansigns.core.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SwipeDecisionPolicyTest {
    @Test
    fun thresholdAndDirectionAreStable() {
        assertNull(SwipeDecisionPolicy.resolve(-35f, 100f))
        assertNull(SwipeDecisionPolicy.resolve(35f, 100f))
        assertEquals(RecallAnswer.I_KNOW, SwipeDecisionPolicy.resolve(-36f, 100f))
        assertEquals(RecallAnswer.NOT_YET, SwipeDecisionPolicy.resolve(36f, 100f))
        assertEquals(RecallAnswer.I_KNOW, SwipeDecisionPolicy.resolve(-180f, 300f))
    }

    @Test
    fun cancellationAndInvalidMeasurementsNeverAnswer() {
        assertNull(SwipeDecisionPolicy.resolve(100f, 100f, cancelled = true))
        listOf(0f, -1f, Float.NaN, Float.POSITIVE_INFINITY).forEach {
            assertNull(SwipeDecisionPolicy.resolve(100f, it))
        }
        assertNull(SwipeDecisionPolicy.resolve(Float.NaN, 100f))
        assertNull(SwipeDecisionPolicy.resolve(Float.POSITIVE_INFINITY, 100f))
    }
}
