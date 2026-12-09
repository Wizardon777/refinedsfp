package com.wizardon007.refinedsfp.block;

import com.mojang.serialization.MapCodec;
import com.wizardon007.refinedsfp.blockentity.BaseMachineBlockEntity;
import com.wizardon007.refinedsfp.blockentity.ChemicalMechanicalPolisherBlockEntity;
import com.wizardon007.refinedsfp.blockentity.EnrichmentChamberBlockEntity;
import com.wizardon007.refinedsfp.blockentity.GateAndJunctionFormerBlockEntity;
import com.wizardon007.refinedsfp.blockentity.MetallizationPackagerBlockEntity;
import com.wizardon007.refinedsfp.blockentity.WaterIonizerBlockEntity;
import com.wizardon007.refinedsfp.registry.ModBlockEntities;
import com.wizardon007.refinedsfp.registry.ModFluids;
import com.wizardon007.refinedsfp.registry.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import org.jetbrains.annotations.Nullable;

import java.util.function.Supplier;

public class MachineBlock extends BaseEntityBlock {
    public static final MapCodec<MachineBlock> CODEC = simpleCodec(props -> new MachineBlock(props, null));
    public static final EnumProperty<Direction> FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    private final Supplier<? extends BlockEntityType<?>> beType;

    public MachineBlock(Properties properties, Supplier<? extends BlockEntityType<?>> beType) {
        super(properties);
        this.beType = beType;
        this.registerDefaultState(this.stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(POWERED, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return CODEC;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED);
    }

    @Nullable
    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return this.defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof BaseMachineBlockEntity machineBE) {
            machineBE.dropContents(level, pos);
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected void affectNeighborsAfterRemoval(BlockState state, ServerLevel level, BlockPos pos, boolean movedByPiston) {
        if (level.getBlockEntity(pos) instanceof BaseMachineBlockEntity machineBE) {
            machineBE.dropContents(level, pos);
        }
        super.affectNeighborsAfterRemoval(state, level, pos, movedByPiston);
    }

    @Override
    public RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hitResult) {
        BlockEntity be = level.getBlockEntity(pos);

        if (be instanceof WaterIonizerBlockEntity ionizer && stack.is(Items.WATER_BUCKET)) {
            int current = ionizer.getInputTank().getAmountAsInt(0);
            if (current + 1000 <= 10_000) {
                if (!level.isClientSide()) {
                    ionizer.getInputTank().set(0, FluidResource.of(Fluids.WATER), current + 1000);
                    ionizer.setChanged();
                    if (!player.isCreative()) {
                        player.setItemInHand(hand, new ItemStack(Items.BUCKET));
                    }
                    level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
                }
                return InteractionResult.SUCCESS;
            }
        }

        if (be instanceof WaterIonizerBlockEntity ionizer && stack.is(Items.BUCKET)) {
            int current = ionizer.getOutputTank().getAmountAsInt(0);
            if (current >= 1000) {
                if (!level.isClientSide()) {
                    int rem = current - 1000;
                    ionizer.getOutputTank().set(0, rem > 0 ? FluidResource.of(ModFluids.IONIZED_WATER_SOURCE.get()) : FluidResource.EMPTY, rem);
                    ionizer.setChanged();
                    if (!player.isCreative()) {
                        stack.shrink(1);
                        ItemStack filled = new ItemStack(ModItems.IONIZED_WATER_BUCKET.get());
                        if (stack.isEmpty()) {
                            player.setItemInHand(hand, filled);
                        } else if (!player.getInventory().add(filled)) {
                            player.drop(filled, false);
                        }
                    }
                    level.playSound(null, pos, SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 1.0F, 1.0F);
                }
                return InteractionResult.SUCCESS;
            }
        }

        if (be instanceof ChemicalMechanicalPolisherBlockEntity cmp && stack.is(ModItems.IONIZED_WATER_BUCKET.get())) {
            int current = cmp.getFluidTank().getAmountAsInt(0);
            if (current + 1000 <= 10_000) {
                if (!level.isClientSide()) {
                    cmp.getFluidTank().set(0, FluidResource.of(ModFluids.IONIZED_WATER_SOURCE.get()), current + 1000);
                    cmp.setChanged();
                    if (!player.isCreative()) {
                        player.setItemInHand(hand, new ItemStack(Items.BUCKET));
                    }
                    level.playSound(null, pos, SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 1.0F, 1.0F);
                }
                return InteractionResult.SUCCESS;
            }
        }

        return super.useItemOn(stack, state, level, pos, player, hand, hitResult);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof BaseMachineBlockEntity machineBE) {
            player.openMenu(machineBE, pos);
        }
        return InteractionResult.SUCCESS;
    }

    @Nullable
    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return beType != null ? beType.get().create(pos, state) : null;
    }

    @Nullable
    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        if (level.isClientSide()) return null;

        if (type == ModBlockEntities.CMP_BE.get()) {
            return createTickerHelper(type, ModBlockEntities.CMP_BE.get(), ChemicalMechanicalPolisherBlockEntity::serverTick);
        }
        if (type == ModBlockEntities.WATER_IONIZER_BE.get()) {
            return createTickerHelper(type, ModBlockEntities.WATER_IONIZER_BE.get(), WaterIonizerBlockEntity::serverTick);
        }
        if (type == ModBlockEntities.GATE_FORMER_BE.get()) {
            return createTickerHelper(type, ModBlockEntities.GATE_FORMER_BE.get(), GateAndJunctionFormerBlockEntity::serverTick);
        }
        if (type == ModBlockEntities.PACKAGER_BE.get()) {
            return createTickerHelper(type, ModBlockEntities.PACKAGER_BE.get(), MetallizationPackagerBlockEntity::serverTick);
        }
        if (type == ModBlockEntities.ENRICHMENT_CHAMBER_BE.get()) {
            return createTickerHelper(type, ModBlockEntities.ENRICHMENT_CHAMBER_BE.get(), EnrichmentChamberBlockEntity::serverTick);
        }

        return null;
    }
}
