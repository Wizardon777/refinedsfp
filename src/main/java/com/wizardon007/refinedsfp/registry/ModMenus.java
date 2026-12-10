package com.wizardon007.refinedsfp.registry;

import com.wizardon007.refinedsfp.RefinedSemiconductorFabricationPlant;
import com.wizardon007.refinedsfp.menu.MachineMenu;
import com.wizardon007.refinedsfp.menu.MainframeMenu;
import com.wizardon007.refinedsfp.menu.AdvancedAutocrafterMenu;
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

    public static void register(IEventBus eventBus) {
        MENUS.register(eventBus);
    }
}
