package com.wizardon007.refinedsfp.blockentity;

import com.refinedmods.refinedstorage.api.network.Network;
import com.refinedmods.refinedstorage.api.network.energy.EnergyNetworkComponent;
import com.refinedmods.refinedstorage.api.network.impl.node.SimpleNetworkNode;
import com.refinedmods.refinedstorage.common.api.support.network.AbstractNetworkNodeContainerBlockEntity;
import com.wizardon007.refinedsfp.block.MachineBlock;
import com.wizardon007.refinedsfp.menu.MachineMenu;
import com.wizardon007.refinedsfp.util.SideMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.energy.SimpleEnergyHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;

public abstract class BaseMachineBlockEntity extends AbstractNetworkNodeContainerBlockEntity<SimpleNetworkNode> implements MenuProvider {
    public static final Identifier RS_SPEED_UPGRADE_ID = Identifier.fromNamespaceAndPath("refinedstorage", "speed_upgrade");

    protected final SimpleEnergyHandler energyStorage = new SimpleEnergyHandler(15_000, 1_000, 0) {
        @Override
        protected void onEnergyChanged(int previousAmount) { setChanged(); }
    };

    protected final ItemStacksResourceHandler upgradeHandler = new ItemStacksResourceHandler(4) {
        @Override
        public boolean isValid(int index, ItemResource resource) {
            Item speedUpgrade = BuiltInRegistries.ITEM.getValue(RS_SPEED_UPGRADE_ID);
            return speedUpgrade != null && resource.is(speedUpgrade);
        }

        @Override
        protected int getCapacity(int index, ItemResource resource) { return 1; }

        @Override
        protected void onContentsChanged(int index, ItemStack previousContents) { setChanged(); }
    };

    protected int progress = 0;
    protected int baseMaxProgress = 200;
    protected int baseEnergyPerTick = 40;

    protected final SideMode[] sideModes = new SideMode[6];
    protected boolean autoInput = false;
    protected boolean autoOutput = false;
    private int ioCooldown = 0;

    protected final ContainerData data = new ContainerData() {
        @Override
        public int get(int index) {
            if (index >= 6 && index <= 11) return sideModes[index - 6].ordinal();
            return switch (index) {
                case 0 -> getDisplayedEnergy();
                case 1 -> getDisplayedMaxEnergy();
                case 2 -> progress;
                case 3 -> getEffectiveMaxProgress();
                case 4 -> getPrimaryFluidAmount();
                case 5 -> getSecondaryFluidAmount();
                case 12 -> autoInput ? 1 : 0;
                case 13 -> autoOutput ? 1 : 0;
                default -> 0;
            };
        }

        @Override
        public void set(int index, int value) {
            if (index >= 6 && index <= 11) { sideModes[index - 6] = SideMode.byId(value); return; }
            switch (index) {
                case 0 -> energyStorage.set(value);
                case 2 -> progress = value;
                case 12 -> autoInput = (value != 0);
                case 13 -> autoOutput = (value != 0);
            }
        }

        @Override
        public int getCount() { return 14; }
    };

