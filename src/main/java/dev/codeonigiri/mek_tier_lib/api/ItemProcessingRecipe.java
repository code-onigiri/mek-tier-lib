package dev.codeonigiri.mek_tier_lib.api;

import java.util.Objects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;

/**
 * An item-to-item operation that can be used by a consumer-owned machine.
 *
 * <p>The returned output is always a copy. Recipe lookup, serialization and energy use are
 * deliberately supplied by the machine.</p>
 */
public final class ItemProcessingRecipe {

    private final Ingredient input;
    private final ItemStack output;
    private final int duration;

    public ItemProcessingRecipe(Ingredient input, ItemStack output, int duration) {
        this.input = Objects.requireNonNull(input, "input");
        Objects.requireNonNull(output, "output");
        if (output.isEmpty() || duration < 1) {
            throw new IllegalArgumentException("A recipe needs a non-empty output and positive duration");
        }
        this.output = output.copy();
        this.duration = duration;
    }

    public boolean matches(ItemStack stack) {
        return !stack.isEmpty() && input.test(stack);
    }

    public ItemStack output() {
        return output.copy();
    }

    public int duration() {
        return duration;
    }
}
