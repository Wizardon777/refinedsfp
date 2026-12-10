package com.wizardon007.refinedsfp.registry;

import com.wizardon007.refinedsfp.RefinedSemiconductorFabricationPlant;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BucketItem;
import net.minecraft.world.item.Item;
import com.wizardon007.refinedsfp.item.AdvancedStorageDiskItem;
import com.wizardon007.refinedsfp.item.QuantumEntanglementCardItem;
import com.wizardon007.refinedsfp.item.QuantumRangeUpgradeItem;
import net.minecraft.world.item.Items;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(RefinedSemiconductorFabricationPlant.MODID);

    public static final DeferredItem<BlockItem> SILICA_SAND = ITEMS.registerSimpleBlockItem(ModBlocks.SILICA_SAND);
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

        public static final DeferredItem<Item> STORAGE_PART_128K = ITEMS.registerSimpleItem("128k_storage_part");
    public static final DeferredItem<Item> STORAGE_PART_256K = ITEMS.registerSimpleItem("256k_storage_part");
    public static final DeferredItem<Item> STORAGE_PART_512K = ITEMS.registerSimpleItem("512k_storage_part");
    public static final DeferredItem<Item> STORAGE_PART_1M = ITEMS.registerSimpleItem("1m_storage_part");

    public static final DeferredItem<AdvancedStorageDiskItem> STORAGE_DISK_128K = ITEMS.registerItem(
        "128k_storage_disk", p -> new AdvancedStorageDiskItem(p, 128_000L, false, STORAGE_PART_128K, "item.refinedsfp.128k_storage_disk"));
    public static final DeferredItem<AdvancedStorageDiskItem> STORAGE_DISK_256K = ITEMS.registerItem(
        "256k_storage_disk", p -> new AdvancedStorageDiskItem(p, 256_000L, false, STORAGE_PART_256K, "item.refinedsfp.256k_storage_disk"));
    public static final DeferredItem<AdvancedStorageDiskItem> STORAGE_DISK_512K = ITEMS.registerItem(
        "512k_storage_disk", p -> new AdvancedStorageDiskItem(p, 512_000L, false, STORAGE_PART_512K, "item.refinedsfp.512k_storage_disk"));
    public static final DeferredItem<AdvancedStorageDiskItem> STORAGE_DISK_1M = ITEMS.registerItem(
        "1m_storage_disk", p -> new AdvancedStorageDiskItem(p, 1_000_000L, false, STORAGE_PART_1M, "item.refinedsfp.1m_storage_disk"));

    public static final DeferredItem<Item> FLUID_STORAGE_PART_8192B = ITEMS.registerSimpleItem("8192b_fluid_storage_part");
    public static final DeferredItem<Item> FLUID_STORAGE_PART_16384B = ITEMS.registerSimpleItem("16384b_fluid_storage_part");
    public static final DeferredItem<Item> FLUID_STORAGE_PART_32768B = ITEMS.registerSimpleItem("32768b_fluid_storage_part");
    public static final DeferredItem<Item> FLUID_STORAGE_PART_65536B = ITEMS.registerSimpleItem("65536b_fluid_storage_part");

    public static final DeferredItem<AdvancedStorageDiskItem> FLUID_STORAGE_DISK_8192B = ITEMS.registerItem(
        "8192b_fluid_storage_disk", p -> new AdvancedStorageDiskItem(p, 8_192_000L, true, FLUID_STORAGE_PART_8192B, "item.refinedsfp.8192b_fluid_storage_disk"));
    public static final DeferredItem<AdvancedStorageDiskItem> FLUID_STORAGE_DISK_16384B = ITEMS.registerItem(
        "16384b_fluid_storage_disk", p -> new AdvancedStorageDiskItem(p, 16_384_000L, true, FLUID_STORAGE_PART_16384B, "item.refinedsfp.16384b_fluid_storage_disk"));
    public static final DeferredItem<AdvancedStorageDiskItem> FLUID_STORAGE_DISK_32768B = ITEMS.registerItem(
        "32768b_fluid_storage_disk", p -> new AdvancedStorageDiskItem(p, 32_768_000L, true, FLUID_STORAGE_PART_32768B, "item.refinedsfp.32768b_fluid_storage_disk"));
    public static final DeferredItem<AdvancedStorageDiskItem> FLUID_STORAGE_DISK_65536B = ITEMS.registerItem(
        "65536b_fluid_storage_disk", p -> new AdvancedStorageDiskItem(p, 65_536_000L, true, FLUID_STORAGE_PART_65536B, "item.refinedsfp.65536b_fluid_storage_disk"));

    public static void register(IEventBus eventBus) {
        ITEMS.register(eventBus);
    }
}