    public BaseMachineBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state, new SimpleNetworkNode(0L));
        Arrays.fill(sideModes, SideMode.NONE);
    }

    public SideMode getRelativeSideMode(int relIndex) {
        return (relIndex >= 0 && relIndex < 6) ? sideModes[relIndex] : SideMode.NONE;
    }

    public SideMode getWorldSideMode(Direction worldSide) {
        if (worldSide == null) return SideMode.BOTH;
        Direction facing = getBlockState().hasProperty(MachineBlock.FACING) ? getBlockState().getValue(MachineBlock.FACING) : Direction.NORTH;
        return getRelativeSideMode(SideMode.toRelativeIndex(worldSide, facing));
    }

    public void cycleRelativeSideMode(int relIndex) {
        if (relIndex >= 0 && relIndex < 6) { sideModes[relIndex] = sideModes[relIndex].next(); setChanged(); }
    }

    public boolean isAutoInput() { return autoInput; }
    public boolean isAutoOutput() { return autoOutput; }
    public void toggleAutoInput() { autoInput = !autoInput; setChanged(); }
    public void toggleAutoOutput() { autoOutput = !autoOutput; setChanged(); }
    @Nullable
    private EnergyNetworkComponent getRsEnergyComponent() {
        if (level != null && !level.isClientSide() && mainNetworkNode.getNetwork() == null) {
            containers.initialize(level, this::containerInitialized);
        }
        Network network = mainNetworkNode.getNetwork();
        return network != null ? network.getComponent(EnergyNetworkComponent.class) : null;
    }

    private int getDisplayedEnergy() {
        return (int) energyStorage.getAmountAsLong();
    }

    private int getDisplayedMaxEnergy() {
        return (int) energyStorage.getCapacityAsLong();
    }

    public ContainerData getContainerData() { return data; }
    public int getPrimaryFluidAmount() { return 0; }
    public int getSecondaryFluidAmount() { return 0; }
    public ItemStacksResourceHandler getMachineItems() { return null; }
    public ResourceHandler<ItemResource> getExposedItemHandler(@Nullable Direction side) { return null; }
    public ResourceHandler<FluidResource> getExposedFluidHandler(@Nullable Direction side) { return null; }
    public SimpleEnergyHandler getEnergyStorage() { return energyStorage; }
    public ItemStacksResourceHandler getUpgradeHandler() { return upgradeHandler; }

    public int getSpeedUpgradeCount() {
        int count = 0;
        for (int i = 0; i < upgradeHandler.size(); i++) if (!upgradeHandler.getResource(i).isEmpty()) count++;
        return Math.min(4, count);
    }

    public int getEffectiveMaxProgress() {
        double mult = switch (getSpeedUpgradeCount()) { case 1 -> 0.80; case 2 -> 0.625; case 3 -> 0.50; case 4 -> 0.40; default -> 1.0; };
        return Math.max(1, (int) Math.round(baseMaxProgress * mult));
    }

    public int getEffectiveEnergyPerTick() {
        return (int) Math.round(baseEnergyPerTick * (1.0 + 0.5 * getSpeedUpgradeCount()));
    }

    protected boolean consumeEnergyForTick() {
        int cost = getEffectiveEnergyPerTick();
        if (energyStorage.getAmountAsLong() >= cost) {
            energyStorage.set((int) (energyStorage.getAmountAsLong() - cost));
            mainNetworkNode.setActive(true);
            return true;
        }
        mainNetworkNode.setActive(false);
        return false;
    }

    private static <T extends net.neoforged.neoforge.transfer.resource.Resource> void transferDirect(
            ResourceHandler<T> from, ResourceHandler<T> to, int maxAmount, Transaction tx) {
        for (int i = 0; i < from.size(); i++) {
            T res = from.getResource(i);
            int avail = from.getAmountAsInt(i);
            if (res.isEmpty() || avail <= 0) continue;
            int canInsert;
            try (Transaction sim = Transaction.open(tx)) {
                int ext = from.extract(i, res, Math.min(avail, maxAmount), sim);
                canInsert = ext > 0 ? to.insert(res, ext, sim) : 0;
            }
            if (canInsert > 0) {
                int moved = from.extract(i, res, canInsert, tx);
                to.insert(res, moved, tx);
                return;
            }
        }
    }

    public void tickAutoIO() {
        if (level != null && !level.isClientSide()) {
            EnergyNetworkComponent rsEnergy = getRsEnergyComponent();
            int stored = (int) energyStorage.getAmountAsLong();
            int cap = (int) energyStorage.getCapacityAsLong();
            if (rsEnergy != null && stored < cap && rsEnergy.getStored() > 0) {
                int toPull = Math.min(1_000, cap - stored);
                long pulled = rsEnergy.extract(toPull);
                if (pulled > 0) energyStorage.set(stored + (int) pulled);
            }
        }
        if (level instanceof ServerLevel sl && getBlockState().hasProperty(MachineBlock.POWERED)) {
            EnergyNetworkComponent netEnergy = getRsEnergyComponent();
            boolean hasPower = getDisplayedEnergy() > 0 || (netEnergy != null && netEnergy.getStored() > 0);
            if (getBlockState().getValue(MachineBlock.POWERED) != hasPower) {
                sl.setBlock(worldPosition, getBlockState().setValue(MachineBlock.POWERED, hasPower), 3);
            }
        }
        if (!(level instanceof ServerLevel serverLevel) || (!autoInput && !autoOutput) || ++ioCooldown < 10) return;
        ioCooldown = 0;
        Direction facing = getBlockState().hasProperty(MachineBlock.FACING) ? getBlockState().getValue(MachineBlock.FACING) : Direction.NORTH;

        for (int rel = 0; rel < 6; rel++) {
            SideMode mode = sideModes[rel];
            if (mode == SideMode.NONE) continue;
            Direction dir = SideMode.toWorldDirection(rel, facing);
            BlockPos neighborPos = worldPosition.relative(dir);
            Direction opp = dir.getOpposite();

            try (Transaction tx = Transaction.openRoot()) {
                if (autoInput && mode.allowsInput()) {
                    var selfItems = getExposedItemHandler(dir);
                    var nbrItems = serverLevel.getCapability(Capabilities.Item.BLOCK, neighborPos, opp);
                    if (selfItems != null && nbrItems != null) transferDirect(nbrItems, selfItems, 16, tx);

                    var selfFluids = getExposedFluidHandler(dir);
                    var nbrFluids = serverLevel.getCapability(Capabilities.Fluid.BLOCK, neighborPos, opp);
                    if (selfFluids != null && nbrFluids != null) transferDirect(nbrFluids, selfFluids, 1000, tx);
                }
                if (autoOutput && mode.allowsOutput()) {
                    var selfItems = getExposedItemHandler(dir);
                    var nbrItems = serverLevel.getCapability(Capabilities.Item.BLOCK, neighborPos, opp);
                    if (selfItems != null && nbrItems != null) transferDirect(selfItems, nbrItems, 16, tx);

                    var selfFluids = getExposedFluidHandler(dir);
                    var nbrFluids = serverLevel.getCapability(Capabilities.Fluid.BLOCK, neighborPos, opp);
                    if (selfFluids != null && nbrFluids != null) transferDirect(selfFluids, nbrFluids, 1000, tx);
                }
                tx.commit();
            }
        }
    }

    public void dropContents(Level level, BlockPos pos) {
        ItemStacksResourceHandler items = getMachineItems();
        if (items != null) {
            for (int i = 0; i < items.size(); i++) {
                int amt = items.getAmountAsInt(i);
                if (amt > 0 && !items.getResource(i).isEmpty()) { Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), items.getResource(i).toStack(amt)); items.set(i, ItemResource.EMPTY, 0); }
            }
        }
        for (int i = 0; i < upgradeHandler.size(); i++) {
            int amt = upgradeHandler.getAmountAsInt(i);
            if (amt > 0 && !upgradeHandler.getResource(i).isEmpty()) { Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), upgradeHandler.getResource(i).toStack(amt)); upgradeHandler.set(i, ItemResource.EMPTY, 0); }
        }
    }

    @Override
    public Component getDisplayName() { return getBlockState().getBlock().getName(); }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, Inventory playerInv, Player player) { return new MachineMenu(containerId, playerInv, this, this.data); }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        energyStorage.serialize(output.child("Energy"));
        upgradeHandler.serialize(output.child("Upgrades"));
        output.putInt("Progress", progress);
        output.putBoolean("AutoInput", autoInput);
        output.putBoolean("AutoOutput", autoOutput);
        for (int i = 0; i < 6; i++) output.putInt("SideMode" + i, sideModes[i].ordinal());
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        input.child("Energy").ifPresent(energyStorage::deserialize);
        input.child("Upgrades").ifPresent(upgradeHandler::deserialize);
        progress = input.getIntOr("Progress", 0);
        autoInput = input.getBooleanOr("AutoInput", false);
        autoOutput = input.getBooleanOr("AutoOutput", false);
        for (int i = 0; i < 6; i++) sideModes[i] = SideMode.byId(input.getIntOr("SideMode" + i, 0));
    }
}
