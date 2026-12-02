package dev.codeonigiri.mek_tier_lib.mixin;

import dev.codeonigiri.mek_tier_lib.client.FactoryScrollLayout;
import mekanism.common.inventory.container.tile.FactoryContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = FactoryContainer.class, remap = false)
public abstract class FactoryContainerMixin {

    @Inject(method = "getInventoryYOffset", at = @At("RETURN"), cancellable = true)
    private void mekTierLib$makeRoomForFactoryScrollBar(CallbackInfoReturnable<Integer> cir) {
        FactoryContainer container = (FactoryContainer) (Object) this;
        if (FactoryScrollLayout.needsExtraHeight(container.getTileEntity().tier)) {
            cir.setReturnValue(cir.getReturnValue() + FactoryScrollLayout.INVENTORY_Y_OFFSET);
        }
    }
}
