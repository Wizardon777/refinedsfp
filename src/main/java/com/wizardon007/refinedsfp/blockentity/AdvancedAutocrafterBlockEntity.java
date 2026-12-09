package com.wizardon007.refinedsfp.blockentity;

import com.refinedmods.refinedstorage.api.autocrafting.Pattern;
import com.refinedmods.refinedstorage.api.autocrafting.task.ExternalPatternSink;
import com.refinedmods.refinedstorage.api.autocrafting.task.ExternalPatternSinkDetails;
import com.refinedmods.refinedstorage.api.autocrafting.task.ExternalPatternSinkId;
import com.refinedmods.refinedstorage.api.autocrafting.task.StepBehavior;
import com.refinedmods.refinedstorage.api.core.Action;
import com.refinedmods.refinedstorage.api.network.energy.EnergyNetworkComponent;
import com.refinedmods.refinedstorage.api.network.impl.node.patternprovider.PatternProviderListener;
import com.refinedmods.refinedstorage.api.network.impl.node.patternprovider.PatternProviderNetworkNode;
import com.refinedmods.refinedstorage.api.network.node.NetworkNode;
import com.refinedmods.refinedstorage.api.network.storage.StorageNetworkComponent;
import com.refinedmods.refinedstorage.api.resource.ResourceAmount;
import com.refinedmods.refinedstorage.api.storage.Actor;
import com.refinedmods.refinedstorage.common.api.RefinedStorageApi;
import com.refinedmods.refinedstorage.common.api.autocrafting.Autocrafter;
import com.refinedmods.refinedstorage.api.network.autocrafting.PatternProviderExternalPatternSink;
import com.refinedmods.refinedstorage.common.api.support.network.ConnectionSink;
import com.refinedmods.refinedstorage.common.api.support.network.InWorldNetworkNodeContainer;
import com.refinedmods.refinedstorage.common.api.support.network.NetworkNodeContainerProvider;
import com.refinedmods.refinedstorage.common.support.PlayerAwareBlockEntity;
import com.wizardon007.refinedsfp.block.AdvancedAutocrafterBlock;
import com.wizardon007.refinedsfp.menu.AdvancedAutocrafterMenu;
import com.wizardon007.refinedsfp.registry.ModBlockEntities;
import com.wizardon007.refinedsfp.registry.ModDataComponents;
import com.wizardon007.refinedsfp.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Container;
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
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jetbrains.annotations.Nullable;

import java.util.Collection;
import java.util.List;
import java.util.UUID;

