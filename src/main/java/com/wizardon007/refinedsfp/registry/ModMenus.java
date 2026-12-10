package com.wizardon007.refinedsfp.registry;

import com.refinedmods.refinedstorage.common.api.RefinedStorageApi;
import com.refinedmods.refinedstorage.common.storage.storageblock.StorageBlockContainerMenu;
import com.wizardon007.refinedsfp.RefinedSemiconductorFabricationPlant;
import com.wizardon007.refinedsfp.menu.MachineMenu;
import com.wizardon007.refinedsfp.menu.MainframeMenu;
import com.refinedmods.refinedstorage.common.exporter.ExporterData;
import com.refinedmods.refinedstorage.common.support.resource.ResourceContainerData;
import com.wizardon007.refinedsfp.menu.AdvancedAutocrafterMenu;
import com.wizardon007.refinedsfp.menu.HighSpeedExporterMenu;
import com.wizardon007.refinedsfp.menu.HighSpeedImporterMenu;
import com.wizardon007.refinedsfp.menu.NetworkPowerMonitorMenu;
import com.wizardon007.refinedsfp.menu.StockKeeperMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENUS =
        DeferredRegister.create(Registries.MENU, RefinedSemiconductorFabricationPlant.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<MachineMenu>> MACHINE_MENU =
        MENUS.register("machine_menu", () -> IMenuTypeExtension.create(MachineMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<AdvancedAutocrafterMenu>> ADVANCED_AUTOCRAFTER_MENU =
        MENUS.register("advanced_autocrafter_menu", () -> IMenuTypeExtension.create(AdvancedAutocrafterMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<StockKeeperMenu>> STOCK_KEEPER_MENU =
        MENUS.register("stock_keeper_menu", () -> IMenuTypeExtension.create(StockKeeperMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<MainframeMenu>> MAINFRAME_MENU =
        MENUS.register("mainframe_menu", () -> IMenuTypeExtension.create(MainframeMenu::new));

    public static final DeferredHolder<MenuType<?>, MenuType<NetworkPowerMonitorMenu>> POWER_MONITOR_MENU =
        MENUS.register("network_power_monitor_menu", () -> IMenuTypeExtension.create(NetworkPowerMonitorMenu::new));

        public static final DeferredHolder<MenuType<?>, MenuType<StorageBlockContainerMenu>> ITEM_STORAGE_BLOCK_MENU =
        MENUS.register("item_storage_block_menu", () -> IMenuTypeExtension.create((id, inv, buf) -> (StorageBlockContainerMenu) RefinedStorageApi.INSTANCE.createStorageBlockContainerMenu(
            id, inv.player, RefinedStorageApi.INSTANCE.getStorageBlockDataStreamCodec().decode(buf), RefinedStorageApi.INSTANCE.getItemResourceFactory(), ModMenus.ITEM_STORAGE_BLOCK_MENU.get())));

    public static final DeferredHolder<MenuType<?>, MenuType<StorageBlockContainerMenu>> FLUID_STORAGE_BLOCK_MENU =
        MENUS.register("fluid_storage_block_menu", () -> IMenuTypeExtension.create((id, inv, buf) -> (StorageBlockContainerMenu) RefinedStorageApi.INSTANCE.createStorageBlockContainerMenu(
            id, inv.player, RefinedStorageApi.INSTANCE.getStorageBlockDataStreamCodec().decode(buf), RefinedStorageApi.INSTANCE.getFluidResourceFactory(), ModMenus.FLUID_STORAGE_BLOCK_MENU.get())));

        public static final DeferredHolder<MenuType<?>, MenuType<HighSpeedImporterMenu>> HIGH_SPEED_IMPORTER_MENU =
        MENUS.register("high_speed_importer_menu", () -> IMenuTypeExtension.create((id, inv, buf) ->
            new HighSpeedImporterMenu(id, inv, ResourceContainerData.STREAM_CODEC.decode(buf))));

    public static final DeferredHolder<MenuType<?>, MenuType<HighSpeedExporterMenu>> HIGH_SPEED_EXPORTER_MENU =
        MENUS.register("high_speed_exporter_menu", () -> IMenuTypeExtension.create((id, inv, buf) ->
            new HighSpeedExporterMenu(id, inv, ExporterData.STREAM_CODEC.decode(buf))));

    public static void register(IEventBus eventBus) {
        MENUS.register(eventBus);
    }
}
