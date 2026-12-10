package com.wizardon007.refinedsfp.menu;

import com.refinedmods.refinedstorage.common.api.support.resource.ResourceContainer;
import com.refinedmods.refinedstorage.common.exporter.ExporterData;
import com.refinedmods.refinedstorage.common.support.RedstoneMode;
import com.refinedmods.refinedstorage.common.support.SchedulingModeType;
import com.refinedmods.refinedstorage.common.support.containermenu.*;
import com.refinedmods.refinedstorage.common.support.exportingindicator.ExportingIndicator;
import com.refinedmods.refinedstorage.common.support.exportingindicator.ExportingIndicatorListener;
import com.refinedmods.refinedstorage.common.support.exportingindicator.ExportingIndicators;
import com.refinedmods.refinedstorage.common.support.resource.ResourceContainerImpl;
import com.refinedmods.refinedstorage.common.upgrade.UpgradeContainer;
import com.refinedmods.refinedstorage.common.upgrade.UpgradeDestinations;
import com.refinedmods.refinedstorage.common.upgrade.UpgradeSlot;
import com.refinedmods.refinedstorage.common.util.IdentifierUtil;
import com.wizardon007.refinedsfp.blockentity.HighSpeedExporterBlockEntity;
import com.wizardon007.refinedsfp.registry.ModItems;
import com.wizardon007.refinedsfp.registry.ModMenus;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class HighSpeedExporterMenu extends AbstractResourceContainerMenu implements ExportingIndicatorListener {
    private static final Component FILTER_HELP = IdentifierUtil.createTranslation("gui", "exporter.filter_help");
    private final @Nullable HighSpeedExporterBlockEntity exporter;
    private final ExportingIndicators indicators;
    private final ContainerData data;

    public HighSpeedExporterMenu(int id, Inventory inv, ExporterData exporterData) {
        super(ModMenus.HIGH_SPEED_EXPORTER_MENU.get(), id);
        this.exporter = null;
        this.indicators = new ExportingIndicators(exporterData.exportingIndicators());
        this.data = new SimpleContainerData(1);
        this.data.set(0, 9);
        this.addDataSlots(this.data);
        registerProperty(new ClientProperty<>(PropertyTypes.FUZZY_MODE, false));
        registerProperty(new ClientProperty<>(PropertyTypes.SCHEDULING_MODE, SchedulingModeType.DEFAULT));
        registerProperty(new ClientProperty<>(PropertyTypes.REDSTONE_MODE, RedstoneMode.IGNORE));
        initSlots(inv.player, ResourceContainerImpl.createForFilter(exporterData.resourceContainerData()), new UpgradeContainer(UpgradeDestinations.EXPORTER), new SimpleContainer(1));
    }

    public HighSpeedExporterMenu(int id, Player player, HighSpeedExporterBlockEntity be, ResourceContainer filter, UpgradeContainer upgrades, ExportingIndicators indicators) {
        super(ModMenus.HIGH_SPEED_EXPORTER_MENU.get(), id, player);
        this.exporter = be;
        this.indicators = indicators;
        this.data = new SimpleContainerData(1);
        this.data.set(0, be.getUnlockedSlots());
        this.addDataSlots(this.data);
        registerProperty(new ServerProperty<>(PropertyTypes.FUZZY_MODE, be::isExporterFuzzyMode, be::setExporterFuzzyMode));
        registerProperty(new ServerProperty<>(PropertyTypes.SCHEDULING_MODE, be::getExporterSchedulingModeType, be::setExporterSchedulingModeType));
        registerProperty(new ServerProperty<>(PropertyTypes.REDSTONE_MODE, be::getExporterRedstoneMode, be::setExporterRedstoneMode));
        initSlots(player, filter, upgrades, be.getAiUpgradeContainer());
    }

    private void initSlots(Player player, ResourceContainer filter, UpgradeContainer upgrades, Container aiCont) {
        for (int i = 0; i < HighSpeedExporterBlockEntity.MAX_FILTER_SLOTS; i++) {
            final int slotIdx = i;
            int col = i % 9, row = i / 9;
            this.addSlot(new ResourceSlot(filter, i, FILTER_HELP, 8 + col * 18, 18 + row * 18, ResourceSlotType.FILTER) {
                @Override public boolean isActive() { return slotIdx < getUnlockedSlots(); }
            });
        }
        this.addSlot(new Slot(aiCont, 0, 184, 7) {
            @Override public boolean mayPlace(ItemStack stack) { return stack.is(ModItems.AI_PROCESSOR.get()); }
            @Override public int getMaxStackSize() { return HighSpeedExporterBlockEntity.MAX_AI_PROCESSORS; }
        });
for (int i = 0; i < Math.min(3, upgrades.getContainerSize()); i++) {
this.addSlot(new UpgradeSlot(upgrades, i, 184, 29 + i * 18));
}
addPlayerInventory(player.getInventory(), 8, 122);
this.transferManager.addBiTransfer(player.getInventory(), upgrades);
this.transferManager.addFilterTransfer(player.getInventory());
}
public int getUnlockedSlots() {
return (exporter != null && exporter.getLevel() != null && !exporter.getLevel().isClientSide()) ? exporter.getUnlockedSlots() : data.get(0);
}
public ExportingIndicator getIndicator(int idx) { return indicators.get(idx); }
public int getIndicatorsCount() { return Math.min(getUnlockedSlots(), indicators.size()); }
@Override
public void broadcastChanges() {
if (exporter != null) {
this.data.set(0, exporter.getUnlockedSlots());
if (this.player instanceof ServerPlayer sp) indicators.detectChanges(sp);
}
super.broadcastChanges();
}
@Override public void indicatorChanged(int idx, ExportingIndicator ind) { indicators.set(idx, ind); }
@Override
public boolean stillValid(Player player) {
return exporter == null || (!exporter.isRemoved() && player.distanceToSqr(exporter.getBlockPos().getCenter()) <= 64.0);
}
}
