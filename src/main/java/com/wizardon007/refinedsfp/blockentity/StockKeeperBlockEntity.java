package com.wizardon007.refinedsfp.blockentity;

import com.refinedmods.refinedstorage.api.autocrafting.calculation.CancellationToken;
import com.refinedmods.refinedstorage.api.network.autocrafting.AutocraftingNetworkComponent;
import com.refinedmods.refinedstorage.api.network.energy.EnergyNetworkComponent;
import com.refinedmods.refinedstorage.api.network.impl.node.SimpleNetworkNode;
import com.refinedmods.refinedstorage.api.network.storage.StorageNetworkComponent;
import com.refinedmods.refinedstorage.api.resource.ResourceKey;
import com.refinedmods.refinedstorage.api.storage.Actor;
import com.refinedmods.refinedstorage.common.api.RefinedStorageApi;
import com.refinedmods.refinedstorage.common.api.support.network.InWorldNetworkNodeContainer;
import com.refinedmods.refinedstorage.common.api.support.network.NetworkNodeContainerProvider;
import com.refinedmods.refinedstorage.common.support.PlayerAwareBlockEntity;
import com.refinedmods.refinedstorage.common.support.resource.FluidResource;
import com.refinedmods.refinedstorage.common.support.resource.ItemResource;
import com.wizardon007.refinedsfp.menu.StockKeeperMenu;
import com.wizardon007.refinedsfp.registry.ModBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

public class StockKeeperBlockEntity extends BlockEntity implements MenuProvider, PlayerAwareBlockEntity {
    public static final int SLOT_COUNT = 18;
    public static final int KIND_EMPTY = 0, KIND_ITEM = 1, KIND_FLUID = 2;
    public static final int STATUS_EMPTY = 0, STATUS_OFFLINE = 1, STATUS_DISABLED = 2,
                            STATUS_STOCKED = 3, STATUS_CRAFTING = 4, STATUS_MISSING = 5, STATUS_NO_PATTERN = 6;

    public static class SlotEntry {
        public int kind = KIND_EMPTY;
        public String id = "";
        public long target = 64;
        public long batch = 16;
        public boolean enabled = true;
        public long currentStock = 0;
        public int status = STATUS_EMPTY;
        public String diagnostic = "";
    }

    private final SimpleNetworkNode networkNode = new SimpleNetworkNode(8L);
    private final NetworkNodeContainerProvider containerProvider = RefinedStorageApi.INSTANCE.createNetworkNodeContainerProvider();
    private final InWorldNetworkNodeContainer mainContainer;
    private final SlotEntry[] slots = new SlotEntry[SLOT_COUNT];
    private @Nullable UUID placedBy;
    private boolean initialized = false;
    public boolean networkOnline = false;
    private int scanTimer = 0;

