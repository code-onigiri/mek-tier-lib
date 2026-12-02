package dev.codeonigiri.mek_tier_lib.api;

import dev.codeonigiri.mek_tier_lib.internal.compat.AddonFactoryTierAdapters;
import java.util.List;
import java.util.Optional;
import java.util.function.Supplier;
import mekanism.common.content.blocktype.BlockType;
import mekanism.common.registration.impl.BlockRegistryObject;

/** Optional tier and upgrade integration. Supported add-ons are not required dependencies. */
public final class AddonFactoryTierCompat {

    public static final String EVOLVED_MEKANISM = "evolvedmekanism";
    public static final String MEKANISM_EXTRAS = "mekanism_extras";
    public static final String EVOLVED_MEKANISM_EXTRAS = "emextras";
    public static final String MEKANISM_EMPOWERED = "mekanism_empowered";

    private AddonFactoryTierCompat() {
    }

    /** Lists detected tiers after Mekanism and the installed add-ons have initialized. */
    public static List<AddonFactoryTier> availableFactoryTiers() {
        return AddonFactoryTierAdapters.availableFactoryTiers();
    }

    /** Lists tiers from separate add-on enums without directly looking up Mekanism's factory tiers. */
    public static List<AddonFactoryTier> availableSeparateFactoryTiers() {
        return AddonFactoryTierAdapters.availableSeparateFactoryTiers();
    }

    /** Looks up a tier by its provider and case-insensitive tier name. */
    public static Optional<AddonFactoryTier> findFactoryTier(String addonModId, String tierName) {
        return AddonFactoryTierAdapters.findFactoryTier(addonModId, tierName);
    }

    /** Installs the add-on's tier and optional upgrade target. Returns false if unsupported. */
    public static boolean applyFactoryTier(BlockType type, String addonModId, String tierName,
          Supplier<BlockRegistryObject<?, ?>> nextTier) {
        return AddonFactoryTierAdapters.applyFactoryTier(type, addonModId, tierName, nextTier);
    }

    /** Adds supported upgrades from installed add-ons while retaining the current upgrades. */
    public static boolean applyOptionalUpgrades(BlockType type) {
        return AddonFactoryTierAdapters.applyOptionalUpgrades(type);
    }
}
