package com.wizardon007.refinedsfp.item;

import com.refinedmods.refinedstorage.common.api.RefinedStorageApi;
import com.refinedmods.refinedstorage.common.api.storage.AbstractStorageContainerItem;
import com.refinedmods.refinedstorage.common.api.storage.SerializableStorage;
import com.refinedmods.refinedstorage.common.api.storage.StorageRepository;
import com.refinedmods.refinedstorage.common.api.storage.StorageType;
import com.refinedmods.refinedstorage.common.api.support.HelpTooltipComponent;
import com.refinedmods.refinedstorage.common.content.Items;
import com.refinedmods.refinedstorage.common.storage.StorageTypes;
import com.refinedmods.refinedstorage.common.util.IdentifierUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Optional;
import java.util.function.Supplier;

public class AdvancedStorageDiskItem extends AbstractStorageContainerItem {
    private final long capacity;
    private final boolean fluid;
    private final Supplier<? extends Item> storagePart;
    private final Component helpText;

    public AdvancedStorageDiskItem(Properties properties, long capacity, boolean fluid, Supplier<? extends Item> storagePart, String translationKey) {
        super(properties.stacksTo(1).fireResistant(), RefinedStorageApi.INSTANCE.getStorageContainerItemHelper());
        this.capacity = capacity;
        this.fluid = fluid;
        this.storagePart = storagePart;
        this.helpText = Component.translatable(translationKey + ".help");
    }

    @Override
    protected Long getCapacity() { return capacity; }

    @Override
    protected String formatAmount(long amount) {
        return fluid ? IdentifierUtil.format(amount / 1000L) + " B" : IdentifierUtil.format(amount);
    }

    @Override
    protected SerializableStorage createStorage(StorageRepository repository) {
        StorageType type = fluid ? StorageTypes.FLUID : StorageTypes.ITEM;
        return type.create(capacity, repository::markAsChanged);
    }

    @Override
    protected ItemStack createPrimaryDisassemblyByproduct(int count) {
        return new ItemStack(Items.INSTANCE.getStorageHousing(), count);
    }

    @Override
    protected ItemStack createSecondaryDisassemblyByproduct(int count) {
        return new ItemStack(storagePart.get(), count);
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        return Optional.of(new HelpTooltipComponent(helpText));
    }
}
