package dev.codeonigiri.mek_tier_lib.mixin.client;

import dev.codeonigiri.mek_tier_lib.client.FactoryScrollAccess;
import mekanism.client.gui.element.GuiElement;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GuiElement.class, remap = false)
public abstract class GuiFactoryProcessWidgetMixin {

    @Inject(method = {"renderShifted", "onDrawBackground"}, at = @At("HEAD"))
    private void mekTierLib$clipFactoryProcessWidget(
          GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        GuiElement widget = (GuiElement) (Object) this;
        if (widget.gui() instanceof FactoryScrollAccess scroll
              && scroll.mekTierLib$hasProcessScroll() && scroll.mekTierLib$isProcessWidget(widget)) {
            scroll.mekTierLib$clipProcessArea(graphics);
        }
    }

    @Inject(method = {"renderShifted", "onDrawBackground"}, at = @At("RETURN"))
    private void mekTierLib$restoreFactoryWidgetClip(
          GuiGraphics graphics, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        GuiElement widget = (GuiElement) (Object) this;
        if (widget.gui() instanceof FactoryScrollAccess scroll
              && scroll.mekTierLib$hasProcessScroll() && scroll.mekTierLib$isProcessWidget(widget)) {
            graphics.disableScissor();
        }
    }
}
