package dev.codeonigiri.mek_tier_lib.datagen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;

/**
 * Basic shaped-upgrade recipe JSON helpers for data providers.
 * Addon-specific ingredients and recipe types can be supplied by the caller.
 */
public final class FactoryRecipeJson {

    private FactoryRecipeJson() {
    }

    public static JsonObject shapedUpgrade(
          String patternRow1,
          String patternRow2,
          String patternRow3,
          String previousFactory,
          String tierIngredient,
          String result) {
        JsonObject recipe = new JsonObject();
        recipe.addProperty("type", "minecraft:crafting_shaped");

        JsonArray pattern = new JsonArray();
        pattern.add(patternRow1);
        pattern.add(patternRow2);
        pattern.add(patternRow3);
        recipe.add("pattern", pattern);

        JsonObject key = new JsonObject();
        key.add("F", ingredient(previousFactory));
        key.add("T", ingredient(tierIngredient));
        recipe.add("key", key);

        JsonObject output = new JsonObject();
        output.addProperty("item", result);
        output.addProperty("count", 1);
        recipe.add("result", output);
        return recipe;
    }

    private static JsonObject ingredient(String id) {
        JsonObject ingredient = new JsonObject();
        if (id.startsWith("#")) {
            ingredient.addProperty("tag", id.substring(1));
        } else {
            ingredient.addProperty("item", id);
        }
        return ingredient;
    }
}
