package dev.codeonigiri.mek_tier_lib.api;

import java.util.Objects;

/**
 * A normalized view of a factory tier supplied by an optional Mekanism add-on.
 *
 * @param addonModId provider mod id
 * @param definition common tier values usable by consumer-owned machines
 * @param addonTier the add-on's original tier enum value, for reflective or native integration
 */
public record AddonFactoryTier(String addonModId, FactoryTierDefinition definition, Object addonTier) {

    public AddonFactoryTier {
        Objects.requireNonNull(addonModId, "addonModId");
        Objects.requireNonNull(definition, "definition");
        Objects.requireNonNull(addonTier, "addonTier");
    }
}
