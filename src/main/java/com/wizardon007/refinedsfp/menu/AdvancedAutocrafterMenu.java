package com.wizardon007.refinedsfp.menu;

import com.refinedmods.refinedstorage.common.api.autocrafting.PatternProviderItem;
import com.wizardon007.refinedsfp.blockentity.AdvancedAutocrafterBlockEntity;
import com.wizardon007.refinedsfp.registry.ModItems;
import com.wizardon007.refinedsfp.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class AdvancedAutocrafterMenu extends AbstractContainerMenu {
    private final @Nullable AdvancedAutocrafterBlockEntity crafter;
    private final ContainerData data;

    public AdvancedAutocrafterMenu(int id, Inventory inv, FriendlyByteBuf buf) {
        this(id, inv, getCrafter(inv, buf.readBlockPos()), new SimpleContainerData(6));
    }

    public AdvancedAutocrafterMenu(int id, Inventory inv, AdvancedAutocrafterBlockEntity crafter) {
        this(id, inv, crafter, new SimpleContainerData(6));
    }

    private AdvancedAutocrafterMenu(int id, Inventory inv, @Nullable AdvancedAutocrafterBlockEntity crafter, ContainerData data) {
        super(ModMenus.ADVANCED_AUTOCRAFTER_MENU.get(), id);
        this.crafter = crafter;
        this.data = data;
        if (crafter != null) {
            this.data.set(0, crafter.getUnlockedSlots());
            this.data.set(1, crafter.getOutputMode());
            this.data.set(2, crafter.isImportMode() ? 1 : 0);
            this.data.set(3, crafter.getLockMode());
            this.data.set(4, crafter.getPriorityValue());
            this.data.set(5, crafter.isVisibleInManager() ? 1 : 0);
        } else {
            this.data.set(0, 9);
        }
        this.addDataSlots(this.data);

        Container patternCont = crafter != null ? crafter.getPatternContainer() : new SimpleContainer(AdvancedAutocrafterBlockEntity.MAX_PATTERNS);
        for (int i = 0; i < AdvancedAutocrafterBlockEntity.MAX_PATTERNS; i++) {
            final int slotIdx = i;
            int col = i % 9, row = i / 9;
            this.addSlot(new Slot(patternCont, i, 8 + col * 18, 18 + row * 18) {
                @Override public boolean isActive() { return slotIdx < getUnlockedSlots(); }
                @Override public boolean mayPlace(ItemStack stack) {
                    return isActive() && stack.getItem() instanceof PatternProviderItem;
                }
                @Override public int getMaxStackSize() { return 1; }
            });
        }

        Container aiCont = crafter != null ? crafter.getAiUpgradeContainer() : new SimpleContainer(1);
        this.addSlot(new Slot(aiCont, 0, 184, 7) {
            @Override public boolean mayPlace(ItemStack stack) { return stack.is(ModItems.AI_PROCESSOR.get()); }
            @Override public int getMaxStackSize() { return AdvancedAutocrafterBlockEntity.MAX_AI_PROCESSORS; }
        });

        Container speedCont = crafter != null ? crafter.getSpeedUpgradeContainer() : new SimpleContainer(AdvancedAutocrafterBlockEntity.SPEED_SLOTS);
        for (int i = 0; i < AdvancedAutocrafterBlockEntity.SPEED_SLOTS; i++) {
            this.addSlot(new Slot(speedCont, i, 184, 29 + i * 18) {
                @Override public boolean mayPlace(ItemStack stack) {
                    return BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(AdvancedAutocrafterBlockEntity.RS_SPEED_UPGRADE_ID);
                }
                @Override public int getMaxStackSize() { return 1; }
            });
        }

        for (int r = 0; r < 3; r++) {
            for (int c = 0; c < 9; c++) {
                this.addSlot(new Slot(inv, c + r * 9 + 9, 8 + c * 18, 122 + r * 18));
            }
        }
        for (int c = 0; c < 9; c++) {
            this.addSlot(new Slot(inv, c, 8 + c * 18, 180));
        }
    }

    @Nullable
    private static AdvancedAutocrafterBlockEntity getCrafter(Inventory inv, BlockPos pos) {
        return inv.player.level().getBlockEntity(pos) instanceof AdvancedAutocrafterBlockEntity ac ? ac : null;
    }

    public int getUnlockedSlots() {
        return (crafter != null && crafter.getLevel() != null && !crafter.getLevel().isClientSide()) ? crafter.getUnlockedSlots() : data.get(0);
    }

    public int getOutputMode() {
        return (crafter != null && crafter.getLevel() != null && !crafter.getLevel().isClientSide()) ? crafter.getOutputMode() : data.get(1);
    }

    public boolean isImportMode() {
        return (crafter != null && crafter.getLevel() != null && !crafter.getLevel().isClientSide()) ? crafter.isImportMode() : data.get(2) == 1;
    }

    public int getLockMode() {
        return (crafter != null && crafter.getLevel() != null && !crafter.getLevel().isClientSide()) ? crafter.getLockMode() : data.get(3);
    }

    public int getPriorityValue() {
        return (crafter != null && crafter.getLevel() != null && !crafter.getLevel().isClientSide()) ? crafter.getPriorityValue() : data.get(4);
    }

    public boolean isVisibleInManager() {
        return (crafter != null && crafter.getLevel() != null && !crafter.getLevel().isClientSide()) ? crafter.isVisibleInManager() : data.get(5) == 1;
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (crafter == null) return false;
        switch (id) {
            case 0 -> crafter.cycleOutputMode();
            case 1 -> crafter.toggleImportMode();
            case 2 -> crafter.cycleLockMode();
            case 3 -> crafter.adjustPriority(1);
            case 4 -> crafter.adjustPriority(-1);
            case 5 -> crafter.adjustPriority(10);
            case 6 -> crafter.adjustPriority(-10);
            case 7 -> crafter.toggleVisibleInManager();
            default -> { return false; }
        }
        broadcastChanges();
        return true;
    }

    @Override
    public void broadcastChanges() {
        if (crafter != null) {
            this.data.set(0, crafter.getUnlockedSlots());
            this.data.set(1, crafter.getOutputMode());
            this.data.set(2, crafter.isImportMode() ? 1 : 0);
            this.data.set(3, crafter.getLockMode());
            this.data.set(4, crafter.getPriorityValue());
            this.data.set(5, crafter.isVisibleInManager() ? 1 : 0);
        }
        super.broadcastChanges();
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        int machineSlots = AdvancedAutocrafterBlockEntity.MAX_PATTERNS + 1 + AdvancedAutocrafterBlockEntity.SPEED_SLOTS;
        if (index < machineSlots) {
            if (!this.moveItemStackTo(stack, machineSlots, this.slots.size(), true)) return ItemStack.EMPTY;
        } else if (stack.is(ModItems.AI_PROCESSOR.get())) {
            if (!this.moveItemStackTo(stack, AdvancedAutocrafterBlockEntity.MAX_PATTERNS, AdvancedAutocrafterBlockEntity.MAX_PATTERNS + 1, false)) return ItemStack.EMPTY;
        } else if (BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(AdvancedAutocrafterBlockEntity.RS_SPEED_UPGRADE_ID)) {
            if (!this.moveItemStackTo(stack, AdvancedAutocrafterBlockEntity.MAX_PATTERNS + 1, machineSlots, false)) return ItemStack.EMPTY;
        } else if (stack.getItem() instanceof PatternProviderItem) {
            if (!this.moveItemStackTo(stack, 0, getUnlockedSlots(), false)) return ItemStack.EMPTY;
        } else {
            return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return crafter == null || (!crafter.isRemoved() && player.distanceToSqr(crafter.getBlockPos().getCenter()) <= 64.0);
    }
}
