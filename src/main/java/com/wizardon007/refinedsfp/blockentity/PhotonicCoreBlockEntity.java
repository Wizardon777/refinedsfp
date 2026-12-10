package com.wizardon007.refinedsfp.blockentity;

import com.refinedmods.refinedstorage.api.autocrafting.Pattern;
import com.refinedmods.refinedstorage.api.autocrafting.task.ExternalPatternSink;
import com.refinedmods.refinedstorage.api.autocrafting.task.ExternalPatternSinkDetails;
import com.refinedmods.refinedstorage.api.autocrafting.task.ExternalPatternSinkId;
import com.refinedmods.refinedstorage.api.autocrafting.task.StepBehavior;
import com.refinedmods.refinedstorage.api.core.Action;
import com.refinedmods.refinedstorage.api.network.autocrafting.PatternProviderExternalPatternSink;
import com.refinedmods.refinedstorage.api.network.impl.node.patternprovider.PatternProviderListener;
import com.refinedmods.refinedstorage.api.network.impl.node.patternprovider.PatternProviderNetworkNode;
import com.refinedmods.refinedstorage.api.resource.ResourceAmount;
import com.refinedmods.refinedstorage.common.api.RefinedStorageApi;
import com.refinedmods.refinedstorage.common.api.autocrafting.Autocrafter;
import com.refinedmods.refinedstorage.common.api.autocrafting.PatternProviderItem;
import com.refinedmods.refinedstorage.api.network.node.NetworkNode;
import com.refinedmods.refinedstorage.common.api.support.network.ConnectionSink;
import com.refinedmods.refinedstorage.common.api.support.network.InWorldNetworkNodeContainer;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.Container;
import com.refinedmods.refinedstorage.common.api.support.network.NetworkNodeContainerProvider;
import com.refinedmods.refinedstorage.common.support.PlayerAwareBlockEntity;
import java.util.*;
import com.refinedmods.refinedstorage.api.network.Network;
import com.wizardon007.refinedsfp.menu.MainframeMenu;
import com.wizardon007.refinedsfp.registry.ModBlockEntities;
import com.wizardon007.refinedsfp.block.MainframePartBlock;
import com.wizardon007.refinedsfp.block.PhotonicCoreBlock;
import com.wizardon007.refinedsfp.util.MainframeMultiblockValidator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;

public class PhotonicCoreBlockEntity extends BlockEntity implements MenuProvider, StepBehavior, PatternProviderExternalPatternSink, PatternProviderListener, PlayerAwareBlockEntity, Autocrafter {
    public static final Set<PhotonicCoreBlockEntity> ACTIVE_CONTROLLERS = Collections.newSetFromMap(new WeakHashMap<>());
    private @Nullable UUID placedBy;
    public static final int SLOTS_PER_CORE = 81;
    public static final int THREADS_PER_COPROCESSOR = 4;
    public static final int MAX_CORES = 343; // 7x7x7 interior max
    public static final int MAX_SLOTS = SLOTS_PER_CORE * MAX_CORES;

    private final PatternProviderNetworkNode patternNode = new PatternProviderNetworkNode(0L, MAX_SLOTS) {
        @Override
        public long getEnergyUsage() {
            if (!formed || !isController) return 0L;
            long totalPerTick = coreCount * 8L + coProcessorCount * 2L;
            return Math.max(1L, totalPerTick / Math.max(1, activePasses));
        }
    };
    private final NetworkNodeContainerProvider containerProvider = RefinedStorageApi.INSTANCE.createNetworkNodeContainerProvider();
    private final InWorldNetworkNodeContainer mainContainer;
    private final NonNullList<ItemStack> patterns = NonNullList.withSize(MAX_SLOTS, ItemStack.EMPTY);

    private boolean formed = false;
    private boolean isController = false;
    private int coreCount = 0;
    private int coProcessorCount = 0;
    private @Nullable BlockPos controllerPos = null;
    private @Nullable BlockPos minPos = null;
    private @Nullable BlockPos maxPos = null;
    private int validateTimer = 0;
    private int activePasses = 1;
    private boolean needsConnectionSync = false;

