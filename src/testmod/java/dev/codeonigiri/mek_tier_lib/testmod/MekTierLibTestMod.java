package dev.codeonigiri.mek_tier_lib.testmod;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import dev.codeonigiri.mek_tier_lib.api.AddonFactoryTierCompat;
import dev.codeonigiri.mek_tier_lib.api.FactoryTierDefinition;
import dev.codeonigiri.mek_tier_lib.api.FactoryTierRegistry;
import dev.codeonigiri.mek_tier_lib.api.ItemProcessingLane;
import dev.codeonigiri.mek_tier_lib.api.ItemProcessingRecipe;
import dev.codeonigiri.mek_tier_lib.api.FactoryRegistrations;
import dev.codeonigiri.mek_tier_lib.api.ItemFactoryRegistration;
import dev.codeonigiri.mek_tier_lib.api.ItemFactoryRecipeTypes;
import dev.codeonigiri.mek_tier_lib.api.ItemFactoryPlan;
import dev.codeonigiri.mek_tier_lib.api.ItemRecipeFactoryBlockEntity;
import dev.codeonigiri.mek_tier_lib.datagen.FactoryTierDataGenerator;
import dev.codeonigiri.mek_tier_lib.client.FactoryScrollLayout;
import java.lang.reflect.Method;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import javax.imageio.ImageIO;
import mekanism.common.content.blocktype.FactoryType;
import mekanism.common.MekanismLang;
import mekanism.common.content.blocktype.BlockType;
import mekanism.common.registries.MekanismBlocks;
import mekanism.common.registries.MekanismTileEntityTypes;
import mekanism.common.tier.FactoryTier;
import mekanism.common.block.attribute.AttributeUpgradeSupport;
import mekanism.api.Upgrade;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.ModList;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.core.BlockPos;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(MekTierLibTestMod.MOD_ID)
@EventBusSubscriber(modid = MekTierLibTestMod.MOD_ID, bus = EventBusSubscriber.Bus.MOD)
public final class MekTierLibTestMod {

