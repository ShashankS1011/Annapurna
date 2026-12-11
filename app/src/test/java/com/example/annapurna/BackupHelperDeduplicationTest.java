// SPDX-License-Identifier: MIT

package com.example.annapurna;

import org.junit.Test;

import java.util.Arrays;
import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

public class BackupHelperDeduplicationTest {

    @Test
    public void testExistingMatchIgnoresCaseAndSurroundingWhitespace() {
        RecipeEntity existing = recipe("Poha", "Mom");
        RecipeEntity duplicate = recipe("  POHA  ", " mom ");
        RecipeEntity unique = recipe("Upma", "Mom");

        List<RecipeEntity> result = BackupHelper.deduplicateNewRecipes(
                Collections.singletonList(existing),
                Arrays.asList(duplicate, unique)
        );

        assertEquals(1, result.size());
        assertSame(unique, result.get(0));
    }

    @Test
    public void testSameNameWithDifferentChefIsPreserved() {
        RecipeEntity existing = recipe("Poha", "Mom");
        RecipeEntity differentChef = recipe("Poha", "Dad");

        List<RecipeEntity> result = BackupHelper.deduplicateNewRecipes(
                Collections.singletonList(existing),
                Collections.singletonList(differentChef)
        );

        assertEquals(1, result.size());
        assertSame(differentChef, result.get(0));
    }

    @Test
    public void testIncomingDuplicatesKeepOnlyFirstRecipe() {
        RecipeEntity first = recipe("Dal Tadka", "Dadi");
        RecipeEntity duplicate = recipe(" dal tadka ", "DADI");

        List<RecipeEntity> result = BackupHelper.deduplicateNewRecipes(
                Collections.emptyList(),
                Arrays.asList(first, duplicate)
        );

        assertEquals(1, result.size());
        assertSame(first, result.get(0));
    }

    @Test
    public void testNullAndEmptyInputsAreHandled() {
        RecipeEntity recipe = recipe("Kheer", "Nani");

        List<RecipeEntity> withNullExisting = BackupHelper.deduplicateNewRecipes(
                null,
                Collections.singletonList(recipe)
        );
        List<RecipeEntity> withEmptyExisting = BackupHelper.deduplicateNewRecipes(
                Collections.emptyList(),
                Collections.singletonList(recipe)
        );

        assertEquals(1, withNullExisting.size());
        assertSame(recipe, withNullExisting.get(0));
        assertEquals(1, withEmptyExisting.size());
        assertSame(recipe, withEmptyExisting.get(0));
        assertTrue(BackupHelper.deduplicateNewRecipes(null, null).isEmpty());
        assertTrue(BackupHelper.deduplicateNewRecipes(null, Collections.emptyList()).isEmpty());
    }

    private static RecipeEntity recipe(String name, String chef) {
        return new RecipeEntity(name, chef, "", "");
    }
}
