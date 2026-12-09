package com.wizardon007.refinedsfp.blockentity;

import com.wizardon007.refinedsfp.registry.ModBlockEntities;
import com.wizardon007.refinedsfp.registry.ModBlocks;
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

public class EnrichmentChamberBlockEntity extends BaseMachineBlockEntity {
    public static final Identifier RS_QUARTZ_ENRICHED_IRON_ID = Identifier.fromNamespaceAndPath("refinedstorage", "quartz_enriched_iron");
    public static final Identifier RS_QUARTZ_ENRICHED_COPPER_ID = Identifier.fromNamespaceAndPath("refinedstorage", "quartz_enriched_copper");

    // Slot 0: Quartz, Slot 1: Iron/Copper Ingot, Slot 2: Output
    private final ItemStacksResourceHandler itemHandler = new ItemStacksResourceHandler(3) {
        @Override
        public boolean isValid(int index, ItemResource resource) {
            return switch (index) {
                case 0 -> resource.is(Items.QUARTZ);
                case 1 -> resource.is(Items.IRON_INGOT) || resource.is(Items.COPPER_INGOT) || resource.is(Items.GLASS);
                default -> false;
            };
        }

        @Override
        protected void onContentsChanged(int index, ItemStack previousContents) {
            setChanged();
        }
    };

    public EnrichmentChamberBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.ENRICHMENT_CHAMBER_BE.get(), pos, state);
        this.baseMaxProgress = 100; // 5 seconds
        this.baseEnergyPerTick = 40;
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

    public static void serverTick(Level level, BlockPos pos, BlockState state, EnrichmentChamberBlockEntity be) {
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
                be.craftItem(result);
                be.progress = 0;
            }
            be.setChanged();
        }
    }

    private ItemStack getRecipeResult() {
        ItemResource quartz = itemHandler.getResource(0);
        ItemResource metal = itemHandler.getResource(1);

        if (!quartz.is(Items.QUARTZ) || itemHandler.getAmountAsInt(0) < 1 || itemHandler.getAmountAsInt(1) < 1) {
            return ItemStack.EMPTY;
        }

        if (metal.is(Items.IRON_INGOT)) {
            Item out = BuiltInRegistries.ITEM.getValue(RS_QUARTZ_ENRICHED_IRON_ID);
            return out != null ? new ItemStack(out, 2) : ItemStack.EMPTY;
        }
        if (metal.is(Items.COPPER_INGOT)) {
            Item out = BuiltInRegistries.ITEM.getValue(RS_QUARTZ_ENRICHED_COPPER_ID);
            return out != null ? new ItemStack(out, 2) : ItemStack.EMPTY;
        }
        if (metal.is(Items.GLASS)) {
            return new ItemStack(ModBlocks.QUARTZ_ENRICHED_GLASS.get(), 1);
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

    private void craftItem(ItemStack result) {
        int remQuartz = itemHandler.getAmountAsInt(0) - 1;
        itemHandler.set(0, remQuartz > 0 ? ItemResource.of(Items.QUARTZ) : ItemResource.EMPTY, remQuartz);

        ItemResource metalRes = itemHandler.getResource(1);
        int remMetal = itemHandler.getAmountAsInt(1) - 1;
        itemHandler.set(1, remMetal > 0 ? metalRes : ItemResource.EMPTY, remMetal);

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
