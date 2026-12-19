package dev.codeonigiri.mek_tier_lib.datagen;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import dev.codeonigiri.mek_tier_lib.api.AddonFactoryTier;
import dev.codeonigiri.mek_tier_lib.api.AddonFactoryTierCompat;
import dev.codeonigiri.mek_tier_lib.api.FactoryTierDefinition;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Objects;

/**
 * File-based Datagen helpers for consumers that own their factory blocks and resources.
 *
 * <p>Inputs and outputs are explicit so this helper can be called from any Forge
 * {@code DataProvider} without imposing a particular registry or resource-pack layout.</p>
 */
public final class FactoryTierDataGenerator {

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    private FactoryTierDataGenerator() {
    }

    /**
     * Model references and display name for one generated native factory.
     * Model IDs identify existing block models, e.g. {@code mekanism:block/factory/enriching/basic}.
     */
    public record FactoryVisual(String tierId, String displayName, String inactiveModel, String activeModel) {
        public FactoryVisual {
            Objects.requireNonNull(tierId, "tierId");
            Objects.requireNonNull(displayName, "displayName");
            Objects.requireNonNull(inactiveModel, "inactiveModel");
            Objects.requireNonNull(activeModel, "activeModel");
            if (displayName.isBlank()) {
                throw new IllegalArgumentException("Factory display name must not be blank");
            }
            for (String model : List.of(inactiveModel, activeModel)) {
                if (!model.matches("[a-z0-9_.-]+:[a-z0-9_.-]+(?:/[a-z0-9_.-]+)*")
                      || java.util.Arrays.stream(model.substring(model.indexOf(':') + 1).split("/"))
                            .anyMatch(segment -> segment.equals(".") || segment.equals(".."))) {
                    throw new IllegalArgumentException("Invalid factory model ID: " + model);
                }
            }
        }
    }

    /**
     * Writes directional active/inactive blockstates, block-item models and merged English names.
     * Referenced models must be supplied by the consumer or a dependency. The generated state
     * ignores unrelated properties such as Mekanism's fluid logging.
     */
    public static void generateFactoryVisuals(
          List<FactoryVisual> visuals, Path generatedResources, String namespace, String blockPathPrefix)
          throws IOException {
        Objects.requireNonNull(visuals, "visuals");
        Objects.requireNonNull(generatedResources, "generatedResources");
        Objects.requireNonNull(blockPathPrefix, "blockPathPrefix");
        requireIdentifierPart(namespace, "namespace");
        var names = new java.util.LinkedHashSet<String>();
        for (FactoryVisual visual : visuals) {
            Objects.requireNonNull(visual, "visual");
            requireFactoryPath(visual.tierId(), "tier ID");
            String path = blockPathPrefix + visual.tierId();
            requireFactoryPath(path, "block path");
            if (!names.add(path)) {
                throw new IllegalArgumentException("Duplicate factory block path: " + path);
            }
        }
        Path languageFile = generatedResources.resolve("assets").resolve(namespace).resolve("lang/en_us.json");
        JsonObject language = new JsonObject();
        if (Files.isRegularFile(languageFile)) {
            try (var reader = Files.newBufferedReader(languageFile)) {
                JsonObject existing = GSON.fromJson(reader, JsonObject.class);
                if (existing != null) {
                    language = existing;
                }
            }
        }
        for (FactoryVisual visual : visuals) {
            String path = blockPathPrefix + visual.tierId();
            var multipart = new com.google.gson.JsonArray();
            String[] directions = {"north", "east", "south", "west"};
            for (int direction = 0; direction < directions.length; direction++) {
                for (boolean active : new boolean[]{false, true}) {
                    JsonObject when = new JsonObject();
                    when.addProperty("facing", directions[direction]);
                    when.addProperty("active", active ? "true" : "false");
                    JsonObject apply = new JsonObject();
                    apply.addProperty("model", active ? visual.activeModel() : visual.inactiveModel());
                    if (direction != 0) {
                        apply.addProperty("y", direction * 90);
                    }
                    JsonObject part = new JsonObject();
                    part.add("when", when);
                    part.add("apply", apply);
                    multipart.add(part);
                }
            }
            JsonObject state = new JsonObject();
            state.add("multipart", multipart);
            writeJson(generatedResources.resolve("assets").resolve(namespace).resolve("blockstates")
                  .resolve(path + ".json"), state);
            JsonObject item = new JsonObject();
            item.addProperty("parent", visual.inactiveModel());
            writeJson(generatedResources.resolve("assets").resolve(namespace).resolve("models/item")
                  .resolve(path + ".json"), item);
            language.addProperty("block." + namespace + "." + path, visual.displayName());
            language.addProperty("container." + namespace + "." + path, visual.displayName());
        }
        writeJson(languageFile, language);
    }

