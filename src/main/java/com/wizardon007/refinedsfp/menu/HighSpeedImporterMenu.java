package com.wizardon007.refinedsfp.menu;

import com.refinedmods.refinedstorage.api.resource.filter.FilterMode;
import com.refinedmods.refinedstorage.common.api.support.resource.ResourceContainer;
import com.refinedmods.refinedstorage.common.support.RedstoneMode;
import com.refinedmods.refinedstorage.common.support.containermenu.*;
import com.refinedmods.refinedstorage.common.support.resource.ResourceContainerData;
import com.refinedmods.refinedstorage.common.support.resource.ResourceContainerImpl;
import com.refinedmods.refinedstorage.common.upgrade.UpgradeContainer;
import com.refinedmods.refinedstorage.common.upgrade.UpgradeDestinations;
import com.refinedmods.refinedstorage.common.upgrade.UpgradeSlot;
import com.refinedmods.refinedstorage.common.util.IdentifierUtil;
import com.wizardon007.refinedsfp.blockentity.HighSpeedImporterBlockEntity;
import com.wizardon007.refinedsfp.registry.ModItems;
import com.wizardon007.refinedsfp.registry.ModMenus;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerData;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class HighSpeedImporterMenu extends AbstractResourceContainerMenu {
    private static final Component FILTER_HELP = IdentifierUtil.createTranslation("gui", "importer.filter_help");
    private final @Nullable HighSpeedImporterBlockEntity importer;
    private final ContainerData data;

    public HighSpeedImporterMenu(int id, Inventory inv, ResourceContainerData containerData) {
        super(ModMenus.HIGH_SPEED_IMPORTER_MENU.get(), id);
        this.importer = null;
        this.data = new SimpleContainerData(1);
        this.data.set(0, 9);
        this.addDataSlots(this.data);
        registerProperty(new ClientProperty<>(PropertyTypes.FILTER_MODE, FilterMode.BLOCK));
        registerProperty(new ClientProperty<>(PropertyTypes.FUZZY_MODE, false));
        registerProperty(new ClientProperty<>(PropertyTypes.REDSTONE_MODE, RedstoneMode.IGNORE));
        initSlots(inv.player, ResourceContainerImpl.createForFilter(containerData), new UpgradeContainer(UpgradeDestinations.IMPORTER), new SimpleContainer(1));
    }

    public HighSpeedImporterMenu(int id, Player player, HighSpeedImporterBlockEntity be, ResourceContainer filter, UpgradeContainer upgrades) {
        super(ModMenus.HIGH_SPEED_IMPORTER_MENU.get(), id, player);
        this.importer = be;
        this.data = new SimpleContainerData(1);
        this.data.set(0, be.getUnlockedSlots());
        this.addDataSlots(this.data);
        registerProperty(new ServerProperty<>(PropertyTypes.FILTER_MODE, be::getImporterFilterMode, be::setImporterFilterMode));
        registerProperty(new ServerProperty<>(PropertyTypes.FUZZY_MODE, be::isImporterFuzzyMode, be::setImporterFuzzyMode));
        registerProperty(new ServerProperty<>(PropertyTypes.REDSTONE_MODE, be::getImporterRedstoneMode, be::setImporterRedstoneMode));
        initSlots(player, filter, upgrades, be.getAiUpgradeContainer());
    }

    private void initSlots(Player player, ResourceContainer filter, UpgradeContainer upgrades, Container aiCont) {
        for (int i = 0; i < HighSpeedImporterBlockEntity.MAX_FILTER_SLOTS; i++) {
            final int slotIdx = i;
            int col = i % 9, row = i / 9;
            this.addSlot(new ResourceSlot(filter, i, FILTER_HELP, 8 + col * 18, 18 + row * 18, ResourceSlotType.FILTER) {
                @Override public boolean isActive() { return slotIdx < getUnlockedSlots(); }
            });
        }
        this.addSlot(new Slot(aiCont, 0, 184, 7) {
            @Override public boolean mayPlace(ItemStack stack) { return stack.is(ModItems.AI_PROCESSOR.get()); }
            @Override public int getMaxStackSize() { return HighSpeedImporterBlockEntity.MAX_AI_PROCESSORS; }
        });
        for (int i = 0; i < Math.min(3, upgrades.getContainerSize()); i++) {
            this.addSlot(new UpgradeSlot(upgrades, i, 184, 29 + i * 18));
        }
        addPlayerInventory(player.getInventory(), 8, 122);
        this.transferManager.addBiTransfer(player.getInventory(), upgrades);
        this.transferManager.addFilterTransfer(player.getInventory());
    }

    public int getUnlockedSlots() {
        return (importer != null && importer.getLevel() != null && !importer.getLevel().isClientSide()) ? importer.getUnlockedSlots() : data.get(0);
    }

    @Override
    public void broadcastChanges() {
        if (importer != null) this.data.set(0, importer.getUnlockedSlots());
        super.broadcastChanges();
    }

    @Override
    public boolean stillValid(Player player) {
        return importer == null || (!importer.isRemoved() && player.distanceToSqr(importer.getBlockPos().getCenter()) <= 64.0);
    }
}
