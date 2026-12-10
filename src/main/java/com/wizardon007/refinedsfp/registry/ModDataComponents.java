package com.wizardon007.refinedsfp.registry;

import com.mojang.serialization.Codec;
import com.wizardon007.refinedsfp.RefinedSemiconductorFabricationPlant;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.codec.ByteBufCodecs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.HashMap;
import java.util.Map;

public class ModDataComponents {
    public static final DeferredRegister.DataComponents DATA_COMPONENTS =
        DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, RefinedSemiconductorFabricationPlant.MODID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<Map<String, Integer>>> INPUT_SIDES =
        DATA_COMPONENTS.registerComponentType("input_sides", builder -> builder
            .persistent(Codec.unboundedMap(Codec.STRING, Codec.INT))
            .networkSynchronized(ByteBufCodecs.map(HashMap::new, ByteBufCodecs.STRING_UTF8, ByteBufCodecs.VAR_INT)));

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<String>> QUANTUM_FREQUENCY =
        DATA_COMPONENTS.registerComponentType("quantum_frequency", builder -> builder
            .persistent(Codec.STRING).networkSynchronized(ByteBufCodecs.STRING_UTF8));

    public static void register(IEventBus bus) {
        DATA_COMPONENTS.register(bus);
    }
}
