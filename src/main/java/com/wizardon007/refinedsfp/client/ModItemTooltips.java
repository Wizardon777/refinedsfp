package com.wizardon007.refinedsfp.client;

import com.mojang.datafixers.util.Either;
import com.refinedmods.refinedstorage.common.api.support.HelpTooltipComponent;
import com.wizardon007.refinedsfp.RefinedSemiconductorFabricationPlant;
import com.wizardon007.refinedsfp.registry.ModBlocks;
import com.wizardon007.refinedsfp.registry.ModDataComponents;
import com.wizardon007.refinedsfp.registry.ModItems;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderTooltipEvent;

import java.util.HashMap;
import java.util.Map;

@EventBusSubscriber(modid = RefinedSemiconductorFabricationPlant.MODID, value = Dist.CLIENT)
public class ModItemTooltips {
    private static Map<Item, Component> tooltipCache;

    private static Map<Item, Component> getTooltips() {
        if (tooltipCache != null) return tooltipCache;
        Map<Item, Component> map = new HashMap<>();

        // Machines
        map.put(ModBlocks.ENRICHMENT_CHAMBER.get().asItem(),
            Component.literal("Purifies Quartz with Iron, Copper, or Glass into enriched alloys and Quartz Enriched Glass. Supports configurable I/O sides and upgrades."));
        map.put(ModBlocks.WATER_IONIZER.get().asItem(),
            Component.literal("Distills Water into Deionized Water (1,000 mB -> 500 mB) for wafer slicing and polishing. Supports configurable fluid I/O sides and upgrades."));
        map.put(ModBlocks.CHEMICAL_MECHANICAL_POLISHER.get().asItem(),
            Component.literal("Slices Monocrystalline Ingots with a Diamond Saw and Deionized Water into Silicon Wafers, or dices Binned Wafers into Processor Dies."));
        map.put(ModBlocks.GATE_AND_JUNCTION_FORMER.get().asItem(),
            Component.literal("Etches copper logic gates and junctions onto Silicon Wafers to produce Binned Wafers. Supports configurable I/O sides and upgrades."));
        map.put(ModBlocks.METALLIZATION_PACKAGER.get().asItem(),
            Component.literal("Packages Processor Dies into Basic, Improved, and Advanced Processors, and upgrades Advanced Processors into AI Processors."));

        // Advanced Autocrafter
        map.put(ModBlocks.ADVANCED_AUTOCRAFTER.get().asItem(),
            Component.literal("High-speed autocrafter with 9 base pattern slots (expandable up to 45 with AI Processors), 2x-5x speed, per-ingredient input side routing, and Import Mode."));

        // AI Mainframe Multiblock
        map.put(ModBlocks.NEURAL_CO_PROCESSOR.get().asItem(),
            Component.literal("Parallel processing module placed inside an AI Mainframe multiblock (3x3x3 to 9x9x9). Adds +4 parallel crafting threads and boosts step throughput per co-processor."));
        map.put(ModBlocks.PHOTONIC_CORE.get().asItem(),
            Component.literal("Core processing module placed inside an AI Mainframe multiblock (3x3x3 to 9x9x9). Adds +81 autocrafting pattern slots per core and executes jobs at 32 items/tick."));
        map.put(ModBlocks.MAINFRAME_CASING.get().asItem(),
            Component.literal("Structural frame and wall block for an AI Mainframe multiblock (3x3x3 to 9x9x9). Required on all outer edges and corners; connect any RS cable to an outer face."));
        map.put(ModBlocks.QUARTZ_ENRICHED_GLASS.get().asItem(),
            Component.literal("Reinforced optical glass usable on the outer faces of an AI Mainframe multiblock (3x3x3 to 9x9x9)."));

        // Quantum Network Bridge
        map.put(ModBlocks.QUANTUM_NETWORK_BRIDGE.get().asItem(),
            Component.literal("Links Refined Storage networks across any distance and dimension when tuned to the same Quantum Frequency (16 FE/t base + 32 FE/t per link, +128 FE/t cross-dimension)."));
        map.put(ModItems.QUANTUM_ENTANGLEMENT_CARD.get(),
            Component.literal("Shift + Right-Click in air to generate a unique Quantum Frequency, then Right-Click Quantum Network Bridges to link them together."));

        // Stock Keeper
        map.put(ModBlocks.STOCK_KEEPER.get().asItem(),
            Component.literal("Automatically maintains target stock levels for up to 18 items or fluids across your Refined Storage network, with custom batch sizes and math expressions."));

        // Items & Components
        map.put(ModItems.SILICA_SAND.get(),
            Component.literal("Refined silica feedstock smelted into Electronic Grade Silicon."));
        map.put(ModItems.ELECTRONIC_GRADE_SILICON.get(),
            Component.literal("High-purity semiconductor silicon smelted into Monocrystalline Crystal Ingots."));
        map.put(ModItems.MONOCRYSTALLINE_CRYSTAL_INGOT.get(),
            Component.literal("Single-crystal silicon boule sliced in a Chemical-Mechanical Polisher into Silicon Wafers."));
        map.put(ModItems.SILICON_WAFER.get(),
            Component.literal("Polished semiconductor substrate etched in a Gate and Junction Former."));
        map.put(ModItems.BINNED_WAFER.get(),
            Component.literal("Tested patterned wafer diced in a Chemical-Mechanical Polisher into Processor Dies."));
        map.put(ModItems.PROCESSOR_DIE.get(),
            Component.literal("Unpackaged integrated circuit bonded in a Metallization Packager to produce Refined Storage processors."));
        map.put(ModItems.AI_PROCESSOR.get(),
            Component.literal("High-density neural processor used to craft Photonic Cores and expand Advanced Autocrafter capacity (+9 slots each)."));
        map.put(ModItems.DIAMOND_SAW.get(),
            Component.literal("Precision wafer-dicing blade used inside the Chemical-Mechanical Polisher."));
        map.put(ModItems.IONIZED_WATER_BUCKET.get(),
            Component.literal("Ultra-pure deionized water used in the Chemical-Mechanical Polisher to slice Monocrystalline Ingots."));

        tooltipCache = map;
        return map;
    }

    @SubscribeEvent
    public static void onGatherTooltipComponents(RenderTooltipEvent.GatherComponents event) {
        Component help = getTooltips().get(event.getItemStack().getItem());
        if (help != null) {
            event.getTooltipElements().add(Either.right(new HelpTooltipComponent(help)));
        }
        if (event.getItemStack().getItem() == ModItems.QUANTUM_ENTANGLEMENT_CARD.get()) {
            String freq = event.getItemStack().get(ModDataComponents.QUANTUM_FREQUENCY.get());
            if (freq != null && !freq.isEmpty()) {
                event.getTooltipElements().add(Either.left(Component.literal("Frequency: " + freq).withStyle(ChatFormatting.LIGHT_PURPLE)));
            } else {
                event.getTooltipElements().add(Either.left(Component.literal("Unbound.").withStyle(ChatFormatting.RED)));
            }
        }
    }
}
