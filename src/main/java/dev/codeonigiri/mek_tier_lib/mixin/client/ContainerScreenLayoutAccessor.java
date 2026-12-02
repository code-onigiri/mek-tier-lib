package dev.codeonigiri.mek_tier_lib.mixin.client;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(AbstractContainerScreen.class)
public interface ContainerScreenLayoutAccessor {

    @Accessor("imageHeight")
    int mekTierLib$getImageHeight();

    @Mutable
    @Accessor("imageHeight")
    void mekTierLib$setImageHeight(int height);

    @Accessor("inventoryLabelY")
    int mekTierLib$getInventoryLabelY();

    @Mutable
    @Accessor("inventoryLabelY")
    void mekTierLib$setInventoryLabelY(int y);
}
