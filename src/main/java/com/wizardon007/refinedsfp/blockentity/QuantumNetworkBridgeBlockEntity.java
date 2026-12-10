package com.wizardon007.refinedsfp.blockentity;
import com.refinedmods.refinedstorage.api.network.impl.node.SimpleNetworkNode;
import com.refinedmods.refinedstorage.common.api.RefinedStorageApi;
import com.refinedmods.refinedstorage.common.api.support.network.*;
import com.refinedmods.refinedstorage.common.support.network.ColoredConnectionStrategy;
import com.wizardon007.refinedsfp.block.QuantumNetworkBridgeBlock;
import com.wizardon007.refinedsfp.registry.ModBlockEntities;
import net.minecraft.core.*;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.*;
import java.util.*;
public class QuantumNetworkBridgeBlockEntity extends BlockEntity {
    public static final Set<QuantumNetworkBridgeBlockEntity> ACTIVE_BRIDGES = Collections.newSetFromMap(new WeakHashMap<>());
    private final SimpleNetworkNode node = new SimpleNetworkNode(16L);
    private final NetworkNodeContainerProvider provider = RefinedStorageApi.INSTANCE.createNetworkNodeContainerProvider();
    private String frequency = "";
    private boolean wasActive = false;
    private boolean initialized = false;
    public QuantumNetworkBridgeBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.QUANTUM_BRIDGE_BE.get(), pos, state);
        provider.addContainer(RefinedStorageApi.INSTANCE.createNetworkNodeContainer(this, node).connectionStrategy(new ColoredConnectionStrategy(() -> getBlockState().getBlock().defaultBlockState(), pos) {
            @Override public void addOutgoingConnections(ConnectionSink sink) {
                super.addOutgoingConnections(sink);
                if (!frequency.isEmpty()) {
                    for (QuantumNetworkBridgeBlockEntity other : ACTIVE_BRIDGES) {
                        if (other != QuantumNetworkBridgeBlockEntity.this && !other.isRemoved() && other.level != null && frequency.equals(other.frequency)) {
                            sink.tryConnect(GlobalPos.of(other.level.dimension(), other.worldPosition), QuantumNetworkBridgeBlock.class);
                        }
                    }
                }
            }
        }).build());
    }
    public NetworkNodeContainerProvider getContainerProvider() { return provider; }
    public String getFrequency() { return frequency; }
    public void setFrequency(String freq) {
        String old = this.frequency;
        this.frequency = freq == null ? "" : freq;
        setChanged();
        if (level instanceof ServerLevel sl) {
            sl.setBlock(worldPosition, getBlockState().setValue(QuantumNetworkBridgeBlock.LINKED, !frequency.isEmpty()), 3);
            refreshFrequency(old);
            refreshFrequency(frequency);
        }
    }
    public long getCurrentEnergyUsage() { return node.getEnergyUsage(); }
    public void updateEnergyUsage() {
        long usage = 16L;
        if (!frequency.isEmpty() && level != null) {
            int peers = 0;
            boolean crossDim = false;
            for (QuantumNetworkBridgeBlockEntity b : ACTIVE_BRIDGES) {
                if (b != this && !b.isRemoved() && b.level != null && frequency.equals(b.frequency)) {
                    peers++;
                    if (!b.level.dimension().equals(level.dimension())) crossDim = true;
                }
            }
            usage += peers * 32L + (crossDim ? 128L : 0L);
        }
        node.setEnergyUsage(usage);
    }
    public int getLinkedCount() {
        if (frequency.isEmpty()) return 0;
        int n = 0;
        for (QuantumNetworkBridgeBlockEntity b : ACTIVE_BRIDGES) if (!b.isRemoved() && frequency.equals(b.frequency)) n++;
        return n;
    }
    public static void refreshFrequency(String freq) {
        if (freq == null || freq.isEmpty()) return;
        for (QuantumNetworkBridgeBlockEntity b : List.copyOf(ACTIVE_BRIDGES)) {
            if (!b.isRemoved() && b.level != null && !b.level.isClientSide() && freq.equals(b.frequency)) b.provider.update(b.level);
        }
    }
    public static void serverTick(Level level, BlockPos pos, BlockState state, QuantumNetworkBridgeBlockEntity be) {
        ACTIVE_BRIDGES.add(be);
        if (!be.initialized) { be.initialized = true; be.provider.initialize(level, () -> {}); }
        be.updateEnergyUsage();
        boolean active = be.node.isActive() && !be.frequency.isEmpty();
        if (active != be.wasActive) { be.wasActive = active; refreshFrequency(be.frequency); }
    }
    @Override public void setRemoved() { ACTIVE_BRIDGES.remove(this); provider.remove(level); super.setRemoved(); refreshFrequency(frequency); }
    @Override protected void saveAdditional(ValueOutput out) { super.saveAdditional(out); out.putString("Frequency", frequency); }
    @Override protected void loadAdditional(ValueInput in) { super.loadAdditional(in); frequency = in.getStringOr("Frequency", ""); }
}
