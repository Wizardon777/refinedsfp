package com.wizardon007.refinedsfp.item;

import com.refinedmods.refinedstorage.common.api.RefinedStorageApi;
import com.refinedmods.refinedstorage.common.api.storage.AbstractStorageContainerBlockItem;
import com.refinedmods.refinedstorage.common.api.storage.SerializableStorage;
import com.refinedmods.refinedstorage.common.api.storage.StorageRepository;
import com.refinedmods.refinedstorage.common.api.storage.StorageType;
import com.refinedmods.refinedstorage.common.api.support.HelpTooltipComponent;
import com.refinedmods.refinedstorage.common.content.Blocks;
import com.refinedmods.refinedstorage.common.storage.StorageTypes;
import com.refinedmods.refinedstorage.common.util.IdentifierUtil;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.inventory.tooltip.TooltipComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Optional;
import java.util.function.Supplier;

public class AdvancedStorageBlockItem extends AbstractStorageContainerBlockItem {
    private final long capacity;
    private final boolean fluid;
    private final Supplier<? extends Item> storagePart;
    private final Component helpText;

    public AdvancedStorageBlockItem(Block block, Properties properties, long capacity, boolean fluid, Supplier<? extends Item> storagePart, String translationKey) {
        super(block, properties.stacksTo(1).fireResistant(), RefinedStorageApi.INSTANCE.getStorageContainerItemHelper());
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
        return new ItemStack(Blocks.INSTANCE.getMachineCasing(), count);
    }

    @Override
    protected ItemStack createSecondaryDisassemblyByproduct(int count) {
        return new ItemStack(storagePart.get(), count);
    }

    @Override
    protected boolean placeBlock(BlockPlaceContext context, BlockState state) {
        if (context.getPlayer() instanceof ServerPlayer serverPlayer
            && !RefinedStorageApi.INSTANCE.canPlaceNetworkNode(serverPlayer, context.getLevel(), context.getClickedPos(), state)) {
            return false;
        }
        return super.placeBlock(context, state);
    }

    @Override
    public Optional<TooltipComponent> getTooltipImage(ItemStack stack) {
        return Optional.of(new HelpTooltipComponent(helpText));
    }
}