    private class MainframeNodeContainer implements InWorldNetworkNodeContainer, Autocrafter {
        private final InWorldNetworkNodeContainer delegate;
        MainframeNodeContainer(InWorldNetworkNodeContainer delegate) { this.delegate = delegate; }
        @Override public NetworkNode getNode() { return delegate.getNode(); }
        @Override public Object createKey() { return delegate.createKey(); }
        @Override public int getPriority() { return delegate.getPriority(); }
        @Override public BlockState getBlockState() { return delegate.getBlockState(); }
        @Override public boolean isRemoved() { return delegate.isRemoved(); }
        @Override public GlobalPos getPosition() { return delegate.getPosition(); }
        @Override public BlockPos getLocalPosition() { return delegate.getLocalPosition(); }
        @Override public String getName() { return delegate.getName(); }
        @Override public void addOutgoingConnections(ConnectionSink sink) {
            delegate.addOutgoingConnections(sink);
            if (minPos != null && maxPos != null) {
                for (int y = minPos.getY(); y <= maxPos.getY(); y++) {
                    for (int z = minPos.getZ(); z <= maxPos.getZ(); z++) {
                        for (int x = minPos.getX(); x <= maxPos.getX(); x++) {
                            BlockPos sp = new BlockPos(x, y, z);
                            if (x == minPos.getX()) sink.tryConnectInSameDimension(sp.west(), Direction.EAST);
                            if (x == maxPos.getX()) sink.tryConnectInSameDimension(sp.east(), Direction.WEST);
                            if (y == minPos.getY()) sink.tryConnectInSameDimension(sp.below(), Direction.UP);
                            if (y == maxPos.getY()) sink.tryConnectInSameDimension(sp.above(), Direction.DOWN);
                            if (z == minPos.getZ()) sink.tryConnectInSameDimension(sp.north(), Direction.SOUTH);
                            if (z == maxPos.getZ()) sink.tryConnectInSameDimension(sp.south(), Direction.NORTH);
                        }
                    }
                }
            }
        }
        @Override public boolean canAcceptIncomingConnection(Direction dir, BlockState st) { return delegate.canAcceptIncomingConnection(dir, st); }
        @Override public Component getAutocrafterName() { return PhotonicCoreBlockEntity.this.getAutocrafterName(); }
        @Override public Container getPatternContainer() { return PhotonicCoreBlockEntity.this.getPatternContainer(); }
        @Override public boolean isVisibleToTheAutocrafterManager() { return PhotonicCoreBlockEntity.this.isVisibleToTheAutocrafterManager(); }
    }

