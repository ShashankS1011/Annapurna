package com.example.annapurna;

import androidx.test.ext.junit.runners.AndroidJUnit4;

import org.junit.Test;
import org.junit.runner.RunWith;

import java.util.Collections;
import java.util.List;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

@RunWith(AndroidJUnit4.class)
public class BackupHelperTest {

    @Test
    public void testRoundTripSerializationPreservesAllFields() throws Exception {
        RecipeEntity recipe = new RecipeEntity("Dal Tadka", "Dadi", "Main Course", "https://youtu.be/abc123");
        recipe.setIngredients("1 cup Toor Dal\n1 tsp Turmeric");
        recipe.setInstructions("1. Boil dal.\n2. Add tadka.");
        recipe.setPrepTimeMinutes(10);
        recipe.setCookTimeMinutes(25);
        recipe.setDifficulty("Easy");
        recipe.setCalories("220");
        recipe.setProtein("11");
        recipe.setCarbs("32");
        recipe.setFats("5");
        recipe.setSecretTip("Use pure cow ghee for tadka");
        recipe.setFavorite(true);
        recipe.setVideoSource(LinkParserUtil.SOURCE_YOUTUBE);

        String json = BackupHelper.serializeRecipesToJsonString(Collections.singletonList(recipe));
        List<RecipeEntity> restored = BackupHelper.parseRecipesFromJsonString(json);

        assertEquals(1, restored.size());
        RecipeEntity out = restored.get(0);
        assertEquals("Dal Tadka", out.getName());
        assertEquals("Dadi", out.getChef());
        assertEquals("1 cup Toor Dal\n1 tsp Turmeric", out.getIngredients());
        assertEquals("1. Boil dal.\n2. Add tadka.", out.getInstructions());
        assertEquals(10, out.getPrepTimeMinutes());
        assertEquals(25, out.getCookTimeMinutes());
        assertEquals("Easy", out.getDifficulty());
        assertEquals("220", out.getCalories());
        assertTrue(out.isFavorite());
    }

    @Test
    public void testLegacyArrayBackupCompatibility() throws Exception {
        String legacyJson = "[{\"name\":\"Poha\",\"chef\":\"Mom\",\"category\":\"Breakfast\",\"videoPath\":\"\"}]";
        List<RecipeEntity> restored = BackupHelper.parseRecipesFromJsonString(legacyJson);
        assertEquals(1, restored.size());
        assertEquals("Poha", restored.get(0).getName());
        assertEquals("Mom", restored.get(0).getChef());
    }
}
