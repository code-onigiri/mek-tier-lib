package dev.codeonigiri.mek_tier_lib.api;

import dev.codeonigiri.mek_tier_lib.internal.MekanismTierRegistry;
import java.util.List;
import java.util.Objects;
import mekanism.common.tier.FactoryTier;

/** Optional, game-wide extension of Mekanism's factory tiers. */
public final class FactoryTierRegistry {

    private FactoryTierRegistry() {
    }

    /**
     * Adds a tier to Mekanism itself, not just to the calling mod's factory family.
     * Register from the mod constructor and order the mod before Mekanism in
     * {@code neoforge.mods.toml}. Provide resources for the additional Mekanism factories.
     */
    public static FactoryTierDefinition register(FactoryTierDefinition definition) {
        return MekanismTierRegistry.register(definition);
    }

    /**
     * Registers game-wide surrogate tiers for installed add-ons with supported separate tier enums.
     * IDs are prefixed with the provider mod ID. Only process count and colour are copied, not the
     * original add-on's installer, recipes, textures or behavior. Call once, before enum initialization.
     */
    public static List<FactoryTierDefinition> registerSeparateAddonSurrogates() {
        return MekanismTierRegistry.registerSeparateAddonSurrogates();
    }

    /**
     * Resolves a Mekanism tier by its base tier ID. Use in a deferred supplier: calling this method
     * can initialize the tier enums and close global registration.
     */
    public static FactoryTier get(String id) {
        Objects.requireNonNull(id, "id");
        for (FactoryTier tier : FactoryTier.values()) {
            if (tier.getBaseTier().getLowerName().equals(id)) {
                return tier;
            }
        }
        throw new IllegalStateException("Unknown Mekanism factory tier: " + id);
    }
}
