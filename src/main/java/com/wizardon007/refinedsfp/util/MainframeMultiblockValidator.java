package com.wizardon007.refinedsfp.util;

import com.wizardon007.refinedsfp.blockentity.PhotonicCoreBlockEntity;
import com.wizardon007.refinedsfp.registry.ModBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public final class MainframeMultiblockValidator {
    public record ValidationResult(boolean valid, BlockPos min, BlockPos max, BlockPos controllerPos, List<BlockPos> cores, List<BlockPos> coProcessors) {
        public static final ValidationResult INVALID = new ValidationResult(false, BlockPos.ZERO, BlockPos.ZERO, BlockPos.ZERO, List.of(), List.of());
    }

    private MainframeMultiblockValidator() {}

    public static boolean isMultiblockBlock(BlockState state) {
        return state.is(ModBlocks.PHOTONIC_CORE.get())
            || state.is(ModBlocks.NEURAL_CO_PROCESSOR.get())
            || state.is(ModBlocks.MAINFRAME_CASING.get())
            || state.is(ModBlocks.QUARTZ_ENRICHED_GLASS.get());
    }

    public static ValidationResult validateFrom(Level level, BlockPos start) {
        if (!isMultiblockBlock(level.getBlockState(start))) return ValidationResult.INVALID;

        Set<BlockPos> visited = new HashSet<>();
        ArrayDeque<BlockPos> queue = new ArrayDeque<>();
        visited.add(start.immutable());
        queue.add(start.immutable());

        int minX = start.getX(), maxX = start.getX();
        int minY = start.getY(), maxY = start.getY();
        int minZ = start.getZ(), maxZ = start.getZ();

        while (!queue.isEmpty()) {
            BlockPos cur = queue.poll();
            for (Direction dir : Direction.values()) {
                BlockPos nxt = cur.relative(dir);
                if (!visited.contains(nxt) && isMultiblockBlock(level.getBlockState(nxt))) {
                    visited.add(nxt);
                    queue.add(nxt);
                    minX = Math.min(minX, nxt.getX()); maxX = Math.max(maxX, nxt.getX());
                    minY = Math.min(minY, nxt.getY()); maxY = Math.max(maxY, nxt.getY());
                    minZ = Math.min(minZ, nxt.getZ()); maxZ = Math.max(maxZ, nxt.getZ());
                    if (maxX - minX >= 9 || maxY - minY >= 9 || maxZ - minZ >= 9) return ValidationResult.INVALID;
                }
            }
        }

        int dx = maxX - minX + 1, dy = maxY - minY + 1, dz = maxZ - minZ + 1;
        if (dx < 3 || dy < 3 || dz < 3 || dx > 9 || dy > 9 || dz > 9) return ValidationResult.INVALID;
        if (visited.size() != dx * dy * dz) return ValidationResult.INVALID;

        List<BlockPos> cores = new ArrayList<>();
        List<BlockPos> coProcessors = new ArrayList<>();
        for (int y = minY; y <= maxY; y++) {
            for (int z = minZ; z <= maxZ; z++) {
                for (int x = minX; x <= maxX; x++) {
                    BlockPos p = new BlockPos(x, y, z);
                    BlockState st = level.getBlockState(p);
                    int onBoundary = (x == minX || x == maxX ? 1 : 0) + (y == minY || y == maxY ? 1 : 0) + (z == minZ || z == maxZ ? 1 : 0);
                    if (onBoundary >= 2) {
                        if (!st.is(ModBlocks.MAINFRAME_CASING.get())) return ValidationResult.INVALID;
                    } else if (onBoundary == 1) {
                        if (!st.is(ModBlocks.MAINFRAME_CASING.get()) && !st.is(ModBlocks.QUARTZ_ENRICHED_GLASS.get())) return ValidationResult.INVALID;
                    } else {
                        if (st.is(ModBlocks.PHOTONIC_CORE.get())) cores.add(p);
                        else if (st.is(ModBlocks.NEURAL_CO_PROCESSOR.get())) coProcessors.add(p);
                        else if (!st.is(ModBlocks.MAINFRAME_CASING.get())) return ValidationResult.INVALID;
                    }
                }
            }
        }

        if (cores.isEmpty()) return ValidationResult.INVALID;
        cores.sort(Comparator.comparingInt((BlockPos p) -> p.getY()).thenComparingInt((BlockPos p) -> p.getZ()).thenComparingInt((BlockPos p) -> p.getX()));
        return new ValidationResult(true, new BlockPos(minX, minY, minZ), new BlockPos(maxX, maxY, maxZ), cores.get(0), cores, coProcessors);
    }

    @Nullable
    public static PhotonicCoreBlockEntity findController(Level level, BlockPos pos) {
        ValidationResult res = validateFrom(level, pos);
        if (!res.valid()) return null;
        return level.getBlockEntity(res.controllerPos()) instanceof PhotonicCoreBlockEntity core ? core : null;
    }
}
