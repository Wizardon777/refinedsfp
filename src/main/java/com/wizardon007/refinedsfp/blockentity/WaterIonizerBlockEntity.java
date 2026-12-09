package com.wizardon007.refinedsfp.blockentity;

import com.wizardon007.refinedsfp.registry.ModBlockEntities;
import com.wizardon007.refinedsfp.registry.ModFluids;
import com.wizardon007.refinedsfp.util.SidedResourceHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.transfer.CombinedResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;

public class WaterIonizerBlockEntity extends BaseMachineBlockEntity {
    private static final int INPUT_COST_MB = 1000;
    private static final int OUTPUT_GAIN_MB = 500;

    private final FluidStacksResourceHandler inputTank = new FluidStacksResourceHandler(1, 10_000) {
        @Override
        public boolean isValid(int index, FluidResource resource) {
            return resource.is(Fluids.WATER);
        }

        @Override
        protected void onContentsChanged(int index, FluidStack previousContents) {
            setChanged();
        }
    };

    private final FluidStacksResourceHandler outputTank = new FluidStacksResourceHandler(1, 10_000) {
        @Override
        public boolean isValid(int index, FluidResource resource) {
            return resource.is(ModFluids.IONIZED_WATER_SOURCE.get());
        }

        @Override
        protected void onContentsChanged(int index, FluidStack previousContents) {
            setChanged();
        }
    };

    public WaterIonizerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.WATER_IONIZER_BE.get(), pos, state);
        this.baseMaxProgress = 200; // 10 seconds
        this.baseEnergyPerTick = 50;
    }

    public FluidStacksResourceHandler getInputTank() {
        return inputTank;
    }

    public FluidStacksResourceHandler getOutputTank() {
        return outputTank;
    }

    @Override
    public ResourceHandler<FluidResource> getExposedFluidHandler(@Nullable Direction s) { return new SidedResourceHandler<>(new CombinedResourceHandler<>(inputTank, outputTank), getWorldSideMode(s), i -> i == 0, i -> i == 1); }

    @Override
    public int getPrimaryFluidAmount() {
        return inputTank.getAmountAsInt(0);
    }

    @Override
    public int getSecondaryFluidAmount() {
        return outputTank.getAmountAsInt(0);
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, WaterIonizerBlockEntity be) {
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
        boolean hasEnoughWater = inputTank.getResource(0).is(Fluids.WATER)
            && inputTank.getAmountAsInt(0) >= INPUT_COST_MB;
        boolean hasOutputSpace = outputTank.getAmountAsInt(0) + OUTPUT_GAIN_MB <= 10_000;
        return hasEnoughWater && hasOutputSpace;
    }

    private void finishProcess() {
        int remainingWater = inputTank.getAmountAsInt(0) - INPUT_COST_MB;
        inputTank.set(0, remainingWater > 0 ? FluidResource.of(Fluids.WATER) : FluidResource.EMPTY, remainingWater);

        int newIonized = outputTank.getAmountAsInt(0) + OUTPUT_GAIN_MB;
        outputTank.set(0, FluidResource.of(ModFluids.IONIZED_WATER_SOURCE.get()), newIonized);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        inputTank.serialize(output.child("InputTank"));
        outputTank.serialize(output.child("OutputTank"));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        input.child("InputTank").ifPresent(inputTank::deserialize);
        input.child("OutputTank").ifPresent(outputTank::deserialize);
    }
}
