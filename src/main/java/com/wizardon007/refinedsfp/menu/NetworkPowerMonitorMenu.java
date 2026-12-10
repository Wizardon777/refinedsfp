package com.wizardon007.refinedsfp.menu;

import com.wizardon007.refinedsfp.blockentity.NetworkPowerMonitorBlockEntity;
import com.wizardon007.refinedsfp.network.PowerMonitorSyncPacket;
import com.wizardon007.refinedsfp.registry.ModMenus;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class NetworkPowerMonitorMenu extends AbstractContainerMenu {
    private final @Nullable NetworkPowerMonitorBlockEntity blockEntity;
    private final Player player;
    private int syncTick = 0;

    public NetworkPowerMonitorMenu(int id, Inventory inv, FriendlyByteBuf buf) {
        this(id, inv, getBE(inv, buf.readBlockPos()));
    }

    public NetworkPowerMonitorMenu(int id, Inventory inv, @Nullable NetworkPowerMonitorBlockEntity be) {
        super(ModMenus.POWER_MONITOR_MENU.get(), id);
        this.blockEntity = be;
        this.player = inv.player;
        if (be != null && inv.player instanceof ServerPlayer sp) {
            PowerMonitorSyncPacket.sendTo(sp, be);
        }
    }

    @Nullable
    private static NetworkPowerMonitorBlockEntity getBE(Inventory inv, BlockPos pos) {
        return inv.player.level().getBlockEntity(pos) instanceof NetworkPowerMonitorBlockEntity be ? be : null;
    }

    public @Nullable NetworkPowerMonitorBlockEntity getBlockEntity() { return blockEntity; }

    @Override
    public void broadcastChanges() {
        super.broadcastChanges();
        if (blockEntity != null && player instanceof ServerPlayer sp && ++syncTick >= 10) {
            syncTick = 0;
            PowerMonitorSyncPacket.sendTo(sp, blockEntity);
        }
    }

    @Override public ItemStack quickMoveStack(Player player, int index) { return ItemStack.EMPTY; }
    @Override public boolean stillValid(Player player) { return blockEntity != null && !blockEntity.isRemoved(); }
}