    /**
     * Generates one tinted PNG per tier, at {@code outputDirectory/<tier id>.png}.
     */
    public static void generateTextures(
          List<FactoryTierDefinition> tiers,
          Path baseTexture,
          Path maskTexture,
          Path outputDirectory) throws IOException {
        Objects.requireNonNull(tiers, "tiers");
        Objects.requireNonNull(baseTexture, "baseTexture");
        Objects.requireNonNull(maskTexture, "maskTexture");
        Objects.requireNonNull(outputDirectory, "outputDirectory");
        for (FactoryTierDefinition tier : tiers) {
            Objects.requireNonNull(tier, "tier");
            MaskedTextureGenerator.generate(
                  baseTexture, maskTexture, outputDirectory.resolve(tier.id() + ".png"), tier);
        }
    }

    /**
     * Generates textures for all tiers exposed by installed supported add-ons.
     */
    public static List<AddonFactoryTier> generateInstalledAddonTextures(
          Path baseTexture,
          Path maskTexture,
          Path outputDirectory) throws IOException {
        List<AddonFactoryTier> tiers = AddonFactoryTierCompat.availableFactoryTiers();
        for (AddonFactoryTier tier : tiers) {
            MaskedTextureGenerator.generate(baseTexture, maskTexture,
                  outputDirectory.resolve(tier.addonModId()).resolve(tier.definition().id() + ".png"),
                  tier.definition());
        }
        return tiers;
    }

    /**
     * Generates shaped upgrade recipes for each tier after the first. The first entry is the
     * starting tier and is intentionally skipped. Recipe IDs are {@code <namespace>:<path>_<tier>}.
     *
     * <p>{@code factoryIdPrefix} is the path prefix before the tier id, for example
     * {@code "machines/smelting_factory_"}; {@code tierIngredientPrefix} is the item or tag
     * identifier prefix, for example {@code "mekanism:ingot_"} or {@code "#c:ingots/"}.</p>
     */
    public static void generateUpgradeRecipes(
          List<FactoryTierDefinition> tiers,
          Path outputDirectory,
          String namespace,
          String recipePathPrefix,
          String factoryIdPrefix,
          String tierIngredientPrefix,
          String patternRow1,
          String patternRow2,
          String patternRow3) throws IOException {
        Objects.requireNonNull(tiers, "tiers");
        Objects.requireNonNull(outputDirectory, "outputDirectory");
        requireIdentifierPart(namespace, "namespace");
        Objects.requireNonNull(recipePathPrefix, "recipePathPrefix");
        Objects.requireNonNull(factoryIdPrefix, "factoryIdPrefix");
        Objects.requireNonNull(tierIngredientPrefix, "tierIngredientPrefix");
        Objects.requireNonNull(patternRow1, "patternRow1");
        Objects.requireNonNull(patternRow2, "patternRow2");
        Objects.requireNonNull(patternRow3, "patternRow3");
        if (tiers.size() < 2) {
            return;
        }
        for (int index = 1; index < tiers.size(); index++) {
            FactoryTierDefinition previous = Objects.requireNonNull(tiers.get(index - 1), "tier");
            FactoryTierDefinition current = Objects.requireNonNull(tiers.get(index), "tier");
            String previousFactory = namespace + ":" + factoryIdPrefix + previous.id();
            String resultFactory = namespace + ":" + factoryIdPrefix + current.id();
            String tierIngredient = tierIngredientPrefix + current.id();
            Path output = outputDirectory.resolve("data").resolve(namespace).resolve("recipes")
                  .resolve(recipePathPrefix + current.id() + ".json");
            Files.createDirectories(output.getParent());
            Files.writeString(output, GSON.toJson(FactoryRecipeJson.shapedUpgrade(
                  patternRow1, patternRow2, patternRow3, previousFactory, tierIngredient, resultFactory)));
        }
    }

