package dev.codeonigiri.mek_tier_lib.mixin;

import java.util.function.Function;
import mekanism.api.recipes.MekanismRecipe;
import mekanism.common.recipe.MekanismRecipeType;
import mekanism.common.recipe.lookup.cache.IInputRecipeCache;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value = MekanismRecipeType.class, remap = false)
public interface MekanismRecipeTypeAccessor {

    @Invoker("<init>")
    static <R extends MekanismRecipe, C extends IInputRecipeCache>
    MekanismRecipeType<R, C> mekTierLib$create(
          String id, Function<MekanismRecipeType<R, C>, C> cache) {
        throw new AssertionError();
    }

    @Invoker("clearCaches")
    void mekTierLib$clearCaches();
}
