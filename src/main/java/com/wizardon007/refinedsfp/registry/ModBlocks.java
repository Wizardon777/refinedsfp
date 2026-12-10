package com.wizardon007.refinedsfp.registry;

import com.wizardon007.refinedsfp.RefinedSemiconductorFabricationPlant;
import com.wizardon007.refinedsfp.block.MachineBlock;
import com.wizardon007.refinedsfp.block.MainframePartBlock;
import com.wizardon007.refinedsfp.block.PhotonicCoreBlock;
import com.wizardon007.refinedsfp.block.AdvancedAutocrafterBlock;
import com.wizardon007.refinedsfp.block.QuantumNetworkBridgeBlock;
import com.wizardon007.refinedsfp.block.NetworkPowerMonitorBlock;
import com.wizardon007.refinedsfp.block.StockKeeperBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(RefinedSemiconductorFabricationPlant.MODID);

    public static final DeferredBlock<Block> CHEMICAL_MECHANICAL_POLISHER = registerMachine("chemical_mechanical_polisher", () -> ModBlockEntities.CMP_BE.get());
    public static final DeferredBlock<Block> WATER_IONIZER = registerMachine("water_ionizer", () -> ModBlockEntities.WATER_IONIZER_BE.get());
    public static final DeferredBlock<Block> GATE_AND_JUNCTION_FORMER = registerMachine("gate_and_junction_former", () -> ModBlockEntities.GATE_FORMER_BE.get());
    public static final DeferredBlock<Block> METALLIZATION_PACKAGER = registerMachine("metallization_packager", () -> ModBlockEntities.PACKAGER_BE.get());
    public static final DeferredBlock<Block> ENRICHMENT_CHAMBER = registerMachine("enrichment_chamber", () -> ModBlockEntities.ENRICHMENT_CHAMBER_BE.get());

    public static final DeferredBlock<Block> PHOTONIC_CORE = registerPart("photonic_core",
        props -> new PhotonicCoreBlock(props.strength(4.0F).sound(SoundType.METAL).lightLevel(s -> 11).requiresCorrectToolForDrops()));
    public static final DeferredBlock<Block> NEURAL_CO_PROCESSOR = registerPart("neural_co_processor",
        props -> new MainframePartBlock(props.strength(4.0F).sound(SoundType.METAL).lightLevel(s -> 9).requiresCorrectToolForDrops()));
    public static final DeferredBlock<Block> MAINFRAME_CASING = registerPart("mainframe_casing",
        props -> new MainframePartBlock(props.strength(4.0F).sound(SoundType.METAL).requiresCorrectToolForDrops()));
    public static final DeferredBlock<Block> ADVANCED_AUTOCRAFTER = registerPart("advanced_autocrafter",
        props -> new AdvancedAutocrafterBlock(props.strength(3.5F).sound(SoundType.METAL).requiresCorrectToolForDrops()));
    public static final DeferredBlock<Block> STOCK_KEEPER = registerPart("stock_keeper",
        props -> new StockKeeperBlock(props.strength(3.5F).sound(SoundType.METAL).requiresCorrectToolForDrops()));
    public static final DeferredBlock<Block> QUARTZ_ENRICHED_GLASS = registerPart("quartz_enriched_glass",
        props -> new MainframePartBlock(props.strength(1.5F).sound(SoundType.GLASS).noOcclusion().isViewBlocking((s, g, p) -> false).isSuffocating((s, g, p) -> false)));

    public static final DeferredBlock<Block> QUANTUM_NETWORK_BRIDGE = registerPart("quantum_network_bridge",
        props -> new QuantumNetworkBridgeBlock(props.strength(4.5F).sound(SoundType.METAL).lightLevel(s -> s.getValue(QuantumNetworkBridgeBlock.LINKED) ? 12 : 4).requiresCorrectToolForDrops()));

    public static final DeferredBlock<Block> NETWORK_POWER_MONITOR = registerPart("network_power_monitor",
        props -> new NetworkPowerMonitorBlock(props.strength(3.5F).sound(SoundType.METAL).lightLevel(s -> s.getValue(NetworkPowerMonitorBlock.ACTIVE) ? 7 : 0).requiresCorrectToolForDrops()));

    private static DeferredBlock<Block> registerPart(String name, java.util.function.Function<net.minecraft.world.level.block.state.BlockBehaviour.Properties, Block> factory) {
        DeferredBlock<Block> block = BLOCKS.registerBlock(name, factory);
        ModItems.ITEMS.registerSimpleBlockItem(block);
        return block;
    }

    private static DeferredBlock<Block> registerMachine(String name, Supplier<BlockEntityType<?>> beType) {
        DeferredBlock<Block> block = BLOCKS.registerBlock(
            name,
            props -> new MachineBlock(props.strength(3.5F).sound(SoundType.METAL).requiresCorrectToolForDrops(), beType)
        );
        ModItems.ITEMS.registerSimpleBlockItem(block);
        return block;
    }

    public static void register(IEventBus eventBus) {
        BLOCKS.register(eventBus);
    }
}
