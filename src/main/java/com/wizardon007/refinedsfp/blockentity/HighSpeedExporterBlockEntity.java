package com.wizardon007.refinedsfp.blockentity;

import com.refinedmods.refinedstorage.api.network.node.exporter.ExporterTransferStrategy;
import com.refinedmods.refinedstorage.common.api.support.resource.ResourceContainer;
import com.refinedmods.refinedstorage.common.exporter.AbstractExporterBlockEntity;
import com.refinedmods.refinedstorage.common.exporter.ExporterData;
import com.refinedmods.refinedstorage.common.support.FilterWithFuzzyMode;
import com.refinedmods.refinedstorage.common.support.RedstoneMode;
import com.refinedmods.refinedstorage.common.support.SchedulingModeContainer;
import com.refinedmods.refinedstorage.common.support.SchedulingModeType;
import com.refinedmods.refinedstorage.common.support.exportingindicator.ExportingIndicator;
import com.refinedmods.refinedstorage.common.support.exportingindicator.ExportingIndicators;
import com.refinedmods.refinedstorage.common.support.resource.ResourceContainerData;
import com.refinedmods.refinedstorage.common.support.resource.ResourceContainerImpl;
import com.refinedmods.refinedstorage.common.upgrade.UpgradeContainer;
import com.refinedmods.refinedstorage.neoforge.exporter.ForgeExporterBlockEntity;
import com.wizardon007.refinedsfp.menu.HighSpeedExporterMenu;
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
import java.util.ArrayList;
import java.util.List;

public class HighSpeedExporterBlockEntity extends ForgeExporterBlockEntity {
    public static final int MAX_FILTER_SLOTS = 45;
    public static final int MAX_AI_PROCESSORS = 4;
    private static final int OPERATIONS_PER_TICK = 16;

    private final SimpleContainer aiUpgradeContainer = new SimpleContainer(1) {
        @Override public int getMaxStackSize() { return MAX_AI_PROCESSORS; }
        @Override public boolean canPlaceItem(int slot, ItemStack stack) { return stack.is(ModItems.AI_PROCESSOR.get()); }
        @Override public void setChanged() { super.setChanged(); HighSpeedExporterBlockEntity.this.setChanged(); }
    };

    public HighSpeedExporterBlockEntity(BlockPos pos, BlockState state) {
        super(pos, state);
        this.mainNetworkNode.setEnergyUsage(64L);
        install45SlotFilter();
    }

    private void install45SlotFilter() {
        try {
            ResourceContainer bigContainer = ResourceContainerImpl.createForFilter(MAX_FILTER_SLOTS);
            FilterWithFuzzyMode bigFilter = FilterWithFuzzyMode.createAndListenForFilters(
                bigContainer, this::setChanged, this.mainNetworkNode::setFilters
            );
            Field filterField = AbstractExporterBlockEntity.class.getDeclaredField("filter");
            filterField.setAccessible(true);
            filterField.set(this, bigFilter);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
    }

    private FilterWithFuzzyMode getFilterObj() {
        try {
            Field f = AbstractExporterBlockEntity.class.getDeclaredField("filter");
            f.setAccessible(true);
            return (FilterWithFuzzyMode) f.get(this);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
    }

    public ResourceContainer getFilterContainer() { return getFilterObj().getFilterContainer(); }

    public UpgradeContainer getUpgradeContainerInstance() {
        try {
            Field u = AbstractExporterBlockEntity.class.getDeclaredField("upgradeContainer");
            u.setAccessible(true);
            return (UpgradeContainer) u.get(this);
        } catch (ReflectiveOperationException e) { throw new IllegalStateException(e); }
    }

    public Container getAiUpgradeContainer() { return aiUpgradeContainer; }
    public int getAiProcessorCount() { ItemStack st = aiUpgradeContainer.getItem(0); return st.isEmpty() ? 0 : Math.min(MAX_AI_PROCESSORS, st.getCount()); }
    public int getUnlockedSlots() { return 9 * (1 + getAiProcessorCount()); }

    public SchedulingModeType getExporterSchedulingModeType() {
        try {
            Field s = AbstractExporterBlockEntity.class.getDeclaredField("schedulingModeContainer");
            s.setAccessible(true);
            return ((SchedulingModeContainer) s.get(this)).getType();
        } catch (ReflectiveOperationException e) { return SchedulingModeType.DEFAULT; }
    }

    public void setExporterSchedulingModeType(SchedulingModeType type) {
        try {
            Field s = AbstractExporterBlockEntity.class.getDeclaredField("schedulingModeContainer");
            s.setAccessible(true);
            ((SchedulingModeContainer) s.get(this)).setType(type);
            setChanged();
        } catch (ReflectiveOperationException ignored) {}
    }

    public boolean isExporterFuzzyMode() { return getFilterObj().isFuzzyMode(); }
    public void setExporterFuzzyMode(boolean fuzzy) { getFilterObj().setFuzzyMode(fuzzy); }
    public RedstoneMode getExporterRedstoneMode() { return super.getRedstoneMode(); }
    public void setExporterRedstoneMode(RedstoneMode mode) { super.setRedstoneMode(mode); }

    public ExportingIndicators createExportingIndicators() {
        try {
            java.lang.reflect.Method m = AbstractExporterBlockEntity.class.getDeclaredMethod("getExportingIndicators");
            m.setAccessible(true);
            return (ExportingIndicators) m.invoke(this);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException(e);
        }
    }

    @Override public Component getName() { return Component.literal("High-Speed ").append(super.getName()); }
    @Override public BlockEntityType<?> getType() { return ModBlockEntities.HIGH_SPEED_EXPORTER_BE.get(); }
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

    @Override public ExporterData getMenuData() { return new ExporterData(ResourceContainerData.of(getFilterContainer()), createExportingIndicators().getAll()); }
    @Override public StreamEncoder<RegistryFriendlyByteBuf, ExporterData> getMenuCodec() { return ExporterData.STREAM_CODEC.cast(); }
    @Override public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new HighSpeedExporterMenu(id, player, this, getFilterContainer(), getUpgradeContainerInstance(), createExportingIndicators());
    }
}
