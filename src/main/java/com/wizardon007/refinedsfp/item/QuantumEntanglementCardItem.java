package com.wizardon007.refinedsfp.item;
import com.wizardon007.refinedsfp.registry.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import java.util.UUID;
public class QuantumEntanglementCardItem extends Item {
    public QuantumEntanglementCardItem(Properties props) { super(props); }
    @Override public boolean isFoil(ItemStack stack) { return stack.has(ModDataComponents.QUANTUM_FREQUENCY.get()); }
    @Override public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (player.isShiftKeyDown()) {
            if (!level.isClientSide()) {
                String freq = "Q-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
                stack.set(ModDataComponents.QUANTUM_FREQUENCY.get(), freq);
                player.sendSystemMessage(Component.literal("Attuned Quantum Frequency: " + freq).withStyle(ChatFormatting.LIGHT_PURPLE));
            }
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }
}