public class AdvancedAutocrafterBlockEntity extends BlockEntity
    implements MenuProvider, StepBehavior, PatternProviderExternalPatternSink, PatternProviderListener, PlayerAwareBlockEntity, Autocrafter {

    public static final int MAX_PATTERNS = 45;
    public static final int MAX_AI_PROCESSORS = 4;
    public static final int SPEED_SLOTS = 3;
    public static final Identifier RS_SPEED_UPGRADE_ID = Identifier.fromNamespaceAndPath("refinedstorage", "speed_upgrade");

    // Output mode: 0 = FACING (default), 1..6 = DOWN, UP, NORTH, SOUTH, WEST, EAST, 7 = ALL SIDES
    public static final int OUT_FACING = 0;
    public static final int OUT_ALL = 7;

    private final PatternProviderNetworkNode patternNode = new PatternProviderNetworkNode(8L, MAX_PATTERNS);
    private final NetworkNodeContainerProvider containerProvider = RefinedStorageApi.INSTANCE.createNetworkNodeContainerProvider();
    private final InWorldNetworkNodeContainer mainContainer;
    private final NonNullList<ItemStack> patterns = NonNullList.withSize(MAX_PATTERNS, ItemStack.EMPTY);

    private final SimpleContainer aiUpgradeContainer = new SimpleContainer(1) {
        @Override public int getMaxStackSize() { return MAX_AI_PROCESSORS; }
        @Override public boolean canPlaceItem(int slot, ItemStack stack) { return stack.is(ModItems.AI_PROCESSOR.get()); }
        @Override public void setChanged() { super.setChanged(); onUpgradesChanged(); }
    };

    private final SimpleContainer speedUpgradeContainer = new SimpleContainer(SPEED_SLOTS) {
        @Override public int getMaxStackSize() { return 1; }
        @Override public boolean canPlaceItem(int slot, ItemStack stack) { return BuiltInRegistries.ITEM.getKey(stack.getItem()).equals(RS_SPEED_UPGRADE_ID); }
        @Override public void setChanged() { super.setChanged(); AdvancedAutocrafterBlockEntity.this.setChanged(); }
    };

    private int outputMode = OUT_FACING;
    private boolean importMode = false;
    private int lockMode = 0; // 0=Never, 1=RedstonePulse, 2=MachineEmpty, 3=AllOutputs, 4=HighRedstone, 5=LowRedstone
    private boolean pulseLocked = false;
    private boolean prevRedstone = false;
    private int priority = 0;
    private boolean visibleToManager = true;
    private @Nullable UUID placedBy;
    private boolean initialized = false;
    private int importTimer = 0;

    private class CrafterNodeContainer implements InWorldNetworkNodeContainer, Autocrafter {
        private final InWorldNetworkNodeContainer delegate;
        CrafterNodeContainer(InWorldNetworkNodeContainer delegate) { this.delegate = delegate; }
        @Override public NetworkNode getNode() { return delegate.getNode(); }
        @Override public Object createKey() { return delegate.createKey(); }
        @Override public int getPriority() { return priority; }
        @Override public BlockState getBlockState() { return delegate.getBlockState(); }
        @Override public boolean isRemoved() { return delegate.isRemoved(); }
        @Override public GlobalPos getPosition() { return delegate.getPosition(); }
        @Override public BlockPos getLocalPosition() { return delegate.getLocalPosition(); }
        @Override public String getName() { return delegate.getName(); }
        @Override public void addOutgoingConnections(ConnectionSink sink) { delegate.addOutgoingConnections(sink); }
        @Override public boolean canAcceptIncomingConnection(Direction dir, BlockState st) { return delegate.canAcceptIncomingConnection(dir, st); }
        @Override public Component getAutocrafterName() { return AdvancedAutocrafterBlockEntity.this.getAutocrafterName(); }
        @Override public Container getPatternContainer() { return AdvancedAutocrafterBlockEntity.this.getPatternContainer(); }
        @Override public boolean isVisibleToTheAutocrafterManager() { return visibleToManager; }
    }

    public AdvancedAutocrafterBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ADVANCED_AUTOCRAFTER_BE.get(), pos, state);
        this.patternNode.setStepBehavior(this);
        this.patternNode.setSink(this);
        this.patternNode.setListener(this);
        this.patternNode.setId(ExternalPatternSinkId.create());
        this.patternNode.setDetailsProvider(() -> new ExternalPatternSinkDetails() {});
        InWorldNetworkNodeContainer raw = RefinedStorageApi.INSTANCE.createNetworkNodeContainer(this, this.patternNode).keyProvider(() -> this).build();
        this.mainContainer = new CrafterNodeContainer(raw);
        this.containerProvider.addContainer(this.mainContainer);
    }
    public static void serverTick(Level level, BlockPos pos, BlockState state, AdvancedAutocrafterBlockEntity be) {
        if (!be.initialized) {
            be.initialized = true;
            RefinedStorageApi.INSTANCE.initializeNetworkNodeContainer(be.mainContainer, level, () -> {});
            be.syncPatternsToNode();
        }
        var net = be.patternNode.getNetwork();
        boolean active = net != null && net.getComponent(EnergyNetworkComponent.class).getStored() > 0;
        if (state.hasProperty(AdvancedAutocrafterBlock.ACTIVE) && state.getValue(AdvancedAutocrafterBlock.ACTIVE) != active) {
            level.setBlock(pos, state.setValue(AdvancedAutocrafterBlock.ACTIVE, active), 3);
        }
        boolean redstone = level.hasNeighborSignal(pos);
        if (redstone && !be.prevRedstone) be.pulseLocked = false;
        be.prevRedstone = redstone;
        be.patternNode.setPriority(be.priority);
        be.patternNode.setActive(active);
        be.patternNode.doWork();

        if (active && be.importMode && level instanceof ServerLevel sl && ++be.importTimer >= 5) {
            be.importTimer = 0;
            be.runImportMode(sl, net.getComponent(StorageNetworkComponent.class));
        }
    }

    public int getAiProcessorCount() {
        ItemStack st = aiUpgradeContainer.getItem(0);
        return st.isEmpty() ? 0 : Math.min(MAX_AI_PROCESSORS, st.getCount());
    }

    public int getUnlockedSlots() { return 9 * (1 + getAiProcessorCount()); }

    public int getSpeedUpgradeCount() {
        int c = 0;
        for (int i = 0; i < SPEED_SLOTS; i++) if (!speedUpgradeContainer.getItem(i).isEmpty()) c++;
        return c;
    }

    public int getOutputMode() { return outputMode; }
    public void cycleOutputMode() { outputMode = (outputMode + 1) % 8; setChanged(); }
    public boolean isImportMode() { return importMode; }
    public void toggleImportMode() { importMode = !importMode; setChanged(); }
    public int getLockMode() { return lockMode; }
    public void cycleLockMode() { lockMode = (lockMode + 1) % 6; pulseLocked = false; setChanged(); }
    public int getPriorityValue() { return priority; }
    public void adjustPriority(int delta) { priority += delta; patternNode.setPriority(priority); setChanged(); }
    public boolean isVisibleInManager() { return visibleToManager; }
    public void toggleVisibleInManager() { visibleToManager = !visibleToManager; setChanged(); }

    public boolean isCrafterLocked() {
        if (level == null) return false;
        return switch (lockMode) {
            case 1 -> pulseLocked;
            case 2 -> !isTargetMachineEmpty();
            case 3 -> !patternNode.getTasks().isEmpty();
            case 4 -> level.hasNeighborSignal(worldPosition);
            case 5 -> !level.hasNeighborSignal(worldPosition);
            default -> false;
        };
    }

    private boolean isTargetMachineEmpty() {
        if (!(level instanceof ServerLevel sl)) return true;
        Direction facing = getBlockState().hasProperty(AdvancedAutocrafterBlock.FACING)
            ? getBlockState().getValue(AdvancedAutocrafterBlock.FACING) : Direction.NORTH;
        BlockPos targetPos = worldPosition.relative(facing);
        Direction opp = facing.getOpposite();
        var ih = sl.getCapability(Capabilities.Item.BLOCK, targetPos, opp);
        if (ih != null) {
            for (int i = 0; i < ih.size(); i++) if (!ih.getResource(i).isEmpty() && ih.getAmountAsInt(i) > 0) return false;
        }
        var fh = sl.getCapability(Capabilities.Fluid.BLOCK, targetPos, opp);
        if (fh != null) {
            for (int i = 0; i < fh.size(); i++) if (!fh.getResource(i).isEmpty() && fh.getAmountAsInt(i) > 0) return false;
        }
        return true;
    }

    public List<Direction> getTargetDirections() {
        if (outputMode == OUT_ALL) return List.of(Direction.values());
        if (outputMode == OUT_FACING) {
            Direction f = getBlockState().hasProperty(AdvancedAutocrafterBlock.FACING)
                ? getBlockState().getValue(AdvancedAutocrafterBlock.FACING) : Direction.NORTH;
            return List.of(f);
        }
        return List.of(Direction.from3DDataValue(outputMode - 1));
    }

    private void runImportMode(ServerLevel sl, StorageNetworkComponent storage) {
        if (storage == null) return;
        for (Direction dir : getTargetDirections()) {
            BlockPos targetPos = worldPosition.relative(dir);
            Direction opp = dir.getOpposite();
            var itemHandler = sl.getCapability(Capabilities.Item.BLOCK, targetPos, opp);
            if (itemHandler != null) {
                for (int i = 0; i < itemHandler.size(); i++) {
                    ItemResource res = itemHandler.getResource(i);
                    int avail = itemHandler.getAmountAsInt(i);
                    if (res.isEmpty() || avail <= 0) continue;
                    var rsKey = new com.refinedmods.refinedstorage.common.support.resource.ItemResource(res.getItem());
                    long inserted = storage.insert(rsKey, Math.min(avail, 64), Action.SIMULATE, Actor.EMPTY);
                    if (inserted > 0) {
                        try (Transaction tx = Transaction.openRoot()) {
                            int extracted = itemHandler.extract(i, res, (int) inserted, tx);
                            if (extracted > 0) { storage.insert(rsKey, extracted, Action.EXECUTE, Actor.EMPTY); tx.commit(); }
                        }
                    }
                }
            }
            var fluidHandler = sl.getCapability(Capabilities.Fluid.BLOCK, targetPos, opp);
            if (fluidHandler != null) {
                for (int i = 0; i < fluidHandler.size(); i++) {
                    FluidResource res = fluidHandler.getResource(i);
                    int avail = fluidHandler.getAmountAsInt(i);
                    if (res.isEmpty() || avail <= 0) continue;
                    var rsKey = new com.refinedmods.refinedstorage.common.support.resource.FluidResource(res.getFluid());
                    long inserted = storage.insert(rsKey, Math.min(avail, 1000), Action.SIMULATE, Actor.EMPTY);
                    if (inserted > 0) {
                        try (Transaction tx = Transaction.openRoot()) {
                            int extracted = fluidHandler.extract(i, res, (int) inserted, tx);
                            if (extracted > 0) { storage.insert(rsKey, extracted, Action.EXECUTE, Actor.EMPTY); tx.commit(); }
                        }
                    }
                }
            }
        }
    }
    private Direction resolveSideForKey(String keyId) {
        Direction facing = getBlockState().hasProperty(AdvancedAutocrafterBlock.FACING)
            ? getBlockState().getValue(AdvancedAutocrafterBlock.FACING) : Direction.NORTH;
        int limit = getUnlockedSlots();
        for (int i = 0; i < limit; i++) {
            ItemStack st = patterns.get(i);
            if (st.isEmpty()) continue;
            var sides = st.get(ModDataComponents.INPUT_SIDES.get());
            if (sides != null && sides.containsKey(keyId)) {
                int s = sides.get(keyId);
                if (s >= 1 && s <= 6) return Direction.from3DDataValue(s - 1);
            }
        }
        return facing;
    }

    @Override
    public ExternalPatternSink.Result insertAll(Collection<ResourceAmount> resources, Action action) {
        if (!(level instanceof ServerLevel sl)) return ExternalPatternSink.Result.REJECTED;
        if (isCrafterLocked()) return ExternalPatternSink.Result.LOCKED;
        Direction facing = getBlockState().hasProperty(AdvancedAutocrafterBlock.FACING)
            ? getBlockState().getValue(AdvancedAutocrafterBlock.FACING) : Direction.NORTH;
        BlockPos machinePos = worldPosition.relative(facing);
        int totalTypes = resources.size(), deliveredTypes = 0;
        try (Transaction tx = Transaction.openRoot()) {
            for (ResourceAmount ra : resources) {
                long remaining = ra.amount();
                if (ra.resource() instanceof com.refinedmods.refinedstorage.common.support.resource.ItemResource ir) {
                    String keyId = BuiltInRegistries.ITEM.getKey(ir.item()).toString();
                    Direction insertFace = resolveSideForKey(keyId);
                    var h = sl.getCapability(Capabilities.Item.BLOCK, machinePos, insertFace);
                    if (h != null) remaining -= h.insert(ItemResource.of(ir.item()), (int) Math.min(Integer.MAX_VALUE, remaining), tx);
                } else if (ra.resource() instanceof com.refinedmods.refinedstorage.common.support.resource.FluidResource fr) {
                    String keyId = BuiltInRegistries.FLUID.getKey(fr.fluid()).toString();
                    Direction insertFace = resolveSideForKey(keyId);
                    var h = sl.getCapability(Capabilities.Fluid.BLOCK, machinePos, insertFace);
                    if (h != null) remaining -= h.insert(FluidResource.of(fr.fluid()), (int) Math.min(Integer.MAX_VALUE, remaining), tx);
                }
                if (remaining == 0) deliveredTypes++;
            }
            if (action == Action.EXECUTE && deliveredTypes > 0) {
                tx.commit();
                if (deliveredTypes == totalTypes && lockMode == 1) pulseLocked = true;
            }
        }
        return deliveredTypes == totalTypes ? ExternalPatternSink.Result.ACCEPTED : ExternalPatternSink.Result.REJECTED;
    }

    public void onUpgradesChanged() {
        if (level != null && !level.isClientSide()) {
            int limit = getUnlockedSlots();
            for (int i = limit; i < MAX_PATTERNS; i++) {
                if (!patterns.get(i).isEmpty()) {
                    Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), patterns.get(i));
                    patterns.set(i, ItemStack.EMPTY);
                }
            }
            syncPatternsToNode();
            setChanged();
        }
    }

    public void syncPatternsToNode() {
        if (level == null || level.isClientSide()) return;
        int limit = getUnlockedSlots();
        for (int i = 0; i < MAX_PATTERNS; i++) {
            ItemStack st = (i < limit) ? patterns.get(i) : ItemStack.EMPTY;
            patternNode.tryUpdatePattern(i, st.isEmpty() ? null : RefinedStorageApi.INSTANCE.getPattern(st, level).orElse(null));
        }
        setChanged();
    }

    public void dropContents(Level lvl, BlockPos pos) {
        for (int i = 0; i < MAX_PATTERNS; i++) {
            if (!patterns.get(i).isEmpty()) { Containers.dropItemStack(lvl, pos.getX(), pos.getY(), pos.getZ(), patterns.get(i)); patterns.set(i, ItemStack.EMPTY); }
        }
        Containers.dropContents(lvl, pos, aiUpgradeContainer);
        Containers.dropContents(lvl, pos, speedUpgradeContainer);
    }

    @Override public void setRemoved() { if (level != null && !level.isClientSide()) RefinedStorageApi.INSTANCE.removeNetworkNodeContainer(mainContainer, level); super.setRemoved(); }
    @Override public boolean canStep(Pattern pattern) { return true; }
    @Override public int getSteps(Pattern pattern) { return 2 + getSpeedUpgradeCount(); }
    @Override public void receivedExternalIteration() { if (lockMode == 1) pulseLocked = true; }
    @Override public void setPlacedBy(UUID playerId) { this.placedBy = playerId; setChanged(); }
    @Override
    public Component getAutocrafterName() {
        if (level != null) {
            Direction facing = getBlockState().hasProperty(AdvancedAutocrafterBlock.FACING)
                ? getBlockState().getValue(AdvancedAutocrafterBlock.FACING) : Direction.NORTH;
            BlockPos targetPos = worldPosition.relative(facing);
            BlockEntity targetBe = level.getBlockEntity(targetPos);
            if (targetBe instanceof MenuProvider mp) return mp.getDisplayName();
            var targetState = level.getBlockState(targetPos);
            if (!targetState.isAir()) return targetState.getBlock().getName();
        }
        return Component.translatable("container.refinedsfp.advanced_autocrafter");
    }
    @Override public boolean isVisibleToTheAutocrafterManager() { return visibleToManager; }
    @Override public BlockPos getLocalPosition() { return worldPosition; }
    public NetworkNodeContainerProvider getContainerProvider() { return containerProvider; }
    public SimpleContainer getAiUpgradeContainer() { return aiUpgradeContainer; }
    public SimpleContainer getSpeedUpgradeContainer() { return speedUpgradeContainer; }

    @Override
    public Container getPatternContainer() {
        return new Container() {
            @Override public int getContainerSize() { return getUnlockedSlots(); }
            @Override public boolean isEmpty() { for (int i = 0; i < getUnlockedSlots(); i++) if (!patterns.get(i).isEmpty()) return false; return true; }
            @Override public ItemStack getItem(int slot) { return (slot >= 0 && slot < getUnlockedSlots()) ? patterns.get(slot) : ItemStack.EMPTY; }
            @Override public ItemStack removeItem(int slot, int amount) {
                if (slot < 0 || slot >= getUnlockedSlots() || patterns.get(slot).isEmpty()) return ItemStack.EMPTY;
                ItemStack res = patterns.get(slot).split(amount); syncPatternsToNode(); return res;
            }
            @Override public ItemStack removeItemNoUpdate(int slot) {
                if (slot < 0 || slot >= getUnlockedSlots()) return ItemStack.EMPTY;
                ItemStack res = patterns.get(slot); patterns.set(slot, ItemStack.EMPTY); return res;
            }
            @Override public void setItem(int slot, ItemStack stack) { if (slot >= 0 && slot < getUnlockedSlots()) { patterns.set(slot, stack); syncPatternsToNode(); } }
            @Override public void setChanged() { AdvancedAutocrafterBlockEntity.this.setChanged(); }
            @Override public boolean stillValid(Player p) { return true; }
            @Override public void clearContent() { patterns.clear(); syncPatternsToNode(); }
        };
    }

    @Override public Component getDisplayName() { return getAutocrafterName(); }
    @Nullable @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) { return new AdvancedAutocrafterMenu(id, inv, this); }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        output.putInt("OutputMode", outputMode);
        output.putBoolean("ImportMode", importMode);
        output.putInt("LockMode", lockMode);
        output.putBoolean("PulseLocked", pulseLocked);
        output.putInt("Priority", priority);
        output.putBoolean("VisibleToManager", visibleToManager);
        if (!aiUpgradeContainer.getItem(0).isEmpty()) output.store("AiUpgrade", ItemStack.CODEC, aiUpgradeContainer.getItem(0));
        for (int i = 0; i < SPEED_SLOTS; i++) if (!speedUpgradeContainer.getItem(i).isEmpty()) output.store("Speed" + i, ItemStack.CODEC, speedUpgradeContainer.getItem(i));
        for (int i = 0; i < MAX_PATTERNS; i++) if (!patterns.get(i).isEmpty()) output.store("Pattern" + i, ItemStack.CODEC, patterns.get(i));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        outputMode = input.getIntOr("OutputMode", OUT_FACING);
        importMode = input.getBooleanOr("ImportMode", false);
        lockMode = input.getIntOr("LockMode", 0);
        pulseLocked = input.getBooleanOr("PulseLocked", false);
        priority = input.getIntOr("Priority", 0);
        visibleToManager = input.getBooleanOr("VisibleToManager", true);
        aiUpgradeContainer.setItem(0, input.read("AiUpgrade", ItemStack.CODEC).orElse(ItemStack.EMPTY));
        for (int i = 0; i < SPEED_SLOTS; i++) speedUpgradeContainer.setItem(i, input.read("Speed" + i, ItemStack.CODEC).orElse(ItemStack.EMPTY));
        for (int i = 0; i < MAX_PATTERNS; i++) patterns.set(i, input.read("Pattern" + i, ItemStack.CODEC).orElse(ItemStack.EMPTY));
    }
}
