package dev.codeonigiri.mek_tier_lib.api;

import java.util.Objects;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.function.Supplier;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.item.BlockItem;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * Small helpers for registering a block and its Block Entity from a tier definition.
 * Machine behavior and menus remain under the calling mod's control.
 */
public final class FactoryRegistrations {

    private FactoryRegistrations() {
    }

    public static <T extends Block> DeferredBlock<T> registerBlock(
          DeferredRegister.Blocks blocks,
          String registryPath,
          FactoryTierDefinition tier,
          Function<FactoryTierDefinition, T> factory) {
        Objects.requireNonNull(tier, "tier");
        return blocks.register(registryPath, () -> factory.apply(tier));
    }

    public static <T extends Block> DeferredItem<BlockItem> registerBlockItem(
          DeferredRegister.Items items, String registryPath, Supplier<T> block) {
        return items.register(registryPath, () -> new BlockItem(block.get(), new BlockItem.Properties()));
    }

    public static <T extends BlockEntity> DeferredHolder<BlockEntityType<?>, BlockEntityType<T>> registerBlockEntity(
          DeferredRegister<BlockEntityType<?>> blockEntities,
          String id,
          BlockEntityType.BlockEntitySupplier<T> factory,
          Supplier<? extends Block> block) {
        Objects.requireNonNull(block, "block");
        return blockEntities.register(id, () -> BlockEntityType.Builder.of(factory, block.get()).build(null));
    }

    /**
     * Convenience constructor shape for Block Entity implementations whose constructor takes
     * the usual position and state arguments.
     */
    public static <T extends BlockEntity> BlockEntityType.BlockEntitySupplier<T> blockEntityFactory(
          FactoryBlockEntityConstructor<T> constructor) {
        return constructor::create;
    }

    /**
     * Registers one block, block item and block entity type for each supplied tier.
     * The factory receives its tier and the corresponding entity type when creating an entity.
     * Call during mod construction, before the deferred registers are attached to the event bus.
     */
    public static <B extends Block, E extends BlockEntity> Map<String, TierMachine<B, E>> registerTierMachines(
          DeferredRegister.Blocks blocks, DeferredRegister.Items items,
          DeferredRegister<BlockEntityType<?>> blockEntities, String pathPrefix,
          List<FactoryTierDefinition> tiers, Function<FactoryTierDefinition, B> blockFactory,
          TierBlockEntityFactory<E> entityFactory) {
        Objects.requireNonNull(blocks, "blocks");
        Objects.requireNonNull(items, "items");
        Objects.requireNonNull(blockEntities, "blockEntities");
        Objects.requireNonNull(pathPrefix, "pathPrefix");
        Objects.requireNonNull(tiers, "tiers");
        Objects.requireNonNull(blockFactory, "blockFactory");
        Objects.requireNonNull(entityFactory, "entityFactory");
        // Validate all names before registering anything, so duplicate input cannot leave a partial set.
        var names = new java.util.HashSet<String>();
        for (FactoryTierDefinition tier : tiers) {
            Objects.requireNonNull(tier, "tier");
            String name = pathPrefix + tier.id();
            if (!name.matches("[a-z0-9_./-]+") || !names.add(name)) {
                throw new IllegalArgumentException("Invalid or duplicate machine registry path: " + name);
            }
        }
        Map<String, TierMachine<B, E>> result = new LinkedHashMap<>();
        for (FactoryTierDefinition tier : tiers) {
            String path = pathPrefix + tier.id();
            DeferredBlock<B> block = registerBlock(blocks, path, tier, blockFactory);
            DeferredItem<BlockItem> item = registerBlockItem(items, path, block);
            DeferredHolder<BlockEntityType<?>, BlockEntityType<E>> entityType =
                  blockEntities.register(path, () -> {
                      // The supplier is evaluated only when a block entity is created, after registration.
                      return BlockEntityType.Builder.of(
                            (pos, state) -> entityFactory.create(tier, pos, state), block.get()).build(null);
                  });
            result.put(tier.id(), new TierMachine<>(tier, block, item, entityType));
        }
        return java.util.Collections.unmodifiableMap(result);
    }

    public record TierMachine<B extends Block, E extends BlockEntity>(
          FactoryTierDefinition tier, DeferredBlock<B> block, DeferredItem<BlockItem> item,
          DeferredHolder<BlockEntityType<?>, BlockEntityType<E>> blockEntityType) {
    }

    @FunctionalInterface
    public interface TierBlockEntityFactory<E extends BlockEntity> {
        E create(FactoryTierDefinition tier, BlockPos pos, BlockState state);
    }

    @FunctionalInterface
    public interface FactoryBlockEntityConstructor<T extends BlockEntity> {
        T create(BlockPos pos, BlockState state);
    }
}
