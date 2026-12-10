package com.wizardon007.refinedsfp.util;

import com.refinedmods.refinedstorage.api.core.Action;
import com.refinedmods.refinedstorage.api.network.energy.EnergyStorage;
import com.refinedmods.refinedstorage.common.Platform;
import com.refinedmods.refinedstorage.common.controller.ControllerBlockEntity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.LevelChunk;
import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.ChunkEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;

import java.lang.reflect.Field;

public final class ControllerBufferEnforcer {
    public static final long TARGET_CONTROLLER_CAPACITY = 20_000L;

    private ControllerBufferEnforcer() {}

    public static void register() {
        NeoForge.EVENT_BUS.addListener((ServerStartedEvent e) -> enforceConfig());
        NeoForge.EVENT_BUS.addListener((ChunkEvent.Load e) -> {
            if (!(e.getLevel() instanceof ServerLevel serverLevel) || !(e.getChunk() instanceof LevelChunk chunk)) return;
            serverLevel.getServer().execute(() -> {
                for (BlockEntity be : chunk.getBlockEntities().values()) {
                    if (be instanceof ControllerBlockEntity controller) {
                        enforceBlockEntity(controller);
                    }
                }
            });
        });
        NeoForge.EVENT_BUS.addListener((PlayerInteractEvent.RightClickBlock e) -> {
            if (!e.getLevel().isClientSide() && e.getLevel().getBlockEntity(e.getPos()) instanceof ControllerBlockEntity controller) {
                enforceBlockEntity(controller);
            }
        });
    }

    public static void enforceConfig() {
        try {
            Object controllerEntry = Platform.INSTANCE.getConfig().getController();
            Field field = controllerEntry.getClass().getDeclaredField("energyCapacity");
            field.setAccessible(true);
            if (field.get(controllerEntry) instanceof ModConfigSpec.LongValue longValue && longValue.get() != TARGET_CONTROLLER_CAPACITY) {
                longValue.set(TARGET_CONTROLLER_CAPACITY);
                longValue.save();
            }
        } catch (Throwable ignored) {}
    }

    public static void enforceBlockEntity(ControllerBlockEntity controller) {
        try {
            EnergyStorage storage = controller.getEnergyStorage();
            if (storage == null || storage.getCapacity() == TARGET_CONTROLLER_CAPACITY || storage.getCapacity() == Long.MAX_VALUE) return;
            if (storage.getStored() > TARGET_CONTROLLER_CAPACITY) {
                storage.extract(storage.getStored() - TARGET_CONTROLLER_CAPACITY, Action.EXECUTE);
            }
            Object target = storage;
            for (Class<?> c = storage.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                for (Field f : c.getDeclaredFields()) {
                    if (EnergyStorage.class.isAssignableFrom(f.getType())) {
                        f.setAccessible(true);
                        Object inner = f.get(storage);
                        if (inner != null) target = inner;
                    }
                }
            }
            for (Class<?> c = target.getClass(); c != null && c != Object.class; c = c.getSuperclass()) {
                try {
                    Field capField = c.getDeclaredField("capacity");
                    capField.setAccessible(true);
                    capField.setLong(target, TARGET_CONTROLLER_CAPACITY);
                    controller.setChanged();
                    if (controller.getLevel() != null) {
                        controller.getLevel().sendBlockUpdated(controller.getBlockPos(), controller.getBlockState(), controller.getBlockState(), 3);
                    }
                    break;
                } catch (NoSuchFieldException ignored) {}
            }
        } catch (Throwable ignored) {}
    }
}
