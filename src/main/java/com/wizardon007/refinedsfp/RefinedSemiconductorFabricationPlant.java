package com.wizardon007.refinedsfp;

import org.slf4j.Logger;
import com.mojang.logging.LogUtils;
import com.wizardon007.refinedsfp.registry.ModBlockEntities;
import com.wizardon007.refinedsfp.registry.ModBlocks;
import com.wizardon007.refinedsfp.registry.ModCreativeTabs;
import com.wizardon007.refinedsfp.registry.ModFluids;
import com.wizardon007.refinedsfp.item.QuantumRangeUpgradeItem;
import com.wizardon007.refinedsfp.util.ControllerBufferEnforcer;
import com.wizardon007.refinedsfp.registry.ModItems;
import com.wizardon007.refinedsfp.network.ModNetworking;
import com.wizardon007.refinedsfp.network.SetPatternInputSidesPayload;
import com.wizardon007.refinedsfp.registry.ModDataComponents;
import com.wizardon007.refinedsfp.registry.ModMenus;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import com.refinedmods.refinedstorage.common.api.RefinedStorageApi;
import com.refinedmods.refinedstorage.common.upgrade.UpgradeDestinations;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod(RefinedSemiconductorFabricationPlant.MODID)
public class RefinedSemiconductorFabricationPlant {
    public static final String MODID = "refinedsfp";
    public static final Logger LOGGER = LogUtils.getLogger();

    public RefinedSemiconductorFabricationPlant(IEventBus modEventBus, ModContainer modContainer) {
        ModItems.register(modEventBus);
        ModBlocks.register(modEventBus);
        ModFluids.register(modEventBus);
        ModBlockEntities.register(modEventBus);
        ModMenus.register(modEventBus);
        ModDataComponents.register(modEventBus);
        modEventBus.addListener((RegisterPayloadHandlersEvent event) -> {
            event.registrar(MODID).playToServer(SetPatternInputSidesPayload.TYPE, SetPatternInputSidesPayload.STREAM_CODEC, SetPatternInputSidesPayload::handle);
        });
        ModNetworking.register(modEventBus);
        ModCreativeTabs.register(modEventBus);
        QuantumRangeUpgradeItem.registerEvents();
        ControllerBufferEnforcer.register();
        modEventBus.addListener((FMLCommonSetupEvent event) -> event.enqueueWork(() -> {
            ControllerBufferEnforcer.enforceConfig();
            RefinedStorageApi.INSTANCE.getUpgradeRegistry()
                .forDestination(UpgradeDestinations.WIRELESS_TRANSMITTER)
                .add(ModItems.QUANTUM_RANGE_UPGRADE.get(), 1);
            RefinedStorageApi.INSTANCE.addWirelessTransmitterRangeModifier((state, range) ->
                state.has(ModItems.QUANTUM_RANGE_UPGRADE.get()) ? Integer.MAX_VALUE : range);
        }));
    }
}
