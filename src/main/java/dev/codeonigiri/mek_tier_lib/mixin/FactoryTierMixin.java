package dev.codeonigiri.mek_tier_lib.mixin;

import dev.codeonigiri.mek_tier_lib.api.FactoryTierDefinition;
import dev.codeonigiri.mek_tier_lib.internal.MekanismTierRegistry;
import java.util.ArrayList;
import java.util.Arrays;
import mekanism.api.tier.BaseTier;
import mekanism.common.tier.FactoryTier;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value = FactoryTier.class, remap = false)
public abstract class FactoryTierMixin {

    @Shadow
    @Final
    @Mutable
    private static FactoryTier[] $VALUES;

    @Invoker("<init>")
    private static FactoryTier mekTierLib$invokeConstructor(
          String enumName, int ordinal, BaseTier baseTier, int processes) {
        throw new AssertionError();
    }

    @Unique
    private static FactoryTier mekTierLib$add(String enumName, BaseTier baseTier, int processes) {
        FactoryTier tier = mekTierLib$invokeConstructor(enumName, $VALUES.length, baseTier, processes);
        ArrayList<FactoryTier> values = new ArrayList<>(Arrays.asList($VALUES));
        values.add(tier);
        $VALUES = values.toArray(FactoryTier[]::new);
        return tier;
    }

    @org.spongepowered.asm.mixin.injection.Inject(
          method = "<clinit>",
          at = @org.spongepowered.asm.mixin.injection.At("TAIL")
    )
    private static void mekTierLib$initializeExtraTiers(
          org.spongepowered.asm.mixin.injection.callback.CallbackInfo callback) {
        for (FactoryTierDefinition definition : MekanismTierRegistry.beginEnumExtension()) {
            FactoryTier tier = mekTierLib$add(
                  MekanismTierRegistry.enumName(definition),
                  MekanismTierRegistry.baseTier(definition.id()),
                  definition.processes()
            );
            MekanismTierRegistry.addFactoryTier(tier);
        }
    }

}
