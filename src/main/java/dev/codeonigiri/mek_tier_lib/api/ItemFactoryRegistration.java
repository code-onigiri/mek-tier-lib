package dev.codeonigiri.mek_tier_lib.api;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.Supplier;
import mekanism.api.recipes.ItemStackToItemStackRecipe;
import mekanism.common.block.attribute.AttributeSideConfig;
import mekanism.common.block.attribute.AttributeUpgradeable;
import mekanism.common.attachments.containers.ContainerType;
import mekanism.common.attachments.containers.item.ItemSlotsBuilder;
import mekanism.common.capabilities.Capabilities;
import mekanism.common.content.blocktype.Factory;
import mekanism.common.content.blocktype.FactoryType;
import mekanism.common.content.blocktype.Machine.FactoryMachine;
import mekanism.common.item.block.machine.ItemBlockFactory;
import mekanism.common.recipe.IMekanismRecipeTypeProvider;
import mekanism.common.recipe.lookup.cache.InputRecipeCache.SingleItem;
import mekanism.common.registration.impl.BlockDeferredRegister;
import mekanism.common.registration.impl.BlockRegistryObject;
import mekanism.common.registration.impl.TileEntityTypeDeferredRegister;
import mekanism.common.registration.impl.TileEntityTypeRegistryObject;
import mekanism.common.registries.MekanismContainerTypes;
import mekanism.common.tier.FactoryTier;
import mekanism.common.tile.base.TileEntityMekanism;
import net.minecraft.world.item.crafting.SingleRecipeInput;

/**
 * Registers Mekanism-backed single-item-input/single-item-output factories.
 * Registration is deferred; callers must attach both Mekanism deferred registers to their mod bus.
 */
public final class ItemFactoryRegistration {
    private ItemFactoryRegistration() {
    }

    public record Tier(String id, Supplier<FactoryTier> tier, int processes) {
        public Tier(String id, Supplier<FactoryTier> tier) {
            this(id, tier, -1);
        }

        public Tier {
            Objects.requireNonNull(id, "id");
            Objects.requireNonNull(tier, "tier");
            if (!id.matches("[a-z0-9_./-]+")) {
                throw new IllegalArgumentException("Invalid tier registry path: " + id);
            }
            if (processes == 0 || processes < -1) {
                throw new IllegalArgumentException("Invalid factory process count: " + processes);
            }
        }
    }

    /** Registers all tiers in a shared plan for a single existing Mekanism base machine. */
    public static Map<String, RegisteredFactory> register(
          BlockDeferredRegister blocks, TileEntityTypeDeferredRegister blockEntities,
          ItemFactoryPlan plan, Supplier<? extends FactoryMachine<?>> baseMachine,
          Supplier<? extends IMekanismRecipeTypeProvider<SingleRecipeInput, ItemStackToItemStackRecipe,
                SingleItem<ItemStackToItemStackRecipe>>> recipes) {
        Objects.requireNonNull(plan, "plan");
        return register(blocks, blockEntities, plan.pathPrefix(), plan.registrationTiers(), baseMachine, recipes);
    }

    public record RegisteredFactory(
          BlockRegistryObject<ItemRecipeFactoryBlock, ItemBlockFactory> block,
          TileEntityTypeRegistryObject<ItemRecipeFactoryBlockEntity> blockEntity) {
    }

