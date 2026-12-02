package dev.codeonigiri.mek_tier_lib.api;

import java.util.Objects;
import net.minecraft.world.item.ItemStack;

/**
 * Progress for one independent item-processing lane.
 * The caller owns and persists the item stacks, chooses a recipe and controls whether a tick
 * has enough energy. Mutations must only be made on the authoritative server.
 */
public final class ItemProcessingLane {

    private int progress;
    private ItemProcessingRecipe currentRecipe;
    private ItemStack currentInput = ItemStack.EMPTY;

    public int progress() {
        return progress;
    }

    public void reset() {
        progress = 0;
        currentRecipe = null;
        currentInput = ItemStack.EMPTY;
    }

    /**
     * Advances one tick. On completion consumes one input and updates the supplied output stack.
     * Returns a new output stack when the output was empty; otherwise returns the same stack.
     * An invalid recipe or incompatible/full output resets progress without consuming anything.
     */
    public ItemStack tick(ItemProcessingRecipe recipe, ItemStack input, ItemStack output, boolean powered) {
        Objects.requireNonNull(input, "input");
        Objects.requireNonNull(output, "output");
        if (recipe == null || !recipe.matches(input)) {
            reset();
            return output;
        }
        ItemStack result = recipe.output();
        if (!output.isEmpty() && (!ItemStack.isSameItemSameComponents(output, result)
              || output.getCount() + result.getCount() > output.getMaxStackSize())) {
            reset();
            return output;
        }
        if (output.isEmpty() && result.getCount() > result.getMaxStackSize()) {
            reset();
            return output;
        }
        if (currentRecipe != recipe || !ItemStack.isSameItemSameComponents(currentInput, input)) {
            progress = 0;
            currentRecipe = recipe;
            currentInput = input.copyWithCount(1);
        }
        if (!powered || ++progress < recipe.duration()) {
            return output;
        }
        input.shrink(1);
        if (output.isEmpty()) {
            output = result;
        } else {
            output.grow(result.getCount());
        }
        reset();
        return output;
    }
}
