package dev.codeonigiri.mek_tier_lib.mixin.client;

import dev.codeonigiri.mek_tier_lib.client.FactoryScrollAccess;
import mekanism.client.gui.GuiMekanism;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = GuiMekanism.class, remap = false)
public abstract class GuiMekanismScrollMixin {

    @Inject(method = "renderBg(Lnet/minecraft/client/gui/GuiGraphics;FII)V", at = @At("TAIL"), remap = true)
    private void mekTierLib$renderFactoryScrollBar(
          GuiGraphics graphics, float partialTick, int mouseX, int mouseY, CallbackInfo ci) {
        if (!((Object) this instanceof FactoryScrollAccess scroll) || !scroll.mekTierLib$hasProcessScroll()) {
            return;
        }
        int left = scroll.mekTierLib$getGuiLeft();
        int top = scroll.mekTierLib$getGuiTop() + scroll.mekTierLib$getTrackY();
        int trackLeft = left + scroll.mekTierLib$getTrackLeft();
        int trackRight = left + scroll.mekTierLib$getTrackRight();
        int thumbLeft = left + scroll.mekTierLib$getThumbLeft();
        int thumbRight = thumbLeft + scroll.mekTierLib$getThumbWidth();
        graphics.fill(trackLeft, top + 1, trackRight, top + 4, 0xFF3B3B3B);
        graphics.fill(trackLeft, top, trackRight, top + 1, 0xFFB0B0B0);
        graphics.fill(trackLeft, top + 4, trackRight, top + 5, 0xFF202020);
        graphics.fill(thumbLeft, top - 1, thumbRight, top + 6, 0xFF777777);
        graphics.fill(thumbLeft + 1, top, thumbRight - 1, top + 4, 0xFFC6C6C6);
    }

    @Inject(method = "mouseScrolled(DDD)Z", at = @At("HEAD"), cancellable = true, remap = true)
    private void mekTierLib$scrollFactoryProcesses(
          double mouseX, double mouseY, double amount,
          CallbackInfoReturnable<Boolean> cir) {
        if (amount != 0 && (Object) this instanceof FactoryScrollAccess scroll
              && scroll.mekTierLib$isProcessArea(mouseX, mouseY)) {
            scroll.mekTierLib$scrollBy(amount < 0 ? 1 : -1);
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "mouseClicked(DDI)Z", at = @At("HEAD"), cancellable = true, remap = true)
    private void mekTierLib$clickFactoryScrollTrack(
          double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
        if (button == 0 && (Object) this instanceof FactoryScrollAccess scroll
              && scroll.mekTierLib$isScrollTrack(mouseX, mouseY)) {
            scroll.mekTierLib$scrollTo(mouseX);
            scroll.mekTierLib$startScrollDrag();
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "mouseDragged(DDIDD)Z", at = @At("HEAD"), cancellable = true, remap = true)
    private void mekTierLib$dragFactoryScrollThumb(
          double mouseX, double mouseY, int button, double dragX, double dragY,
          CallbackInfoReturnable<Boolean> cir) {
        if (button == 0 && (Object) this instanceof FactoryScrollAccess scroll
              && scroll.mekTierLib$isScrollDragging()) {
            scroll.mekTierLib$scrollTo(mouseX);
            cir.setReturnValue(true);
        }
    }

    @Inject(method = "mouseReleased(DDI)Z", at = @At("HEAD"), cancellable = true, remap = true)
    private void mekTierLib$releaseFactoryScrollThumb(
          double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
        if (button == 0 && (Object) this instanceof FactoryScrollAccess scroll
              && scroll.mekTierLib$isScrollDragging()) {
            scroll.mekTierLib$stopScrollDrag();
            cir.setReturnValue(true);
        }
    }
}
