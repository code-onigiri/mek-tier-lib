package dev.codeonigiri.mek_tier_lib.mixin;

import dev.codeonigiri.mek_tier_lib.api.FactoryTierDefinition;
import dev.codeonigiri.mek_tier_lib.internal.MekanismTierRegistry;
import java.util.ArrayList;
import java.util.Arrays;
import mekanism.api.tier.BaseTier;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.world.level.material.MapColor;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(value = BaseTier.class, remap = false)
public abstract class BaseTierMixin {

    @Shadow
    @Final
    @Mutable
    private static BaseTier[] $VALUES;

    @Shadow
    @Final
    @Mutable
    public static java.util.function.IntFunction<BaseTier> BY_ID;

    @Shadow
    @Final
    @Mutable
    public static net.minecraft.network.codec.StreamCodec<io.netty.buffer.ByteBuf, BaseTier> STREAM_CODEC;

    @Invoker("<init>")
    private static BaseTier mekTierLib$invokeConstructor(
          String enumName, int ordinal, String displayName, int[] rgb, MapColor mapColor) {
        throw new AssertionError();
    }

    @Unique
    private static BaseTier mekTierLib$add(String enumName, String displayName, int[] rgb, MapColor mapColor) {
        BaseTier tier = mekTierLib$invokeConstructor(enumName, $VALUES.length, displayName, rgb, mapColor);
        ArrayList<BaseTier> values = new ArrayList<>(Arrays.asList($VALUES));
        values.add(tier);
        $VALUES = values.toArray(BaseTier[]::new);
        return tier;
    }

    @org.spongepowered.asm.mixin.injection.Inject(
          method = "<clinit>",
          at = @org.spongepowered.asm.mixin.injection.At("TAIL")
    )
    private static void mekTierLib$initializeExtraTiers(
          org.spongepowered.asm.mixin.injection.callback.CallbackInfo callback) {
        var definitions = MekanismTierRegistry.beginEnumExtension();
        if (definitions.isEmpty()) {
            return;
        }
        for (FactoryTierDefinition definition : definitions) {
            BaseTier tier = mekTierLib$add(
                  MekanismTierRegistry.enumName(definition),
                  definition.id(),
                  new int[]{definition.red(), definition.green(), definition.blue()},
                  MapColor.STONE
            );
            MekanismTierRegistry.addBaseTier(definition.id(), tier);
        }
        BY_ID = net.minecraft.util.ByIdMap.continuous(BaseTier::ordinal, BaseTier.values(),
              net.minecraft.util.ByIdMap.OutOfBoundsStrategy.WRAP);
        STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, BaseTier::ordinal);
    }
}
