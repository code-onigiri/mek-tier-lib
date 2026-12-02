package dev.codeonigiri.mek_tier_lib.mixin;

import dev.codeonigiri.mek_tier_lib.api.ItemFactoryRecipeTypes;
import mekanism.common.recipe.MekanismRecipeType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = MekanismRecipeType.class, remap = false)
public abstract class MekanismRecipeCacheMixin {
    @Inject(method = "clearCache", at = @At("TAIL"))
    private static void mekTierLib$clearAddonRecipeCaches(CallbackInfo ci) {
        ItemFactoryRecipeTypes.clearCaches();
    }
}