    public PhotonicCoreBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PHOTONIC_CORE_BE.get(), pos, state);
        this.patternNode.setStepBehavior(this);
        this.patternNode.setSink(this);
        this.patternNode.setListener(this);
        this.patternNode.setId(ExternalPatternSinkId.create());
        this.patternNode.setDetailsProvider(() -> new ExternalPatternSinkDetails() {});
        InWorldNetworkNodeContainer raw = RefinedStorageApi.INSTANCE.createNetworkNodeContainer(this, this.patternNode).keyProvider(() -> this).build();
        this.mainContainer = new MainframeNodeContainer(raw);
        this.containerProvider.addContainer(this.mainContainer);
    }
    public static void serverTick(Level level, BlockPos pos, BlockState state, PhotonicCoreBlockEntity be) {
        if (!be.formed || ++be.validateTimer >= 20) {
            be.validateTimer = 0;
            be.revalidate();
        }
        if (be.formed && be.isController) {
            var net = be.patternNode.getNetwork();
            if (net != null && be.needsConnectionSync) {
                be.needsConnectionSync = false;
                RefinedStorageApi.INSTANCE.updateNetworkNodeContainer(be.mainContainer, level);
            }
            be.patternNode.setActive(net != null);
            int passes = Math.min(be.getParallelThreads(), Math.max(1, be.patternNode.getTasks().size()));
            be.activePasses = passes;
            for (int t = 0; t < passes; t++) be.patternNode.doWork();
        }
    }

    private void applyFormedState(BlockPos min, BlockPos max, boolean stateFormed) {
        if (level == null || min == null || max == null) return;
        for (int y = min.getY(); y <= max.getY(); y++) {
            for (int z = min.getZ(); z <= max.getZ(); z++) {
                for (int x = min.getX(); x <= max.getX(); x++) {
                    BlockPos bp = new BlockPos(x, y, z);
                    BlockState st = level.getBlockState(bp);
                    if (st.getBlock() instanceof MainframePartBlock part) {
                        BlockState ns = st.setValue(MainframePartBlock.FORMED, stateFormed)
                            .setValue(MainframePartBlock.NORTH, level.getBlockState(bp.north()).is(part))
                            .setValue(MainframePartBlock.EAST, level.getBlockState(bp.east()).is(part))
                            .setValue(MainframePartBlock.SOUTH, level.getBlockState(bp.south()).is(part))
                            .setValue(MainframePartBlock.WEST, level.getBlockState(bp.west()).is(part))
                            .setValue(MainframePartBlock.UP, level.getBlockState(bp.above()).is(part))
                            .setValue(MainframePartBlock.DOWN, level.getBlockState(bp.below()).is(part));
                        if (!ns.equals(st)) level.setBlock(bp, ns, 3);
                    } else if (st.getBlock() instanceof PhotonicCoreBlock) {
                        BlockState ns = st.setValue(PhotonicCoreBlock.FORMED, stateFormed);
                        if (!ns.equals(st)) level.setBlock(bp, ns, 3);
                    }
                }
            }
        }
    }

    public void revalidate() {
        if (level == null || level.isClientSide()) return;
        var res = MainframeMultiblockValidator.validateFrom(level, worldPosition);
        if (!res.valid()) {
            if (formed || isController) {
                BlockPos oldMin = minPos, oldMax = maxPos;
                ACTIVE_CONTROLLERS.remove(this);
                formed = false;
                isController = false;
                coreCount = 0;
                coProcessorCount = 0;
                controllerPos = null;
                minPos = null;
                maxPos = null;
                applyFormedState(oldMin, oldMax, false);
                syncPatternsToNode();
                RefinedStorageApi.INSTANCE.removeNetworkNodeContainer(mainContainer, level);
                level.invalidateCapabilities(worldPosition);
                setChanged();
            }
            return;
        }
        boolean nowController = res.controllerPos().equals(worldPosition);
        int newCores = res.cores().size();
        int newCoProcs = res.coProcessors().size();
        boolean changed = (!formed || isController != nowController || coreCount != newCores || coProcessorCount != newCoProcs || !res.controllerPos().equals(controllerPos));
        formed = true;
        isController = nowController;
        if (nowController) ACTIVE_CONTROLLERS.add(this); else ACTIVE_CONTROLLERS.remove(this);
        coreCount = newCores;
        coProcessorCount = newCoProcs;
        controllerPos = res.controllerPos();
        minPos = res.min();
        maxPos = res.max();
        if (isController) applyFormedState(minPos, maxPos, true);
        if (changed) {
            syncPatternsToNode();
            if (isController) {
                needsConnectionSync = true;
                RefinedStorageApi.INSTANCE.initializeNetworkNodeContainer(mainContainer, level, () -> {});
                if (minPos != null && maxPos != null) {
                    for (int y = minPos.getY(); y <= maxPos.getY(); y++) {
                        for (int z = minPos.getZ(); z <= maxPos.getZ(); z++) {
                            for (int x = minPos.getX(); x <= maxPos.getX(); x++) {
                                if (x == minPos.getX() || x == maxPos.getX() || y == minPos.getY() || y == maxPos.getY() || z == minPos.getZ() || z == maxPos.getZ()) {
                                    BlockPos shellPos = new BlockPos(x, y, z);
                                    level.invalidateCapabilities(shellPos);
                                    level.updateNeighborsAt(shellPos, level.getBlockState(shellPos).getBlock());
                                }
                            }
                        }
                    }
                }
            } else {
                RefinedStorageApi.INSTANCE.removeNetworkNodeContainer(mainContainer, level);
            }
            level.invalidateCapabilities(worldPosition);
            setChanged();
        }
    }

    public void syncPatternsToNode() {
        int active = getActiveSlotCount();
        for (int i = 0; i < MAX_SLOTS; i++) {
            if (i < active && level != null) {
                ItemStack st = patterns.get(i);
                Pattern pat = (!st.isEmpty() && st.getItem() instanceof PatternProviderItem p) ? p.getPattern(st, level).orElse(null) : null;
                patternNode.tryUpdatePattern(i, pat);
            } else {
                patternNode.tryUpdatePattern(i, null);
            }
        }
    }

    public boolean isFormed() { return formed; }
    public boolean isController() { return isController; }
    public int getCoreCount() { return coreCount; }
    public int getCoProcessorCount() { return coProcessorCount; }
    public int getParallelThreads() { return 1 + coProcessorCount * THREADS_PER_COPROCESSOR; }
    public int getActiveSlotCount() { return (formed && isController) ? Math.min(MAX_SLOTS, coreCount * SLOTS_PER_CORE) : 0; }
    public int countUsedSlots() {
        int used = 0, limit = getActiveSlotCount();
        for (int i = 0; i < limit && i < patterns.size(); i++) if (!patterns.get(i).isEmpty()) used++;
        return used;
    }
    public NonNullList<ItemStack> getPatterns() { return patterns; }
    public NetworkNodeContainerProvider getContainerProvider() { return containerProvider; }

    @Nullable
    public PhotonicCoreBlockEntity getController() {
        if (!formed) revalidate();
        if (!formed || controllerPos == null || level == null) return null;
        return level.getBlockEntity(controllerPos) instanceof PhotonicCoreBlockEntity c ? c : null;
    }

    public void onPatternChanged(int slot) {
        if (level != null && !level.isClientSide() && formed && isController) {
            int active = getActiveSlotCount();
            if (slot >= 0 && slot < active) {
                ItemStack st = patterns.get(slot);
                Pattern pat = (!st.isEmpty() && st.getItem() instanceof PatternProviderItem p) ? p.getPattern(st, level).orElse(null) : null;
                patternNode.tryUpdatePattern(slot, pat);
            }
            setChanged();
        }
    }

    public void dropPatterns(Level lvl, BlockPos pos) {
        SimpleContainer drop = new SimpleContainer(patterns.size());
        for (int i = 0; i < patterns.size(); i++) {
            if (!patterns.get(i).isEmpty()) { drop.setItem(i, patterns.get(i)); patterns.set(i, ItemStack.EMPTY); }
        }
        Containers.dropContents(lvl, pos, drop);
    }

    public boolean tryInsertPattern(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof PatternProviderItem)) return false;
        for (int i = 0; i != getActiveSlotCount(); i++) {
            if (patterns.get(i).isEmpty()) { patterns.set(i, stack.copyWithCount(1)); onPatternChanged(i); setChanged(); return true; }
        }
        return false;
    }
    @Nullable public static PhotonicCoreBlockEntity findOnNetwork(Level level, @Nullable Network net) {
        if (level == null || net == null) return null;
        for (PhotonicCoreBlockEntity c : ACTIVE_CONTROLLERS)
            if (!c.isRemoved() && c.level == level && c.formed && c.isController && c.patternNode.getNetwork() == net && c.countUsedSlots() != c.getActiveSlotCount()) return c;
        return null;
    }
    @Override
    public void setRemoved() { ACTIVE_CONTROLLERS.remove(this);
        if (level != null && !level.isClientSide()) RefinedStorageApi.INSTANCE.removeNetworkNodeContainer(mainContainer, level);
        super.setRemoved();
    }

    @Override public boolean canStep(Pattern pattern) { return true; }
    @Override public int getSteps(Pattern pattern) { return 8 * getParallelThreads(); }
    @Override public ExternalPatternSink.Result insertAll(Collection<ResourceAmount> resources, Action action) { return ExternalPatternSink.Result.SKIPPED; }
    @Override public void receivedExternalIteration() {}
    @Override public void setPlacedBy(UUID playerId) { this.placedBy = playerId; setChanged(); }
    @Override public Component getAutocrafterName() { return Component.translatable("container.refinedsfp.ai_mainframe"); }
    @Override public boolean isVisibleToTheAutocrafterManager() { return formed && isController; }
    @Override public BlockPos getLocalPosition() { return worldPosition; }
    @Override
    public net.minecraft.world.Container getPatternContainer() {
        return new net.minecraft.world.Container() {
            @Override public int getContainerSize() { return getActiveSlotCount(); }
            @Override public boolean isEmpty() {
                for (int i = 0; i < getActiveSlotCount(); i++) if (!patterns.get(i).isEmpty()) return false;
                return true;
            }
            @Override public ItemStack getItem(int slot) { return (slot >= 0 && slot < getActiveSlotCount()) ? patterns.get(slot) : ItemStack.EMPTY; }
            @Override public ItemStack removeItem(int slot, int amount) {
                if (slot < 0 || slot >= getActiveSlotCount() || patterns.get(slot).isEmpty()) return ItemStack.EMPTY;
                ItemStack split = patterns.get(slot).split(amount);
                onPatternChanged(slot);
                return split;
            }
            @Override public ItemStack removeItemNoUpdate(int slot) {
                if (slot < 0 || slot >= getActiveSlotCount()) return ItemStack.EMPTY;
                ItemStack cur = patterns.get(slot);
                patterns.set(slot, ItemStack.EMPTY);
                onPatternChanged(slot);
                return cur;
            }
            @Override public void setItem(int slot, ItemStack stack) {
                if (slot >= 0 && slot < getActiveSlotCount()) {
                    patterns.set(slot, stack);
                    onPatternChanged(slot);
                }
            }
            @Override public void setChanged() { PhotonicCoreBlockEntity.this.setChanged(); }
            @Override public boolean stillValid(Player player) { return isFormed() && isController(); }
            @Override public void clearContent() {
                for (int i = 0; i < getActiveSlotCount(); i++) patterns.set(i, ItemStack.EMPTY);
                syncPatternsToNode();
                PhotonicCoreBlockEntity.this.setChanged();
            }
        };
    }
    @Override public Component getDisplayName() { return Component.translatable("container.refinedsfp.ai_mainframe"); }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new MainframeMenu(id, inv, this);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        ContainerHelper.saveAllItems(output, patterns);
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        ContainerHelper.loadAllItems(input, patterns);
    }
}
