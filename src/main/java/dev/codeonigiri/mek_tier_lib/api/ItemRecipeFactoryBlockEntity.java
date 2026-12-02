package dev.codeonigiri.mek_tier_lib.api;

import mekanism.api.recipes.ItemStackToItemStackRecipe;
import mekanism.common.recipe.IMekanismRecipeTypeProvider;
import mekanism.common.recipe.lookup.cache.InputRecipeCache.SingleItem;
import mekanism.common.tile.factory.TileEntityItemStackToItemStackFactory;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Mekanism's native item-to-item factory with recipe lookup supplied by the block.
 * It retains Mekanism's parallel recipe cache, energy, upgrades, slots and sided configuration.
 * The block must implement {@link ItemFactoryRecipeSource} and carry Mekanism's factory
 * attributes. Construct it only after the block holder is bound.
 */
public class ItemRecipeFactoryBlockEntity extends TileEntityItemStackToItemStackFactory {

    public ItemRecipeFactoryBlockEntity(Holder<Block> block, BlockPos pos, BlockState state) {
        super(block, pos, state);
        if (!(block.value() instanceof ItemFactoryRecipeSource)) {
            throw new IllegalArgumentException("Item factory block must implement ItemFactoryRecipeSource");
        }
    }

    @Override
    public IMekanismRecipeTypeProvider<SingleRecipeInput, ItemStackToItemStackRecipe,
          SingleItem<ItemStackToItemStackRecipe>> getRecipeType() {
        Block block = getBlockState().getBlock();
        if (!(block instanceof ItemFactoryRecipeSource source)) {
            throw new IllegalStateException("Item factory block no longer supplies its recipe type");
        }
        return java.util.Objects.requireNonNull(source.mekTierLib$itemFactoryRecipes(), "factory recipe type");
    }
}
