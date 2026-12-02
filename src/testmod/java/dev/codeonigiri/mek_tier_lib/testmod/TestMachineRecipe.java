package dev.codeonigiri.mek_tier_lib.testmod;

import mekanism.api.recipes.basic.BasicItemStackToItemStackRecipe;
import mekanism.api.recipes.ingredients.ItemStackIngredient;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;

/** Test mod's independent item-to-item recipe, shared by all its factories. */
public final class TestMachineRecipe extends BasicItemStackToItemStackRecipe {
    public TestMachineRecipe(ItemStackIngredient input, ItemStack output) {
        super(input, output, MekTierLibTestMod.NATIVE_RECIPE_TYPE.get());
    }

    @Override
    public RecipeSerializer<TestMachineRecipe> getSerializer() {
        return MekTierLibTestMod.NATIVE_RECIPE_SERIALIZER.get();
    }
}
