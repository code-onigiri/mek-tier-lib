package dev.codeonigiri.mek_tier_lib.mixin.client;

import dev.codeonigiri.mek_tier_lib.client.FactoryScrollAccess;
import dev.codeonigiri.mek_tier_lib.client.FactoryScrollLayout;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import mekanism.client.gui.element.GuiElement;
import mekanism.client.gui.element.progress.GuiProgress;
import mekanism.client.gui.element.slot.GuiSlot;
import mekanism.client.gui.machine.GuiFactory;
import mekanism.common.inventory.container.slot.InventoryContainerSlot;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import mekanism.common.tile.factory.TileEntityFactory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = GuiFactory.class, remap = false)
public abstract class GuiFactoryScrollMixin implements FactoryScrollAccess {

    @Unique private static final int mekTierLib$PROCESS_STEP = FactoryScrollLayout.PROCESS_STEP;
    @Unique private static final int mekTierLib$RIGHT_MARGIN = FactoryScrollLayout.RIGHT_MARGIN;
    @Unique private static final int mekTierLib$HIDDEN_X = -10_000;

    @Unique private final TreeMap<Integer, List<Slot>> mekTierLib$processSlots = new TreeMap<>();
    @Unique private final IdentityHashMap<Slot, Integer> mekTierLib$processIndexes = new IdentityHashMap<>();
    @Unique private final IdentityHashMap<GuiSlot, Integer> mekTierLib$slotFrames = new IdentityHashMap<>();
    @Unique private final List<GuiProgress> mekTierLib$progressBars = new ArrayList<>();
    @Unique private int mekTierLib$scrollOffset;
    @Unique private int mekTierLib$visibleProcesses;
    @Unique private int mekTierLib$processCount;
    @Unique private int mekTierLib$slotStartX;
    @Unique private int mekTierLib$progressStartX;
    @Unique private boolean mekTierLib$scrollDragging;

    @Inject(
          method = "<init>(Lmekanism/common/inventory/container/tile/MekanismTileContainer;Lnet/minecraft/world/entity/player/Inventory;Lnet/minecraft/network/chat/Component;)V",
          at = @At("RETURN"))
    private void mekTierLib$expandGuiForScrollBar(
          MekanismTileContainer<TileEntityFactory<?>> container,
          Inventory inventory,
          Component title,
          CallbackInfo ci) {
        if (FactoryScrollLayout.needsExtraHeight(container.getTileEntity().tier)) {
            ContainerScreenLayoutAccessor layout = (ContainerScreenLayoutAccessor) (Object) this;
            layout.mekTierLib$setImageHeight(layout.mekTierLib$getImageHeight()
                  + FactoryScrollLayout.INVENTORY_Y_OFFSET);
            layout.mekTierLib$setInventoryLabelY(layout.mekTierLib$getInventoryLabelY()
                  + FactoryScrollLayout.INVENTORY_Y_OFFSET);
        }
    }

    @Inject(method = "addGuiElements()V", at = @At("HEAD"))
    private void mekTierLib$restoreSlotPositionsBeforeRebuild(CallbackInfo ci) {
        // Resizing rebuilds the widgets but keeps the same menu and slots.
        mekTierLib$processSlots.forEach((x, slots) -> {
            for (Slot slot : slots) {
                ((SlotPositionAccessor) slot).mekTierLib$setX(x);
            }
        });
    }

