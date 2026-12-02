package dev.codeonigiri.mek_tier_lib.testmod;

import dev.codeonigiri.mek_tier_lib.api.FactoryTierDefinition;
import dev.codeonigiri.mek_tier_lib.api.ItemFactoryPlan;
import java.util.List;

/** Shared by the test mod and the standalone resource-generation task. */
public final class TestFactoryDefinitions {
    public static final List<FactoryTierDefinition> EXTRA_TIERS = List.of(
          new FactoryTierDefinition("seven_test", 7, 0xFFAA33, 1.0),
          new FactoryTierDefinition("overclocked_test", 11, 0x55DDFF, 1.5));
    public static final ItemFactoryPlan PLAN = ItemFactoryPlan.create(
          "auto_test_factory_", "Test Factory", EXTRA_TIERS);
    public static final List<FactoryTierDefinition> EXTRAS_SURROGATES = List.of(
          new FactoryTierDefinition("mekanism_extras_absolute", 11, 0xEDEE46, 1.0),
          new FactoryTierDefinition("mekanism_extras_supreme", 13, 0xA60002, 1.0),
          new FactoryTierDefinition("mekanism_extras_cosmic", 15, 0xE7D4FF, 1.0),
          new FactoryTierDefinition("mekanism_extras_infinite", 17, 0x00D93A, 1.0));
    public static final ItemFactoryPlan EXTRAS_PLAN = ItemFactoryPlan.create("auto_test_factory_", "Test Factory",
          java.util.stream.Stream.concat(EXTRA_TIERS.stream(), EXTRAS_SURROGATES.stream()).toList());

    private TestFactoryDefinitions() {
    }
}
