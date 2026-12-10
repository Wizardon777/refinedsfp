package com.wizardon007.refinedsfp.blockentity;

import com.refinedmods.refinedstorage.api.network.Network;
import com.refinedmods.refinedstorage.api.network.energy.EnergyNetworkComponent;
import com.refinedmods.refinedstorage.api.network.impl.node.AbstractNetworkNode;
import com.refinedmods.refinedstorage.api.network.impl.node.SimpleNetworkNode;
import com.refinedmods.refinedstorage.api.network.node.GraphNetworkComponent;
import com.refinedmods.refinedstorage.api.network.node.container.NetworkNodeContainer;
import com.refinedmods.refinedstorage.common.api.RefinedStorageApi;
import com.refinedmods.refinedstorage.common.api.support.network.InWorldNetworkNodeContainer;
import com.refinedmods.refinedstorage.common.api.support.network.NetworkNodeContainerProvider;
import com.wizardon007.refinedsfp.block.NetworkPowerMonitorBlock;
import com.wizardon007.refinedsfp.menu.NetworkPowerMonitorMenu;
import com.wizardon007.refinedsfp.network.PowerMonitorSyncPacket;
import com.wizardon007.refinedsfp.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class NetworkPowerMonitorBlockEntity extends BlockEntity implements MenuProvider {
    private final NetworkNodeContainerProvider containerProvider = RefinedStorageApi.INSTANCE.createNetworkNodeContainerProvider();
    private final SimpleNetworkNode mainNode = new SimpleNetworkNode(0L);
    private final InWorldNetworkNodeContainer mainContainer;
    private boolean initialized = false;
    private int syncTimer = 0;

    public boolean clientOnline = false;
    public long clientTotalFePerTick = 0L;
    public long clientStoredFe = 0L;
    public long clientCapacityFe = 0L;
    public int clientTotalNodes = 0;
    public List<PowerMonitorSyncPacket.DeviceEntry> clientBreakdown = new ArrayList<>();

    public NetworkPowerMonitorBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.POWER_MONITOR_BE.get(), pos, state);
        this.mainContainer = RefinedStorageApi.INSTANCE.createNetworkNodeContainer(this, mainNode).build();
        this.containerProvider.addContainer(this.mainContainer);
    }

    public NetworkNodeContainerProvider getContainerProvider() { return containerProvider; }

    @Override
    public void setRemoved() {
        super.setRemoved();
        if (level != null && !level.isClientSide() && initialized) {
            initialized = false;
            RefinedStorageApi.INSTANCE.removeNetworkNodeContainer(mainContainer, level);
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, NetworkPowerMonitorBlockEntity be) {
        if (!be.initialized) {
            be.initialized = true;
            RefinedStorageApi.INSTANCE.initializeNetworkNodeContainer(be.mainContainer, level, () -> {});
        }
        Network net = be.mainNode.getNetwork();
        boolean active = net != null && net.getComponent(EnergyNetworkComponent.class).getStored() > 0;
        be.mainNode.setActive(active);
        if (state.getValue(NetworkPowerMonitorBlock.ACTIVE) != active) {
            level.setBlock(pos, state.setValue(NetworkPowerMonitorBlock.ACTIVE, active), 3);
        }
        if (++be.syncTimer >= 5 && level instanceof net.minecraft.server.level.ServerLevel sl) {
            be.syncTimer = 0;
            for (var sp : sl.players()) {
                if (sp.containerMenu instanceof NetworkPowerMonitorMenu menu && menu.getBlockEntity() == be) {
                    PowerMonitorSyncPacket.sendTo(sp, be);
                }
            }
        }
    }

    public record PowerReport(boolean online, long totalFePerTick, long storedFe, long capacityFe, int totalNodes, List<PowerMonitorSyncPacket.DeviceEntry> breakdown) {}

    public PowerReport buildReport() {
        Network net = mainNode.getNetwork();
        boolean active = net != null && net.getComponent(EnergyNetworkComponent.class).getStored() > 0;
        if (!active) {
            return new PowerReport(false, 0L, 0L, 0L, 0, List.of());
        }
        EnergyNetworkComponent energy = net.getComponent(EnergyNetworkComponent.class);
        long stored = energy.getStored();
        long cap = energy.getCapacity();
        GraphNetworkComponent graph = net.getComponent(GraphNetworkComponent.class);
        long totalUsage = 0L;
        int nodeCount = 0;
        Map<String, long[]> grouped = new LinkedHashMap<>();

        if (graph != null) {
            for (NetworkNodeContainer c : graph.getContainers()) {
                nodeCount++;
                long usage = 0L;
                if (c.getNode() instanceof AbstractNetworkNode ann) {
                    if (!ann.isActive()) continue;
                    usage = Math.max(0L, ann.getEnergyUsage());
                }
                if (usage <= 0L) continue;
                totalUsage += usage;
                String label = c instanceof InWorldNetworkNodeContainer iwc
                    ? iwc.getBlockState().getBlock().getName().getString()
                    : (c.getNode() != null ? c.getNode().getClass().getSimpleName() : "Node");
                long[] stat = grouped.computeIfAbsent(label, k -> new long[2]);
                stat[0] += 1L;
                stat[1] += usage;
            }
        }
        List<PowerMonitorSyncPacket.DeviceEntry> list = new ArrayList<>(grouped.size());
        for (var e : grouped.entrySet()) {
            list.add(new PowerMonitorSyncPacket.DeviceEntry(e.getKey(), (int) e.getValue()[0], e.getValue()[1]));
        }
        list.sort(Comparator.comparingLong(PowerMonitorSyncPacket.DeviceEntry::fePerTick).reversed());
        return new PowerReport(true, totalUsage, stored, cap, nodeCount, list);
    }

    @Override public Component getDisplayName() { return Component.translatable("block.refinedsfp.network_power_monitor"); }
    @Nullable @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) { return new NetworkPowerMonitorMenu(id, inv, this); }
}
