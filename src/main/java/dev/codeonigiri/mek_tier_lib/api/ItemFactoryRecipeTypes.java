package dev.codeonigiri.mek_tier_lib.api;

import dev.codeonigiri.mek_tier_lib.mixin.MekanismRecipeTypeAccessor;
import java.util.ArrayList;
import java.util.List;
import mekanism.api.recipes.ItemStackToItemStackRecipe;
import mekanism.common.recipe.MekanismRecipeType;
import mekanism.common.recipe.lookup.cache.InputRecipeCache.SingleItem;
import mekanism.common.registration.impl.RecipeTypeDeferredRegister;
import mekanism.common.registration.impl.RecipeTypeRegistryObject;
import net.minecraft.world.item.crafting.SingleRecipeInput;

/** Registration of independently cached Mekanism item-to-item recipe types for add-ons. */
public final class ItemFactoryRecipeTypes {
    private static final List<RecipeTypeRegistryObject<SingleRecipeInput, ItemStackToItemStackRecipe,
          SingleItem<ItemStackToItemStackRecipe>>> TYPES = new ArrayList<>();

    private ItemFactoryRecipeTypes() {
    }

    public static RecipeTypeRegistryObject<SingleRecipeInput, ItemStackToItemStackRecipe,
          SingleItem<ItemStackToItemStackRecipe>> register(RecipeTypeDeferredRegister registry, String name) {
        var type = registry.<SingleRecipeInput, ItemStackToItemStackRecipe, SingleItem<ItemStackToItemStackRecipe>>
              registerMek(name, id -> MekanismRecipeTypeAccessor.mekTierLib$create(id,
                    recipeType -> new SingleItem<>(recipeType, ItemStackToItemStackRecipe::getInput)));
        TYPES.add(type);
        return type;
    }

    /** Invoked after Mekanism clears its own caches during recipe reload. */
    public static void clearCaches() {
        for (var type : TYPES) {
            if (type.isBound()) {
                ((MekanismRecipeTypeAccessor) (Object) type.get()).mekTierLib$clearCaches();
            }
        }
    }
}
