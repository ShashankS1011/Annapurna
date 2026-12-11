// Copyright (c) 2026 Shashank Singh
// SPDX-License-Identifier: MIT

package com.example.annapurna;

import java.util.ArrayList;
import java.util.List;

/**
 * Provides curated, authentic starter recipes so new users can explore scaling,
 * unit conversion, timers, meal planning, and grocery generation immediately.
 */
public final class SampleRecipeSeeder {

    private SampleRecipeSeeder() {
    }

    public static List<RecipeEntity> createStarterRecipes() {
        List<RecipeEntity> starters = new ArrayList<>();

        RecipeEntity dalTadka = new RecipeEntity(
                "Grandma's Dal Tadka",
                "Dadi",
                "Main Course",
                ""
        );
        dalTadka.setDifficulty("Easy");
        dalTadka.setPrepTimeMinutes(10);
        dalTadka.setCookTimeMinutes(25);
        dalTadka.setServings(4);
        dalTadka.setOccasion("Everyday Comfort");
        dalTadka.setIngredients(
                "1 cup Toor Dal (split pigeon peas)\n"
                        + "3 cups Water\n"
                        + "1/2 tsp Turmeric powder\n"
                        + "2 tbsp Ghee\n"
                        + "1 tsp Cumin seeds\n"
                        + "4 cloves Garlic, finely chopped\n"
                        + "1 medium Onion, finely chopped\n"
                        + "2 medium Tomatoes, chopped\n"
                        + "1 tsp Kashmiri red chili powder\n"
                        + "1 pinch Hing (asafoetida)\n"
                        + "Salt to taste\n"
                        + "2 tbsp Fresh coriander leaves"
        );
        dalTadka.setInstructions(
                "1. Rinse 1 cup toor dal thoroughly and soak for 15 minutes.\n"
                        + "2. Pressure cook the dal with 3 cups water, turmeric, and salt for 3 whistles until soft.\n"
                        + "3. Whisk the cooked dal gently until creamy and keep warm on low heat.\n"
                        + "4. Heat 2 tbsp ghee in a small tadka pan and splutter cumin seeds and hing.\n"
                        + "5. Add chopped garlic and onions; saute until golden brown.\n"
                        + "6. Stir in tomatoes and red chili powder, cooking until the ghee separates.\n"
                        + "7. Pour the sizzling tadka over the dal, garnish with coriander, and serve hot with steamed rice."
        );
        dalTadka.setSecretTip("Finish with a tiny pinch of kasuri methi crushed between your palms right before serving.");
        dalTadka.setCookingNotes("Add 1/2 cup warm water if the dal thickens after standing.");
        dalTadka.setCalories("280");
        dalTadka.setProtein("14");
        dalTadka.setCarbs("42");
        dalTadka.setFats("7");
        starters.add(dalTadka);

        RecipeEntity masalaChai = new RecipeEntity(
                "Kadak Masala Chai",
                "Mom",
                "Beverages",
                ""
        );
        masalaChai.setDifficulty("Easy");
        masalaChai.setPrepTimeMinutes(5);
        masalaChai.setCookTimeMinutes(10);
        masalaChai.setServings(2);
        masalaChai.setOccasion("Morning & Rainy Evenings");
        masalaChai.setIngredients(
                "1 cup Water\n"
                        + "1 cup Whole Milk\n"
                        + "2 tsp Assam loose black tea leaves\n"
                        + "2 tsp Sugar (or to taste)\n"
                        + "1 inch Fresh ginger, crushed\n"
                        + "2 Green cardamom pods, lightly crushed\n"
                        + "1 small Cinnamon stick"
        );
        masalaChai.setInstructions(
                "1. Bring 1 cup water to a rolling boil with crushed ginger, cardamom, and cinnamon.\n"
                        + "2. Simmer the spiced water for 2 minutes so the aromatics infuse cleanly.\n"
                        + "3. Add tea leaves and sugar, boiling for another 2 minutes until deep amber.\n"
                        + "4. Pour in 1 cup milk and bring to a gentle rise twice while whisking with a ladle.\n"
                        + "5. Strain through a fine sieve into warm cups and serve immediately."
        );
        masalaChai.setSecretTip("Always crush fresh ginger and cardamom just before boiling instead of using pre-ground powder.");
        masalaChai.setCookingNotes("Reduce sugar by half if pairing with sweet biscuits or besan ladoo.");
        masalaChai.setCalories("110");
        masalaChai.setProtein("3");
        masalaChai.setCarbs("14");
        masalaChai.setFats("4");
        starters.add(masalaChai);

        RecipeEntity kandaPoha = new RecipeEntity(
                "Kanda Batata Poha",
                "Shashank",
                "Breakfast",
                ""
        );
        kandaPoha.setDifficulty("Easy");
        kandaPoha.setPrepTimeMinutes(10);
        kandaPoha.setCookTimeMinutes(12);
        kandaPoha.setServings(2);
        kandaPoha.setOccasion("Quick Weekday Breakfast");
        kandaPoha.setIngredients(
                "2 cups Thick Poha (flattened rice)\n"
                        + "1.5 tbsp Cooking Oil\n"
                        + "1/2 tsp Mustard seeds\n"
                        + "1/4 cup Raw peanuts\n"
                        + "1 medium Onion, finely chopped\n"
                        + "1 small Potato, finely diced\n"
                        + "8 Curry leaves\n"
                        + "1/2 tsp Turmeric powder\n"
                        + "1 tsp Sugar\n"
                        + "1 tbsp Lemon juice\n"
                        + "Salt to taste\n"
                        + "2 tbsp Fresh coriander leaves"
        );
        kandaPoha.setInstructions(
                "1. Rinse poha in a colander under running water for 15 seconds and drain completely.\n"
                        + "2. Toss the damp poha gently with turmeric, salt, and sugar; set aside for 5 minutes.\n"
                        + "3. Heat oil in a kadhai, roast peanuts until crisp, and set them aside.\n"
                        + "4. Temper mustard seeds and curry leaves, then saute diced potatoes until tender.\n"
                        + "5. Add onions and cook until translucent without browning.\n"
                        + "6. Fold in the seasoned poha, cover for 2 minutes on low steam, finish with lemon juice, peanuts, and coriander."
        );
        kandaPoha.setSecretTip("Never soak thick poha in a bowl; a quick rinse in a sieve keeps every flake fluffy and separate.");
        kandaPoha.setCookingNotes("Top with crunchy sev right before serving for authentic street-style texture.");
        kandaPoha.setCalories("260");
        kandaPoha.setProtein("6");
        kandaPoha.setCarbs("44");
        kandaPoha.setFats("7");
        starters.add(kandaPoha);

        RecipeEntity besanLadoo = new RecipeEntity(
                "Festive Besan Ladoo",
                "Nani",
                "Sweets",
                ""
        );
        besanLadoo.setDifficulty("Medium");
        besanLadoo.setPrepTimeMinutes(10);
        besanLadoo.setCookTimeMinutes(30);
        besanLadoo.setServings(6);
        besanLadoo.setOccasion("Diwali & Celebrations");
        besanLadoo.setIngredients(
                "2 cups Coarse Besan (gram flour)\n"
                        + "1/2 cup Pure Ghee\n"
                        + "1 cup Powdered sugar (or boora)\n"
                        + "1/2 tsp Cardamom powder\n"
                        + "2 tbsp Chopped almonds and cashews"
        );
        besanLadoo.setInstructions(
                "1. Heat ghee in a heavy-bottomed kadhai over low flame and add coarse besan.\n"
                        + "2. Roast slowly for 20 to 25 minutes, stirring continuously so it turns golden and nutty without scorching.\n"
                        + "3. Sprinkle 1 tbsp water on the hot mixture for traditional grainy texture, then turn off heat.\n"
                        + "4. Transfer to a wide bowl and cool until just warm to the touch.\n"
                        + "5. Mix in powdered sugar, cardamom powder, and roasted nuts thoroughly.\n"
                        + "6. Shape into smooth, firm ladoos while slightly warm."
        );
        besanLadoo.setSecretTip("Wait until the roasted besan cools to lukewarm before adding sugar; hot besan melts sugar into a sticky paste.");
        besanLadoo.setCookingNotes("Stores well in an airtight steel container for up to 3 weeks.");
        besanLadoo.setCalories("195");
        besanLadoo.setProtein("4");
        besanLadoo.setCarbs("22");
        besanLadoo.setFats("10");
        starters.add(besanLadoo);

        return starters;
    }
}
