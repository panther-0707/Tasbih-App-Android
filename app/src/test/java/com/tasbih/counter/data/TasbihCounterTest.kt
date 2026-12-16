package com.tasbih.counter.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TasbihCounterTest {
    @Test
    fun incrementAtDisplayLimitWrapsCountAndStillRecordsDailyTap() {
        val result = calculateIncrementResult(
            current = TasbihCounter.MAX_COUNT,
            todayCount = 12,
            sets = 4,
            continueMode = true,
            goal = 100
        )

        assertEquals(0, result.count)
        assertEquals(13, result.todayCount)
        assertEquals(4, result.sets)
        assertFalse(result.goalReached)
        assertFalse(result.continueMode)
    }

    @Test
    fun incrementCrossingGoalAwardsOneSet() {
        val result = calculateIncrementResult(
            current = 32,
            todayCount = 50,
            sets = 2,
            continueMode = false,
            goal = 33
        )

        assertEquals(33, result.count)
        assertEquals(51, result.todayCount)
        assertEquals(3, result.sets)
        assertTrue(result.goalReached)
        assertFalse(result.continueMode)
    }

    @Test
    fun incrementInContinueModeDoesNotAwardAnotherSet() {
        val result = calculateIncrementResult(
            current = 33,
            todayCount = 50,
            sets = 2,
            continueMode = true,
            goal = 33
        )

        assertEquals(34, result.count)
        assertEquals(51, result.todayCount)
        assertEquals(2, result.sets)
        assertFalse(result.goalReached)
        assertTrue(result.continueMode)
    }
}
