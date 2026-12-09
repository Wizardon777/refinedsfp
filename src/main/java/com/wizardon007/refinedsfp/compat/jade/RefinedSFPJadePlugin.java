package com.wizardon007.refinedsfp.compat.jade;

import com.wizardon007.refinedsfp.RefinedSemiconductorFabricationPlant;
import com.wizardon007.refinedsfp.block.*;
import com.wizardon007.refinedsfp.blockentity.*;
import com.wizardon007.refinedsfp.util.MainframeMultiblockValidator;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import snownee.jade.api.*;
import snownee.jade.api.config.IPluginConfig;

@WailaPlugin
public class RefinedSFPJadePlugin implements IWailaPlugin {
    public static final Identifier MACHINE_INFO = Identifier.fromNamespaceAndPath(RefinedSemiconductorFabricationPlant.MODID, "machine_info");
    public static final Identifier MAINFRAME_INFO = Identifier.fromNamespaceAndPath(RefinedSemiconductorFabricationPlant.MODID, "mainframe_info");
    public static final Identifier STOCK_KEEPER_INFO = Identifier.fromNamespaceAndPath(RefinedSemiconductorFabricationPlant.MODID, "stock_keeper_info");
    public static final Identifier ADV_CRAFTER_INFO = Identifier.fromNamespaceAndPath(RefinedSemiconductorFabricationPlant.MODID, "advanced_autocrafter_info");

    @Override
    public void register(IWailaCommonRegistration reg) {
        reg.registerBlockDataProvider(MachineDataProvider.INSTANCE, BaseMachineBlockEntity.class);
        reg.registerBlockDataProvider(MainframeDataProvider.INSTANCE, PhotonicCoreBlockEntity.class);
        reg.registerBlockDataProvider(MainframeDataProvider.INSTANCE, MainframePartBlockEntity.class);
        reg.registerBlockDataProvider(StockKeeperDataProvider.INSTANCE, StockKeeperBlockEntity.class);
        reg.registerBlockDataProvider(AdvCrafterDataProvider.INSTANCE, AdvancedAutocrafterBlockEntity.class);
    }

    @Override
    public void registerClient(IWailaClientRegistration reg) {
        reg.registerBlockComponent(MachineComponentProvider.INSTANCE, MachineBlock.class);
        reg.registerBlockComponent(MainframeComponentProvider.INSTANCE, MainframePartBlock.class);
        reg.registerBlockComponent(MainframeComponentProvider.INSTANCE, PhotonicCoreBlock.class);
        reg.registerBlockComponent(StockKeeperComponentProvider.INSTANCE, StockKeeperBlock.class);
        reg.registerBlockComponent(AdvCrafterComponentProvider.INSTANCE, AdvancedAutocrafterBlock.class);
    }

    public enum MachineDataProvider implements IServerDataProvider<BlockAccessor> {
        INSTANCE;
        @Override public Identifier getUid() { return MACHINE_INFO; }
        @Override public void appendServerData(CompoundTag data, BlockAccessor acc) {
            if (acc.getBlockEntity() instanceof BaseMachineBlockEntity m) {
                var cd = m.getContainerData();
                data.putInt("Energy", cd.get(0));
                data.putInt("MaxEnergy", cd.get(1));
                data.putInt("Progress", cd.get(2));
                data.putInt("MaxProgress", cd.get(3));
            }
        }
    }

    public enum MachineComponentProvider implements IBlockComponentProvider {
        INSTANCE;
        @Override public Identifier getUid() { return MACHINE_INFO; }
        @Override public void appendTooltip(ITooltip tooltip, BlockAccessor acc, IPluginConfig cfg) {
            CompoundTag data = acc.getServerData();
            if (data.contains("MaxEnergy")) {
                tooltip.add(Component.literal("Energy: ").withStyle(ChatFormatting.GRAY)
                    .append(Component.literal(String.format("%,d / %,d FE", data.getIntOr("Energy", 0), data.getIntOr("MaxEnergy", 0))).withStyle(ChatFormatting.AQUA)));
            }
            int p = data.getIntOr("Progress", 0), mp = data.getIntOr("MaxProgress", 0);
            if (p > 0 && mp > 0) {
                tooltip.add(Component.literal("Progress: ").withStyle(ChatFormatting.GRAY)
                    .append(Component.literal(Math.min(100, (p * 100) / mp) + "%").withStyle(ChatFormatting.GREEN)));
            }
        }
    }
    public enum MainframeDataProvider implements IServerDataProvider<BlockAccessor> {
        INSTANCE;
        @Override public Identifier getUid() { return MAINFRAME_INFO; }
        @Override public void appendServerData(CompoundTag data, BlockAccessor acc) {
            PhotonicCoreBlockEntity ctrl = (acc.getBlockEntity() instanceof PhotonicCoreBlockEntity c)
                ? c.getController() : MainframeMultiblockValidator.findController(acc.getLevel(), acc.getPosition());
            if (ctrl != null && ctrl.isFormed()) {
                data.putBoolean("Formed", true);
                data.putInt("Cores", ctrl.getCoreCount());
                data.putInt("Used", ctrl.countUsedSlots());
                data.putInt("Total", ctrl.getActiveSlotCount());
            } else data.putBoolean("Formed", false);
        }
    }