    @Inject(method = "addGuiElements()V", at = @At("TAIL"))
    private void mekTierLib$initializeProcessScroll(CallbackInfo ci) {
        GuiFactory gui = (GuiFactory) (Object) this;
        TileEntityFactory<?> factory = gui.getTileEntity();
        mekTierLib$processSlots.clear();
        mekTierLib$processIndexes.clear();
        mekTierLib$slotFrames.clear();
        mekTierLib$progressBars.clear();
        mekTierLib$scrollDragging = false;
        if (!FactoryScrollLayout.needsExtraHeight(factory.tier)) {
            return;
        }
        mekTierLib$processCount = factory.tier.processes;

        for (Slot slot : gui.getMenu().slots) {
            // The factory's energy slot is at x=7 and belongs to the machine controls,
            // not to the process columns.
            if (slot instanceof InventoryContainerSlot && slot.x >= 8 && slot.y < 80) {
                mekTierLib$processSlots.computeIfAbsent(slot.x, ignored -> new ArrayList<>()).add(slot);
            }
        }
        if (mekTierLib$processSlots.size() != mekTierLib$processCount) {
            mekTierLib$processSlots.clear();
            return;
        }
        mekTierLib$slotStartX = mekTierLib$processSlots.firstKey();
        mekTierLib$visibleProcesses = FactoryScrollLayout.visibleProcesses(
              mekTierLib$processCount, gui.getXSize(), mekTierLib$slotStartX,
              mekTierLib$PROCESS_STEP, FactoryScrollLayout.PROCESS_SLOT_WIDTH, mekTierLib$RIGHT_MARGIN);
        var renderables = ((ScreenRenderableAccessor) (Object) this).mekTierLib$getRenderables();
        Map<Long, GuiSlot> framesByPosition = new HashMap<>();
        for (var renderable : renderables) {
            if (renderable instanceof GuiSlot frame) {
                // Mekanism's dynamic slot frame starts one pixel above and left of its menu slot.
                framesByPosition.put(mekTierLib$positionKey(frame.getRelativeX() + 1, frame.getRelativeY() + 1), frame);
            }
        }
        int processIndex = 0;
        for (List<Slot> slots : mekTierLib$processSlots.values()) {
            for (Slot slot : slots) {
                GuiSlot frame = framesByPosition.get(mekTierLib$positionKey(slot.x, slot.y));
                if (frame == null) {
                    mekTierLib$processSlots.clear();
                    return;
                }
                mekTierLib$slotFrames.put(frame, processIndex);
                mekTierLib$processIndexes.put(slot, processIndex);
            }
            processIndex++;
        }

        List<GuiProgress> candidates = renderables.stream()
              .filter(GuiProgress.class::isInstance)
              .map(GuiProgress.class::cast)
              .filter(progress -> progress.getRelativeY() == 33)
              .sorted((first, second) -> Integer.compare(first.getRelativeX(), second.getRelativeX()))
              .toList();
        if (candidates.size() != mekTierLib$processCount) {
            mekTierLib$processSlots.clear();
            return;
        }
        mekTierLib$progressBars.addAll(candidates);
        mekTierLib$progressStartX = candidates.get(0).getRelativeX();
        mekTierLib$scrollOffset = Math.min(mekTierLib$scrollOffset, mekTierLib$processCount - mekTierLib$visibleProcesses);
        mekTierLib$applyProcessScroll();
    }

    @Unique
    private static long mekTierLib$positionKey(int x, int y) {
        return ((long) x << 32) | Integer.toUnsignedLong(y);
    }

    @Unique
    private int mekTierLib$columnX(int index, int firstX) {
        int relativeIndex = index - mekTierLib$scrollOffset;
        return relativeIndex >= 0 && relativeIndex < mekTierLib$visibleProcesses
              ? firstX + relativeIndex * mekTierLib$PROCESS_STEP : mekTierLib$HIDDEN_X;
    }

    @Unique
    private void mekTierLib$applyProcessScroll() {
        int processIndex = 0;
        for (Map.Entry<Integer, List<Slot>> entry : mekTierLib$processSlots.entrySet()) {
            int x = mekTierLib$columnX(processIndex, mekTierLib$slotStartX);
            for (Slot slot : entry.getValue()) {
                ((SlotPositionAccessor) slot).mekTierLib$setX(x);
            }
            processIndex++;
        }
        mekTierLib$slotFrames.forEach((frame, index) -> {
            int x = mekTierLib$columnX(index, mekTierLib$slotStartX - 1);
            frame.move(x - frame.getRelativeX(), 0);
        });
        for (int index = 0; index < mekTierLib$progressBars.size(); index++) {
            GuiProgress progress = mekTierLib$progressBars.get(index);
            int x = mekTierLib$columnX(index, mekTierLib$progressStartX);
            progress.move(x - progress.getRelativeX(), 0);
        }
    }

    @Override
    public boolean mekTierLib$hasProcessScroll() {
        return !mekTierLib$processSlots.isEmpty() && mekTierLib$processCount > mekTierLib$visibleProcesses;
    }

    @Override
    public boolean mekTierLib$isProcessSlot(Slot slot) {
        return mekTierLib$processIndexes.containsKey(slot);
    }

    @Override
    public boolean mekTierLib$isProcessSlotVisible(Slot slot) {
        Integer processIndex = mekTierLib$processIndexes.get(slot);
        return processIndex == null || (processIndex >= mekTierLib$scrollOffset
              && processIndex < mekTierLib$scrollOffset + mekTierLib$visibleProcesses);
    }

    @Override
    public boolean mekTierLib$isProcessWidget(GuiElement widget) {
        return mekTierLib$slotFrames.containsKey(widget) || mekTierLib$progressBars.contains(widget);
    }

