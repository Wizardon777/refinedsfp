package com.wizardon007.refinedsfp.menu;

import com.wizardon007.refinedsfp.blockentity.StockKeeperBlockEntity;
import com.wizardon007.refinedsfp.network.StockKeeperSyncPacket;
import com.wizardon007.refinedsfp.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class StockKeeperMenu extends AbstractContainerMenu {
    private final @Nullable StockKeeperBlockEntity blockEntity;
    private final Player player;
    private int syncTick = 0;

    public StockKeeperMenu(int id, Inventory inv, FriendlyByteBuf buf) {
        this(id, inv, getBE(inv, buf.readBlockPos()));
    }

    public StockKeeperMenu(int id, Inventory inv, @Nullable StockKeeperBlockEntity be) {
        super(ModMenus.STOCK_KEEPER_MENU.get(), id);
        this.blockEntity = be;
        this.player = inv.player;

        for (int row = 0; row < 3; row++) {
            for (int col = 0; col < 9; col++) {
                this.addSlot(new Slot(inv, col + row * 9 + 9, 48 + col * 18, 198 + row * 18));
            }
        }
        for (int col = 0; col < 9; col++) {
            this.addSlot(new Slot(inv, col, 48 + col * 18, 256));
        }

        if (be != null && inv.player instanceof ServerPlayer sp) {
            StockKeeperSyncPacket.sendTo(sp, be);
        }
    }

    @Nullable
    private static StockKeeperBlockEntity getBE(Inventory inv, BlockPos pos) {
        return inv.player.level().getBlockEntity(pos) instanceof StockKeeperBlockEntity sk ? sk : null;
    }

    public @Nullable StockKeeperBlockEntity getBlockEntity() { return blockEntity; }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (blockEntity != null && player instanceof ServerPlayer sp && ++syncTick >= 10) {
            syncTick = 0;
            StockKeeperSyncPacket.sendTo(sp, blockEntity);
        }
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        Slot slot = this.slots.get(index);
        if (!slot.hasItem()) return ItemStack.EMPTY;
        ItemStack stack = slot.getItem();
        ItemStack copy = stack.copy();
        if (index < 27) {
            if (!this.moveItemStackTo(stack, 27, 36, false)) return ItemStack.EMPTY;
        } else {
            if (!this.moveItemStackTo(stack, 0, 27, false)) return ItemStack.EMPTY;
        }
        if (stack.isEmpty()) slot.set(ItemStack.EMPTY);
        else slot.setChanged();
        return copy;
    }

    @Override
    public boolean stillValid(Player player) {
        return blockEntity == null || (!blockEntity.isRemoved() && player.distanceToSqr(blockEntity.getBlockPos().getCenter()) <= 64.0);
    }
}
