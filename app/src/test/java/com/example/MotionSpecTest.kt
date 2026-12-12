package com.example

import com.example.ui.components.MotionSpecHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class MotionSpecTest {

    @Test
    fun isReducedMotionScale_detects_zero_and_tiny_scales() {
        assertTrue(MotionSpecHelper.isReducedMotionScale(0f))
        assertTrue(MotionSpecHelper.isReducedMotionScale(0.005f))
        assertTrue(MotionSpecHelper.isReducedMotionScale(-1f))
        assertFalse(MotionSpecHelper.isReducedMotionScale(0.5f))
        assertFalse(MotionSpecHelper.isReducedMotionScale(1.0f))
        assertFalse(MotionSpecHelper.isReducedMotionScale(1.5f))
    }

    @Test
    fun computeStaggerDelayMs_staggers_at_150ms_and_caps_at_maxDelay() {
        assertEquals(
            0,
            MotionSpecHelper.computeStaggerDelayMs(
                index = 0,
                stepDelayMs = 150,
                maxDelayMs = 900,
                reducedMotion = false
            )
        )
        assertEquals(
            150,
            MotionSpecHelper.computeStaggerDelayMs(
                index = 1,
                stepDelayMs = 150,
                maxDelayMs = 900,
                reducedMotion = false
            )
        )
        assertEquals(
            450,
            MotionSpecHelper.computeStaggerDelayMs(
                index = 3,
                stepDelayMs = 150,
                maxDelayMs = 900,
                reducedMotion = false
            )
        )
        assertEquals(
            900,
            MotionSpecHelper.computeStaggerDelayMs(
                index = 10,
                stepDelayMs = 150,
                maxDelayMs = 900,
                reducedMotion = false
            )
        )
    }

    @Test
    fun computeStaggerDelayMs_returns_zero_when_reduced_motion_enabled() {
        assertEquals(
            0,
            MotionSpecHelper.computeStaggerDelayMs(
                index = 4,
                stepDelayMs = 150,
                maxDelayMs = 900,
                reducedMotion = true
            )
        )
    }
}
