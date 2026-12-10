package com.wizardon007.refinedsfp.registry;

import com.wizardon007.refinedsfp.RefinedSemiconductorFabricationPlant;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModCreativeTabs {
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
        DeferredRegister.create(Registries.CREATIVE_MODE_TAB, RefinedSemiconductorFabricationPlant.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> REFINED_SFP_TAB = CREATIVE_MODE_TABS.register("main",
        () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.refinedsfp"))
            .icon(() -> new ItemStack(ModItems.SILICON_WAFER.get()))
            .displayItems((_, output) -> {
                output.accept(ModBlocks.ENRICHMENT_CHAMBER.get());
                    output.accept(ModBlocks.PHOTONIC_CORE.get());
                    output.accept(ModBlocks.NEURAL_CO_PROCESSOR.get());
                    output.accept(ModBlocks.MAINFRAME_CASING.get());
                    output.accept(ModBlocks.QUARTZ_ENRICHED_GLASS.get());
                    output.accept(ModBlocks.STOCK_KEEPER.get());
                output.accept(ModBlocks.NETWORK_POWER_MONITOR.get());
                    output.accept(ModBlocks.ADVANCED_AUTOCRAFTER.get());
                    output.accept(ModBlocks.QUANTUM_NETWORK_BRIDGE.get());
                output.accept(ModBlocks.WATER_IONIZER.get());
                output.accept(ModBlocks.CHEMICAL_MECHANICAL_POLISHER.get());
                output.accept(ModBlocks.GATE_AND_JUNCTION_FORMER.get());
                output.accept(ModBlocks.METALLIZATION_PACKAGER.get());

                output.accept(ModItems.SILICA_SAND.get());
                output.accept(ModItems.ELECTRONIC_GRADE_SILICON.get());
                output.accept(ModItems.MONOCRYSTALLINE_CRYSTAL_INGOT.get());
                output.accept(ModItems.DIAMOND_SAW.get());
                output.accept(ModItems.SILICON_WAFER.get());
                output.accept(ModItems.BINNED_WAFER.get());
                output.accept(ModItems.PROCESSOR_DIE.get());
                    output.accept(ModItems.AI_PROCESSOR.get());
                output.accept(ModItems.IONIZED_WATER_BUCKET.get());
                output.accept(ModItems.QUANTUM_ENTANGLEMENT_CARD.get());
                output.accept(ModItems.QUANTUM_RANGE_UPGRADE.get());
                output.accept(ModItems.STORAGE_PART_128K.get());
                output.accept(ModItems.STORAGE_PART_256K.get());
                output.accept(ModItems.STORAGE_PART_512K.get());
                output.accept(ModItems.STORAGE_PART_1M.get());
                output.accept(ModItems.STORAGE_DISK_128K.get());
                output.accept(ModItems.STORAGE_DISK_256K.get());
                output.accept(ModItems.STORAGE_DISK_512K.get());
                output.accept(ModItems.STORAGE_DISK_1M.get());
                output.accept(ModItems.FLUID_STORAGE_PART_8192B.get());
                output.accept(ModItems.FLUID_STORAGE_PART_16384B.get());
                output.accept(ModItems.FLUID_STORAGE_PART_32768B.get());
                output.accept(ModItems.FLUID_STORAGE_PART_65536B.get());
                output.accept(ModItems.FLUID_STORAGE_DISK_8192B.get());
                output.accept(ModItems.FLUID_STORAGE_DISK_16384B.get());
                output.accept(ModItems.FLUID_STORAGE_DISK_32768B.get());
                output.accept(ModItems.FLUID_STORAGE_DISK_65536B.get());
                output.accept(ModBlocks.STORAGE_BLOCK_128K.get());
                output.accept(ModBlocks.STORAGE_BLOCK_256K.get());
                output.accept(ModBlocks.STORAGE_BLOCK_512K.get());
                output.accept(ModBlocks.STORAGE_BLOCK_1M.get());
                output.accept(ModBlocks.FLUID_STORAGE_BLOCK_8192B.get());
                output.accept(ModBlocks.FLUID_STORAGE_BLOCK_16384B.get());
                output.accept(ModBlocks.FLUID_STORAGE_BLOCK_32768B.get());
                output.accept(ModBlocks.FLUID_STORAGE_BLOCK_65536B.get());
                output.accept(ModBlocks.HIGH_SPEED_IMPORTER.get());
                output.accept(ModBlocks.HIGH_SPEED_EXPORTER.get());
            })
            .build());

    public static void register(IEventBus eventBus) {
        CREATIVE_MODE_TABS.register(eventBus);
    }
}
