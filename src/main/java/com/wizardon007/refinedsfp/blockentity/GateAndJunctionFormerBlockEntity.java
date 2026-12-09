package com.wizardon007.refinedsfp.blockentity;

import com.wizardon007.refinedsfp.registry.ModBlockEntities;
import com.wizardon007.refinedsfp.registry.ModItems;
import com.wizardon007.refinedsfp.util.SidedResourceHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.transfer.ResourceHandler;
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;

public class GateAndJunctionFormerBlockEntity extends BaseMachineBlockEntity {
    // Slot 0: Silicon Wafer, Slot 1: Copper Ingot, Slot 2: Binned Wafer
    private final ItemStacksResourceHandler itemHandler = new ItemStacksResourceHandler(3) {
        @Override
        public boolean isValid(int index, ItemResource resource) {
            return switch (index) {
                case 0 -> resource.is(ModItems.SILICON_WAFER.get());
                case 1 -> resource.is(Items.COPPER_INGOT);
                default -> false;
            };
        }

        @Override
        protected void onContentsChanged(int index, ItemStack previousContents) {
            setChanged();
        }
    };

    public GateAndJunctionFormerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GATE_FORMER_BE.get(), pos, state);
        this.baseMaxProgress = 160; // 8 seconds
        this.baseEnergyPerTick = 50;
    }

    public ItemStacksResourceHandler getItemHandler() {
        return itemHandler;
    }

    @Override
    public ResourceHandler<ItemResource> getExposedItemHandler(@Nullable Direction s) { return new SidedResourceHandler<>(itemHandler, getWorldSideMode(s), i -> i < 2, i -> i == 2); }
    @Override
    public ItemStacksResourceHandler getMachineItems() {
        return itemHandler;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, GateAndJunctionFormerBlockEntity be) {
        be.tickAutoIO();
        if (!be.canProcess()) {
            if (be.progress > 0) {
                be.progress = 0;
                be.setChanged();
            }
            return;
        }

        if (be.consumeEnergyForTick()) {
            be.progress++;
            if (be.progress >= be.getEffectiveMaxProgress()) {
                be.finishProcess();
                be.progress = 0;
            }
            be.setChanged();
        }
    }

    private boolean canProcess() {
        boolean hasInputs = itemHandler.getResource(0).is(ModItems.SILICON_WAFER.get())
            && itemHandler.getAmountAsInt(0) >= 1
            && itemHandler.getResource(1).is(Items.COPPER_INGOT)
            && itemHandler.getAmountAsInt(1) >= 1;

        if (!hasInputs) return false;

        ItemResource currentOut = itemHandler.getResource(2);
        int currentAmt = itemHandler.getAmountAsInt(2);
        return currentOut.isEmpty() || (currentOut.is(ModItems.BINNED_WAFER.get()) && currentAmt + 1 <= 64);
    }

    private void finishProcess() {
        int remWafer = itemHandler.getAmountAsInt(0) - 1;
        itemHandler.set(0, remWafer > 0 ? ItemResource.of(ModItems.SILICON_WAFER.get()) : ItemResource.EMPTY, remWafer);

        int remCopper = itemHandler.getAmountAsInt(1) - 1;
        itemHandler.set(1, remCopper > 0 ? ItemResource.of(Items.COPPER_INGOT) : ItemResource.EMPTY, remCopper);

        int newOutCount = itemHandler.getAmountAsInt(2) + 1;
        itemHandler.set(2, ItemResource.of(ModItems.BINNED_WAFER.get()), newOutCount);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        itemHandler.serialize(output.child("Items"));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        input.child("Items").ifPresent(itemHandler::deserialize);
    }
}
