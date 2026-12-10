package com.wizardon007.refinedsfp.blockentity;

import com.wizardon007.refinedsfp.registry.ModBlockEntities;
import com.wizardon007.refinedsfp.registry.ModItems;
import com.wizardon007.refinedsfp.util.SidedResourceHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import org.jetbrains.annotations.Nullable;

public class GateAndJunctionFormerBlockEntity extends BaseMachineBlockEntity {
    public static final Identifier RS_BASIC_PROCESSOR_ID = Identifier.fromNamespaceAndPath("refinedstorage", "basic_processor");
    public static final Identifier RS_CONSTRUCTION_CORE_ID = Identifier.fromNamespaceAndPath("refinedstorage", "construction_core");
    public static final Identifier RS_DESTRUCTION_CORE_ID = Identifier.fromNamespaceAndPath("refinedstorage", "destruction_core");

    // Slot 0: Silicon Wafer / Basic Processor, Slot 1: Copper Ingot / Glowstone Dust / Quartz, Slot 2: Output
    private final ItemStacksResourceHandler itemHandler = new ItemStacksResourceHandler(3) {
        @Override
        public boolean isValid(int index, ItemResource resource) {
            Item basicProc = BuiltInRegistries.ITEM.getValue(RS_BASIC_PROCESSOR_ID);
            return switch (index) {
                case 0 -> resource.is(ModItems.SILICON_WAFER.get()) || (basicProc != null && resource.is(basicProc));
                case 1 -> resource.is(Items.COPPER_INGOT) || resource.is(Items.GLOWSTONE_DUST) || resource.is(Items.QUARTZ);
                default -> false;
            };
        }

        @Override
        protected void onContentsChanged(int index, ItemStack previousContents) {
            setChanged();
        }
    };

    public GateAndJunctionFormerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.GATE_FORMER_BE.get(), pos, state);
        this.baseMaxProgress = 160; // 8 seconds
        this.baseEnergyPerTick = 50;
    }

    public ItemStacksResourceHandler getItemHandler() {
        return itemHandler;
    }

    @Override
    public ResourceHandler<ItemResource> getExposedItemHandler(@Nullable Direction s) {
        return new SidedResourceHandler<>(itemHandler, getWorldSideMode(s), i -> i < 2, i -> i == 2);
    }

    @Override
    public ItemStacksResourceHandler getMachineItems() {
        return itemHandler;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, GateAndJunctionFormerBlockEntity be) {
        be.tickAutoIO();
        ItemStack result = be.getRecipeResult();
        if (result.isEmpty() || !be.canAcceptOutput(result)) {
            if (be.progress > 0) {
                be.progress = 0;
                be.setChanged();
            }
            return;
        }

        if (be.consumeEnergyForTick()) {
            be.progress++;
            if (be.progress >= be.getEffectiveMaxProgress()) {
                be.finishProcess(result);
                be.progress = 0;
            }
            be.setChanged();
        }
    }

    private ItemStack getRecipeResult() {
        if (itemHandler.getAmountAsInt(0) < 1 || itemHandler.getAmountAsInt(1) < 1) {
            return ItemStack.EMPTY;
        }
        ItemResource in0 = itemHandler.getResource(0);
        ItemResource in1 = itemHandler.getResource(1);

        if (in0.is(ModItems.SILICON_WAFER.get()) && in1.is(Items.COPPER_INGOT)) {
            return new ItemStack(ModItems.BINNED_WAFER.get(), 1);
        }

        Item basicProc = BuiltInRegistries.ITEM.getValue(RS_BASIC_PROCESSOR_ID);
        if (basicProc != null && in0.is(basicProc)) {
            Identifier targetId = null;
            if (in1.is(Items.GLOWSTONE_DUST)) {
                targetId = RS_CONSTRUCTION_CORE_ID;
            } else if (in1.is(Items.QUARTZ)) {
                targetId = RS_DESTRUCTION_CORE_ID;
            }
            if (targetId != null) {
                Item out = BuiltInRegistries.ITEM.getValue(targetId);
                return out != null ? new ItemStack(out, 1) : ItemStack.EMPTY;
            }
        }
        return ItemStack.EMPTY;
    }

    private boolean canAcceptOutput(ItemStack result) {
        ItemResource currentOut = itemHandler.getResource(2);
        int currentAmt = itemHandler.getAmountAsInt(2);
        if (currentOut.isEmpty()) return true;
        if (!currentOut.is(result.getItem())) return false;
        return currentAmt + result.getCount() <= result.getMaxStackSize();
    }

    private void finishProcess(ItemStack result) {
        ItemResource in0 = itemHandler.getResource(0);
        int rem0 = itemHandler.getAmountAsInt(0) - 1;
        itemHandler.set(0, rem0 > 0 ? in0 : ItemResource.EMPTY, rem0);

        ItemResource in1 = itemHandler.getResource(1);
        int rem1 = itemHandler.getAmountAsInt(1) - 1;
        itemHandler.set(1, rem1 > 0 ? in1 : ItemResource.EMPTY, rem1);

        int newOutCount = itemHandler.getAmountAsInt(2) + result.getCount();
        itemHandler.set(2, ItemResource.of(result), newOutCount);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        itemHandler.serialize(output.child("Items"));
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        input.child("Items").ifPresent(itemHandler::deserialize);
    }
}
