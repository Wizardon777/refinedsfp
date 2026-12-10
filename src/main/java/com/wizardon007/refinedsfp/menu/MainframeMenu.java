package com.wizardon007.refinedsfp.menu;

import com.refinedmods.refinedstorage.common.api.autocrafting.PatternProviderItem;
import com.wizardon007.refinedsfp.blockentity.PhotonicCoreBlockEntity;
import com.wizardon007.refinedsfp.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class MainframeMenu extends AbstractContainerMenu {
    public static final int VISIBLE_COLS = 9;
    public static final int VISIBLE_ROWS = 6;
    public static final int VISIBLE_SLOTS = VISIBLE_COLS * VISIBLE_ROWS;

    private final @Nullable PhotonicCoreBlockEntity controller;
    private final ContainerData data;
    private int scrollRow = 0;

    public MainframeMenu(int id, Inventory inv, FriendlyByteBuf buf) {
        this(id, inv, getController(inv, buf.readBlockPos()), new SimpleContainerData(4));
    }

    public MainframeMenu(int id, Inventory inv, PhotonicCoreBlockEntity controller) {
        this(id, inv, controller, new SimpleContainerData(4));
    }

    private MainframeMenu(int id, Inventory inv, @Nullable PhotonicCoreBlockEntity controller, ContainerData data) {
        super(ModMenus.MAINFRAME_MENU.get(), id);
        this.controller = controller;
        this.data = data;
        if (controller != null) {
            this.data.set(0, controller.getCoreCount());
            this.data.set(2, controller.countUsedSlots());
            this.data.set(3, controller.getCoProcessorCount());
        }
        this.addDataSlots(this.data);

        net.minecraft.world.SimpleContainer clientDisplay = new net.minecraft.world.SimpleContainer(VISIBLE_SLOTS);
        Container windowContainer = inv.player.level().isClientSide() ? clientDisplay : new Container() {
            @Override public int getContainerSize() { return VISIBLE_SLOTS; }
            @Override public boolean isEmpty() {
                for (int i = 0; i < VISIBLE_SLOTS; i++) if (!getItem(i).isEmpty()) return false;
                return true;
            }
            @Override public ItemStack getItem(int slot) {
                int idx = toBackingIndex(slot);
                return (controller != null && idx >= 0 && idx < getTotalSlots()) ? controller.getPatterns().get(idx) : ItemStack.EMPTY;
            }
            @Override public ItemStack removeItem(int slot, int amount) {
                int idx = toBackingIndex(slot);
                if (controller == null || idx < 0 || idx >= getTotalSlots()) return ItemStack.EMPTY;
                ItemStack cur = controller.getPatterns().get(idx);
                if (cur.isEmpty()) return ItemStack.EMPTY;
                ItemStack split = cur.split(amount);
                controller.onPatternChanged(idx);
                return split;
            }
            @Override public ItemStack removeItemNoUpdate(int slot) {
                int idx = toBackingIndex(slot);
                if (controller == null || idx < 0 || idx >= getTotalSlots()) return ItemStack.EMPTY;
                ItemStack cur = controller.getPatterns().get(idx);
                controller.getPatterns().set(idx, ItemStack.EMPTY);
                return cur;
            }
            @Override public void setItem(int slot, ItemStack stack) {
                int idx = toBackingIndex(slot);
                if (controller != null && idx >= 0 && idx < getTotalSlots()) {
                    controller.getPatterns().set(idx, stack);
                    controller.onPatternChanged(idx);
                }
            }
            @Override public void setChanged() { if (controller != null) controller.setChanged(); }
            @Override public boolean stillValid(Player p) { return true; }
            @Override public void clearContent() {}
        };

        for (int r = 0; r < VISIBLE_ROWS; r++) {
            for (int c = 0; c < VISIBLE_COLS; c++) {
                int idx = r * VISIBLE_COLS + c;
                this.addSlot(new Slot(windowContainer, idx, 8 + c * 18, 20 + r * 18) {
                    @Override public boolean mayPlace(ItemStack stack) {
                        return stack.getItem() instanceof PatternProviderItem && toBackingIndex(idx) < getTotalSlots();
                    }
                    @Override public int getMaxStackSize() { return 1; }
                });
            }
        }

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(inv, col + row * 9 + 9, 8 + col * 18, 140 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(inv, col, 8 + col * 18, 198));
        }
    }
    @Nullable
    private static PhotonicCoreBlockEntity getController(Inventory inv, BlockPos pos) {
        if (inv.player.level().getBlockEntity(pos) instanceof PhotonicCoreBlockEntity core) return core;
        return null;
    }

    public int getCoProcessorCount() { return (controller != null && controller.getLevel() != null && !controller.getLevel().isClientSide()) ? controller.getCoProcessorCount() : data.get(3); }
    public int getParallelThreads() { return 1 + getCoProcessorCount() * PhotonicCoreBlockEntity.THREADS_PER_COPROCESSOR; }
    public int getCoreCount() {
        return (controller != null && controller.getLevel() != null && !controller.getLevel().isClientSide()) ? controller.getCoreCount() : data.get(0);
    }

    public int getUsedSlots() { return data.get(2); }
    public int getTotalSlots() {
        return getCoreCount() * PhotonicCoreBlockEntity.SLOTS_PER_CORE;
    }

    public int getTotalRows() {
        return Math.max(VISIBLE_ROWS, getTotalSlots() / VISIBLE_COLS);
    }

    public int getMaxScrollRow() {
        return Math.max(0, getTotalRows() - VISIBLE_ROWS);
    }

    public int getScrollRow() {
        return controller != null ? scrollRow : data.get(1);
    }

    public void setScrollRow(int row) {
        int clamped = Math.max(0, Math.min(getMaxScrollRow(), row));
        this.scrollRow = clamped;
        this.data.set(1, clamped);
    }

    public int toBackingIndex(int visibleSlot) {
        return (getScrollRow() * VISIBLE_COLS) + visibleSlot;
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id >= 1000) {
            setScrollRow(id - 1000);
            broadcastChanges();
            return true;
        }
        return false;
    }

    @Override
    public void broadcastChanges() {
        if (controller != null) {
            this.data.set(0, controller.getCoreCount());
            this.data.set(1, scrollRow);
            this.data.set(2, controller.countUsedSlots());
        }
        super.broadcastChanges();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();

        if (index < VISIBLE_SLOTS) {
            if (!this.moveItemStackTo(stack, VISIBLE_SLOTS, this.slots.size(), true)) return ItemStack.EMPTY;
        } else {
            if (!(stack.getItem() instanceof PatternProviderItem)) return ItemStack.EMPTY;
            if (!this.moveItemStackTo(stack, 0, VISIBLE_SLOTS, false)) return ItemStack.EMPTY;
        }

        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return controller == null || (!controller.isRemoved() && controller.isFormed() && player.distanceToSqr(controller.getBlockPos().getCenter()) <= 400.0);
    }
}
