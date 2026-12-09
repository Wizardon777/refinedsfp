package com.wizardon007.refinedsfp.menu;

import com.wizardon007.refinedsfp.blockentity.BaseMachineBlockEntity;
import com.wizardon007.refinedsfp.blockentity.ChemicalMechanicalPolisherBlockEntity;
import com.wizardon007.refinedsfp.blockentity.WaterIonizerBlockEntity;
import com.wizardon007.refinedsfp.registry.ModMenus;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;

public class MachineMenu extends AbstractContainerMenu {
    public final BaseMachineBlockEntity blockEntity;
    private final ContainerData data;

    public MachineMenu(int containerId, Inventory inv, RegistryFriendlyByteBuf extraData) {
        this(containerId, inv, inv.player.level().getBlockEntity(extraData.readBlockPos()), new SimpleContainerData(14));
    }

    public MachineMenu(int containerId, Inventory inv, BlockEntity entity, ContainerData data) {
        super(ModMenus.MACHINE_MENU.get(), containerId);
        this.blockEntity = (BaseMachineBlockEntity) entity;
        this.data = data;

        // Machine Item Slots (if applicable)
        ItemStacksResourceHandler items = blockEntity.getMachineItems();
        if (items != null) {
            this.addSlot(new ResourceHandlerSlot(items, items::set, 0, 52, 35));
            this.addSlot(new ResourceHandlerSlot(items, items::set, 1, 74, 35));
            this.addSlot(new ResourceHandlerSlot(items, items::set, 2, 122, 35));
        }

        // 4x Refined Storage Speed Upgrade Slots on right edge
        ItemStacksResourceHandler upgrades = blockEntity.getUpgradeHandler();
        for (int i = 0; i < 4; i++) {
            this.addSlot(new ResourceHandlerSlot(upgrades, upgrades::set, i, 185, 11 + i * 18));
        }

        // Player Inventory (3x9)
        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(inv, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
            }
        }

        // Player Hotbar (1x9)
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(inv, col, 8 + col * 18, 142));
        }

        addDataSlots(data);
    }

    public boolean hasItemSlots() {
        return blockEntity.getMachineItems() != null;
    }

    public boolean isCMP() {
        return blockEntity instanceof ChemicalMechanicalPolisherBlockEntity;
    }

    public boolean isWaterIonizer() {
        return blockEntity instanceof WaterIonizerBlockEntity;
    }

    public int getEnergy() { return data.get(0); }
    public int getMaxEnergy() { return Math.max(1, data.get(1)); }
    public int getProgress() { return data.get(2); }
    public int getMaxProgress() { return Math.max(1, data.get(3)); }
    public int getPrimaryFluid() { return data.get(4); }
    public int getSecondaryFluid() { return data.get(5); }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        ItemStack quickMovedStack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack rawStack = slot.getItem();
            quickMovedStack = rawStack.copy();
            int machineSlotCount = hasItemSlots() ? 7 : 4;
            int totalSlots = machineSlotCount + 36;

            if (index < machineSlotCount) {
                if (!this.moveItemStackTo(rawStack, machineSlotCount, totalSlots, true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                if (!this.moveItemStackTo(rawStack, 0, machineSlotCount, false)) {
                    return ItemStack.EMPTY;
                }
            }

            if (rawStack.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return quickMovedStack;
    }

    public String getMachineBlockId() { return net.minecraft.core.registries.BuiltInRegistries.BLOCK.getKey(blockEntity.getBlockState().getBlock()).getPath(); }
    public com.wizardon007.refinedsfp.util.SideMode getSideMode(int rel) { return com.wizardon007.refinedsfp.util.SideMode.byId(data.get(6 + rel)); }
    public boolean isAutoInput() { return data.get(12) != 0; }
    public boolean isAutoOutput() { return data.get(13) != 0; }
    @Override
    public boolean clickMenuButton(Player player, int id) {
        if (id >= 0 && id <= 5) { blockEntity.cycleRelativeSideMode(id); return true; }
        if (id == 6) { blockEntity.toggleAutoInput(); return true; }
        if (id == 7) { blockEntity.toggleAutoOutput(); return true; }
        return super.clickMenuButton(player, id);
    }
    @Override
    public boolean stillValid(Player player) {
        return stillValid(ContainerLevelAccess.create(blockEntity.getLevel(), blockEntity.getBlockPos()),
            player, blockEntity.getBlockState().getBlock());
    }
}
