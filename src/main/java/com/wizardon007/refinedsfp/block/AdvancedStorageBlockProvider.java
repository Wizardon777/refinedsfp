package com.wizardon007.refinedsfp.block;

import com.refinedmods.refinedstorage.common.api.RefinedStorageApi;
import com.refinedmods.refinedstorage.common.api.storage.SerializableStorage;
import com.refinedmods.refinedstorage.common.api.storage.StorageBlockProvider;
import com.refinedmods.refinedstorage.common.api.storage.StorageType;
import com.refinedmods.refinedstorage.common.api.support.resource.ResourceFactory;
import com.refinedmods.refinedstorage.common.storage.StorageTypes;
import com.wizardon007.refinedsfp.registry.ModMenus;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.entity.BlockEntityType;

import java.util.function.Supplier;

public class AdvancedStorageBlockProvider implements StorageBlockProvider {
    private final long capacity;
    private final boolean fluid;
    private final long energyUsage;
    private final Component displayName;
    private final Supplier<BlockEntityType<?>> beType;

    public AdvancedStorageBlockProvider(String name, long capacity, boolean fluid, long energyUsage, Supplier<BlockEntityType<?>> beType) {
        this.capacity = capacity;
        this.fluid = fluid;
        this.energyUsage = energyUsage;
        this.displayName = Component.translatable("block.refinedsfp." + name);
        this.beType = beType;
    }

    @Override
    public SerializableStorage createStorage(Runnable listener) {
        StorageType type = fluid ? StorageTypes.FLUID : StorageTypes.ITEM;
        return type.create(capacity, listener);
    }

    @Override
    public Component getDisplayName() { return displayName; }

    @Override
    public long getEnergyUsage() { return energyUsage; }

    @Override
    public ResourceFactory getResourceFactory() {
        return fluid ? RefinedStorageApi.INSTANCE.getFluidResourceFactory() : RefinedStorageApi.INSTANCE.getItemResourceFactory();
    }

    @Override
    public BlockEntityType<?> getBlockEntityType() { return beType.get(); }

    @Override
    public MenuType<?> getMenuType() {
        return fluid ? ModMenus.FLUID_STORAGE_BLOCK_MENU.get() : ModMenus.ITEM_STORAGE_BLOCK_MENU.get();
    }
}