    /**
     * Writes a basic vanilla blockstate pointing at the supplied block model for every tier.
     */
    public static void generateBlockstates(
          List<FactoryTierDefinition> tiers,
          Path generatedResources,
          String namespace,
          String blockPathPrefix,
          String modelPathPrefix) throws IOException {
        requireIdentifierPart(namespace, "namespace");
        for (FactoryTierDefinition tier : tiers) {
            String path = blockPathPrefix + tier.id();
            JsonObject variants = new JsonObject();
            JsonObject emptyVariant = new JsonObject();
            emptyVariant.addProperty("model", namespace + ":block/" + modelPathPrefix + tier.id());
            variants.add("", emptyVariant);
            JsonObject state = new JsonObject();
            state.add("variants", variants);
            writeJson(generatedResources.resolve("assets").resolve(namespace).resolve("blockstates")
                  .resolve(path + ".json"), state);
        }
    }

    /**
     * Writes standard item models whose parent is the corresponding block model.
     */
    public static void generateBlockItemModels(
          List<FactoryTierDefinition> tiers,
          Path generatedResources,
          String namespace,
          String blockPathPrefix,
          String modelPathPrefix) throws IOException {
        requireIdentifierPart(namespace, "namespace");
        for (FactoryTierDefinition tier : tiers) {
            String blockPath = blockPathPrefix + tier.id();
            JsonObject model = new JsonObject();
            model.addProperty("parent", namespace + ":block/" + modelPathPrefix + tier.id());
            writeJson(generatedResources.resolve("assets").resolve(namespace).resolve("models/item")
                  .resolve(blockPath + ".json"), model);
        }
    }