    public enum MainframeComponentProvider implements IBlockComponentProvider {
        INSTANCE;
        @Override public Identifier getUid() { return MAINFRAME_INFO; }
        @Override public void appendTooltip(ITooltip tooltip, BlockAccessor acc, IPluginConfig cfg) {
            CompoundTag data = acc.getServerData();
            boolean formed = data.getBooleanOr("Formed", acc.getBlockState().hasProperty(MainframePartBlock.FORMED) && acc.getBlockState().getValue(MainframePartBlock.FORMED));
            if (formed) {
                tooltip.add(Component.literal("Status: ").withStyle(ChatFormatting.GRAY).append(Component.literal("Assembled").withStyle(ChatFormatting.GREEN)));
                if (data.contains("Total")) {
                    tooltip.add(Component.literal("Cores: ").withStyle(ChatFormatting.GRAY).append(Component.literal(String.valueOf(data.getIntOr("Cores", 0))).withStyle(ChatFormatting.AQUA)));
                    tooltip.add(Component.literal(data.getIntOr("Used", 0) + " Slots used out of " + data.getIntOr("Total", 0)).withStyle(ChatFormatting.YELLOW));
                }
            } else {
                tooltip.add(Component.literal("Status: ").withStyle(ChatFormatting.GRAY).append(Component.literal("Incomplete (3x3x3 - 9x9x9)").withStyle(ChatFormatting.RED)));
            }
        }
    }

    public enum StockKeeperDataProvider implements IServerDataProvider<BlockAccessor> {
        INSTANCE;
        @Override public Identifier getUid() { return STOCK_KEEPER_INFO; }
        @Override public void appendServerData(CompoundTag data, BlockAccessor acc) {
            if (acc.getBlockEntity() instanceof StockKeeperBlockEntity sk) {
                data.putBoolean("Online", sk.networkOnline);
                int active = 0, stocked = 0, crafting = 0, missing = 0;
                for (int i = 0; i < StockKeeperBlockEntity.SLOT_COUNT; i++) {
                    var s = sk.getSlot(i);
                    if (s.kind != StockKeeperBlockEntity.KIND_EMPTY && s.enabled) {
                        active++;
                        if (s.status == StockKeeperBlockEntity.STATUS_STOCKED) stocked++;
                        else if (s.status == StockKeeperBlockEntity.STATUS_CRAFTING) crafting++;
                        else if (s.status == StockKeeperBlockEntity.STATUS_MISSING) missing++;
                    }
                }
                data.putInt("Active", active); data.putInt("Stocked", stocked);
                data.putInt("Crafting", crafting); data.putInt("Missing", missing);
            }
        }
    }

    public enum StockKeeperComponentProvider implements IBlockComponentProvider {
        INSTANCE;
        @Override public Identifier getUid() { return STOCK_KEEPER_INFO; }
        @Override public void appendTooltip(ITooltip tooltip, BlockAccessor acc, IPluginConfig cfg) {
            CompoundTag data = acc.getServerData();
            boolean online = data.getBooleanOr("Online", acc.getBlockState().hasProperty(StockKeeperBlock.ACTIVE) && acc.getBlockState().getValue(StockKeeperBlock.ACTIVE));
            tooltip.add(Component.literal("Network: ").withStyle(ChatFormatting.GRAY)
                .append(online ? Component.literal("Online").withStyle(ChatFormatting.GREEN) : Component.literal("Offline").withStyle(ChatFormatting.RED)));
            if (data.contains("Active")) {
                int a = data.getIntOr("Active", 0), m = data.getIntOr("Missing", 0);
                tooltip.add(Component.literal("Active Slots: ").withStyle(ChatFormatting.GRAY).append(Component.literal(a + " / 18").withStyle(ChatFormatting.AQUA)));
                if (a > 0) tooltip.add(Component.literal("Stocked: " + data.getIntOr("Stocked", 0) + " | Crafting: " + data.getIntOr("Crafting", 0) + " | Missing: " + m).withStyle(m > 0 ? ChatFormatting.RED : ChatFormatting.GREEN));
            }
        }
    }

    public enum AdvCrafterDataProvider implements IServerDataProvider<BlockAccessor> {
        INSTANCE;
        @Override public Identifier getUid() { return ADV_CRAFTER_INFO; }
        @Override public void appendServerData(CompoundTag data, BlockAccessor acc) {
            if (acc.getBlockEntity() instanceof AdvancedAutocrafterBlockEntity ac) {
                int used = 0;
                var cont = ac.getPatternContainer();
                for (int i = 0; i < cont.getContainerSize(); i++) if (!cont.getItem(i).isEmpty()) used++;
                data.putInt("Used", used);
                data.putInt("Total", ac.getUnlockedSlots());
                data.putInt("Speed", 2 + ac.getSpeedUpgradeCount());
                data.putBoolean("Import", ac.isImportMode());
            }
        }
    }

    public enum AdvCrafterComponentProvider implements IBlockComponentProvider {
        INSTANCE;
        @Override public Identifier getUid() { return ADV_CRAFTER_INFO; }
        @Override public void appendTooltip(ITooltip tooltip, BlockAccessor acc, IPluginConfig cfg) {
            CompoundTag data = acc.getServerData();
            if (data.contains("Total")) {
                tooltip.add(Component.literal("Patterns: ").withStyle(ChatFormatting.GRAY)
                    .append(Component.literal(data.getIntOr("Used", 0) + " / " + data.getIntOr("Total", 9)).withStyle(ChatFormatting.AQUA)));
                tooltip.add(Component.literal("Speed: ").withStyle(ChatFormatting.GRAY)
                    .append(Component.literal(data.getIntOr("Speed", 2) + "x").withStyle(ChatFormatting.GREEN)));
                tooltip.add(Component.literal("Import Mode: ").withStyle(ChatFormatting.GRAY)
                    .append(data.getBooleanOr("Import", false)
                        ? Component.literal("ON").withStyle(ChatFormatting.GREEN)
                        : Component.literal("OFF").withStyle(ChatFormatting.RED)));
            }
        }
    }
}
