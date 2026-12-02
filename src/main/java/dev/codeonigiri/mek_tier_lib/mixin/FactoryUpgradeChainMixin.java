package dev.codeonigiri.mek_tier_lib.mixin;

import dev.codeonigiri.mek_tier_lib.internal.FactoryUpgradeGuard;
import dev.codeonigiri.mek_tier_lib.internal.MekanismTierRegistry;
import java.util.Comparator;
import java.util.function.Supplier;
import java.util.stream.Stream;
import mekanism.common.block.attribute.AttributeUpgradeable;
import mekanism.common.content.blocktype.Factory;
import mekanism.common.content.blocktype.Machine.FactoryMachine;
import mekanism.common.registries.MekanismBlocks;
import mekanism.common.tier.FactoryTier;
import mekanism.common.util.EnumUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Factory.class, remap = false, priority = 1100)
public abstract class FactoryUpgradeChainMixin {

    @Inject(method = "<init>", at = @At("RETURN"))
    private void mekTierLib$linkGrowingFactories(Supplier<?> tile, Supplier<?> container,
          FactoryMachine<?> base, FactoryTier tier, CallbackInfo ci) {
        boolean owned = MekanismTierRegistry.owns(tier);
        int nextOrdinal = tier.ordinal() + 1;
        // Replace only our tiers' links and Mekanism's built-in link into our extension.
        // The other vanilla links and dedicated upgrade attributes from add-ons are left alone.
        if (!owned && (tier != FactoryTier.ULTIMATE || nextOrdinal >= EnumUtils.FACTORY_TIERS.length
              || !MekanismTierRegistry.owns(EnumUtils.FACTORY_TIERS[nextOrdinal]))) {
            return;
        }
        FactoryTier next = Stream.concat(
                    Stream.of(FactoryTier.BASIC, FactoryTier.ADVANCED, FactoryTier.ELITE, FactoryTier.ULTIMATE),
                    MekanismTierRegistry.factoryTiers().stream())
              .filter(candidate -> candidate.processes > tier.processes)
              .min(Comparator.comparingInt((FactoryTier candidate) -> candidate.processes)
                    .thenComparing(MekanismTierRegistry::owns)
                    .thenComparing(candidate -> candidate.getBaseTier().getLowerName()))
              .orElse(null);
        var factory = (Factory<?>) (Object) this;
        factory.remove(AttributeUpgradeable.class);
        if (next != null) {
            factory.add(FactoryUpgradeGuard.checked(() -> MekanismBlocks.getFactory(next, base.getFactoryType())));
        }
    }
}
