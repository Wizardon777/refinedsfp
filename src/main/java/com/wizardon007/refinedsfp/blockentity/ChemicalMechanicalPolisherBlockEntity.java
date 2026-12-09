package com.wizardon007.refinedsfp.blockentity;

import com.wizardon007.refinedsfp.registry.ModBlockEntities;
import com.wizardon007.refinedsfp.registry.ModFluids;
import com.wizardon007.refinedsfp.registry.ModItems;
import com.wizardon007.refinedsfp.util.SidedResourceHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.transfer.ResourceHandler;
import org.jetbrains.annotations.Nullable;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidStacksResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;

public class ChemicalMechanicalPolisherBlockEntity extends BaseMachineBlockEntity {
    private static final int IONIZED_WATER_COST_MB = 250;

    // Slot 0: Diamond Saw, Slot 1: Ingot / Binned Wafer, Slot 2: Output
    private final ItemStacksResourceHandler itemHandler = new ItemStacksResourceHandler(3) {
        @Override
        public boolean isValid(int index, ItemResource resource) {
            return switch (index) {
                case 0 -> resource.is(ModItems.DIAMOND_SAW.get());
                case 1 -> resource.is(ModItems.MONOCRYSTALLINE_CRYSTAL_INGOT.get())
                       || resource.is(ModItems.BINNED_WAFER.get());
                default -> false;
            };
        }

        @Override
        protected void onContentsChanged(int index, ItemStack previousContents) {
            setChanged();
        }
    };

    private final FluidStacksResourceHandler fluidTank = new FluidStacksResourceHandler(1, 10_000) {
        @Override
        public boolean isValid(int index, FluidResource resource) {
            return resource.is(ModFluids.IONIZED_WATER_SOURCE.get());
        }

        @Override
        protected void onContentsChanged(int index, FluidStack previousContents) {
            setChanged();
        }
    };

    public ChemicalMechanicalPolisherBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.CMP_BE.get(), pos, state);
        this.baseMaxProgress = 160; // 8 seconds
        this.baseEnergyPerTick = 60;
    }

    public ItemStacksResourceHandler getItemHandler() {
        return itemHandler;
    }

    public FluidStacksResourceHandler getFluidTank() {
        return fluidTank;
    }

    @Override
    public ResourceHandler<ItemResource> getExposedItemHandler(@Nullable Direction s) { return new SidedResourceHandler<>(itemHandler, getWorldSideMode(s), i -> i < 2, i -> i == 2); }
    @Override
    public ItemStacksResourceHandler getMachineItems() {
        return itemHandler;
    }

    @Override
    public ResourceHandler<FluidResource> getExposedFluidHandler(@Nullable Direction s) { return new SidedResourceHandler<>(fluidTank, getWorldSideMode(s), i -> i == 0, i -> false); }

    @Override
    public int getPrimaryFluidAmount() {
        return fluidTank.getAmountAsInt(0);
    }

    private static void damageDiamondSaw(ChemicalMechanicalPolisherBlockEntity be) {
        ItemResource sawRes = be.itemHandler.getResource(0);
        if (!sawRes.isEmpty()) {
            ItemStack sawStack = sawRes.toStack(1);
            int nextDamage = sawStack.getDamageValue() + 1;
            if (nextDamage >= sawStack.getMaxDamage()) {
                be.itemHandler.set(0, ItemResource.EMPTY, 0);
            } else {
                sawStack.setDamageValue(nextDamage);
                be.itemHandler.set(0, ItemResource.of(sawStack), 1);
            }
        }
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, ChemicalMechanicalPolisherBlockEntity be) {
        be.tickAutoIO();
        ItemStack result = be.getRecipeResult();
        if (result.isEmpty() || !be.canAcceptOutput(result)) {
            if (be.progress > 0) {
                be.progress = 0;
                be.setChanged();
            }
            return;
        }

        if (be.consumeEnergyForTick()) {
            be.progress++;
            if (be.progress >= be.getEffectiveMaxProgress()) {
                be.finishProcess(result);
                be.progress = 0;
            }
            be.setChanged();
        }
    }

    private ItemStack getRecipeResult() {
        ItemResource saw = itemHandler.getResource(0);
        ItemResource input = itemHandler.getResource(1);

        if (!saw.is(ModItems.DIAMOND_SAW.get()) || itemHandler.getAmountAsInt(0) < 1 || itemHandler.getAmountAsInt(1) < 1) {
            return ItemStack.EMPTY;
        }

        if (input.is(ModItems.MONOCRYSTALLINE_CRYSTAL_INGOT.get())) {
            boolean hasFluid = fluidTank.getResource(0).is(ModFluids.IONIZED_WATER_SOURCE.get())
                && fluidTank.getAmountAsInt(0) >= IONIZED_WATER_COST_MB;
            return hasFluid ? new ItemStack(ModItems.SILICON_WAFER.get(), 2) : ItemStack.EMPTY;
        }

        if (input.is(ModItems.BINNED_WAFER.get())) {
            return new ItemStack(ModItems.PROCESSOR_DIE.get(), 2);
        }

        return ItemStack.EMPTY;
    }

    private boolean canAcceptOutput(ItemStack result) {
        ItemResource currentOut = itemHandler.getResource(2);
        int currentAmt = itemHandler.getAmountAsInt(2);
        if (currentOut.isEmpty()) return true;
        if (!currentOut.is(result.getItem())) return false;
        return currentAmt + result.getCount() <= result.getMaxStackSize();
    }

    private void finishProcess(ItemStack result) {
        boolean isIngotPolish = itemHandler.getResource(1).is(ModItems.MONOCRYSTALLINE_CRYSTAL_INGOT.get());

        // Consume 1 input item
        int remIn = itemHandler.getAmountAsInt(1) - 1;
        itemHandler.set(1, remIn > 0 ? itemHandler.getResource(1) : ItemResource.EMPTY, remIn);

        // Consume 250mB Ionized Water if polishing an ingot into wafers
        if (isIngotPolish) {
            int remFluid = fluidTank.getAmountAsInt(0) - IONIZED_WATER_COST_MB;
            fluidTank.set(0, remFluid > 0 ? FluidResource.of(ModFluids.IONIZED_WATER_SOURCE.get()) : FluidResource.EMPTY, remFluid);
        }

        // Damage Diamond Saw by 1 durability
        ItemStack sawStack = itemHandler.getResource(0).toStack(1);
        int nextDamage = sawStack.getDamageValue() + 1;
        if (nextDamage >= sawStack.getMaxDamage()) {
            itemHandler.set(0, ItemResource.EMPTY, 0);
        } else {
            sawStack.setDamageValue(nextDamage);
            itemHandler.set(0, ItemResource.of(sawStack), 1);
        }

        // Output 2x Silicon Wafer or 2x Processor Die
        int newOutCount = itemHandler.getAmountAsInt(2) + result.getCount();
        itemHandler.set(2, ItemResource.of(result), newOutCount);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        itemHandler.serialize(output.child("Items"));
        fluidTank.serialize(output.child("FluidTank"));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        input.child("Items").ifPresent(itemHandler::deserialize);
        input.child("FluidTank").ifPresent(fluidTank::deserialize);
    }
}
