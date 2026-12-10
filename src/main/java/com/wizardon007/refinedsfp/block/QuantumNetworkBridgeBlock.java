package com.wizardon007.refinedsfp.block;
import com.wizardon007.refinedsfp.blockentity.QuantumNetworkBridgeBlockEntity;
import com.wizardon007.refinedsfp.item.QuantumEntanglementCardItem;
import com.wizardon007.refinedsfp.registry.*;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.*;
import net.minecraft.world.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.*;
import net.minecraft.world.level.block.entity.*;
import net.minecraft.world.level.block.state.*;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.Nullable;
public class QuantumNetworkBridgeBlock extends Block implements EntityBlock {
    public static final BooleanProperty LINKED = BooleanProperty.create("linked");
    public QuantumNetworkBridgeBlock(Properties props) { super(props); registerDefaultState(stateDefinition.any().setValue(LINKED, false)); }
    @Override protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> b) { b.add(LINKED); }
    @Nullable @Override public BlockEntity newBlockEntity(BlockPos pos, BlockState state) { return new QuantumNetworkBridgeBlockEntity(pos, state); }
    @Nullable @Override public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level l, BlockState s, BlockEntityType<T> t) {
        return l.isClientSide() ? null : (lvl, p, st, be) -> { if (be instanceof QuantumNetworkBridgeBlockEntity qb) QuantumNetworkBridgeBlockEntity.serverTick(lvl, p, st, qb); };
    }
    @Override protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!level.isClientSide() && level.getBlockEntity(pos) instanceof QuantumNetworkBridgeBlockEntity qb) {
            if (player.isShiftKeyDown()) { qb.setFrequency(""); player.sendSystemMessage(Component.literal("Cleared Quantum Frequency.").withStyle(ChatFormatting.GRAY)); }
            else {
                String f = qb.getFrequency().isEmpty() ? "Unlinked" : qb.getFrequency();
                player.sendSystemMessage(Component.literal("Quantum Bridge [" + f + "] | Nodes: " + qb.getLinkedCount() + " | " + qb.getCurrentEnergyUsage() + " FE/t").withStyle(ChatFormatting.AQUA));
            }
        }
        return InteractionResult.SUCCESS;
    }
    @Override protected InteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
        if (stack.getItem() instanceof QuantumEntanglementCardItem && level.getBlockEntity(pos) instanceof QuantumNetworkBridgeBlockEntity qb) {
            if (!level.isClientSide()) {
                String cardFreq = stack.get(ModDataComponents.QUANTUM_FREQUENCY.get());
                if (cardFreq != null && !cardFreq.isEmpty()) {
                    qb.setFrequency(cardFreq);
                    level.playSound(null, pos, SoundEvents.ENDER_EYE_DEATH, SoundSource.BLOCKS, 0.8f, 1.3f);
                    player.sendSystemMessage(Component.literal("Bridge tuned to " + cardFreq + " (" + qb.getLinkedCount() + " nodes)").withStyle(ChatFormatting.LIGHT_PURPLE));
                } else if (!qb.getFrequency().isEmpty()) {
                    stack.set(ModDataComponents.QUANTUM_FREQUENCY.get(), qb.getFrequency());
                    player.sendSystemMessage(Component.literal("Copied frequency " + qb.getFrequency() + " to card").withStyle(ChatFormatting.AQUA));
                } else {
                    player.sendSystemMessage(Component.literal("Shift + Right-Click air with card first to generate a frequency.").withStyle(ChatFormatting.YELLOW));
                }
            }
            return InteractionResult.SUCCESS;
        }
        return super.useItemOn(stack, state, level, pos, player, hand, hit);
    }
}

