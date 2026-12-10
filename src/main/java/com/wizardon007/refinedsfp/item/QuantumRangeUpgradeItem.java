package com.wizardon007.refinedsfp.item;

import com.refinedmods.refinedstorage.api.network.impl.node.SimpleNetworkNode;
import com.refinedmods.refinedstorage.api.network.node.NetworkNode;
import com.refinedmods.refinedstorage.common.api.RefinedStorageApi;
import com.refinedmods.refinedstorage.common.api.support.network.ConnectionSink;
import com.refinedmods.refinedstorage.common.api.support.network.InWorldNetworkNodeContainer;
import com.refinedmods.refinedstorage.common.api.support.network.item.NetworkItemPlayerValidator;
import com.refinedmods.refinedstorage.common.api.upgrade.AbstractUpgradeItem;
import com.refinedmods.refinedstorage.common.content.DataComponents;
import com.refinedmods.refinedstorage.common.networking.WirelessTransmitterBlock;
import com.refinedmods.refinedstorage.common.networking.WirelessTransmitterBlockEntity;
import com.wizardon007.refinedsfp.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;

public class QuantumRangeUpgradeItem extends AbstractUpgradeItem {
    private static final Set<WirelessTransmitterBlockEntity> ATTACHED = Collections.newSetFromMap(new WeakHashMap<>());

    public QuantumRangeUpgradeItem(Properties properties) {
        super(
            properties.stacksTo(1),
            RefinedStorageApi.INSTANCE.getUpgradeRegistry(),
            Component.literal("Grants infinite range and cross-dimension access to a Wireless Transmitter.")
        );
    }

    @Override
    public long getEnergyUsage() {
        return 64L;
    }

    public static void registerEvents() {
        NeoForge.EVENT_BUS.addListener((PlayerInteractEvent.RightClickBlock event) -> {
            if (!event.getLevel().isClientSide() && event.getLevel().getBlockEntity(event.getPos()) instanceof WirelessTransmitterBlockEntity wt) {
                attachValidator(wt);
            }
        });
        NeoForge.EVENT_BUS.addListener((PlayerInteractEvent.RightClickItem event) -> {
            if (!(event.getLevel() instanceof ServerLevel sl) || sl.getServer() == null) return;
            GlobalPos bound = event.getItemStack().get(DataComponents.INSTANCE.getNetworkLocation());
            if (bound == null) return;
            ServerLevel targetLvl = sl.getServer().getLevel(bound.dimension());
            if (targetLvl == null || !targetLvl.isLoaded(bound.pos())) return;
            for (BlockPos p : BlockPos.betweenClosed(bound.pos().offset(-16, -16, -16), bound.pos().offset(16, 16, 16))) {
                if (targetLvl.getBlockEntity(p) instanceof WirelessTransmitterBlockEntity wt && !wt.isRemoved()
                    && wt.getUpgrades().stream().anyMatch(s -> s.is(ModItems.QUANTUM_RANGE_UPGRADE.get()))) {
                    attachValidator(wt);
                }
            }
        });
    }

    public static void attachValidator(WirelessTransmitterBlockEntity wt) {
        if (!ATTACHED.add(wt) || wt.getLevel() == null || wt.getLevel().isClientSide()) return;
        SimpleNetworkNode dummyNode = new SimpleNetworkNode(0L);
        InWorldNetworkNodeContainer delegate = RefinedStorageApi.INSTANCE.createNetworkNodeContainer(wt, dummyNode).name("quantum_relay").build();
        class QuantumValidatorContainer implements InWorldNetworkNodeContainer, NetworkItemPlayerValidator {
            @Override public boolean isValid(PlayerCoordinates coords) {
                return !wt.isRemoved() && wt.getUpgrades().stream().anyMatch(s -> s.is(ModItems.QUANTUM_RANGE_UPGRADE.get()));
            }
            @Override public BlockState getBlockState() { return delegate.getBlockState(); }
            @Override public boolean isRemoved() { return delegate.isRemoved(); }
            @Override public GlobalPos getPosition() { return delegate.getPosition(); }
            @Override public BlockPos getLocalPosition() { return delegate.getLocalPosition(); }
            @Override public String getName() { return delegate.getName(); }
            @Override public NetworkNode getNode() { return delegate.getNode(); }
            @Override public void addOutgoingConnections(ConnectionSink sink) {
                if (wt.getLevel() != null) {
                    sink.tryConnect(GlobalPos.of(wt.getLevel().dimension(), wt.getBlockPos()), WirelessTransmitterBlock.class);
                }
            }
            @Override public boolean canAcceptIncomingConnection(Direction dir, BlockState state) { return true; }
        }
        wt.getContainerProvider().addContainer(new QuantumValidatorContainer());
        wt.getContainerProvider().update(wt.getLevel());
    }
}
