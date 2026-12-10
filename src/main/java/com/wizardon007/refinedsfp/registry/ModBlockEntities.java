package com.wizardon007.refinedsfp.registry;

import com.refinedmods.refinedstorage.api.network.impl.node.SimpleNetworkNode;
import com.refinedmods.refinedstorage.api.network.node.NetworkNode;
import com.refinedmods.refinedstorage.common.api.RefinedStorageApi;
import com.refinedmods.refinedstorage.common.api.support.network.InWorldNetworkNodeContainer;
import com.refinedmods.refinedstorage.common.api.support.network.NetworkNodeContainerProvider;
import com.refinedmods.refinedstorage.common.api.support.network.item.NetworkItemPlayerValidator;
import com.refinedmods.refinedstorage.common.content.BlockEntities;
import com.refinedmods.refinedstorage.common.networking.WirelessTransmitterBlockEntity;
import com.refinedmods.refinedstorage.neoforge.api.RefinedStorageNeoForgeApi;
import java.util.Collections;
import java.util.Set;
import java.util.WeakHashMap;
import com.wizardon007.refinedsfp.RefinedSemiconductorFabricationPlant;
import com.wizardon007.refinedsfp.blockentity.ChemicalMechanicalPolisherBlockEntity;
import com.wizardon007.refinedsfp.blockentity.EnrichmentChamberBlockEntity;
import com.wizardon007.refinedsfp.blockentity.GateAndJunctionFormerBlockEntity;
import com.wizardon007.refinedsfp.blockentity.MetallizationPackagerBlockEntity;
import com.wizardon007.refinedsfp.blockentity.MainframePartBlockEntity;
import com.wizardon007.refinedsfp.blockentity.PhotonicCoreBlockEntity;
import com.wizardon007.refinedsfp.blockentity.AdvancedAutocrafterBlockEntity;
import com.wizardon007.refinedsfp.blockentity.QuantumNetworkBridgeBlockEntity;
import com.wizardon007.refinedsfp.blockentity.NetworkPowerMonitorBlockEntity;
import com.wizardon007.refinedsfp.blockentity.StockKeeperBlockEntity;
import com.wizardon007.refinedsfp.blockentity.WaterIonizerBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlockEntities {
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES =
        DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, RefinedSemiconductorFabricationPlant.MODID);

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<ChemicalMechanicalPolisherBlockEntity>> CMP_BE =
        BLOCK_ENTITIES.register("chemical_mechanical_polisher",
            () -> new BlockEntityType<>(ChemicalMechanicalPolisherBlockEntity::new, ModBlocks.CHEMICAL_MECHANICAL_POLISHER.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<WaterIonizerBlockEntity>> WATER_IONIZER_BE =
        BLOCK_ENTITIES.register("water_ionizer",
            () -> new BlockEntityType<>(WaterIonizerBlockEntity::new, ModBlocks.WATER_IONIZER.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<GateAndJunctionFormerBlockEntity>> GATE_FORMER_BE =
        BLOCK_ENTITIES.register("gate_and_junction_former",
            () -> new BlockEntityType<>(GateAndJunctionFormerBlockEntity::new, ModBlocks.GATE_AND_JUNCTION_FORMER.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MetallizationPackagerBlockEntity>> PACKAGER_BE =
        BLOCK_ENTITIES.register("metallization_packager",
            () -> new BlockEntityType<>(MetallizationPackagerBlockEntity::new, ModBlocks.METALLIZATION_PACKAGER.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<EnrichmentChamberBlockEntity>> ENRICHMENT_CHAMBER_BE =
        BLOCK_ENTITIES.register("enrichment_chamber",
            () -> new BlockEntityType<>(EnrichmentChamberBlockEntity::new, ModBlocks.ENRICHMENT_CHAMBER.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<PhotonicCoreBlockEntity>> PHOTONIC_CORE_BE =
        BLOCK_ENTITIES.register("photonic_core",
            () -> new BlockEntityType<>(PhotonicCoreBlockEntity::new, ModBlocks.PHOTONIC_CORE.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<AdvancedAutocrafterBlockEntity>> ADVANCED_AUTOCRAFTER_BE =
        BLOCK_ENTITIES.register("advanced_autocrafter",
            () -> new BlockEntityType<>(AdvancedAutocrafterBlockEntity::new, ModBlocks.ADVANCED_AUTOCRAFTER.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StockKeeperBlockEntity>> STOCK_KEEPER_BE =
        BLOCK_ENTITIES.register("stock_keeper",
            () -> new BlockEntityType<>(StockKeeperBlockEntity::new, ModBlocks.STOCK_KEEPER.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<MainframePartBlockEntity>> MAINFRAME_PART_BE =
        BLOCK_ENTITIES.register("mainframe_part",
            () -> new BlockEntityType<>(MainframePartBlockEntity::new, ModBlocks.MAINFRAME_CASING.get(), ModBlocks.QUARTZ_ENRICHED_GLASS.get(), ModBlocks.NEURAL_CO_PROCESSOR.get()));

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<QuantumNetworkBridgeBlockEntity>> QUANTUM_BRIDGE_BE =
        BLOCK_ENTITIES.register("quantum_network_bridge", () -> new BlockEntityType<>(QuantumNetworkBridgeBlockEntity::new, ModBlocks.QUANTUM_NETWORK_BRIDGE.get()));

    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        var rsNodeCap = RefinedStorageNeoForgeApi.INSTANCE.getNetworkNodeContainerProviderCapability();
        event.registerBlockEntity(rsNodeCap, CMP_BE.get(), (be, side) -> be.getContainerProvider());
        event.registerBlockEntity(rsNodeCap, WATER_IONIZER_BE.get(), (be, side) -> be.getContainerProvider());
        event.registerBlockEntity(rsNodeCap, GATE_FORMER_BE.get(), (be, side) -> be.getContainerProvider());
        event.registerBlockEntity(rsNodeCap, PACKAGER_BE.get(), (be, side) -> be.getContainerProvider());
        event.registerBlockEntity(rsNodeCap, ENRICHMENT_CHAMBER_BE.get(), (be, side) -> be.getContainerProvider());
        event.registerBlockEntity(rsNodeCap, PHOTONIC_CORE_BE.get(), (be, side) -> (be.isFormed() && be.isController()) ? be.getContainerProvider() : null);
        event.registerBlockEntity(rsNodeCap, MAINFRAME_PART_BE.get(), (be, side) -> be.getNetworkProvider());
        event.registerBlockEntity(rsNodeCap, STOCK_KEEPER_BE.get(), (be, side) -> be.getContainerProvider());
        event.registerBlockEntity(rsNodeCap, POWER_MONITOR_BE.get(), (be, side) -> be.getContainerProvider());
        event.registerBlockEntity(rsNodeCap, ADVANCED_AUTOCRAFTER_BE.get(), (be, side) -> be.getContainerProvider());
        event.registerBlockEntity(rsNodeCap, QUANTUM_BRIDGE_BE.get(), (be, side) -> be.getContainerProvider());

        event.registerBlockEntity(Capabilities.Energy.BLOCK, CMP_BE.get(), (be, side) -> be.getEnergyStorage());
        event.registerBlockEntity(Capabilities.Energy.BLOCK, WATER_IONIZER_BE.get(), (be, side) -> be.getEnergyStorage());
        event.registerBlockEntity(Capabilities.Energy.BLOCK, GATE_FORMER_BE.get(), (be, side) -> be.getEnergyStorage());
        event.registerBlockEntity(Capabilities.Energy.BLOCK, PACKAGER_BE.get(), (be, side) -> be.getEnergyStorage());
        event.registerBlockEntity(Capabilities.Energy.BLOCK, ENRICHMENT_CHAMBER_BE.get(), (be, side) -> be.getEnergyStorage());

        event.registerBlockEntity(Capabilities.Item.BLOCK, CMP_BE.get(), (be, side) -> be.getExposedItemHandler(side));
        event.registerBlockEntity(Capabilities.Item.BLOCK, GATE_FORMER_BE.get(), (be, side) -> be.getExposedItemHandler(side));
        event.registerBlockEntity(Capabilities.Item.BLOCK, PACKAGER_BE.get(), (be, side) -> be.getExposedItemHandler(side));
        event.registerBlockEntity(Capabilities.Item.BLOCK, ENRICHMENT_CHAMBER_BE.get(), (be, side) -> be.getExposedItemHandler(side));

        event.registerBlockEntity(Capabilities.Fluid.BLOCK, CMP_BE.get(), (be, side) -> be.getExposedFluidHandler(side));
        event.registerBlockEntity(Capabilities.Fluid.BLOCK, WATER_IONIZER_BE.get(),
            (be, side) -> be.getExposedFluidHandler(side));
    }

    public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<NetworkPowerMonitorBlockEntity>> POWER_MONITOR_BE =
        BLOCK_ENTITIES.register("network_power_monitor",
            () -> new BlockEntityType<>(NetworkPowerMonitorBlockEntity::new, ModBlocks.NETWORK_POWER_MONITOR.get()));

    public static void register(IEventBus eventBus) {
        BLOCK_ENTITIES.register(eventBus);
        eventBus.addListener(ModBlockEntities::registerCapabilities);
    }
}
