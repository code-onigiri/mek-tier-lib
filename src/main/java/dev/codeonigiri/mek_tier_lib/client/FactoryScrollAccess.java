package dev.codeonigiri.mek_tier_lib.client;

import mekanism.client.gui.element.GuiElement;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.inventory.Slot;

public interface FactoryScrollAccess {

    boolean mekTierLib$hasProcessScroll();

    boolean mekTierLib$isProcessSlot(Slot slot);

    boolean mekTierLib$isProcessSlotVisible(Slot slot);

    boolean mekTierLib$isProcessWidget(GuiElement widget);

    default void mekTierLib$clipProcessArea(GuiGraphics graphics) {
        int x = mekTierLib$getGuiLeft();
        int y = mekTierLib$getGuiTop();
        // Minecraft 1.21.1 scissor coordinates are screen-relative, regardless of the drawing pose.
        graphics.enableScissor(x + mekTierLib$getTrackLeft(), y + 10,
              x + mekTierLib$getTrackRight(), y + mekTierLib$getTrackY() - 1);
    }

    boolean mekTierLib$isProcessArea(double mouseX, double mouseY);

    boolean mekTierLib$isScrollTrack(double mouseX, double mouseY);

    void mekTierLib$scrollBy(int amount);

    void mekTierLib$scrollTo(double mouseX);

    void mekTierLib$startScrollDrag();

    boolean mekTierLib$isScrollDragging();

    void mekTierLib$stopScrollDrag();

    int mekTierLib$getTrackLeft();

    int mekTierLib$getTrackRight();

    int mekTierLib$getTrackY();

    int mekTierLib$getThumbLeft();

    int mekTierLib$getThumbWidth();

    int mekTierLib$getGuiLeft();

    int mekTierLib$getGuiTop();
}
