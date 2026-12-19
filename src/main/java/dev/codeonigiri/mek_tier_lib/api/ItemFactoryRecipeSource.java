package dev.codeonigiri.mek_tier_lib.api;

import mekanism.api.recipes.ItemStackToItemStackRecipe;
import mekanism.common.recipe.IMekanismRecipeTypeProvider;
import mekanism.common.recipe.lookup.cache.InputRecipeCache.SingleItem;


/**
 * Implemented by a factory block whose item-to-item recipes are not the recipes associated
 * with Mekanism's built-in factory type. The returned provider must remain stable.
 */
public interface ItemFactoryRecipeSource {

    IMekanismRecipeTypeProvider<ItemStackToItemStackRecipe,
          SingleItem<ItemStackToItemStackRecipe>> mekTierLib$itemFactoryRecipes();
}
