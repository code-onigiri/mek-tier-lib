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
import net.minecraft.world.item.Item;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

/**
 * Small helpers for registering a block and its Block Entity from a tier definition.
 * Machine behavior and menus remain under the calling mod's control.
 */
public final class FactoryRegistrations {

    private FactoryRegistrations() {
    }

    public static <T extends Block> RegistryObject<T> registerBlock(
          DeferredRegister<Block> blocks,
          String registryPath,
          FactoryTierDefinition tier,
          Function<FactoryTierDefinition, T> factory) {
        Objects.requireNonNull(tier, "tier");
        return blocks.register(registryPath, () -> factory.apply(tier));
    }

    public static <T extends Block> RegistryObject<BlockItem> registerBlockItem(
          DeferredRegister<Item> items, String registryPath, Supplier<T> block) {
        return items.register(registryPath, () -> new BlockItem(block.get(), new BlockItem.Properties()));
    }

    public static <T extends BlockEntity> RegistryObject<BlockEntityType<T>> registerBlockEntity(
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
          DeferredRegister<Block> blocks, DeferredRegister<Item> items,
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
            RegistryObject<B> block = registerBlock(blocks, path, tier, blockFactory);
            RegistryObject<BlockItem> item = registerBlockItem(items, path, block);
            RegistryObject<BlockEntityType<E>> entityType = registerBlockEntity(blockEntities, path,
                  (pos, state) -> entityFactory.create(tier, pos, state), block);
            result.put(tier.id(), new TierMachine<>(tier, block, item, entityType));
        }
        return java.util.Collections.unmodifiableMap(result);
    }

    public record TierMachine<B extends Block, E extends BlockEntity>(
          FactoryTierDefinition tier, RegistryObject<B> block, RegistryObject<BlockItem> item,
          RegistryObject<BlockEntityType<E>> blockEntityType) implements mekanism.api.providers.IBlockProvider {
        @Override public B getBlock() { return block.get(); }
        @Override public BlockItem asItem() { return item.get(); }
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
