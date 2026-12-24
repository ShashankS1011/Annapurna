// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class WearCompanionStateHelperTest {

    @Test
    public void formatWearStepTitle_formatsStepPrefix() {
        assertEquals("Step 1/3: Boil water", WearCompanionStateHelper.formatWearStepTitle(1, 3, "Boil water"));
        assertEquals("No instruction", WearCompanionStateHelper.formatWearStepTitle(1, 3, null));
    }

    @Test
    public void formatWearTimerStatus_formatsCountdown() {
        assertEquals("05:30", WearCompanionStateHelper.formatWearTimerStatus(330L));
        assertEquals("00:00", WearCompanionStateHelper.formatWearTimerStatus(0L));
    }
}
