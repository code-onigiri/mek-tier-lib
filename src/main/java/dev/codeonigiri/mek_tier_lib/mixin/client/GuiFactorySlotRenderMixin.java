package dev.codeonigiri.mek_tier_lib.mixin.client;

import dev.codeonigiri.mek_tier_lib.client.FactoryScrollAccess;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AbstractContainerScreen.class)
public abstract class GuiFactorySlotRenderMixin {

    @Inject(method = "renderSlot(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/world/inventory/Slot;)V", at = @At("HEAD"), cancellable = true)
    private void mekTierLib$hideSlotsOutsideFactoryWindow(
          GuiGraphics graphics, Slot slot, CallbackInfo ci) {
        if ((Object) this instanceof FactoryScrollAccess scroll
              && scroll.mekTierLib$hasProcessScroll() && scroll.mekTierLib$isProcessSlot(slot)) {
            if (!scroll.mekTierLib$isProcessSlotVisible(slot)) {
                ci.cancel();
            } else {
                scroll.mekTierLib$clipProcessArea(graphics);
            }
        }
    }

    @Inject(method = "renderSlot(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/world/inventory/Slot;)V", at = @At("RETURN"))
    private void mekTierLib$restoreFactorySlotClip(
          GuiGraphics graphics, Slot slot, CallbackInfo ci) {
        if ((Object) this instanceof FactoryScrollAccess scroll
              && scroll.mekTierLib$hasProcessScroll() && scroll.mekTierLib$isProcessSlot(slot)
              && scroll.mekTierLib$isProcessSlotVisible(slot)) {
            graphics.disableScissor();
        }
    }
}