    public static final String MOD_ID = "mek_tier_testmod";
    private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final String TEST_TIER_ID = "overclocked_test";
    public static final String SEVEN_PROCESS_TIER_ID = "seven_test";
    private static final List<FactoryTierDefinition> TEST_TIERS = TestFactoryDefinitions.EXTRA_TIERS;
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MOD_ID);
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);
    public static final net.neoforged.neoforge.registries.DeferredItem<mekanism.common.item.ItemTierInstaller>
          INSTALL_SEVEN = ITEMS.register("test_install_seven", () -> new mekanism.common.item.ItemTierInstaller(
                FactoryTier.BASIC.getBaseTier(), FactoryTierRegistry.get(SEVEN_PROCESS_TIER_ID).getBaseTier(),
                new net.minecraft.world.item.Item.Properties()));
    public static final net.neoforged.neoforge.registries.DeferredItem<mekanism.common.item.ItemTierInstaller>
          INSTALL_ELEVEN = ITEMS.register("test_install_eleven", () -> new mekanism.common.item.ItemTierInstaller(
                FactoryTierRegistry.get(SEVEN_PROCESS_TIER_ID).getBaseTier(),
                FactoryTierRegistry.get(TEST_TIER_ID).getBaseTier(), new net.minecraft.world.item.Item.Properties()));
    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
          DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, MOD_ID);
    private static final mekanism.common.registration.impl.BlockDeferredRegister NATIVE_BLOCKS =
          new mekanism.common.registration.impl.BlockDeferredRegister(MOD_ID);
    private static final mekanism.common.registration.impl.TileEntityTypeDeferredRegister NATIVE_ENTITIES =
          new mekanism.common.registration.impl.TileEntityTypeDeferredRegister(MOD_ID);
    private static final mekanism.common.registration.impl.RecipeTypeDeferredRegister NATIVE_RECIPE_TYPES =
          new mekanism.common.registration.impl.RecipeTypeDeferredRegister(MOD_ID);
    public static final mekanism.common.registration.impl.RecipeTypeRegistryObject<
          net.minecraft.world.item.crafting.SingleRecipeInput, mekanism.api.recipes.ItemStackToItemStackRecipe,
          mekanism.common.recipe.lookup.cache.InputRecipeCache.SingleItem<mekanism.api.recipes.ItemStackToItemStackRecipe>> NATIVE_RECIPE_TYPE =
          ItemFactoryRecipeTypes.register(NATIVE_RECIPE_TYPES, "test_processing");
    private static final DeferredRegister<net.minecraft.world.item.crafting.RecipeSerializer<?>> NATIVE_SERIALIZERS =
          DeferredRegister.create(Registries.RECIPE_SERIALIZER, MOD_ID);
    public static final net.neoforged.neoforge.registries.DeferredHolder<
          net.minecraft.world.item.crafting.RecipeSerializer<?>,
          mekanism.common.recipe.serializer.MekanismRecipeSerializer<TestMachineRecipe>> NATIVE_RECIPE_SERIALIZER = NATIVE_SERIALIZERS.register("test_processing",
          () -> mekanism.common.recipe.serializer.MekanismRecipeSerializer.itemToItem(TestMachineRecipe::new));
    private static java.util.Map<String, ItemFactoryRegistration.RegisteredFactory> nativeFactories;
    private static java.util.Map<String, ItemFactoryRegistration.RegisteredFactory> autoFactories;

    public static java.util.Map<String, ItemFactoryRegistration.RegisteredFactory> nativeFactories() {
        return nativeFactories;
    }
    public static java.util.Map<String, ItemFactoryRegistration.RegisteredFactory> autoFactories() {
        return autoFactories;
    }
    public static final java.util.Map<String, FactoryRegistrations.TierMachine<TestTierMachine, TestTierMachine.Entity>>
          MACHINES = FactoryRegistrations.registerTierMachines(BLOCKS, ITEMS, BLOCK_ENTITIES,
                "test_machine_", TEST_TIERS, TestTierMachine::new, TestTierMachine.Entity::new);
    private static final DeferredRegister<CreativeModeTab> CREATIVE_TABS =
          DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);
    private static final net.neoforged.neoforge.registries.DeferredHolder<CreativeModeTab, CreativeModeTab>
          TEST_TAB = CREATIVE_TABS.register("factory_tests", () -> CreativeModeTab.builder()
                .title(Component.translatable("itemGroup.mek_tier_testmod.factory_tests"))
                .icon(() -> Items.OAK_PLANKS.getDefaultInstance())
                .displayItems((parameters, output) -> {
                    nativeFactories.forEach((tier, factory) -> {
                        if (tier.equals("basic") || tier.equals(SEVEN_PROCESS_TIER_ID)) {
                            output.accept(factory.block().asItem());
                        }
                    });
                    if (autoFactories != null) {
                        autoFactories.forEach((tier, factory) -> {
                            if (!tier.equals(TEST_TIER_ID)) {
                                output.accept(factory.block().asItem());
                            }
                        });
                    }
                    output.accept(INSTALL_SEVEN.get());
                }).build());

    public MekTierLibTestMod(IEventBus bus) {
        validatePlanDoesNotFreezeRegistration();
        boolean testSurrogates = Boolean.getBoolean("mek_tier_testmod.addonSurrogates");
        if (testSurrogates) {
            if (!ModList.get().isLoaded(AddonFactoryTierCompat.MEKANISM_EXTRAS)
                  || !ModList.get().isLoaded(AddonFactoryTierCompat.MEKANISM_EMPOWERED)) {
                throw new IllegalStateException("Add-on test requires both Mekanism Extras and Empowered");
            }
            var bridged = FactoryTierRegistry.registerSeparateAddonSurrogates();
            if (!bridged.equals(TestFactoryDefinitions.EXTRAS_SURROGATES)) {
                throw new IllegalStateException("Discovered add-on tiers differ from the test resource plan: " + bridged);
            }
            try {
                FactoryTierRegistry.registerSeparateAddonSurrogates();
                throw new IllegalStateException("Duplicate add-on surrogate registration was accepted");
            } catch (IllegalStateException expected) {
                if (!expected.getMessage().contains("already been registered")) {
                    throw expected;
                }
            }
            LOGGER.info("Bridged {} Mekanism Extras tiers as library-owned surrogates", bridged.size());
        }
        BLOCKS.register(bus);
        ITEMS.register(bus);
        BLOCK_ENTITIES.register(bus);
        CREATIVE_TABS.register(bus);
        nativeFactories = ItemFactoryRegistration.register(NATIVE_BLOCKS, NATIVE_ENTITIES,
              "native_test_factory_", List.of(
                    new ItemFactoryRegistration.Tier("basic", () -> FactoryTier.BASIC),
                    new ItemFactoryRegistration.Tier(SEVEN_PROCESS_TIER_ID,
                          () -> FactoryTierRegistry.get(SEVEN_PROCESS_TIER_ID)),
                    new ItemFactoryRegistration.Tier(TEST_TIER_ID, () -> FactoryTierRegistry.get(TEST_TIER_ID))),
              () -> mekanism.common.registries.MekanismBlockTypes.ENRICHMENT_CHAMBER,
              () -> NATIVE_RECIPE_TYPE);
        ItemFactoryPlan plan = testSurrogates
              ? TestFactoryDefinitions.EXTRAS_PLAN : TestFactoryDefinitions.PLAN;
        autoFactories = ItemFactoryRegistration.register(NATIVE_BLOCKS, NATIVE_ENTITIES, plan,
              () -> mekanism.common.registries.MekanismBlockTypes.ENRICHMENT_CHAMBER,
              () -> NATIVE_RECIPE_TYPE);
        NATIVE_BLOCKS.register(bus);
        NATIVE_ENTITIES.register(bus);
        NATIVE_RECIPE_TYPES.register(bus);
        NATIVE_SERIALIZERS.register(bus);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(
              MekTierLibTestMod::validateNativeEntitiesOnServerStart);
        LOGGER.info("Registered test factory tiers '{}' and '{}'", SEVEN_PROCESS_TIER_ID, TEST_TIER_ID);
    }

    @SuppressWarnings("deprecation")
    private static void validatePlanDoesNotFreezeRegistration() {
        // Model two consumers: the first captures a plan, the second still registers its tier.
        FactoryTierRegistry.register(TEST_TIERS.getFirst());
        var firstPlan = ItemFactoryPlan.allRegistered("snapshot_test_", "Snapshot Test");
        FactoryTierRegistry.register(TEST_TIERS.getLast());
        var firstIds = firstPlan.tiers().stream().map(FactoryTierDefinition::id).toList();
        if (!firstIds.contains(SEVEN_PROCESS_TIER_ID) || firstIds.contains(TEST_TIER_ID)) {
            throw new IllegalStateException("The first consumer's plan did not retain its own tier snapshot");
        }
    }

    @SubscribeEvent
    public static void validateTierIntegration(FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            try {
                FactoryTierRegistry.register(new FactoryTierDefinition("too_late", 13, 0, 1));
                throw new IllegalStateException("Accepted registration after Mekanism initialized its enums");
            } catch (IllegalStateException expected) {
                if (!expected.getMessage().contains("before Mekanism initializes")) {
                    throw expected;
                }
            }
            validateOptionalAddonCompatibility();
            if (AddonFactoryTierCompat.applyOptionalUpgrades(null)) {
                throw new IllegalStateException("Optional upgrade compatibility should ignore a null block type");
            }
            validateDatagenHelpers();
            validateItemProcessing();
            validateGeneratedMachines();
            validateNativeFactories();
            validateFactoryScrollLayout();
            FactoryTier tier = FactoryTierRegistry.get(TEST_TIER_ID);
            if (tier.processes != 11) {
                throw new IllegalStateException("FactoryTier lost its configured process count");
            }
            FactoryTier sevenProcessTier = FactoryTierRegistry.get(SEVEN_PROCESS_TIER_ID);
            if (sevenProcessTier.processes != 7) {
                throw new IllegalStateException("Seven-process factory tier lost its configured process count");
            }
            var factory = MekanismBlocks.getFactory(tier, FactoryType.SMELTING);
            if (factory == null || factory.value() == Blocks.AIR) {
                throw new IllegalStateException("Mekanism did not register the test factory block");
            }
            var blockEntityType = MekanismTileEntityTypes.getFactoryTile(tier, FactoryType.SMELTING);
            if (blockEntityType == null || !blockEntityType.value().isValid(factory.value().defaultBlockState())) {
                throw new IllegalStateException("Mekanism did not register a compatible factory Block Entity");
            }
            LOGGER.info("Validated Mekanism factory tier '{}': block={}, block entity={}, registry={}",
                  TEST_TIER_ID, factory.value(), blockEntityType.value(),
                  BuiltInRegistries.BLOCK.getKey(factory.value()));
        });
    }

    private static void validateNativeFactories() {
        for (var entry : nativeFactories.entrySet()) {
            var factory = entry.getValue();
            var block = factory.block().get();
            var type = factory.blockEntity().get();
            if (block.mekTierLib$itemFactoryRecipes() != NATIVE_RECIPE_TYPE
                  || !type.isValid(block.defaultBlockState())) {
                throw new IllegalStateException("Native factory registration failed: " + entry.getKey());
            }
        }
        for (var tier : (Boolean.getBoolean("mek_tier_testmod.addonSurrogates")
              ? TestFactoryDefinitions.EXTRAS_PLAN : TestFactoryDefinitions.PLAN).tiers()) {
            var factory = autoFactories.get(tier.id());
            if (factory == null || !factory.blockEntity().get().isValid(factory.block().get().defaultBlockState())) {
                throw new IllegalStateException("Automatic factory missing for tier " + tier.id());
            }
        }
        LOGGER.info("Validated Mekanism-backed factory registrations for {} tiers", nativeFactories.size());
        LOGGER.info("Validated automatic factory family for {} tiers", autoFactories.size());
    }

    private static void validateFactoryScrollLayout() {
        int standardWidth = FactoryScrollLayout.visibleProcesses(
              11, 176, 26, FactoryScrollLayout.PROCESS_STEP, FactoryScrollLayout.PROCESS_SLOT_WIDTH,
              FactoryScrollLayout.RIGHT_MARGIN);
        int widerWidth = FactoryScrollLayout.visibleProcesses(
              11, 214, 26, FactoryScrollLayout.PROCESS_STEP, FactoryScrollLayout.PROCESS_SLOT_WIDTH,
              FactoryScrollLayout.RIGHT_MARGIN);
        int fewerProcesses = FactoryScrollLayout.visibleProcesses(
              5, 214, 26, FactoryScrollLayout.PROCESS_STEP, FactoryScrollLayout.PROCESS_SLOT_WIDTH,
              FactoryScrollLayout.RIGHT_MARGIN);
        if (standardWidth != 7 || widerWidth != 9 || fewerProcesses != 5) {
            throw new IllegalStateException("Factory process columns are not limited by available width and process count: "
                  + standardWidth + "/" + widerWidth + "/" + fewerProcesses);
        }
        LOGGER.info("Validated process-column layout: standard width {}, wider GUI {}, 5-process tier {}",
              standardWidth, widerWidth, fewerProcesses);
    }

    private static void validateNativeEntitiesOnServerStart(
          net.neoforged.neoforge.event.server.ServerStartedEvent event) {
        for (var entry : nativeFactories.entrySet()) {
            var factory = entry.getValue();
            var block = factory.block().get();
            var entity = factory.blockEntity().get().create(BlockPos.ZERO, block.defaultBlockState());
            if (!(entity instanceof ItemRecipeFactoryBlockEntity machine)
                  || machine.getRecipeType() != NATIVE_RECIPE_TYPE) {
                throw new IllegalStateException("Native factory entity failed: " + entry.getKey());
            }
            int expected = switch (entry.getKey()) {
                case "basic" -> FactoryTier.BASIC.processes;
                case SEVEN_PROCESS_TIER_ID -> 7;
                case TEST_TIER_ID -> 11;
                default -> throw new IllegalStateException("Unexpected tier: " + entry.getKey());
            };
            if (machine.progress.length != expected) {
                throw new IllegalStateException("Wrong native process count for " + entry.getKey());
            }
        }
        LOGGER.info("Validated native Mekanism factory entities and process counts for {} tiers", nativeFactories.size());
    }

    private static void validateGeneratedMachines() {
        if (MACHINES.size() != TEST_TIERS.size()) {
            throw new IllegalStateException("Incorrect number of tier machine registrations");
        }
        for (FactoryTierDefinition tier : TEST_TIERS) {
            var machine = MACHINES.get(tier.id());
            var block = machine.block().get();
            var item = machine.item().get();
            var type = machine.blockEntityType().get();
            var id = net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(MOD_ID, "test_machine_" + tier.id());
            var entity = block.newBlockEntity(BlockPos.ZERO, block.defaultBlockState());
            if (!id.equals(BuiltInRegistries.BLOCK.getKey(block))
                  || !id.equals(BuiltInRegistries.ITEM.getKey(item))
                  || !id.equals(BuiltInRegistries.BLOCK_ENTITY_TYPE.getKey(type))
                  || item.getBlock() != block || !type.isValid(block.defaultBlockState())
                  || !(entity instanceof TestTierMachine.Entity testEntity)
                  || !testEntity.tier.equals(tier) || entity.getType() != type) {
                throw new IllegalStateException("Invalid tier machine registration: " + id);
            }
            var machineEntity = (TestTierMachine.Entity) entity;
            for (int lane = 0; lane < tier.processes(); lane++) {
                machineEntity.inventory.setItem(lane, new ItemStack(Items.COBBLESTONE));
            }
            for (int tick = 0; tick < 20; tick++) {
                machineEntity.tick();
            }
            for (int lane = 0; lane < tier.processes(); lane++) {
                if (!machineEntity.inventory.getItem(lane).isEmpty()
                      || !machineEntity.inventory.getItem(lane + tier.processes()).is(Items.OAK_PLANKS)) {
                    throw new IllegalStateException("Tier machine processing failed: " + id + " lane " + lane);
                }
            }
        }
        LOGGER.info("Validated generated machines and cobblestone processing in all lanes for {} test tiers", MACHINES.size());
    }

    private static void validateItemProcessing() {
        var recipe = new ItemProcessingRecipe(Ingredient.of(Items.COBBLESTONE),
              new ItemStack(Items.OAK_PLANKS), 2);
        for (String id : List.of(SEVEN_PROCESS_TIER_ID, TEST_TIER_ID)) {
            int processes = FactoryTierRegistry.get(id).processes;
            for (int i = 0; i < processes; i++) {
                var lane = new ItemProcessingLane();
                var input = new ItemStack(Items.COBBLESTONE);
                var output = lane.tick(recipe, input, ItemStack.EMPTY, true);
                if (input.isEmpty() || !output.isEmpty() || lane.progress() != 1) {
                    throw new IllegalStateException("Processing advanced incorrectly for " + id);
                }
                output = lane.tick(recipe, input, output, true);
                if (!input.isEmpty() || !output.is(Items.OAK_PLANKS) || output.getCount() != 1) {
                    throw new IllegalStateException("Processing failed for " + id);
                }
                var blockedInput = new ItemStack(Items.COBBLESTONE);
                var blockedOutput = new ItemStack(Items.DIRT);
                lane.tick(recipe, blockedInput, blockedOutput, true);
                if (blockedInput.getCount() != 1 || blockedOutput.getCount() != 1 || lane.progress() != 0) {
                    throw new IllegalStateException("Blocked output consumed input for " + id);
                }
            }
        }
        LOGGER.info("Validated cobblestone-to-planks processing lanes for both test tiers");
    }

    @SuppressWarnings({"rawtypes", "unchecked"})
    private static void validateOptionalAddonCompatibility() {
        var tiers = AddonFactoryTierCompat.availableFactoryTiers();
        if (ModList.get().isLoaded(AddonFactoryTierCompat.MEKANISM_EXTRAS)) {
            var tier = AddonFactoryTierCompat.findFactoryTier(
                  AddonFactoryTierCompat.MEKANISM_EXTRAS, "ABSOLUTE");
            if (tier.isEmpty()) {
                throw new IllegalStateException("Mekanism Extras tiers were not discovered");
            }
            BlockType type = BlockType.BlockTypeBuilder.createBlock(MekanismLang.EMPTY).build();
            if (!AddonFactoryTierCompat.applyFactoryTier(type,
                  AddonFactoryTierCompat.MEKANISM_EXTRAS, "ABSOLUTE", null)) {
                throw new IllegalStateException("Mekanism Extras tier attribute could not be applied");
            }
            try {
                Class<?> attribute = Class.forName(
                      "com.jerry.mekextras.common.block.attribute.ExtraAttributeTier");
                Method get = BlockType.class.getMethod("get", Class.class);
                if (get.invoke(type, attribute) == null) {
                    throw new IllegalStateException("Mekanism Extras tier attribute is missing");
                }
            } catch (ReflectiveOperationException exception) {
                throw new IllegalStateException("Could not inspect Mekanism Extras tier attribute", exception);
            }
            BlockType upgradeType = BlockType.BlockTypeBuilder.createBlock(MekanismLang.EMPTY)
                  .with(AttributeUpgradeSupport.create(Upgrade.SPEED)).build();
            if (!AddonFactoryTierCompat.applyOptionalUpgrades(upgradeType)
                  || upgradeType.get(AttributeUpgradeSupport.class).supportedUpgrades().size() <= 1) {
                throw new IllegalStateException("Mekanism Extras upgrades were not added to a consumer block type");
            }
        }
        if (ModList.get().isLoaded(AddonFactoryTierCompat.EVOLVED_MEKANISM)
              && tiers.stream().noneMatch(tier -> tier.addonModId()
                    .equals(AddonFactoryTierCompat.EVOLVED_MEKANISM))) {
            throw new IllegalStateException("Evolved Mekanism factory tiers were not discovered");
        }
        if (ModList.get().isLoaded(AddonFactoryTierCompat.EVOLVED_MEKANISM_EXTRAS)
              && AddonFactoryTierCompat.findFactoryTier(
                    AddonFactoryTierCompat.EVOLVED_MEKANISM_EXTRAS, "ABSOLUTE_OVERCLOCKED").isEmpty()) {
            throw new IllegalStateException("Evolved Mekanism Extras tiers were not discovered");
        }
        LOGGER.info("Validated optional addon tiers ({} discovered)", tiers.size());
    }

    private static void validateDatagenHelpers() {
        Path tempDirectory = null;
        try {
            tempDirectory = Files.createTempDirectory("mek-tier-lib-datagen-test");
            Path base = tempDirectory.resolve("base.png");
            Path mask = tempDirectory.resolve("mask.png");
            int[] basePixels = {0xFFFFFFFF, 0xFF808080, 0x7FFFFFFF, 0x00FF0000, 0xFF808080};
            int[] maskPixels = {0xFF000000, 0x00FFFFFF, 0x80FFFFFF, 0xFFFFFFFF, 0xFFFFFFFF};
            BufferedImage baseImage = new BufferedImage(basePixels.length, 1, BufferedImage.TYPE_INT_ARGB);
            baseImage.setRGB(0, 0, basePixels.length, 1, basePixels, 0, basePixels.length);
            ImageIO.write(baseImage, "png", base.toFile());
            BufferedImage maskImage = new BufferedImage(maskPixels.length, 1, BufferedImage.TYPE_INT_ARGB);
            maskImage.setRGB(0, 0, maskPixels.length, 1, maskPixels, 0, maskPixels.length);
            ImageIO.write(maskImage, "png", mask.toFile());

            List<FactoryTierDefinition> tiers = List.of(
                  new FactoryTierDefinition("test_basic", 3, 0xAA2211, 1.0),
                  new FactoryTierDefinition("test_advanced", 6, 0x22AA11, 1.5));
            Path textures = tempDirectory.resolve("assets/testmod/textures/block");
            FactoryTierDataGenerator.generateTextures(tiers, base, mask, textures);
            BufferedImage tinted = ImageIO.read(textures.resolve("test_basic.png").toFile());
            // Full mask, zero mask, partial mask with translucent base, transparent base, shaded tint.
            int[] expectedPixels = {0xFFAA2211, 0xFF808080, 0x7FD49087, 0x00FF0000, 0xFF551108};
            if (tinted == null || tinted.getWidth() != expectedPixels.length || tinted.getHeight() != 1
                  || !Arrays.equals(expectedPixels, tinted.getRGB(0, 0, expectedPixels.length, 1,
                        null, 0, expectedPixels.length))) {
                throw new IllegalStateException("Masked tier texture generation did not preserve mask behavior");
            }

            Path resources = tempDirectory.resolve("generated");
            Path languageFile = resources.resolve("assets/testmod/lang/en_us.json");
            Files.createDirectories(languageFile.getParent());
            Files.writeString(languageFile, "{\"existing.key\":\"Preserved\"}");
            FactoryTierDataGenerator.generateUpgradeRecipes(tiers, resources, "testmod",
                  "machines/smelting_factory_", "smelting_factory_", "#c:ingots/test_", "FTF", "T T", "FTF");
            Path recipePath = resources.resolve("data/testmod/recipe/machines/smelting_factory_test_advanced.json");
            JsonObject recipe = JsonParser.parseString(Files.readString(recipePath)).getAsJsonObject();
            if (!recipe.getAsJsonObject("result").get("id").getAsString()
                  .equals("testmod:smelting_factory_test_advanced")) {
                throw new IllegalStateException("Factory upgrade recipe output was not generated correctly");
            }

            FactoryTierDataGenerator.generateBlockstates(tiers, resources, "testmod",
                  "smelting_factory_", "smelting_factory_");
            FactoryTierDataGenerator.generateBlockItemModels(tiers, resources, "testmod",
                  "smelting_factory_", "smelting_factory_");
            FactoryTierDataGenerator.generateFactoryLootTables(
                  List.of("test_basic", "test_advanced"), resources, "testmod", "smelting_factory_");
            FactoryTierDataGenerator.generateFactoryVisuals(List.of(
                  new FactoryTierDataGenerator.FactoryVisual("test_basic", "Test Basic Factory",
                        "mekanism:block/factory/enriching/basic", "mekanism:block/factory/enriching/active/basic")),
                  resources, "testmod", "native_factory_");
            JsonObject visual = JsonParser.parseString(Files.readString(resources.resolve(
                  "assets/testmod/blockstates/native_factory_test_basic.json"))).getAsJsonObject();
            JsonObject visualLanguage = JsonParser.parseString(Files.readString(languageFile)).getAsJsonObject();
            if (visual.getAsJsonArray("multipart").size() != 8
                  || !visualLanguage.get("container.testmod.native_factory_test_basic").getAsString()
                        .equals("Test Basic Factory")
                  || !visualLanguage.has("existing.key")
                  || !Files.isRegularFile(resources.resolve("assets/testmod/models/item/native_factory_test_basic.json"))) {
                throw new IllegalStateException("Native factory visual resources were not generated correctly");
            }
            JsonObject loot = JsonParser.parseString(Files.readString(resources.resolve(
                  "data/testmod/loot_table/blocks/smelting_factory_test_advanced.json"))).getAsJsonObject();
            JsonObject lootEntry = loot.getAsJsonArray("pools").get(0).getAsJsonObject()
                  .getAsJsonArray("entries").get(0).getAsJsonObject();
            if (!lootEntry.get("name").getAsString().equals("testmod:smelting_factory_test_advanced")) {
                throw new IllegalStateException("Factory loot table points to the wrong item");
            }
            try {
                FactoryTierDataGenerator.generateFactoryLootTables(
                      List.of("valid", "../invalid"), resources, "testmod", "factory_");
                throw new IllegalStateException("Unsafe factory loot table path was accepted");
            } catch (IllegalArgumentException expected) {
                if (Files.exists(resources.resolve("data/testmod/loot_table/blocks/factory_valid.json"))) {
                    throw new IllegalStateException("Invalid tier list produced a partial loot table");
                }
            }
            FactoryTierDataGenerator.generateEnglishNames(tiers, resources, "testmod",
                  "smelting_factory_", "Test");
            var installedAddonTiers = FactoryTierDataGenerator.generateInstalledAddonTextures(base, mask,
                  tempDirectory.resolve("generated-addon-textures"));
            Path statePath = resources.resolve("assets/testmod/blockstates/smelting_factory_test_basic.json");
            Path itemModelPath = resources.resolve("assets/testmod/models/item/smelting_factory_test_basic.json");
            Path languagePath = resources.resolve("assets/testmod/lang/en_us.json");
            if (!Files.isRegularFile(statePath) || !Files.isRegularFile(itemModelPath)
                  || !JsonParser.parseString(Files.readString(languagePath)).getAsJsonObject()
                        .has("block.testmod.smelting_factory_test_basic")
                  || !JsonParser.parseString(Files.readString(languagePath)).getAsJsonObject()
                        .has("existing.key")) {
                throw new IllegalStateException("Factory tier model or language Datagen output is missing");
            }
            for (var addonTier : installedAddonTiers) {
                if (!Files.isRegularFile(tempDirectory.resolve("generated-addon-textures")
                      .resolve(addonTier.addonModId()).resolve(addonTier.definition().id() + ".png"))) {
                    throw new IllegalStateException("Installed add-on tier texture was not generated");
                }
            }
            LOGGER.info("Validated factory tier texture, recipe, blockstate, item model, and language Datagen");
        } catch (IOException exception) {
            throw new IllegalStateException("Factory tier Datagen smoke test failed", exception);
        } finally {
            if (tempDirectory != null) {
                try (var paths = Files.walk(tempDirectory)) {
                    paths.sorted(Comparator.reverseOrder()).forEach(path -> {
                        try {
                            Files.deleteIfExists(path);
                        } catch (IOException exception) {
                            throw new IllegalStateException("Could not clean Datagen smoke-test files", exception);
                        }
                    });
                } catch (IOException exception) {
                    throw new IllegalStateException("Could not clean Datagen smoke-test directory", exception);
                }
            }
        }
    }
}
