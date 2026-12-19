package dev.codeonigiri.mek_tier_lib.api;

import java.util.Objects;
import java.util.function.Supplier;
import mekanism.api.recipes.ItemStackToItemStackRecipe;
import mekanism.common.block.prefab.BlockFactoryMachine.BlockFactory;
import mekanism.common.content.blocktype.Factory;
import mekanism.common.recipe.IMekanismRecipeTypeProvider;
import mekanism.common.recipe.lookup.cache.InputRecipeCache.SingleItem;


/**
 * Native Mekanism factory block with an explicitly supplied item-to-item recipe type.
 */
public final class ItemRecipeFactoryBlock extends BlockFactory<ItemRecipeFactoryBlockEntity>
      implements ItemFactoryRecipeSource {

    private final Supplier<? extends IMekanismRecipeTypeProvider<
          ItemStackToItemStackRecipe, SingleItem<ItemStackToItemStackRecipe>>> recipeType;

    public ItemRecipeFactoryBlock(Factory<ItemRecipeFactoryBlockEntity> type,
          Supplier<? extends IMekanismRecipeTypeProvider<
                ItemStackToItemStackRecipe, SingleItem<ItemStackToItemStackRecipe>>> recipeType) {
        super(type);
        this.recipeType = Objects.requireNonNull(recipeType, "recipeType");
    }

    @Override
    public IMekanismRecipeTypeProvider<ItemStackToItemStackRecipe,
          SingleItem<ItemStackToItemStackRecipe>> mekTierLib$itemFactoryRecipes() {
        return Objects.requireNonNull(recipeType.get(), "recipe type");
    }
}
