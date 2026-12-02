package dev.codeonigiri.mek_tier_lib.mixin;

import java.util.function.Function;
import mekanism.api.recipes.MekanismRecipe;
import mekanism.common.recipe.MekanismRecipeType;
import mekanism.common.recipe.lookup.cache.IInputRecipeCache;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.RecipeInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value = MekanismRecipeType.class, remap = false)
public interface MekanismRecipeTypeAccessor {

    @Invoker("<init>")
    static <I extends RecipeInput, R extends MekanismRecipe<I>, C extends IInputRecipeCache>
    MekanismRecipeType<I, R, C> mekTierLib$create(
          ResourceLocation id, Function<MekanismRecipeType<I, R, C>, C> cache) {
        throw new AssertionError();
    }

    @Invoker("clearCaches")
    void mekTierLib$clearCaches();
}
