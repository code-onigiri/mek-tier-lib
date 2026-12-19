package dev.codeonigiri.mek_tier_lib.testmod;

import java.util.List;
import dev.codeonigiri.mek_tier_lib.api.FactoryTierRegistry;
import dev.codeonigiri.mek_tier_lib.api.ItemFactoryRegistration.RegisteredFactory;
import dev.codeonigiri.mek_tier_lib.api.ItemRecipeFactoryBlockEntity;
import mekanism.api.inventory.IInventorySlot;
import mekanism.common.block.attribute.Attribute;
import mekanism.common.block.attribute.AttributeUpgradeable;
import mekanism.common.content.blocktype.FactoryType;
import mekanism.common.inventory.slot.FactoryInputInventorySlot;
import mekanism.common.inventory.slot.OutputInventorySlot;
import mekanism.common.registries.MekanismBlocks;
import mekanism.common.tier.FactoryTier;
import mekanism.api.math.FloatingLong;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import mekanism.common.item.ItemTierInstaller;
import mekanism.common.tile.interfaces.IRedstoneControl.RedstoneControl;
import net.minecraftforge.gametest.GameTestHolder;
import net.minecraftforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(MekTierLibTestMod.MOD_ID)
@PrefixGameTestTemplate(false)
public final class NativeFactoryGameTests {
    private NativeFactoryGameTests() {
    }

    @GameTest(template = "empty", timeoutTicks = 500)
    public static void basicFactory(GameTestHelper helper) {
        testFactory(helper, "basic", 3);
    }

    @GameTest(template = "empty", timeoutTicks = 500)
    public static void sevenFactory(GameTestHelper helper) {
        testFactory(helper, MekTierLibTestMod.SEVEN_PROCESS_TIER_ID, 7);
    }

    @GameTest(template = "empty", timeoutTicks = 500)
    public static void elevenFactory(GameTestHelper helper) {
        testFactory(helper, MekTierLibTestMod.TEST_TIER_ID, 11);
    }

    @GameTest(template = "empty", timeoutTicks = 500)
    public static void autoBasic(GameTestHelper helper) {
        testFactory(helper, MekTierLibTestMod.autoFactories(), "basic", 3);
    }

    @GameTest(template = "empty", timeoutTicks = 500)
    public static void autoAdvanced(GameTestHelper helper) {
        testFactory(helper, MekTierLibTestMod.autoFactories(), "advanced", 5);
    }

    @GameTest(template = "empty", timeoutTicks = 500)
    public static void autoElite(GameTestHelper helper) {
        testFactory(helper, MekTierLibTestMod.autoFactories(), "elite", 7);
    }

    @GameTest(template = "empty", timeoutTicks = 500)
    public static void autoSeven(GameTestHelper helper) {
        testFactory(helper, MekTierLibTestMod.autoFactories(), "seven_test", 7);
    }

    @GameTest(template = "empty", timeoutTicks = 500)
    public static void autoUltimate(GameTestHelper helper) {
        testFactory(helper, MekTierLibTestMod.autoFactories(), "ultimate", 9);
    }

    @GameTest(template = "empty", timeoutTicks = 500)
    public static void autoEleven(GameTestHelper helper) {
        testFactory(helper, MekTierLibTestMod.autoFactories(), "overclocked_test", 11);
    }

    @GameTest(template = "empty", timeoutTicks = 500)
    public static void addonAbsoluteSurrogate(GameTestHelper helper) {
        testAddonSurrogate(helper, "mekanism_extras_absolute", 11);
    }

    @GameTest(template = "empty", timeoutTicks = 500)
    public static void addonSupremeSurrogate(GameTestHelper helper) {
        testAddonSurrogate(helper, "mekanism_extras_supreme", 13);
    }

    @GameTest(template = "empty", timeoutTicks = 500)
    public static void addonCosmicSurrogate(GameTestHelper helper) {
        testAddonSurrogate(helper, "mekanism_extras_cosmic", 15);
    }

    @GameTest(template = "empty", timeoutTicks = 500)
    public static void addonInfiniteSurrogate(GameTestHelper helper) {
        testAddonSurrogate(helper, "mekanism_extras_infinite", 17);
    }

