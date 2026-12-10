package com.wizardon007.refinedsfp.registry;

import com.wizardon007.refinedsfp.RefinedSemiconductorFabricationPlant;
import com.wizardon007.refinedsfp.block.MachineBlock;
import com.wizardon007.refinedsfp.block.MainframePartBlock;
import com.wizardon007.refinedsfp.block.PhotonicCoreBlock;
import com.wizardon007.refinedsfp.block.AdvancedAutocrafterBlock;
import com.wizardon007.refinedsfp.block.QuantumNetworkBridgeBlock;
import com.wizardon007.refinedsfp.block.NetworkPowerMonitorBlock;
import com.refinedmods.refinedstorage.common.api.RefinedStorageApi;
import com.refinedmods.refinedstorage.common.exporter.ExporterBlock;
import com.refinedmods.refinedstorage.common.support.network.NetworkNodeBlockEntityTicker;
import com.refinedmods.refinedstorage.common.importer.ImporterBlock;
import com.wizardon007.refinedsfp.blockentity.HighSpeedExporterBlockEntity;
import com.wizardon007.refinedsfp.blockentity.HighSpeedImporterBlockEntity;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.DyeColor;
import com.wizardon007.refinedsfp.block.AdvancedStorageBlockProvider;
import com.wizardon007.refinedsfp.block.StockKeeperBlock;
import com.wizardon007.refinedsfp.item.AdvancedStorageBlockItem;
import net.minecraft.util.ColorRGBA;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.ColoredFallingBlock;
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

    public static final DeferredBlock<Block> SILICA_SAND = BLOCKS.registerBlock("silica_sand",
        props -> new ColoredFallingBlock(new ColorRGBA(0xE6E2D6), props.strength(0.5F).sound(SoundType.SAND)));

    public static final DeferredBlock<Block> NETWORK_POWER_MONITOR = registerPart("network_power_monitor",
        props -> new NetworkPowerMonitorBlock(props.strength(3.5F).sound(SoundType.METAL).lightLevel(s -> s.getValue(NetworkPowerMonitorBlock.ACTIVE) ? 7 : 0).requiresCorrectToolForDrops()));

        public static final AdvancedStorageBlockProvider PROVIDER_128K = new AdvancedStorageBlockProvider("128k_storage_block", 128_000L, false, 16, () -> ModBlockEntities.STORAGE_BLOCK_128K_BE.get());
    public static final AdvancedStorageBlockProvider PROVIDER_256K = new AdvancedStorageBlockProvider("256k_storage_block", 256_000L, false, 20, () -> ModBlockEntities.STORAGE_BLOCK_256K_BE.get());
    public static final AdvancedStorageBlockProvider PROVIDER_512K = new AdvancedStorageBlockProvider("512k_storage_block", 512_000L, false, 24, () -> ModBlockEntities.STORAGE_BLOCK_512K_BE.get());
    public static final AdvancedStorageBlockProvider PROVIDER_1M = new AdvancedStorageBlockProvider("1m_storage_block", 1_000_000L, false, 32, () -> ModBlockEntities.STORAGE_BLOCK_1M_BE.get());
    public static final AdvancedStorageBlockProvider PROVIDER_8192B = new AdvancedStorageBlockProvider("8192b_fluid_storage_block", 8_192_000L, true, 16, () -> ModBlockEntities.FLUID_STORAGE_BLOCK_8192B_BE.get());
    public static final AdvancedStorageBlockProvider PROVIDER_16384B = new AdvancedStorageBlockProvider("16384b_fluid_storage_block", 16_384_000L, true, 20, () -> ModBlockEntities.FLUID_STORAGE_BLOCK_16384B_BE.get());
    public static final AdvancedStorageBlockProvider PROVIDER_32768B = new AdvancedStorageBlockProvider("32768b_fluid_storage_block", 32_768_000L, true, 24, () -> ModBlockEntities.FLUID_STORAGE_BLOCK_32768B_BE.get());
    public static final AdvancedStorageBlockProvider PROVIDER_65536B = new AdvancedStorageBlockProvider("65536b_fluid_storage_block", 65_536_000L, true, 32, () -> ModBlockEntities.FLUID_STORAGE_BLOCK_65536B_BE.get());

    public static final DeferredBlock<Block> STORAGE_BLOCK_128K = registerStorageBlock("128k_storage_block", PROVIDER_128K, 128_000L, false, ModItems.STORAGE_PART_128K);
    public static final DeferredBlock<Block> STORAGE_BLOCK_256K = registerStorageBlock("256k_storage_block", PROVIDER_256K, 256_000L, false, ModItems.STORAGE_PART_256K);
    public static final DeferredBlock<Block> STORAGE_BLOCK_512K = registerStorageBlock("512k_storage_block", PROVIDER_512K, 512_000L, false, ModItems.STORAGE_PART_512K);
    public static final DeferredBlock<Block> STORAGE_BLOCK_1M = registerStorageBlock("1m_storage_block", PROVIDER_1M, 1_000_000L, false, ModItems.STORAGE_PART_1M);
    public static final DeferredBlock<Block> FLUID_STORAGE_BLOCK_8192B = registerStorageBlock("8192b_fluid_storage_block", PROVIDER_8192B, 8_192_000L, true, ModItems.FLUID_STORAGE_PART_8192B);
    public static final DeferredBlock<Block> FLUID_STORAGE_BLOCK_16384B = registerStorageBlock("16384b_fluid_storage_block", PROVIDER_16384B, 16_384_000L, true, ModItems.FLUID_STORAGE_PART_16384B);
    public static final DeferredBlock<Block> FLUID_STORAGE_BLOCK_32768B = registerStorageBlock("32768b_fluid_storage_block", PROVIDER_32768B, 32_768_000L, true, ModItems.FLUID_STORAGE_PART_32768B);
    public static final DeferredBlock<Block> FLUID_STORAGE_BLOCK_65536B = registerStorageBlock("65536b_fluid_storage_block", PROVIDER_65536B, 65_536_000L, true, ModItems.FLUID_STORAGE_PART_65536B);

        public static final DeferredBlock<Block> HIGH_SPEED_IMPORTER = registerPart("high_speed_importer",
        p -> new ImporterBlock(Identifier.fromNamespaceAndPath("refinedsfp", "high_speed_importer"), DyeColor.GRAY, Component.translatable("block.refinedsfp.high_speed_importer"), HighSpeedImporterBlockEntity::new) {
            @Override
            public <T extends net.minecraft.world.level.block.entity.BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(
                net.minecraft.world.level.Level level, net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.block.entity.BlockEntityType<T> type) {
                return new NetworkNodeBlockEntityTicker<>(ModBlockEntities.HIGH_SPEED_IMPORTER_BE::get).get(level, type);
            }
        });

    public static final DeferredBlock<Block> HIGH_SPEED_EXPORTER = registerPart("high_speed_exporter",
        p -> new ExporterBlock(Identifier.fromNamespaceAndPath("refinedsfp", "high_speed_exporter"), DyeColor.GRAY, Component.translatable("block.refinedsfp.high_speed_exporter"), HighSpeedExporterBlockEntity::new) {
            @Override
            public <T extends net.minecraft.world.level.block.entity.BlockEntity> net.minecraft.world.level.block.entity.BlockEntityTicker<T> getTicker(
                net.minecraft.world.level.Level level, net.minecraft.world.level.block.state.BlockState state, net.minecraft.world.level.block.entity.BlockEntityType<T> type) {
                return new NetworkNodeBlockEntityTicker<>(ModBlockEntities.HIGH_SPEED_EXPORTER_BE::get).get(level, type);
            }
        });

    private static DeferredBlock<Block> registerStorageBlock(String name, AdvancedStorageBlockProvider provider, long cap, boolean fluid, Supplier<? extends net.minecraft.world.item.Item> part) {
        DeferredBlock<Block> block = BLOCKS.registerBlock(name, p -> RefinedStorageApi.INSTANCE.createStorageBlock(p.strength(3.5F).sound(SoundType.METAL).requiresCorrectToolForDrops(), provider));
        ModItems.ITEMS.registerItem(name, p -> new AdvancedStorageBlockItem(block.get(), p, cap, fluid, part, "item.refinedsfp." + name));
        return block;
    }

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