    @Override
    public boolean mekTierLib$isProcessArea(double mouseX, double mouseY) {
        if (!mekTierLib$hasProcessScroll()) {
            return false;
        }
        GuiFactory gui = (GuiFactory) (Object) this;
        int x = gui.getGuiLeft();
        int y = gui.getGuiTop();
        return mouseX >= x + mekTierLib$getTrackLeft() && mouseX < x + mekTierLib$getTrackRight()
              && mouseY >= y + 10 && mouseY <= y + mekTierLib$getTrackY() + 5;
    }

    @Override
    public boolean mekTierLib$isScrollTrack(double mouseX, double mouseY) {
        if (!mekTierLib$hasProcessScroll()) {
            return false;
        }
        GuiFactory gui = (GuiFactory) (Object) this;
        int x = gui.getGuiLeft();
        int y = gui.getGuiTop() + mekTierLib$getTrackY() - 2;
        return mouseX >= x + mekTierLib$getTrackLeft() && mouseX <= x + mekTierLib$getTrackRight()
              && mouseY >= y && mouseY <= y + 8;
    }

    @Override
    public void mekTierLib$scrollBy(int amount) {
        if (!mekTierLib$hasProcessScroll()) {
            return;
        }
        mekTierLib$scrollOffset = Math.max(0, Math.min(
              mekTierLib$processCount - mekTierLib$visibleProcesses,
              mekTierLib$scrollOffset + amount));
        mekTierLib$applyProcessScroll();
    }

    @Override
    public void mekTierLib$scrollTo(double mouseX) {
        if (!mekTierLib$hasProcessScroll()) {
            return;
        }
        int trackWidth = mekTierLib$getTrackRight() - mekTierLib$getTrackLeft();
        int thumbWidth = mekTierLib$getThumbWidth();
        double usable = Math.max(1, trackWidth - thumbWidth);
        GuiFactory gui = (GuiFactory) (Object) this;
        double local = mouseX - gui.getGuiLeft() - mekTierLib$getTrackLeft() - thumbWidth / 2.0;
        double fraction = Math.max(0, Math.min(1, local / usable));
        int maxOffset = mekTierLib$processCount - mekTierLib$visibleProcesses;
        mekTierLib$scrollOffset = (int) Math.round(fraction * maxOffset);
        mekTierLib$applyProcessScroll();
    }

    @Override
    public void mekTierLib$startScrollDrag() {
        mekTierLib$scrollDragging = true;
    }

    @Override
    public boolean mekTierLib$isScrollDragging() {
        return mekTierLib$scrollDragging;
    }

    @Override
    public void mekTierLib$stopScrollDrag() {
        mekTierLib$scrollDragging = false;
    }

    @Override
    public int mekTierLib$getTrackLeft() {
        return mekTierLib$slotStartX - 1;
    }

    @Override
    public int mekTierLib$getTrackRight() {
        GuiFactory gui = (GuiFactory) (Object) this;
        return gui.getXSize() - mekTierLib$RIGHT_MARGIN;
    }

    @Override
    public int mekTierLib$getTrackY() {
        // The base label already accounts for an extra output row or a resource bar.
        var layout = (ContainerScreenLayoutAccessor) (Object) this;
        return layout.mekTierLib$getInventoryLabelY() - FactoryScrollLayout.INVENTORY_Y_OFFSET + 3;
    }

    @Override
    public int mekTierLib$getThumbLeft() {
        int maxOffset = mekTierLib$processCount - mekTierLib$visibleProcesses;
        int trackWidth = mekTierLib$getTrackRight() - mekTierLib$getTrackLeft();
        int travel = trackWidth - mekTierLib$getThumbWidth();
        if (maxOffset <= 0 || travel <= 0) {
            return mekTierLib$getTrackLeft();
        }
        return mekTierLib$getTrackLeft() + (int) Math.round((double) travel * mekTierLib$scrollOffset / maxOffset);
    }

    @Override
    public int mekTierLib$getThumbWidth() {
        int trackWidth = mekTierLib$getTrackRight() - mekTierLib$getTrackLeft();
        return Math.max(12, trackWidth * mekTierLib$visibleProcesses / Math.max(1, mekTierLib$processCount));
    }

    @Override
    public int mekTierLib$getGuiLeft() {
        return ((GuiFactory) (Object) this).getGuiLeft();
    }

    @Override
    public int mekTierLib$getGuiTop() {
        return ((GuiFactory) (Object) this).getGuiTop();
    }
}
