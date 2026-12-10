package com.wizardon007.refinedsfp.blockentity;

import com.refinedmods.refinedstorage.api.resource.filter.FilterMode;
import com.refinedmods.refinedstorage.common.api.support.resource.ResourceContainer;
import com.refinedmods.refinedstorage.common.importer.AbstractImporterBlockEntity;
import com.refinedmods.refinedstorage.common.support.FilterWithFuzzyMode;
import com.refinedmods.refinedstorage.common.support.RedstoneMode;
import com.refinedmods.refinedstorage.common.support.resource.ResourceContainerData;
import com.refinedmods.refinedstorage.common.support.resource.ResourceContainerImpl;
import com.refinedmods.refinedstorage.common.upgrade.UpgradeContainer;
import com.refinedmods.refinedstorage.neoforge.importer.ForgeImporterBlockEntity;
import com.wizardon007.refinedsfp.menu.HighSpeedImporterMenu;
import com.wizardon007.refinedsfp.registry.ModBlockEntities;
import com.wizardon007.refinedsfp.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamEncoder;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

import java.lang.reflect.Field;

public class HighSpeedImporterBlockEntity extends ForgeImporterBlockEntity {
    public static final int MAX_FILTER_SLOTS = 45;
    public static final int MAX_AI_PROCESSORS = 4;
    private static final int OPERATIONS_PER_TICK = 16;

    private final SimpleContainer aiUpgradeContainer = new SimpleContainer(1) {
        @Override public int getMaxStackSize() { return MAX_AI_PROCESSORS; }
        @Override public boolean canPlaceItem(int slot, ItemStack stack) { return stack.is(ModItems.AI_PROCESSOR.get()); }
        @Override public void setChanged() { super.setChanged(); HighSpeedImporterBlockEntity.this.setChanged(); }
    };

    public HighSpeedImporterBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
        this.mainNetworkNode.setEnergyUsage(64L);
        install45SlotFilter();
    }

    private void install45SlotFilter() {
        try {
            ResourceContainer bigContainer = ResourceContainerImpl.createForFilter(MAX_FILTER_SLOTS);
            FilterWithFuzzyMode bigFilter = FilterWithFuzzyMode.createAndListenForUniqueFilters(
                bigContainer, this::setChanged, this.mainNetworkNode::setFilters
            );
            Field filterField = AbstractImporterBlockEntity.class.getDeclaredField("filter");
            filterField.setAccessible(true);
            filterField.set(this, bigFilter);
            this.mainNetworkNode.setNormalizer(bigFilter.createNormalizer());
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    private FilterWithFuzzyMode getFilterObj() {
        try {
            Field f = AbstractImporterBlockEntity.class.getDeclaredField("filter");
            f.setAccessible(true);
            return (FilterWithFuzzyMode) f.get(this);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
    }

    public ResourceContainer getFilterContainer() { return getFilterObj().getFilterContainer(); }

    public UpgradeContainer getUpgradeContainerInstance() {
        try {
            Field u = AbstractImporterBlockEntity.class.getDeclaredField("upgradeContainer");
            u.setAccessible(true);
            return (UpgradeContainer) u.get(this);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
    }

    public Container getAiUpgradeContainer() { return aiUpgradeContainer; }
    public int getAiProcessorCount() { ItemStack st = aiUpgradeContainer.getItem(0); return st.isEmpty() ? 0 : Math.min(MAX_AI_PROCESSORS, st.getCount()); }
    public int getUnlockedSlots() { return 9 * (1 + getAiProcessorCount()); }
    public FilterMode getImporterFilterMode() { return this.mainNetworkNode.getFilterMode(); }
    public void setImporterFilterMode(FilterMode mode) { this.mainNetworkNode.setFilterMode(mode); setChanged(); }
    public boolean isImporterFuzzyMode() { return getFilterObj().isFuzzyMode(); }
    public void setImporterFuzzyMode(boolean fuzzy) { getFilterObj().setFuzzyMode(fuzzy); }
    public RedstoneMode getImporterRedstoneMode() { return super.getRedstoneMode(); }
    public void setImporterRedstoneMode(RedstoneMode mode) { super.setRedstoneMode(mode); }

    @Override public Component getName() { return Component.literal("High-Speed ").append(super.getName()); }
    @Override public BlockEntityType<?> getType() { return ModBlockEntities.HIGH_SPEED_IMPORTER_BE.get(); }
    @Override public void doWork() { for (int i = 0; i < OPERATIONS_PER_TICK; i++) this.mainNetworkNode.doWork(); }

    @Override
    public void saveAdditional(ValueOutput out) {
        super.saveAdditional(out);
        if (!aiUpgradeContainer.getItem(0).isEmpty()) out.putInt("AiProcessors", aiUpgradeContainer.getItem(0).getCount());
    }

    @Override
    public void loadAdditional(ValueInput in) {
        super.loadAdditional(in);
        int c = Math.min(MAX_AI_PROCESSORS, Math.max(0, in.getIntOr("AiProcessors", 0)));
        aiUpgradeContainer.setItem(0, c > 0 ? new ItemStack(ModItems.AI_PROCESSOR.get(), c) : ItemStack.EMPTY);
    }

    @Override
    public void preRemoveSideEffects(BlockPos pos, BlockState state) {
        super.preRemoveSideEffects(pos, state);
        if (this.level != null) Containers.dropContents(this.level, pos, aiUpgradeContainer);
    }

    @Override public ResourceContainerData getMenuData() { return ResourceContainerData.of(getFilterContainer()); }
    @Override public StreamEncoder<RegistryFriendlyByteBuf, ResourceContainerData> getMenuCodec() { return ResourceContainerData.STREAM_CODEC.cast(); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new HighSpeedImporterMenu(id, player, this, getFilterContainer(), getUpgradeContainerInstance());
    }
}
