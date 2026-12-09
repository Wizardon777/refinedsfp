package com.wizardon007.refinedsfp.block;

import com.wizardon007.refinedsfp.blockentity.MainframePartBlockEntity;
import com.wizardon007.refinedsfp.blockentity.PhotonicCoreBlockEntity;
import com.wizardon007.refinedsfp.util.MainframeMultiblockValidator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.ScheduledTickAccess;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;

public class MainframePartBlock extends Block implements EntityBlock {
    public static final BooleanProperty FORMED = BooleanProperty.create("formed");
    public static final BooleanProperty NORTH = BlockStateProperties.NORTH;
    public static final BooleanProperty EAST = BlockStateProperties.EAST;
    public static final BooleanProperty SOUTH = BlockStateProperties.SOUTH;
    public static final BooleanProperty WEST = BlockStateProperties.WEST;
    public static final BooleanProperty UP = BlockStateProperties.UP;
    public static final BooleanProperty DOWN = BlockStateProperties.DOWN;

    public MainframePartBlock(Properties properties) {
        super(properties);
        this.registerDefaultState(this.stateDefinition.any()
            .setValue(FORMED, false)
            .setValue(NORTH, false).setValue(EAST, false)
            .setValue(SOUTH, false).setValue(WEST, false)
            .setValue(UP, false).setValue(DOWN, false));
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext ctx) {
        Level lvl = ctx.getLevel();
        BlockPos p = ctx.getClickedPos();
        return this.defaultBlockState()
            .setValue(NORTH, lvl.getBlockState(p.north()).is(this))
            .setValue(EAST, lvl.getBlockState(p.east()).is(this))
            .setValue(SOUTH, lvl.getBlockState(p.south()).is(this))
            .setValue(WEST, lvl.getBlockState(p.west()).is(this))
            .setValue(UP, lvl.getBlockState(p.above()).is(this))
            .setValue(DOWN, lvl.getBlockState(p.below()).is(this));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FORMED, NORTH, EAST, SOUTH, WEST, UP, DOWN);
    }

    @Override
    protected BlockState updateShape(BlockState state, LevelReader level, ScheduledTickAccess scheduledTick, BlockPos pos, Direction dir, BlockPos neighborPos, BlockState neighborState, RandomSource random) {
        boolean same = neighborState.is(this);
        return switch (dir) {
            case NORTH -> state.setValue(NORTH, same);
            case EAST -> state.setValue(EAST, same);
            case SOUTH -> state.setValue(SOUTH, same);
            case WEST -> state.setValue(WEST, same);
            case UP -> state.setValue(UP, same);
            case DOWN -> state.setValue(DOWN, same);
        };
    }

    @Override
    protected boolean skipRendering(BlockState state, BlockState adjacentState, Direction side) {
        return adjacentState.is(this) || super.skipRendering(state, adjacentState, side);
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new MainframePartBlockEntity(pos, state);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide()) {
            PhotonicCoreBlockEntity controller = MainframeMultiblockValidator.findController(level, pos);
            if (controller != null && !controller.isFormed()) controller.revalidate();
            if (controller != null && controller.isFormed()) {
                player.openMenu(controller, controller.getBlockPos());
            } else {
                player.sendSystemMessage(Component.literal("AI Mainframe incomplete (requires 3x3x3 to 9x9x9 shell with Photonic Cores inside)"));
            }
        }
        return InteractionResult.SUCCESS;
    }
}
