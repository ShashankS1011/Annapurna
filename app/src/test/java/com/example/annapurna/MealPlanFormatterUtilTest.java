// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class MealPlanFormatterUtilTest {

    @Test
    public void formatSingleDayPlan_returnsEmptyWhenNoMealsPlanned() {
        assertEquals("", MealPlanFormatterUtil.formatSingleDayPlan(
                "Monday's Meal Schedule", Collections.emptyList(), "Flexible / Rest", "Planned with Annapurna", null));
        assertEquals("", MealPlanFormatterUtil.formatSingleDayPlan(
                "Monday's Meal Schedule", null, "Flexible / Rest", "Planned with Annapurna", null));
    }

    @Test
    public void formatSingleDayPlan_formatsPlannedAndUnplannedSlots() {
        List<MealPlanEntity> plans = Arrays.asList(
                new MealPlanEntity("Monday", "Breakfast", 1, "Kanda Batata Poha"),
                new MealPlanEntity("Monday", "dinner", 2, "Grandma's Dal Tadka")
        );

        String formatted = MealPlanFormatterUtil.formatSingleDayPlan(
                "Monday's Meal Schedule", plans, "Flexible / Rest", "Planned with Annapurna", null);

        assertTrue(formatted.startsWith("*Monday's Meal Schedule*\n\n"));
        assertTrue(formatted.contains(" • Breakfast: Kanda Batata Poha\n"));
        assertTrue(formatted.contains(" • Lunch: Flexible / Rest\n"));
        assertTrue(formatted.contains(" • Snacks: Flexible / Rest\n"));
        assertTrue(formatted.contains(" • Dinner: Grandma's Dal Tadka\n"));
        assertTrue(formatted.endsWith("\nPlanned with Annapurna"));
    }

    @Test
    public void formatSingleDayPlan_usesLocalizedMealTypeNames() {
        List<MealPlanEntity> plans = Collections.singletonList(
                new MealPlanEntity("Monday", "Lunch", 1, "Gujarati Thali")
        );

        String formatted = MealPlanFormatterUtil.formatSingleDayPlan(
                "Monday's Meal Schedule",
                plans,
                "Flexible / Rest",
                "Planned with Annapurna",
                new MealPlanFormatterUtil.LocalizationProvider() {
                    @Override
                    public String localizeDay(String canonicalDay) {
                        return canonicalDay;
                    }

                    @Override
                    public String localizeMealType(String canonicalMealType) {
                        if ("Lunch".equals(canonicalMealType)) {
                            return "બપોરનું ભોજન";
                        }
                        return canonicalMealType;
                    }
                }
        );

        assertTrue(formatted.contains(" • બપોરનું ભોજન: Gujarati Thali\\n"));
        assertTrue(formatted.contains(" • Breakfast: Flexible / Rest\\n"));
        assertTrue(formatted.contains(" • Snacks: Flexible / Rest\\n"));
        assertTrue(formatted.contains(" • Dinner: Flexible / Rest\\n"));
    }

    @Test
    public void formatSingleDayPlan_keepsAllRecipesInSameSlotInOrder() {
        List<MealPlanEntity> plans = Arrays.asList(
                new MealPlanEntity("Monday", "Dinner", 1, "Dal"),
                new MealPlanEntity("Monday", "Dinner", 2, "Rice")
        );

        String formatted = MealPlanFormatterUtil.formatSingleDayPlan(
                "Monday's Meal Schedule", plans, "Flexible / Rest", "Planned with Annapurna", null);

        assertTrue(formatted.contains(" • Dinner: Dal, Rice\n"));
    }

    @Test
    public void formatWeeklyPlan_handlesEmptyAndPartialDays() {
        assertEquals("", MealPlanFormatterUtil.formatWeeklyPlan(
                "Weekly Meal Planner", new String[]{"Monday", "Tuesday"},
                Collections.emptyList(), "Flexible / Rest", "Planned with Annapurna", null));

        List<MealPlanEntity> plans = Collections.singletonList(
                new MealPlanEntity("Monday", "Lunch", 3, "Kadak Masala Chai")
        );
        String formatted = MealPlanFormatterUtil.formatWeeklyPlan(
                "Weekly Meal Planner",
                new String[]{"Monday", "Tuesday"},
                plans,
                "Flexible / Rest",
                "Planned with Annapurna",
                new MealPlanFormatterUtil.LocalizationProvider() {
                    @Override
                    public String localizeDay(String canonicalDay) {
                        return "Day:" + canonicalDay;
                    }

                    @Override
                    public String localizeMealType(String canonicalMealType) {
                        return "Meal:" + canonicalMealType;
                    }
                }
        );

        assertTrue(formatted.contains("*Day:Monday*\n • Meal:Lunch: Kadak Masala Chai\n"));
        assertTrue(formatted.contains("*Day:Tuesday*\n • Flexible / Rest\n"));
        assertTrue(formatted.endsWith("\nPlanned with Annapurna"));
    }

    @Test
    public void getPlansToClear_returnsOnlySelectedDay() {
        MealPlanEntity breakfast = new MealPlanEntity("Monday", "Breakfast", 1, "Poha");
        MealPlanEntity dinner = new MealPlanEntity("Monday", "Dinner", 2, "Dal Tadka");
        MealPlanEntity tuesday = new MealPlanEntity("Tuesday", "Lunch", 3, "Chai");

        assertEquals(Arrays.asList(breakfast, dinner), MealPlanFormatterUtil.getPlansToClear(
                Arrays.asList(breakfast, tuesday, null, dinner), "Monday"));
    }

    @Test
    public void getPlansToClear_returnsEmptyWhenNothingMatches() {
        List<MealPlanEntity> plans = Collections.singletonList(
                new MealPlanEntity("Tuesday", "Lunch", 3, "Chai"));

        assertTrue(MealPlanFormatterUtil.getPlansToClear(plans, "Monday").isEmpty());
        assertTrue(MealPlanFormatterUtil.getPlansToClear(plans, null).isEmpty());
        assertTrue(MealPlanFormatterUtil.getPlansToClear(null, "Monday").isEmpty());
    }
}
