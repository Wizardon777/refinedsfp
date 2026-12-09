package com.wizardon007.refinedsfp.registry;

import com.wizardon007.refinedsfp.RefinedSemiconductorFabricationPlant;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.SoundActions;
import net.neoforged.neoforge.fluids.BaseFlowingFluid;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class ModFluids {
    public static final DeferredRegister<FluidType> FLUID_TYPES = DeferredRegister.create(NeoForgeRegistries.FLUID_TYPES, RefinedSemiconductorFabricationPlant.MODID);
    public static final DeferredRegister<Fluid> FLUIDS = DeferredRegister.create(Registries.FLUID, RefinedSemiconductorFabricationPlant.MODID);

    public static final DeferredHolder<FluidType, FluidType> IONIZED_WATER_TYPE = FLUID_TYPES.register("ionized_water", () ->
        new FluidType(FluidType.Properties.create()
            .descriptionId("fluid.refinedsfp.ionized_water")
            .density(1000)
            .viscosity(1000)
            .sound(SoundActions.BUCKET_FILL, SoundEvents.BUCKET_FILL)
            .sound(SoundActions.BUCKET_EMPTY, SoundEvents.BUCKET_EMPTY))
    );

    public static final DeferredHolder<Fluid, FlowingFluid> IONIZED_WATER_SOURCE = FLUIDS.register("ionized_water",
        () -> new BaseFlowingFluid.Source(ModFluids.IONIZED_WATER_PROPERTIES));

    public static final DeferredHolder<Fluid, FlowingFluid> IONIZED_WATER_FLOWING = FLUIDS.register("flowing_ionized_water",
        () -> new BaseFlowingFluid.Flowing(ModFluids.IONIZED_WATER_PROPERTIES));

    public static final DeferredBlock<LiquidBlock> IONIZED_WATER_BLOCK = ModBlocks.BLOCKS.registerBlock(
        "ionized_water",
        props -> new LiquidBlock(IONIZED_WATER_SOURCE.get(), props.mapColor(MapColor.WATER).replaceable().noCollision().strength(100.0F).pushReaction(PushReaction.DESTROY).noLootTable().liquid())
    );

    public static final BaseFlowingFluid.Properties IONIZED_WATER_PROPERTIES = new BaseFlowingFluid.Properties(
        IONIZED_WATER_TYPE, IONIZED_WATER_SOURCE, IONIZED_WATER_FLOWING)
        .bucket(ModItems.IONIZED_WATER_BUCKET)
        .block(IONIZED_WATER_BLOCK);

    public static void register(IEventBus eventBus) {
        FLUID_TYPES.register(eventBus);
        FLUIDS.register(eventBus);
    }
}
