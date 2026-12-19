package dev.codeonigiri.mek_tier_lib.mixin;

import dev.codeonigiri.mek_tier_lib.api.ItemFactoryRecipeSource;
import dev.codeonigiri.mek_tier_lib.internal.FactoryUpgradeGuard;
import java.util.function.Supplier;
import mekanism.api.tier.BaseTier;
import mekanism.common.block.attribute.Attribute;
import mekanism.common.block.attribute.AttributeUpgradeable;
import mekanism.common.registration.impl.BlockRegistryObject;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = AttributeUpgradeable.class, remap = false)
public abstract class ItemFactoryUpgradeMixin implements FactoryUpgradeGuard {
    @Shadow @Final private Supplier<BlockRegistryObject<?, ?>> upgradeBlock;
    @Unique private boolean mekTierLib$checkTarget;

    @Override
    public void mekTierLib$requireTargetTier() {
        mekTierLib$checkTarget = true;
    }

    @Inject(method = "upgradeResult", at = @At("HEAD"), cancellable = true)
    private void mekTierLib$checkTargetTier(BlockState current, BaseTier requestedTier,
          CallbackInfoReturnable<BlockState> cir) {
        if ((mekTierLib$checkTarget || current.getBlock() instanceof ItemFactoryRecipeSource)
              && Attribute.getBaseTier(upgradeBlock.get().getBlock()) != requestedTier) {
            cir.setReturnValue(current);
        }
    }
}
