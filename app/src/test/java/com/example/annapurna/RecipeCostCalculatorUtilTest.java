// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static com.example.annapurna.RecipeCostCalculatorUtil.calculateCostBreakdown;
import static com.example.annapurna.RecipeCostCalculatorUtil.calculateCostPerServing;
import static com.example.annapurna.RecipeCostCalculatorUtil.calculateRecipeTotalCost;
import static com.example.annapurna.RecipeCostCalculatorUtil.formatCurrency;
import static org.junit.Assert.assertEquals;

public class RecipeCostCalculatorUtilTest {

    private static final double DELTA = 0.000001;

    @Test
    public void estimatesDalRiceFromStoredIngredients() {
        Map<String, Double> prices = new HashMap<>();
        prices.put("basmati rice", 60.0);
        prices.put("toor dal", 80.0);
        prices.put("turmeric powder", 200.0);
        prices.put("salt", 10.0);
        prices.put("oil", 100.0);
        prices.put("cumin seeds", 150.0);
        List<String> lines = RecipeScalerUtil.parseIngredientLines(
                "1 1/2 cups Basmati Rice\n1 cup Toor Dal\n1/2 tsp Turmeric Powder\n"
                        + "1 tsp Salt\n1 tbsp Oil\n1 tsp Cumin Seeds");

        RecipeCostCalculatorUtil.CostBreakdown cost = calculateCostBreakdown(lines, prices, 0.0, 4);

        // 90 + 80 + 100 + 10 + 100 + 150
        assertEquals(530.0, cost.getTotalCost(), DELTA);
        assertEquals(132.5, cost.getCostPerServing(), DELTA);
        assertEquals("₹132.50", RecipeCostCalculatorUtil.formatINR(cost.getCostPerServing()));
    }

    @Test
    public void usesTheWrittenUnitForAttachedAndTrailingAmounts() {
        Map<String, Double> prices = new HashMap<>();
        prices.put("Paneer", 0.4); // per gram
        prices.put("Milk", 60.0); // per litre
        prices.put("sugar", 25.0); // per kg
        List<String> lines = Arrays.asList("200g paneer", "Milk (½ l)", "2.5 kg Sugar");

        assertEquals(172.5, calculateRecipeTotalCost(lines, prices, 0.0), DELTA);
    }

    @Test
    public void addsRepeatedItemsAndMatchesNamesWithoutCaseOrPluralDifferences() {
        List<String> lines = Arrays.asList("2 Eggs", "1 egg", "3 EGGS");
        assertEquals(36.0, calculateRecipeTotalCost(lines, Collections.singletonMap("Egg", 6.0), 0), DELTA);
    }

    @Test
    public void matchesWholeItemsAndUsesTheFallbackPerMissingUnit() {
        Map<String, Double> prices = new HashMap<>();
        prices.put("salt", 2.0);
        prices.put("oil", 40.0);
        prices.put("water", 0.0);
        List<String> lines = Arrays.asList("Salt to taste", "Water as needed", "2 boiled eggs");

        assertEquals(12.0, calculateRecipeTotalCost(lines, prices, 5.0), DELTA);
        assertEquals(2.0, calculateRecipeTotalCost(lines, prices, 0.0), DELTA);
    }

    @Test
    public void ignoresBlankLinesAndAmbiguousOrInvalidAmounts() {
        List<String> lines = Arrays.asList(null, "", "   ", "1/0 cup rice", "2-3 cups rice",
                "-1 cup rice", "0 cups rice", "Rice");
        assertEquals(50.0, calculateRecipeTotalCost(lines, Collections.singletonMap("rice", 50.0), 5), DELTA);
    }

    @Test
    public void matchesMultiWordProduceSoldByTheBunch() {
        List<String> lines = Collections.singletonList("2 bunches Fresh Coriander Leaves");
        Map<String, Double> prices = Collections.singletonMap("fresh coriander leaves", 5.0);
        assertEquals(10.0, calculateRecipeTotalCost(lines, prices, 0), DELTA);
    }

    @Test
    public void handlesMissingInputs() {
        assertEquals(0.0, calculateRecipeTotalCost(null, Collections.emptyMap(), 10), DELTA);
        assertEquals(0.0, calculateRecipeTotalCost(Collections.emptyList(), Collections.emptyMap(), 10), DELTA);
        assertEquals(0.0, calculateRecipeTotalCost(Collections.singletonList("Rice"), null, 10), DELTA);
    }

    @Test
    public void invalidPricesUseTheFallbackAndCannotPoisonTheTotal() {
        Map<String, Double> prices = new HashMap<>();
        prices.put("rice", Double.NaN);
        prices.put("milk", Double.POSITIVE_INFINITY);
        prices.put("salt", -2.0);
        prices.put("sugar", null);
        List<String> lines = Arrays.asList("rice", "milk", "salt", "sugar");
        assertEquals(12.0, calculateRecipeTotalCost(lines, prices, 3.0), DELTA);
        assertEquals(0.0, calculateRecipeTotalCost(lines, prices, Double.NaN), DELTA);
    }

    @Test
    public void dividesBeforeRoundingForDisplay() {
        RecipeCostCalculatorUtil.CostBreakdown cost = calculateCostBreakdown(
                Arrays.asList("⅓ cup Sugar", "¼ liter Milk", "½ cup Rice"),
                Map.of("sugar", 25.0, "milk", 30.0, "rice", 50.0), 0.0, 2);
        assertEquals(40.833333, cost.getTotalCost(), DELTA);
        assertEquals(20.416667, cost.getCostPerServing(), DELTA);
        assertEquals("$20.42", RecipeCostCalculatorUtil.formatUSD(cost.getCostPerServing()));
    }

    @Test
    public void invalidServingCountPreservesTotalAndReturnsZeroShare() {
        RecipeCostCalculatorUtil.CostBreakdown cost = calculateCostBreakdown(
                Collections.singletonList("2 cups Rice"), Collections.singletonMap("rice", 50.0), 0, 0);
        assertEquals(100.0, cost.getTotalCost(), DELTA);
        assertEquals(0.0, cost.getCostPerServing(), DELTA);
        assertEquals(0.0, calculateCostPerServing(100, -1), DELTA);
        assertEquals(0.0, calculateCostPerServing(Double.NaN, 2), DELTA);
        assertEquals(100.0, calculateCostPerServing(100, 1), DELTA);
    }

    @Test
    public void changingSymbolDoesNotConvertTheAmount() {
        assertEquals("₹1,234.50", RecipeCostCalculatorUtil.formatINR(1234.5));
        assertEquals("$1,234.50", RecipeCostCalculatorUtil.formatUSD(1234.5));
        assertEquals("€1,234.50", RecipeCostCalculatorUtil.formatEUR(1234.5));
        assertEquals("£1,234.50", formatCurrency(1234.5, "£", 2));
        assertEquals("1,234.50", formatCurrency(1234.5, null, 2));
    }

    @Test
    public void roundsHalfUpAndKeepsTheSignBeforeTheSymbol() {
        assertEquals("¥121", formatCurrency(120.5, "¥", 0));
        assertEquals("-₹120.51", formatCurrency(-120.505, "₹", 2));
        assertEquals("$1.01", formatCurrency(1.005, "$", 2));
        assertEquals("€120.5000000000", formatCurrency(120.5, "€", 15));
        assertEquals("€121", formatCurrency(120.5, "€", -1));
        assertEquals("", formatCurrency(Double.NaN, "$", 2));
    }
}