    public StockKeeperBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.STOCK_KEEPER_BE.get(), pos, state);
        for (int i = 0; i < SLOT_COUNT; i++) slots[i] = new SlotEntry();
        this.mainContainer = RefinedStorageApi.INSTANCE.createNetworkNodeContainer(this, this.networkNode).build();
        this.containerProvider.addContainer(this.mainContainer);
    }

    public SlotEntry getSlot(int index) { return slots[index]; }
    public NetworkNodeContainerProvider getContainerProvider() { return containerProvider; }
    @Override public void setPlacedBy(UUID playerId) { this.placedBy = playerId; setChanged(); }
    public static void serverTick(Level level, BlockPos pos, BlockState state, StockKeeperBlockEntity be) {
        if (!be.initialized) {
            be.initialized = true;
            RefinedStorageApi.INSTANCE.initializeNetworkNodeContainer(be.mainContainer, level, () -> {});
        }
        var net = be.networkNode.getNetwork();
        boolean active = net != null && net.getComponent(EnergyNetworkComponent.class).getStored() > 0;
        be.networkOnline = active;
        if (state.hasProperty(com.wizardon007.refinedsfp.block.StockKeeperBlock.ACTIVE)
                && state.getValue(com.wizardon007.refinedsfp.block.StockKeeperBlock.ACTIVE) != active) {
            level.setBlock(pos, state.setValue(com.wizardon007.refinedsfp.block.StockKeeperBlock.ACTIVE, active), 3);
        }
        be.networkNode.setActive(active);
        be.networkNode.doWork();

        if (++be.scanTimer >= 20) {
            be.scanTimer = 0;
            be.evaluateSlots(active);
        }
    }

    public @Nullable ResourceKey resolveKey(SlotEntry e) {
        if (e.kind == KIND_ITEM && !e.id.isEmpty()) {
            Item item = BuiltInRegistries.ITEM.getValue(Identifier.parse(e.id));
            return (item != null && item != Items.AIR) ? new ItemResource(item) : null;
        }
        if (e.kind == KIND_FLUID && !e.id.isEmpty()) {
            Fluid fluid = BuiltInRegistries.FLUID.getValue(Identifier.parse(e.id));
            return (fluid != null && fluid != Fluids.EMPTY) ? new FluidResource(fluid) : null;
        }
        return null;
    }

    public void evaluateSlots(boolean active) {
        var net = networkNode.getNetwork();
        StorageNetworkComponent storage = active && net != null ? net.getComponent(StorageNetworkComponent.class) : null;
        AutocraftingNetworkComponent crafting = active && net != null ? net.getComponent(AutocraftingNetworkComponent.class) : null;

        for (SlotEntry e : slots) {
            ResourceKey key = resolveKey(e);
            if (key == null) {
                e.status = STATUS_EMPTY;
                e.currentStock = 0;
                e.diagnostic = "";
                continue;
            }
            if (!e.enabled) {
                e.status = STATUS_DISABLED;
                e.currentStock = storage != null ? storage.get(key) : 0;
                e.diagnostic = "Slot paused";
                continue;
            }
            if (!active || storage == null || crafting == null) {
                e.status = STATUS_OFFLINE;
                e.currentStock = 0;
                e.diagnostic = "Network offline";
                continue;
            }
            long stock = storage.get(key);
            e.currentStock = stock;
            if (stock >= e.target) {
                e.status = STATUS_STOCKED;
                e.diagnostic = "Target reached";
                continue;
            }
            if (crafting.getPatternsByOutput(key).isEmpty()) {
                e.status = STATUS_NO_PATTERN;
                e.diagnostic = "No autocrafting pattern";
                continue;
            }
            long toRequest = Math.max(1L, Math.min(e.batch, e.target - stock));
            var res = crafting.ensureTask(key, toRequest, Actor.EMPTY, CancellationToken.NONE);
            switch (res) {
                case TASK_CREATED, TASK_ALREADY_RUNNING -> {
                    e.status = STATUS_CRAFTING;
                    e.diagnostic = "Crafting batch (" + toRequest + ")";
                }
                case MISSING_RESOURCES -> {
                    e.status = STATUS_MISSING;
                    if (e.diagnostic.isEmpty() || !e.diagnostic.startsWith("Missing:")) {
                        e.diagnostic = "Missing ingredients";
                    }
                    crafting.getPreview(key, toRequest, CancellationToken.NONE).thenAccept(opt -> opt.ifPresent(prev -> {
                        for (var pi : prev.items()) {
                            if (pi.missing() > 0) {
                                e.diagnostic = "Missing: " + pi.missing() + "x " + formatKeyName(pi.resource());
                                return;
                            }
                        }
                    }));
                }
            }
        }
    }

    private static String formatKeyName(ResourceKey key) {
        if (key instanceof ItemResource ir) return ir.item().getName(ir.toItemStack()).getString();
        if (key instanceof FluidResource fr) return fr.fluid().getFluidType().getDescription().getString();
        return key.toString();
    }

    public void updateSlotConfig(int idx, int kind, String id, long target, long batch, boolean enabled) {
        if (idx < 0 || idx >= SLOT_COUNT) return;
        SlotEntry e = slots[idx];
        e.kind = kind;
        e.id = id == null ? "" : id;
        e.target = Math.max(1L, target);
        e.batch = Math.max(1L, batch);
        e.enabled = enabled;
        e.diagnostic = "";
        setChanged();
        if (level != null && !level.isClientSide()) {
            evaluateSlots(networkNode.isActive());
        }
    }

    @Override
    public void setRemoved() {
        if (level != null && !level.isClientSide()) {
            RefinedStorageApi.INSTANCE.removeNetworkNodeContainer(mainContainer, level);
        }
        super.setRemoved();
    }

    @Override public Component getDisplayName() { return Component.translatable("container.refinedsfp.stock_keeper"); }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int id, Inventory inv, Player player) {
        return new StockKeeperMenu(id, inv, this);
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        for (int i = 0; i < SLOT_COUNT; i++) {
            ValueOutput c = output.child("Slot" + i);
            c.putInt("Kind", slots[i].kind);
            c.putString("Id", slots[i].id);
            c.putLong("Target", slots[i].target);
            c.putLong("Batch", slots[i].batch);
            c.putBoolean("Enabled", slots[i].enabled);
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        for (int i = 0; i < SLOT_COUNT; i++) {
            final int idx = i;
            input.child("Slot" + i).ifPresent(c -> {
                slots[idx].kind = c.getIntOr("Kind", KIND_EMPTY);
                slots[idx].id = c.getStringOr("Id", "");
                slots[idx].target = c.getLongOr("Target", 64L);
                slots[idx].batch = c.getLongOr("Batch", 16L);
                slots[idx].enabled = c.getBooleanOr("Enabled", true);
            });
        }
    }
}
