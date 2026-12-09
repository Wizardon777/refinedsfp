package com.wizardon007.refinedsfp.blockentity;

import com.wizardon007.refinedsfp.registry.ModBlockEntities;
import com.wizardon007.refinedsfp.registry.ModItems;
import com.wizardon007.refinedsfp.util.SidedResourceHandler;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.neoforged.neoforge.transfer.ResourceHandler;
import org.jetbrains.annotations.Nullable;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;

public class MetallizationPackagerBlockEntity extends BaseMachineBlockEntity {
    public static final Identifier RS_BASIC_PROCESSOR_ID = Identifier.fromNamespaceAndPath("refinedstorage", "basic_processor");
    public static final Identifier RS_IMPROVED_PROCESSOR_ID = Identifier.fromNamespaceAndPath("refinedstorage", "improved_processor");
    public static final Identifier RS_ADVANCED_PROCESSOR_ID = Identifier.fromNamespaceAndPath("refinedstorage", "advanced_processor");

    // Slot 0: Processor Die, Slot 1: Iron/Gold/Diamond, Slot 2: Processor Output
    private final ItemStacksResourceHandler itemHandler = new ItemStacksResourceHandler(3) {
        @Override
        public boolean isValid(int index, ItemResource resource) {
            return switch (index) {
                case 0 -> resource.is(ModItems.PROCESSOR_DIE.get()) || resource.is(BuiltInRegistries.ITEM.getValue(RS_ADVANCED_PROCESSOR_ID));
                case 1 -> resource.is(Items.IRON_INGOT) || resource.is(Items.GOLD_INGOT) || resource.is(Items.DIAMOND) || resource.is(Items.EMERALD);
                default -> false;
            };
        }

        @Override
        protected void onContentsChanged(int index, ItemStack previousContents) {
            setChanged();
        }
    };

    public MetallizationPackagerBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.PACKAGER_BE.get(), pos, state);
        this.baseMaxProgress = 200; // 10 seconds
        this.baseEnergyPerTick = 60;
    }

    public ItemStacksResourceHandler getItemHandler() {
        return itemHandler;
    }

    @Override
    public ResourceHandler<ItemResource> getExposedItemHandler(@Nullable Direction s) { return new SidedResourceHandler<>(itemHandler, getWorldSideMode(s), i -> i < 2, i -> i == 2); }
    @Override
    public ItemStacksResourceHandler getMachineItems() {
        return itemHandler;
    }

    public static void serverTick(Level level, BlockPos pos, BlockState state, MetallizationPackagerBlockEntity be) {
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
        ItemResource die = itemHandler.getResource(0);
        ItemResource catalyst = itemHandler.getResource(1);

        if (itemHandler.getAmountAsInt(0) < 1 || itemHandler.getAmountAsInt(1) < 1) {
            return ItemStack.EMPTY;
        }
        Item advProc = BuiltInRegistries.ITEM.getValue(RS_ADVANCED_PROCESSOR_ID);
        if (advProc != null && die.is(advProc) && catalyst.is(Items.EMERALD)) {
            return new ItemStack(ModItems.AI_PROCESSOR.get(), 1);
        }
        if (!die.is(ModItems.PROCESSOR_DIE.get())) {
            return ItemStack.EMPTY;
        }

        Identifier targetId = null;
        if (catalyst.is(Items.IRON_INGOT)) {
            targetId = RS_BASIC_PROCESSOR_ID;
        } else if (catalyst.is(Items.GOLD_INGOT)) {
            targetId = RS_IMPROVED_PROCESSOR_ID;
        } else if (catalyst.is(Items.DIAMOND)) {
            targetId = RS_ADVANCED_PROCESSOR_ID;
        }

        if (targetId == null) return ItemStack.EMPTY;
        Item out = BuiltInRegistries.ITEM.getValue(targetId);
        return out != null ? new ItemStack(out, 1) : ItemStack.EMPTY;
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
        int remDie = itemHandler.getAmountAsInt(0) - 1;
        itemHandler.set(0, remDie > 0 ? in0 : ItemResource.EMPTY, remDie);

        ItemResource cat = itemHandler.getResource(1);
        int remCat = itemHandler.getAmountAsInt(1) - 1;
        itemHandler.set(1, remCat > 0 ? cat : ItemResource.EMPTY, remCat);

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
