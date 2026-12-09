package com.wizardon007.refinedsfp.compat.jei;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;

public record MachineJeiRecipe(
    ItemStack input1,
    ItemStack input2,
    FluidStack fluidInput,
    ItemStack output,
    FluidStack fluidOutput,
    int ticks,
    int rfPerTick
) {
    public int totalRf() {
        return ticks * rfPerTick;
    }

    public double seconds() {
        return ticks / 20.0;
    }
}
