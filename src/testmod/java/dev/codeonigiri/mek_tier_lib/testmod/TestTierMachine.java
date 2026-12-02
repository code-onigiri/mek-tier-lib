package dev.codeonigiri.mek_tier_lib.testmod;

import dev.codeonigiri.mek_tier_lib.api.FactoryTierDefinition;
import dev.codeonigiri.mek_tier_lib.api.ItemProcessingLane;
import dev.codeonigiri.mek_tier_lib.api.ItemProcessingRecipe;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

/** Consumer-owned machine using the library's per-lane processing API. */
public final class TestTierMachine extends Block implements EntityBlock {

    private final FactoryTierDefinition tier;

    public TestTierMachine(FactoryTierDefinition tier) {
        super(Properties.of().strength(3.5F));
        this.tier = tier;
    }

    @Override
    public @Nullable BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new Entity(tier, pos, state);
    }

    @Override
    public <T extends BlockEntity> @Nullable BlockEntityTicker<T> getTicker(
          Level level, BlockState state, BlockEntityType<T> type) {
        return level.isClientSide ? null : (world, pos, blockState, entity) -> {
            if (entity instanceof Entity machine) {
                machine.tick();
            }
        };
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos,
          Player player, BlockHitResult hit) {
        if (!level.isClientSide && level.getBlockEntity(pos) instanceof Entity machine) {
            player.openMenu(new SimpleMenuProvider(
                  (id, inventory, ignored) -> ChestMenu.threeRows(id, inventory, machine.inventory),
                  Component.literal("Test Machine (" + tier.processes() + " lanes)")));
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level,
          BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        useWithoutItem(state, level, pos, player, hit);
        return ItemInteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean moving) {
        if (!state.is(newState.getBlock()) && level.getBlockEntity(pos) instanceof Entity machine) {
            Containers.dropContents(level, pos, machine.inventory);
        }
        super.onRemove(state, level, pos, newState, moving);
    }

    public static final class Entity extends BlockEntity {
        private static final ItemProcessingRecipe RECIPE = new ItemProcessingRecipe(
              Ingredient.of(Items.COBBLESTONE), new ItemStack(Items.OAK_PLANKS), 20);
        public final FactoryTierDefinition tier;
        final SimpleContainer inventory = new SimpleContainer(27);
        private final ItemProcessingLane[] lanes;

        public Entity(FactoryTierDefinition tier, BlockPos pos, BlockState state) {
            super(MekTierLibTestMod.MACHINES.get(tier.id()).blockEntityType().get(), pos, state);
            this.tier = tier;
            if (tier.processes() > 13) {
                throw new IllegalArgumentException("Test machine inventory supports at most 13 lanes");
            }
            lanes = new ItemProcessingLane[tier.processes()];
            java.util.Arrays.setAll(lanes, ignored -> new ItemProcessingLane());
            inventory.addListener(ignored -> setChanged());
        }

        void tick() {
            for (int i = 0; i < lanes.length; i++) {
                ItemStack input = inventory.getItem(i);
                ItemStack output = inventory.getItem(i + lanes.length);
                ItemStack result = lanes[i].tick(RECIPE, input, output, true);
                if (result != output) {
                    inventory.setItem(i + lanes.length, result);
                }
                if (input.isEmpty() && inventory.getItem(i) != ItemStack.EMPTY) {
                    inventory.setItem(i, ItemStack.EMPTY);
                }
                if (!input.isEmpty() || !output.isEmpty() || !result.isEmpty()) {
                    setChanged();
                }
            }
        }

        @Override
        protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
            super.saveAdditional(tag, registries);
            tag.put("items", inventory.createTag(registries));
        }

        @Override
        protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
            super.loadAdditional(tag, registries);
            inventory.fromTag(tag.getList("items", 10), registries);
        }
    }
}
