// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import org.junit.Test;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class CookingTimerControllerTest {

    @Test
    public void stopwatch_countsElapsedSecondsAcrossPauses() {
        CookingTimerController.TimerState state = new CookingTimerController.TimerState();
        state.start(10_000L);
        assertTrue(state.isRunning());
        assertFalse(state.isCountdownMode());

        // Sub-second tick does not advance
        assertFalse(state.tick(10_500L));
        assertEquals(0L, state.getSecondsElapsed());

        // 3 seconds elapsed
        assertFalse(state.tick(13_200L));
        assertEquals(3L, state.getSecondsElapsed());

        // Pause and tick should not advance
        state.pause();
        assertFalse(state.isRunning());
        assertFalse(state.tick(20_000L));
        assertEquals(3L, state.getSecondsElapsed());

        // Reset clears stopwatch state
        state.reset();
        assertEquals(0L, state.getSecondsElapsed());
        assertFalse(state.isRunning());
    }

    @Test
    public void countdown_decrementsAndCompletesAtZero() {
        CookingTimerController.TimerState state = new CookingTimerController.TimerState();
        state.startCountdown(2, 1_000L);
        assertTrue(state.isRunning());
        assertTrue(state.isCountdownMode());
        assertEquals(120L, state.getCountdownRemainingSeconds());

        assertFalse(state.tick(61_000L));
        assertEquals(60L, state.getCountdownRemainingSeconds());
        assertTrue(state.isRunning());

        // Reaching zero returns true and stops timer
        assertTrue(state.tick(121_000L));
        assertEquals(0L, state.getCountdownRemainingSeconds());
        assertFalse(state.isRunning());
        assertFalse(state.isCountdownMode());
    }

    @Test
    public void formatMinutesSeconds_formatsZeroPaddedMinutesAndSeconds() {
        assertEquals("00:00", CookingTimerController.TimerState.formatMinutesSeconds(0));
        assertEquals("00:09", CookingTimerController.TimerState.formatMinutesSeconds(9));
        assertEquals("01:05", CookingTimerController.TimerState.formatMinutesSeconds(65));
        assertEquals("10:00", CookingTimerController.TimerState.formatMinutesSeconds(600));
        assertEquals("00:00", CookingTimerController.TimerState.formatMinutesSeconds(-5));
    }
}
