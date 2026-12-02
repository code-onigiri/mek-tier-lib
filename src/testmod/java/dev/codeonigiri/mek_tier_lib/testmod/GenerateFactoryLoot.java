package dev.codeonigiri.mek_tier_lib.testmod;

import dev.codeonigiri.mek_tier_lib.api.FactoryTierDefinition;
import dev.codeonigiri.mek_tier_lib.datagen.FactoryTierDataGenerator;
import java.nio.file.Path;
import java.util.List;

/** Build-time test of the public factory loot generator. */
public final class GenerateFactoryLoot {
    private GenerateFactoryLoot() {
    }

    public static void main(String[] args) throws Exception {
        if (args.length < 1 || args.length > 2) {
            throw new IllegalArgumentException("Expected output directory and optional include-addon-tiers flag");
        }
        FactoryTierDataGenerator.generateFactoryLootTables(
              List.of("basic", "seven_test", "overclocked_test"),
              Path.of(args[0]), "mek_tier_testmod", "native_test_factory_");
        FactoryTierDataGenerator.generateEnglishNames(List.of(
              new FactoryTierDefinition("seven_test", 7, 0xFFAA33, 1),
              new FactoryTierDefinition("overclocked_test", 11, 0x55DDFF, 1)),
              Path.of(args[0]), "mek_tier_testmod", "test_machine_", "Test Machine");
        FactoryTierDataGenerator.generateFactoryVisuals(List.of(
              new FactoryTierDataGenerator.FactoryVisual("basic", "Basic Test Factory",
                    "mekanism:block/factory/enriching/basic", "mekanism:block/factory/enriching/active/basic"),
              new FactoryTierDataGenerator.FactoryVisual("seven_test", "Seven Test Factory",
                    "mekanism:block/factory/enriching/elite", "mekanism:block/factory/enriching/active/elite"),
              new FactoryTierDataGenerator.FactoryVisual("overclocked_test", "Overclocked Test Factory",
                    "mekanism:block/factory/enriching/ultimate", "mekanism:block/factory/enriching/active/ultimate")),
              Path.of(args[0]), "mek_tier_testmod", "native_test_factory_");
        TestFactoryDefinitions.PLAN.generateResources(Path.of(args[0]), "mek_tier_testmod",
              "mekanism:block/factory/enriching/basic",
              "mekanism:block/factory/enriching/active/basic");
        if (args.length == 2 && Boolean.parseBoolean(args[1])) {
            TestFactoryDefinitions.EXTRAS_PLAN.generateResources(Path.of(args[0]), "mek_tier_testmod",
                  "mekanism:block/factory/enriching/basic",
                  "mekanism:block/factory/enriching/active/basic");
        }
    }
}
