package com.wizardon007.refinedsfp.blockentity;

import com.refinedmods.refinedstorage.common.api.support.network.NetworkNodeContainerProvider;
import com.wizardon007.refinedsfp.registry.ModBlockEntities;
import com.wizardon007.refinedsfp.util.MainframeMultiblockValidator;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class MainframePartBlockEntity extends BlockEntity {
    public MainframePartBlockEntity(BlockPos pos, BlockState state) {
        super(ModBlockEntities.MAINFRAME_PART_BE.get(), pos, state);
    }

    @Nullable
    public NetworkNodeContainerProvider getNetworkProvider() {
        if (level == null) return null;
        PhotonicCoreBlockEntity controller = MainframeMultiblockValidator.findController(level, worldPosition);
        return (controller != null && controller.isFormed()) ? controller.getContainerProvider() : null;
    }
}