    /**
     * Writes one loot table per factory block. The generated drops retain the components
     * used by Mekanism's item-to-item factories, including inventory, energy and configuration.
     * Block and loot table IDs are in the consumer's namespace; this method does not register blocks.
     *
     * @param tierIds ordered tier IDs used in {@code blockPathPrefix + tierId}
     */
    public static void generateFactoryLootTables(
          List<String> tierIds, Path generatedResources, String namespace,
          String blockPathPrefix) throws IOException {
        Objects.requireNonNull(tierIds, "tierIds");
        Objects.requireNonNull(generatedResources, "generatedResources");
        Objects.requireNonNull(blockPathPrefix, "blockPathPrefix");
        requireIdentifierPart(namespace, "namespace");
        var paths = new java.util.LinkedHashSet<String>();
        for (String tierId : tierIds) {
            Objects.requireNonNull(tierId, "tierId");
            String path = blockPathPrefix + tierId;
            if (!tierId.matches("[a-z0-9_.-]+(?:/[a-z0-9_.-]+)*")
                  || java.util.Arrays.stream(tierId.split("/")).anyMatch(segment -> segment.equals(".") || segment.equals(".."))
                  || !path.matches("[a-z0-9_.-]+(?:/[a-z0-9_.-]+)*")
                  || java.util.Arrays.stream(path.split("/")).anyMatch(segment -> segment.equals(".") || segment.equals(".."))
                  || !paths.add(path)) {
                throw new IllegalArgumentException("Invalid or duplicate factory block path: " + path);
            }
        }
        for (String path : paths) {
            JsonObject copyName = new JsonObject();
            copyName.addProperty("function", "minecraft:copy_name");
            copyName.addProperty("source", "block_entity");
            JsonObject copyNbt = new JsonObject();
            copyNbt.addProperty("function", "minecraft:copy_nbt");
            copyNbt.addProperty("source", "block_entity");
            var ops = new com.google.gson.JsonArray();
            for (String tag : List.of("componentSecurity.owner", "componentSecurity.securityMode",
                  "componentUpgrade", "componentConfig", "componentEjector", "sorting", "controlType",
                  "EnergyContainers", "Items")) {
                JsonObject op = new JsonObject();
                op.addProperty("op", "replace");
                op.addProperty("source", tag);
                op.addProperty("target", "mekData." + tag.substring(tag.lastIndexOf('.') + 1));
                ops.add(op);
            }
            copyNbt.add("ops", ops);
            var functions = new com.google.gson.JsonArray();
            functions.add(copyName);
            functions.add(copyNbt);
            JsonObject entry = new JsonObject();
            entry.addProperty("type", "minecraft:item");
            entry.addProperty("name", namespace + ":" + path);
            entry.add("functions", functions);
            var entries = new com.google.gson.JsonArray();
            entries.add(entry);
            JsonObject pool = new JsonObject();
            pool.addProperty("rolls", 1);
            pool.add("entries", entries);
            var pools = new com.google.gson.JsonArray();
            pools.add(pool);
            JsonObject loot = new JsonObject();
            loot.addProperty("type", "minecraft:block");
            loot.add("pools", pools);
            writeJson(generatedResources.resolve("data").resolve(namespace).resolve("loot_tables/blocks")
                  .resolve(path + ".json"), loot);
        }
    }

    /**
     * Writes block and item English display names for the supplied registry paths.
     */
    public static void generateEnglishNames(
          List<FactoryTierDefinition> tiers,
          Path generatedResources,
          String namespace,
          String blockPathPrefix,
          String displayPrefix) throws IOException {
        requireIdentifierPart(namespace, "namespace");
        Path languageFile = generatedResources.resolve("assets").resolve(namespace).resolve("lang/en_us.json");
        JsonObject language = new JsonObject();
        if (Files.isRegularFile(languageFile)) {
            try (var reader = Files.newBufferedReader(languageFile)) {
                JsonObject existing = GSON.fromJson(reader, JsonObject.class);
                if (existing != null) {
                    language = existing;
                }
            }
        }
        for (FactoryTierDefinition tier : tiers) {
            String path = blockPathPrefix + tier.id();
            String displayName = displayPrefix + " " + titleCase(tier.id());
            language.addProperty("block." + namespace + "." + path, displayName);
            language.addProperty("item." + namespace + "." + path, displayName);
        }
        writeJson(languageFile, language);
    }

    private static String titleCase(String id) {
        StringBuilder result = new StringBuilder();
        for (String part : id.split("[_./-]+")) {
            if (!part.isEmpty()) {
                if (!result.isEmpty()) {
                    result.append(' ');
                }
                result.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
            }
        }
        return result.toString();
    }

    private static void writeJson(Path output, JsonObject json) throws IOException {
        Files.createDirectories(output.getParent());
        Files.writeString(output, GSON.toJson(json));
    }

    private static void requireIdentifierPart(String value, String label) {
        Objects.requireNonNull(value, label);
        if (!value.matches("[a-z0-9_.-]+")) {
            throw new IllegalArgumentException("Invalid " + label + ": " + value);
        }
    }

    private static void requireFactoryPath(String path, String label) {
        if (!path.matches("[a-z0-9_.-]+(?:/[a-z0-9_.-]+)*")
              || java.util.Arrays.stream(path.split("/")).anyMatch(segment -> segment.equals(".") || segment.equals(".."))) {
            throw new IllegalArgumentException("Invalid " + label + ": " + path);
        }
    }
}