    private static void testAddonSurrogate(GameTestHelper helper, String tier, int processes) {
        if (!Boolean.getBoolean("mek_tier_testmod.addonSurrogates")) {
            helper.succeed();
            return;
        }
        if (!MekTierLibTestMod.autoFactories().containsKey(tier)) {
            helper.fail("Missing discovered add-on surrogate factory: " + tier);
            return;
        }
        testFactory(helper, MekTierLibTestMod.autoFactories(), tier, processes);
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void basicItemRoundTrip(GameTestHelper helper) {
        testItemRoundTrip(helper, "basic", 3);
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void sevenItemRoundTrip(GameTestHelper helper) {
        testItemRoundTrip(helper, MekTierLibTestMod.SEVEN_PROCESS_TIER_ID, 7);
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void elevenItemRoundTrip(GameTestHelper helper) {
        testItemRoundTrip(helper, MekTierLibTestMod.TEST_TIER_ID, 11);
    }

    private static void testItemRoundTrip(GameTestHelper helper, String tier, int processes) {
        BlockPos pos = new BlockPos(1, 1, 1);
        var factory = MekTierLibTestMod.nativeFactories().get(tier);
        helper.setBlock(pos, factory.block().getBlock());
        var original = (ItemRecipeFactoryBlockEntity) helper.getBlockEntity(pos);
        var inputs = original.getInventorySlots(null).stream().filter(FactoryInputInventorySlot.class::isInstance).toList();
        var outputs = original.getInventorySlots(null).stream().filter(OutputInventorySlot.class::isInstance).toList();
        inputs.get(0).setStack(new ItemStack(Items.COBBLESTONE, 12));
        outputs.get(0).setStack(new ItemStack(Items.OAK_PLANKS, 5));
        inputs.get(processes - 1).setStack(new ItemStack(Items.COBBLESTONE, 9));
        outputs.get(processes - 1).setStack(new ItemStack(Items.OAK_PLANKS, 3));
        var energy = FloatingLong.create(1_000).min(original.getEnergyContainer().getMaxEnergy());
        original.getEnergyContainer().setEnergy(energy);
        original.setControlType(RedstoneControl.HIGH);
        original.toggleSorting();
        var absolute = helper.absolutePos(pos);
        if (!helper.getLevel().destroyBlock(absolute, true, null)) {
            helper.fail("Could not break factory " + tier);
        }
        var drops = helper.getLevel().getEntitiesOfClass(net.minecraft.world.entity.item.ItemEntity.class,
              new net.minecraft.world.phys.AABB(absolute).inflate(2),
              entity -> entity.getItem().is(factory.block().asItem()));
        if (drops.size() != 1) {
            helper.fail("Expected one factory drop for " + tier + ", found " + drops.size());
            return;
        }
        ItemStack dropped = drops.get(0).getItem().copy();
        drops.get(0).discard();
        BlockPos support = absolute.below();
        helper.getLevel().setBlockAndUpdate(support, net.minecraft.world.level.block.Blocks.STONE.defaultBlockState());
        var hit = new BlockHitResult(Vec3.atCenterOf(support), Direction.UP, support, false);
        var context = new UseOnContext(helper.getLevel(), null, InteractionHand.MAIN_HAND, dropped, hit);
        if (!dropped.useOn(context).consumesAction()) {
            helper.fail("Could not place recovered factory " + tier);
        }
        if (!(helper.getLevel().getBlockEntity(absolute) instanceof ItemRecipeFactoryBlockEntity restored)) {
            helper.fail("Replaced factory has no block entity");
            return;
        }
        var slots = restored.getInventorySlots(null);
        var restoredInputs = slots.stream().filter(FactoryInputInventorySlot.class::isInstance).toList();
        var restoredOutputs = slots.stream().filter(OutputInventorySlot.class::isInstance).toList();
        if (restored.tier.processes != processes
              || !restoredInputs.get(0).getStack().is(Items.COBBLESTONE) || restoredInputs.get(0).getCount() != 12
              || !restoredOutputs.get(0).getStack().is(Items.OAK_PLANKS) || restoredOutputs.get(0).getCount() != 5
              || !restoredInputs.get(processes - 1).getStack().is(Items.COBBLESTONE)
              || restoredInputs.get(processes - 1).getCount() != 9
              || !restoredOutputs.get(processes - 1).getStack().is(Items.OAK_PLANKS)
              || restoredOutputs.get(processes - 1).getCount() != 3
              || !restored.getEnergyContainer().getEnergy().equals(energy)
              || restored.getControlType() != RedstoneControl.HIGH || !restored.isSorting()) {
            helper.fail("Factory item did not preserve inventory, energy, redstone or sorting: " + tier);
        }
        helper.succeed();
    }

    @GameTest(template = "empty")
    public static void mekanismFactoryUpgradeChain(GameTestHelper helper) {
        FactoryTier seven = FactoryTierRegistry.get(MekTierLibTestMod.SEVEN_PROCESS_TIER_ID);
        FactoryTier eleven = FactoryTierRegistry.get(MekTierLibTestMod.TEST_TIER_ID);
        boolean surrogates = Boolean.getBoolean("mek_tier_testmod.addonSurrogates");
        FactoryTier absolute = surrogates ? FactoryTierRegistry.get("mekanism_extras_absolute") : null;
        FactoryTier supreme = surrogates ? FactoryTierRegistry.get("mekanism_extras_supreme") : null;
        FactoryTier cosmic = surrogates ? FactoryTierRegistry.get("mekanism_extras_cosmic") : null;
        FactoryTier infinite = surrogates ? FactoryTierRegistry.get("mekanism_extras_infinite") : null;
        for (FactoryType type : FactoryType.values()) {
            assertMekanismUpgrade(helper, type, FactoryTier.BASIC, FactoryTier.ADVANCED, null);
            assertMekanismUpgrade(helper, type, FactoryTier.ADVANCED, FactoryTier.ELITE, null);
            assertMekanismUpgrade(helper, type, FactoryTier.ELITE, FactoryTier.ULTIMATE, null);
            assertMekanismUpgrade(helper, type, seven, FactoryTier.ULTIMATE, FactoryTier.ELITE);
            assertMekanismUpgrade(helper, type, FactoryTier.ULTIMATE, surrogates ? absolute : eleven, seven);
            assertMekanismUpgrade(helper, type, eleven, supreme, absolute);
            if (surrogates) {
                assertMekanismUpgrade(helper, type, absolute, supreme, eleven);
                assertMekanismUpgrade(helper, type, supreme, cosmic, infinite);
                assertMekanismUpgrade(helper, type, cosmic, infinite, null);
                assertMekanismUpgrade(helper, type, infinite, null, null);
            }
        }
        helper.succeed();
    }

    private static void assertMekanismUpgrade(GameTestHelper helper, FactoryType type, FactoryTier from,
          FactoryTier to, FactoryTier rejected) {
        var state = MekanismBlocks.getFactory(from, type).getBlock().defaultBlockState();
        var upgrade = Attribute.get(state, AttributeUpgradeable.class);
        if (to == null) {
            if (upgrade != null) {
                helper.fail(type + " " + from + " should be the end of its upgrade chain");
            }
            return;
        }
        if (upgrade == null || upgrade.upgradeResult(state, to.getBaseTier()).getBlock()
              != MekanismBlocks.getFactory(to, type).getBlock()) {
            helper.fail(type + " " + from + " did not link to " + to);
            return;
        }
        if (rejected != null && upgrade.upgradeResult(state, rejected.getBaseTier()) != state) {
            helper.fail(type + " " + from + " did not reject installer for " + rejected);
        }
    }

    @GameTest(template = "empty", timeoutTicks = 100)
    public static void factoryUpgradeChain(GameTestHelper helper) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, MekTierLibTestMod.nativeFactories().get("basic").block().getBlock());
        var original = (ItemRecipeFactoryBlockEntity) helper.getBlockEntity(pos);
        var inputs = original.getInventorySlots(null).stream().filter(FactoryInputInventorySlot.class::isInstance).toList();
        var outputs = original.getInventorySlots(null).stream().filter(OutputInventorySlot.class::isInstance).toList();
        inputs.get(0).setStack(new ItemStack(Items.COBBLESTONE, 12));
        outputs.get(0).setStack(new ItemStack(Items.OAK_PLANKS, 5));
        var energy = FloatingLong.create(1_000).min(original.getEnergyContainer().getMaxEnergy());
        original.getEnergyContainer().setEnergy(energy);
        original.setControlType(RedstoneControl.HIGH);
        original.toggleSorting();
        original.setFacing(Direction.EAST);
        var player = helper.makeMockPlayer();
        var absolute = helper.absolutePos(pos);

        var upgradeable = mekanism.common.block.attribute.Attribute.get(
              original.getBlockState(), mekanism.common.block.attribute.AttributeUpgradeable.class);
        if (upgradeable == null || upgradeable.upgradeResult(original.getBlockState(),
              mekanism.api.tier.BaseTier.ADVANCED) != original.getBlockState()) {
            helper.fail("Factory accepted an installer for an unrelated tier");
        }
        upgrade(helper, player, absolute, original, MekTierLibTestMod.SEVEN_PROCESS_TIER_ID);
        var seven = (ItemRecipeFactoryBlockEntity) helper.getBlockEntity(pos);
        assertUpgradedState(helper, seven, 7, energy);
        upgrade(helper, player, absolute, seven, MekTierLibTestMod.TEST_TIER_ID);
        var eleven = (ItemRecipeFactoryBlockEntity) helper.getBlockEntity(pos);
        assertUpgradedState(helper, eleven, 11, energy);
        if (mekanism.common.block.attribute.Attribute.get(eleven.getBlockState(),
              mekanism.common.block.attribute.AttributeUpgradeable.class) != null) {
            helper.fail("Final factory tier has an unexpected upgrade target");
        }
        helper.succeed();
    }

    private static void upgrade(GameTestHelper helper, net.minecraft.world.entity.player.Player player,
          BlockPos pos, ItemRecipeFactoryBlockEntity machine, String targetId) {
        var target = MekTierLibTestMod.nativeFactories().get(targetId);
        var installer = (targetId.equals(MekTierLibTestMod.SEVEN_PROCESS_TIER_ID)
              ? MekTierLibTestMod.INSTALL_SEVEN : MekTierLibTestMod.INSTALL_ELEVEN).get();
        var hit = new BlockHitResult(Vec3.atCenterOf(pos), Direction.UP, pos, false);
        var context = new UseOnContext(helper.getLevel(), player, InteractionHand.MAIN_HAND,
              new ItemStack(installer), hit);
        if (installer.useOn(context) != InteractionResult.CONSUME) {
            helper.fail("Installer did not upgrade to " + targetId);
        }
        if (helper.getLevel().getBlockState(pos).getBlock() != target.block().getBlock()) {
            helper.fail("Installer upgraded to the wrong machine for " + targetId);
        }
    }

    private static void assertUpgradedState(GameTestHelper helper, ItemRecipeFactoryBlockEntity machine,
          int processes, FloatingLong energy) {
        var slots = machine.getInventorySlots(null);
        var inputs = slots.stream().filter(FactoryInputInventorySlot.class::isInstance).toList();
        var outputs = slots.stream().filter(OutputInventorySlot.class::isInstance).toList();
        if (machine.tier.processes != processes || inputs.size() != processes || outputs.size() != processes
              || !inputs.get(0).getStack().is(Items.COBBLESTONE) || inputs.get(0).getCount() != 12
              || !outputs.get(0).getStack().is(Items.OAK_PLANKS) || outputs.get(0).getCount() != 5
              || !machine.getEnergyContainer().getEnergy().equals(energy)
              || machine.getControlType() != RedstoneControl.HIGH || !machine.isSorting()
              || machine.getDirection() != Direction.EAST) {
            helper.fail("Input, output, energy, settings or direction were lost upgrading to " + processes + " lanes");
        }
    }

    private static void testFactory(GameTestHelper helper, String tier, int processes) {
        testFactory(helper, MekTierLibTestMod.nativeFactories(), tier, processes);
    }

    private static void testFactory(GameTestHelper helper,
          java.util.Map<String, RegisteredFactory> factories,
          String tier, int processes) {
        BlockPos pos = new BlockPos(1, 1, 1);
        helper.setBlock(pos, factories.get(tier).block().getBlock());
        var machine = (ItemRecipeFactoryBlockEntity) helper.getBlockEntity(pos);
        List<IInventorySlot> slots = machine.getInventorySlots(null);
        var inputs = slots.stream().filter(FactoryInputInventorySlot.class::isInstance).toList();
        var outputs = slots.stream().filter(OutputInventorySlot.class::isInstance).toList();
        if (inputs.size() != processes || outputs.size() != processes) {
            helper.fail("Wrong number of factory slots: " + inputs.size() + "/" + outputs.size());
            return;
        }
        if (!machine.getRecipeType().getInputCache().containsInput(helper.getLevel(), new ItemStack(Items.COBBLESTONE))) {
            helper.fail("Custom recipe was not loaded or not found by the factory");
            return;
        }
        var maxEnergy = machine.getEnergyContainer().getMaxEnergy();
        inputs.forEach(input -> input.setStack(new ItemStack(Items.COBBLESTONE)));
        helper.runAfterDelay(25, () -> {
            for (int i = 0; i < processes; i++) {
                if (inputs.get(i).getCount() != 1 || !outputs.get(i).isEmpty()) {
                    helper.fail("Lane " + i + " processed input without energy");
                }
            }
            machine.getEnergyContainer().setEnergy(maxEnergy);
            helper.succeedWhen(() -> {
                for (int i = 0; i < processes; i++) {
                    if (!inputs.get(i).isEmpty() || !outputs.get(i).getStack().is(Items.OAK_PLANKS)
                          || outputs.get(i).getCount() != 1) {
                        helper.fail("Lane " + i + " did not turn cobblestone into one plank");
                    }
                }
                if (machine.getEnergyContainer().getEnergy().greaterOrEqual(maxEnergy)) {
                    helper.fail("Factory did not consume energy");
                }
            });
        });
    }
}
