package dev.codeonigiri.mek_tier_lib.internal;

import dev.codeonigiri.mek_tier_lib.api.FactoryTierDefinition;
import dev.codeonigiri.mek_tier_lib.internal.compat.AddonFactoryTierAdapters;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import mekanism.api.tier.BaseTier;
import mekanism.common.tier.FactoryTier;

/** Shared state for the public registrar and the two enum mixins. */
public final class MekanismTierRegistry {

    private static final List<String> RESERVED_IDS = List.of("basic", "advanced", "elite", "ultimate", "creative");
    private static final List<FactoryTierDefinition> DEFINITIONS = new ArrayList<>();
    private static final Map<String, BaseTier> BASE_TIERS = new LinkedHashMap<>();
    private static final Set<FactoryTier> OWNED_FACTORY_TIERS = new HashSet<>();
    private static boolean enumInitializationStarted;
    private static boolean surrogatesRegistered;

    private MekanismTierRegistry() {
    }

    public static synchronized FactoryTierDefinition register(FactoryTierDefinition definition) {
        registerAll(List.of(Objects.requireNonNull(definition, "definition")));
        return definition;
    }

    public static synchronized List<FactoryTierDefinition> registerSeparateAddonSurrogates() {
        requireRegistrationOpen();
        if (surrogatesRegistered) {
            throw new IllegalStateException("Add-on surrogates have already been registered");
        }
        var definitions = AddonFactoryTierAdapters.availableSeparateFactoryTiers().stream().map(addon -> {
            FactoryTierDefinition source = addon.definition();
            return new FactoryTierDefinition(
                  addon.addonModId() + "_" + source.id(), source.processes(), source.tint(), source.energyScale());
        }).toList();
        registerAll(definitions);
        surrogatesRegistered = true;
        return definitions;
    }

    private static void requireRegistrationOpen() {
        if (enumInitializationStarted) {
            throw new IllegalStateException("Factory tiers must be registered before Mekanism initializes its tier enums");
        }
    }

    private static void registerAll(List<FactoryTierDefinition> definitions) {
        requireRegistrationOpen();
        var names = new HashSet<String>();
        var enumNames = new HashSet<String>();
        for (FactoryTierDefinition existing : DEFINITIONS) {
            names.add(existing.id());
            enumNames.add(enumName(existing));
        }
        for (FactoryTierDefinition definition : definitions) {
            String id = definition.id();
            if (!names.add(id)) {
                throw new IllegalArgumentException("Duplicate factory tier id: " + id);
            }
            if (!enumNames.add(enumName(definition))) {
                throw new IllegalArgumentException("Factory tier id normalizes to a duplicate enum name: " + id);
            }
            if (RESERVED_IDS.contains(id)) {
                throw new IllegalArgumentException("Factory tier id is reserved by Mekanism: " + id);
            }
            if (AddonFactoryTierAdapters.isEvolvedTierProvided(id)) {
                throw new IllegalArgumentException("Evolved Mekanism already provides factory tier '" + id + "'");
            }
        }
        DEFINITIONS.addAll(definitions);
    }

    public static synchronized List<FactoryTierDefinition> snapshot() {
        return List.copyOf(DEFINITIONS);
    }

    public static synchronized List<FactoryTierDefinition> beginEnumExtension() {
        enumInitializationStarted = true;
        return List.copyOf(DEFINITIONS);
    }

    public static synchronized void addBaseTier(String id, BaseTier tier) {
        BASE_TIERS.put(id, tier);
    }

    public static synchronized BaseTier baseTier(String id) {
        BaseTier tier = BASE_TIERS.get(id);
        if (tier == null) {
            throw new IllegalStateException("Base tier has not been initialized: " + id);
        }
        return tier;
    }

    public static synchronized void addFactoryTier(FactoryTier tier) {
        OWNED_FACTORY_TIERS.add(tier);
    }

    public static synchronized boolean owns(FactoryTier tier) {
        return OWNED_FACTORY_TIERS.contains(tier);
    }

    public static synchronized List<FactoryTier> factoryTiers() {
        return List.copyOf(OWNED_FACTORY_TIERS);
    }

    public static String enumName(FactoryTierDefinition definition) {
        return "MEK_TIER_LIB_" + definition.id().toUpperCase(Locale.ROOT).replaceAll("[^A-Z0-9]", "_");
    }
}
