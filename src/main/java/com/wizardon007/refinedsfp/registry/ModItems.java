package com.wizardon007.refinedsfp.registry;

import com.wizardon007.refinedsfp.RefinedSemiconductorFabricationPlant;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import com.wizardon007.refinedsfp.item.QuantumEntanglementCardItem;
import com.wizardon007.refinedsfp.item.QuantumRangeUpgradeItem;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(RefinedSemiconductorFabricationPlant.MODID);

    public static final DeferredItem<Item> SILICA_SAND = ITEMS.registerSimpleItem("silica_sand");
    public static final DeferredItem<Item> ELECTRONIC_GRADE_SILICON = ITEMS.registerSimpleItem("electronic_grade_silicon");
    public static final DeferredItem<Item> MONOCRYSTALLINE_CRYSTAL_INGOT = ITEMS.registerSimpleItem("monocrystalline_crystal_ingot");
    public static final DeferredItem<Item> SILICON_WAFER = ITEMS.registerSimpleItem("silicon_wafer");
    public static final DeferredItem<Item> BINNED_WAFER = ITEMS.registerSimpleItem("binned_wafer");
    public static final DeferredItem<Item> PROCESSOR_DIE = ITEMS.registerSimpleItem("processor_die");
    public static final DeferredItem<Item> AI_PROCESSOR = ITEMS.registerSimpleItem("ai_processor");

    public static final DeferredItem<Item> DIAMOND_SAW = ITEMS.registerItem(
        "diamond_saw",
        props -> new Item(props.durability(256).stacksTo(1))
    );

    public static final DeferredItem<BucketItem> IONIZED_WATER_BUCKET = ITEMS.registerItem(
        "ionized_water_bucket",
        props -> new BucketItem(ModFluids.IONIZED_WATER_SOURCE.get(), props.craftRemainder(Items.BUCKET).stacksTo(1))
    );

    public static final DeferredItem<Item> QUANTUM_ENTANGLEMENT_CARD = ITEMS.registerItem(
        "quantum_entanglement_card", props -> new QuantumEntanglementCardItem(props.stacksTo(1)));

    public static final DeferredItem<QuantumRangeUpgradeItem> QUANTUM_RANGE_UPGRADE = ITEMS.registerItem(
        "quantum_range_upgrade", QuantumRangeUpgradeItem::new);

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