    /**
     * The base machine must have the standard item-factory attributes and an energy attribute.
     * Recipe lookup uses {@code recipes}, not the base machine's recipe type.
     *
     * <p>The tier list is the upgrade order. Each entry except the last points at the next
     * generated block, rather than Mekanism's factory of the base machine's type. The next
     * tier must have strictly more processes to avoid losing inventory on upgrade.
     * Mekanism's item-attached inventory is registered for each tier; consumers must generate
     * a loot table that copies Mekanism's block entity components into the dropped item.</p>
     */
    public static Map<String, RegisteredFactory> register(
          BlockDeferredRegister blocks, TileEntityTypeDeferredRegister blockEntities,
          String pathPrefix, List<Tier> tiers, Supplier<? extends FactoryMachine<?>> baseMachine,
          Supplier<? extends IMekanismRecipeTypeProvider<SingleRecipeInput, ItemStackToItemStackRecipe,
                SingleItem<ItemStackToItemStackRecipe>>> recipes) {
        Objects.requireNonNull(blocks, "blocks");
        Objects.requireNonNull(blockEntities, "blockEntities");
        Objects.requireNonNull(pathPrefix, "pathPrefix");
        Objects.requireNonNull(tiers, "tiers");
        Objects.requireNonNull(baseMachine, "baseMachine");
        Objects.requireNonNull(recipes, "recipes");
        var names = new java.util.HashSet<String>();
        for (Tier tier : tiers) {
            String path = pathPrefix + Objects.requireNonNull(tier, "tier").id();
            if (!path.matches("[a-z0-9_./-]+") || !names.add(path)) {
                throw new IllegalArgumentException("Invalid or duplicate factory registry path: " + path);
            }
        }
        Map<String, RegisteredFactory> result = new LinkedHashMap<>();
        for (int index = 0; index < tiers.size(); index++) {
            Tier tier = tiers.get(index);
            String path = pathPrefix + tier.id();
            Tier candidate = null;
            for (int nextIndex = index + 1; nextIndex < tiers.size(); nextIndex++) {
                Tier possible = tiers.get(nextIndex);
                if (tier.processes() < 0 || possible.processes() < 0 || possible.processes() > tier.processes()) {
                    candidate = possible;
                    break;
                }
            }
            Tier next = candidate;
            // Deferred block construction occurs after all registry holders have been added to result.
            BlockRegistryObject<ItemRecipeFactoryBlock, ItemBlockFactory> block = blocks.register(path, () -> {
                FactoryMachine<?> original = Objects.requireNonNull(baseMachine.get(), "base machine");
                FactoryType kind = original.getFactoryType();
                if (kind != FactoryType.SMELTING && kind != FactoryType.ENRICHING && kind != FactoryType.CRUSHING) {
                    throw new IllegalArgumentException("Only Mekanism's item-to-item factory types are supported: " + kind);
                }
                FactoryTier resolvedTier = Objects.requireNonNull(tier.tier().get(), "factory tier");
                if (tier.processes() > 0 && resolvedTier.processes != tier.processes()) {
                    throw new IllegalStateException("Factory plan process count differs from actual tier: " + tier.id());
                }
                Factory<ItemRecipeFactoryBlockEntity> type = new Factory<>(
                      () -> result.get(tier.id()).blockEntity(), () -> MekanismContainerTypes.FACTORY,
                      original, resolvedTier);
                // Factory's built-in chain targets Mekanism's original blocks, not this machine.
                type.remove(AttributeUpgradeable.class);
                if (next != null) {
                    type.add(new AttributeUpgradeable(() -> {
                        FactoryTier nextTier = Objects.requireNonNull(next.tier().get(), "next factory tier");
                        if (nextTier.processes <= resolvedTier.processes || nextTier.getBaseTier() == resolvedTier.getBaseTier()) {
                            throw new IllegalStateException("Factory upgrades require a distinct tier with more processes: "
                                  + tier.id() + " -> " + next.id());
                        }
                        return result.get(next.id()).block();
                    }));
                }
                type.add(AttributeSideConfig.ELECTRIC_MACHINE);
                return new ItemRecipeFactoryBlock(type, recipes);
            }, ItemBlockFactory::new);
            block.forItemHolder(holder -> holder.addAttachmentOnlyContainers(ContainerType.ITEM,
                  () -> ItemSlotsBuilder.builder()
                        .addBasicFactorySlots(tier.tier().get().processes,
                              stack -> recipes.get().getInputCache().containsInput(null, stack))
                        .addEnergy()
                        .build()));
            TileEntityTypeRegistryObject<ItemRecipeFactoryBlockEntity> entity = blockEntities
                  .mekBuilder(block, (pos, state) -> new ItemRecipeFactoryBlockEntity(block, pos, state))
                  .clientTicker(TileEntityMekanism::tickClient)
                  .serverTicker(TileEntityMekanism::tickServer)
                  .withSimple(Capabilities.CONFIG_CARD)
                  .build();
            result.put(tier.id(), new RegisteredFactory(block, entity));
        }
        return Collections.unmodifiableMap(result);
    }
}
