package dev.codeonigiri.mek_tier_lib.api;

import dev.codeonigiri.mek_tier_lib.mixin.MekanismRecipeTypeAccessor;
import java.util.ArrayList;
import java.util.List;
import mekanism.api.recipes.ItemStackToItemStackRecipe;
import mekanism.common.recipe.MekanismRecipeType;
import mekanism.common.recipe.lookup.cache.InputRecipeCache.SingleItem;
import mekanism.common.registration.impl.RecipeTypeDeferredRegister;
import mekanism.common.registration.impl.RecipeTypeRegistryObject;


/** Registration of independently cached Mekanism item-to-item recipe types for add-ons. */
public final class ItemFactoryRecipeTypes {
    private static final List<RecipeTypeRegistryObject<ItemStackToItemStackRecipe,
          SingleItem<ItemStackToItemStackRecipe>>> TYPES = new ArrayList<>();

    private ItemFactoryRecipeTypes() {
    }

    public static RecipeTypeRegistryObject<ItemStackToItemStackRecipe,
          SingleItem<ItemStackToItemStackRecipe>> register(RecipeTypeDeferredRegister registry, String name) {
        var type = registry.<ItemStackToItemStackRecipe, SingleItem<ItemStackToItemStackRecipe>>
              register(name, () -> MekanismRecipeTypeAccessor.mekTierLib$create(
                    name, recipeType -> new SingleItem<>(recipeType, ItemStackToItemStackRecipe::getInput)));
        TYPES.add(type);
        return type;
    }

    /** Invoked after Mekanism clears its own caches during recipe reload. */
    public static void clearCaches() {
        for (var type : TYPES) {
            ((MekanismRecipeTypeAccessor) (Object) type.get()).mekTierLib$clearCaches();
        }
    }
}
