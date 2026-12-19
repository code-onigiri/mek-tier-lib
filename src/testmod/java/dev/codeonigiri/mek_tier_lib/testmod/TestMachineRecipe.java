package dev.codeonigiri.mek_tier_lib.testmod;

import mekanism.api.recipes.ItemStackToItemStackRecipe;
import mekanism.api.recipes.ingredients.ItemStackIngredient;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;

/** Test mod's independent item-to-item recipe, shared by all its factories. */
public final class TestMachineRecipe extends ItemStackToItemStackRecipe {
    public TestMachineRecipe(ResourceLocation id, ItemStackIngredient input, ItemStack output) {
        super(id, input, output);
    }

    @Override
    public RecipeType<?> getType() {
        return MekTierLibTestMod.NATIVE_RECIPE_TYPE.getRecipeType();
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return MekTierLibTestMod.NATIVE_RECIPE_SERIALIZER.get();
    }
}
