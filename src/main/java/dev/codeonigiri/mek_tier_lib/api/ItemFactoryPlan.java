package dev.codeonigiri.mek_tier_lib.api;

import dev.codeonigiri.mek_tier_lib.datagen.FactoryTierDataGenerator;
import dev.codeonigiri.mek_tier_lib.internal.MekanismTierRegistry;
import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;

/**
 * A reusable description of the tiers and resources for one item-to-item factory family.
 * Includes Mekanism's four built-in factory tiers and explicitly supplied library tiers.
 * Tiers supplied by other mods' separate factory APIs are not automatically included.
 */
public final class ItemFactoryPlan {
    private final String pathPrefix;
    private final String displayName;
    private final List<FactoryTierDefinition> tiers;

    private ItemFactoryPlan(String pathPrefix, String displayName, List<FactoryTierDefinition> tiers) {
        this.pathPrefix = pathPrefix;
        this.displayName = displayName;
        this.tiers = List.copyOf(tiers);
    }

    /** Does not initialize Mekanism enums; can also be used from a separate datagen JVM. */
    public static ItemFactoryPlan create(String pathPrefix, String displayName, List<FactoryTierDefinition> extraTiers) {
        Objects.requireNonNull(pathPrefix, "pathPrefix");
        if (!pathPrefix.matches("[a-z0-9_.-]+(?:/[a-z0-9_.-]+)*")
              || java.util.Arrays.stream(pathPrefix.split("/")).anyMatch(part -> part.equals(".") || part.equals(".."))) {
            throw new IllegalArgumentException("Invalid factory path prefix: " + pathPrefix);
        }
        if (Objects.requireNonNull(displayName, "displayName").isBlank()) {
            throw new IllegalArgumentException("Factory display name must not be blank");
        }
        var tiers = new ArrayList<FactoryTierDefinition>(List.of(
              new FactoryTierDefinition("basic", 3, 0xA8A8A8, 1),
              new FactoryTierDefinition("advanced", 5, 0xE83C3C, 1),
              new FactoryTierDefinition("elite", 7, 0x3B8CFF, 1),
              new FactoryTierDefinition("ultimate", 9, 0xB445E8, 1)));
        tiers.addAll(Objects.requireNonNull(extraTiers, "extraTiers"));
        var seen = new java.util.HashSet<String>();
        for (var tier : tiers) {
            Objects.requireNonNull(tier, "tier");
            if (!tier.id().matches("[a-z0-9_]+") || !seen.add(tier.id())) {
                throw new IllegalArgumentException("Invalid or duplicate factory tier ID: " + tier.id());
            }
        }
        tiers.sort(Comparator.comparingInt(FactoryTierDefinition::processes));
        return new ItemFactoryPlan(pathPrefix, displayName, tiers);
    }

    /**
     * Takes a point-in-time snapshot of tiers registered so far, without closing global registration.
     *
     * @deprecated Select tiers explicitly with {@link #create(String, String, List)} so registry IDs
     * and generated resources do not depend on which other mods are installed or their load order.
     */
    @Deprecated
    public static ItemFactoryPlan allRegistered(String pathPrefix, String displayName) {
        return create(pathPrefix, displayName, MekanismTierRegistry.snapshot());
    }

    public String pathPrefix() {
        return pathPrefix;
    }

    public List<FactoryTierDefinition> tiers() {
        return tiers;
    }

    List<ItemFactoryRegistration.Tier> registrationTiers() {
        return tiers.stream().map(tier -> new ItemFactoryRegistration.Tier(
              tier.id(), () -> FactoryTierRegistry.get(tier.id()), tier.processes())).toList();
    }

    /**
     * Generates item models, blockstates, names and state-preserving loot for all tiers.
     * The supplied model IDs are shared by all tiers; consumers can replace them with
     * tier-specific models via {@link FactoryTierDataGenerator#generateFactoryVisuals}.
     */
    public void generateResources(Path output, String namespace, String inactiveModel, String activeModel)
          throws IOException {
        var visuals = tiers.stream().map(tier -> new FactoryTierDataGenerator.FactoryVisual(
              tier.id(), titleCase(tier.id()) + " " + displayName, inactiveModel, activeModel)).toList();
        FactoryTierDataGenerator.generateFactoryVisuals(visuals, output, namespace, pathPrefix);
        FactoryTierDataGenerator.generateFactoryLootTables(tiers.stream().map(FactoryTierDefinition::id).toList(),
              output, namespace, pathPrefix);
    }

    private static String titleCase(String id) {
        return java.util.Arrays.stream(id.split("_"))
              .filter(part -> !part.isEmpty())
              .map(part -> Character.toUpperCase(part.charAt(0)) + part.substring(1))
              .collect(java.util.stream.Collectors.joining(" "));
    }
}
