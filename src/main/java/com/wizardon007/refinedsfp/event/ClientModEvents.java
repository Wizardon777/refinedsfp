package com.wizardon007.refinedsfp.event;

import com.refinedmods.refinedstorage.common.storage.storageblock.StorageBlockContainerMenu;
import com.refinedmods.refinedstorage.common.storage.storageblock.StorageBlockScreen;
import com.refinedmods.refinedstorage.common.support.resource.FluidResourceRendering;
import com.refinedmods.refinedstorage.common.support.resource.ItemResourceRendering;
import com.wizardon007.refinedsfp.RefinedSemiconductorFabricationPlant;
import com.wizardon007.refinedsfp.client.screen.MachineScreen;
import com.wizardon007.refinedsfp.client.screen.MainframeScreen;
import com.wizardon007.refinedsfp.client.PatternGridSideOverlay;
import com.wizardon007.refinedsfp.client.screen.AdvancedAutocrafterScreen;
import com.wizardon007.refinedsfp.client.screen.HighSpeedExporterScreen;
import com.wizardon007.refinedsfp.client.screen.HighSpeedImporterScreen;
import com.wizardon007.refinedsfp.client.screen.NetworkPowerMonitorScreen;
import com.wizardon007.refinedsfp.client.screen.StockKeeperScreen;
import com.wizardon007.refinedsfp.registry.ModFluids;
import com.wizardon007.refinedsfp.registry.ModMenus;
import net.minecraft.client.Camera;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.block.FluidModel;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterFluidModelsEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.client.extensions.common.IClientFluidTypeExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.fluid.FluidTintSources;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import org.joml.Vector4f;

@EventBusSubscriber(modid = RefinedSemiconductorFabricationPlant.MODID, value = Dist.CLIENT)
public class ClientModEvents {

    @SubscribeEvent
    public static void onBuildCreativeTab(BuildCreativeModeTabContentsEvent event) {
        for (String hiddenId : new String[]{"processor_binding", "silicon", "raw_basic_processor", "raw_improved_processor", "raw_advanced_processor"}) {
            Item item = BuiltInRegistries.ITEM.getValue(
                Identifier.fromNamespaceAndPath("refinedstorage", hiddenId)
            );
            if (item != null) {
                event.remove(
                    new ItemStack(item),
                    CreativeModeTab.TabVisibility.PARENT_AND_SEARCH_TABS
                );
            }
        }
    }

    @SubscribeEvent
    public static void onRegisterScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.MACHINE_MENU.get(), MachineScreen::new);
        event.register(ModMenus.MAINFRAME_MENU.get(), MainframeScreen::new);
        event.register(ModMenus.STOCK_KEEPER_MENU.get(), StockKeeperScreen::new);
        event.register(ModMenus.POWER_MONITOR_MENU.get(), NetworkPowerMonitorScreen::new);
        event.register(ModMenus.ADVANCED_AUTOCRAFTER_MENU.get(), AdvancedAutocrafterScreen::new);
        event.register(ModMenus.HIGH_SPEED_IMPORTER_MENU.get(), HighSpeedImporterScreen::new);
        event.register(ModMenus.HIGH_SPEED_EXPORTER_MENU.get(), HighSpeedExporterScreen::new);
        event.<StorageBlockContainerMenu, StorageBlockScreen>register(ModMenus.ITEM_STORAGE_BLOCK_MENU.get(), (menu, inv, title) -> new StorageBlockScreen(menu, inv, title, ItemResourceRendering.INSTANCE));
        event.<StorageBlockContainerMenu, StorageBlockScreen>register(ModMenus.FLUID_STORAGE_BLOCK_MENU.get(), (menu, inv, title) -> new StorageBlockScreen(menu, inv, title, new FluidResourceRendering(1000L)));
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.register(PatternGridSideOverlay.class);
    }

    @SubscribeEvent
    public static void onRegisterFluidModels(RegisterFluidModelsEvent event) {
        event.register(
            new FluidModel.Unbaked(
                new Material(Identifier.withDefaultNamespace("block/water_still")),
                new Material(Identifier.withDefaultNamespace("block/water_flow")),
                new Material(Identifier.withDefaultNamespace("block/water_overlay")),
                FluidTintSources.constant(0xFF7DF9FF)
            ),
            ModFluids.IONIZED_WATER_SOURCE.get(),
            ModFluids.IONIZED_WATER_FLOWING.get()
        );
    }

    @SubscribeEvent
    public static void onRegisterClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerFluidType(new IClientFluidTypeExtensions() {
            @Override
            public void modifyFogColor(Camera camera, float partialTick, ClientLevel level, int renderDistance, float darkenWorldAmount, Vector4f fluidFogColor) {
                fluidFogColor.set(0.49F, 0.98F, 1.0F, 1.0F);
            }
        }, ModFluids.IONIZED_WATER_TYPE.get());
    }
}
