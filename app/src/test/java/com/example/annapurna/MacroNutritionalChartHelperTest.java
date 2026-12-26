// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import org.junit.Test;

import static org.junit.Assert.assertEquals;

public class MacroNutritionalChartHelperTest {

    @Test
    public void calculateSweepAngles_computesProportionalAngles() {
        MacroNutritionalChartHelper.ChartAngles angles = MacroNutritionalChartHelper.calculateSweepAngles(20.0, 50.0, 10.0);
        float sum = angles.getProteinSweepAngle() + angles.getCarbsSweepAngle() + angles.getFatsSweepAngle();
        assertEquals(360.0f, sum, 0.5f);
    }

    @Test
    public void calculateSweepAngles_handlesZeroInput() {
        MacroNutritionalChartHelper.ChartAngles angles = MacroNutritionalChartHelper.calculateSweepAngles(0.0, 0.0, 0.0);
        assertEquals(0.0f, angles.getProteinSweepAngle(), 0.01f);
    }
}
