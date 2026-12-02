package dev.codeonigiri.mek_tier_lib.internal;

import java.util.function.Supplier;
import mekanism.common.block.attribute.AttributeUpgradeable;
import mekanism.common.registration.impl.BlockRegistryObject;

/** Enables target-tier checking on a library-owned upgrade attribute. */
public interface FactoryUpgradeGuard {

    void mekTierLib$requireTargetTier();

    static AttributeUpgradeable checked(Supplier<BlockRegistryObject<?, ?>> target) {
        var upgrade = new AttributeUpgradeable(target);
        ((FactoryUpgradeGuard) upgrade).mekTierLib$requireTargetTier();
        return upgrade;
    }
}
