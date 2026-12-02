package dev.codeonigiri.mek_tier_lib.mixin.client;

import java.util.List;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Screen.class)
public interface ScreenRenderableAccessor {

    @Accessor("renderables")
    List<Renderable> mekTierLib$getRenderables();
}
