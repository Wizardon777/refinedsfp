package com.wizardon007.refinedsfp.network;

import com.refinedmods.refinedstorage.common.api.autocrafting.PatternProviderItem;
import com.refinedmods.refinedstorage.common.autocrafting.patterngrid.PatternGridContainerMenu;
import com.wizardon007.refinedsfp.RefinedSemiconductorFabricationPlant;
import com.wizardon007.refinedsfp.registry.ModDataComponents;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.HashMap;
import java.util.Map;

public record SetPatternInputSidesPayload(Map<String, Integer> sides) implements CustomPacketPayload {
    public static final Type<SetPatternInputSidesPayload> TYPE =
        new Type<>(Identifier.fromNamespaceAndPath(RefinedSemiconductorFabricationPlant.MODID, "set_pattern_input_sides"));

    public static final StreamCodec<FriendlyByteBuf, SetPatternInputSidesPayload> STREAM_CODEC =
        StreamCodec.composite(
            ByteBufCodecs.map(HashMap::new, ByteBufCodecs.STRING_UTF8, ByteBufCodecs.VAR_INT),
            SetPatternInputSidesPayload::sides,
            SetPatternInputSidesPayload::new
        );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(SetPatternInputSidesPayload payload, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player().containerMenu instanceof PatternGridContainerMenu menu) {
                Map<String, Integer> clean = new HashMap<>();
                for (var e : payload.sides().entrySet()) {
                    if (e.getValue() != null && e.getValue() > 0 && e.getValue() <= 6) {
                        clean.put(e.getKey(), e.getValue());
                    }
                }
                for (Slot slot : menu.slots) {
                    if (slot.container != ctx.player().getInventory() && slot.hasItem()) {
                        ItemStack stack = slot.getItem();
                        if (stack.getItem() instanceof PatternProviderItem) {
                            if (clean.isEmpty()) stack.remove(ModDataComponents.INPUT_SIDES.get());
                            else stack.set(ModDataComponents.INPUT_SIDES.get(), Map.copyOf(clean));
                            slot.set(stack);
                            slot.setChanged();
                            menu.broadcastChanges();
                        }
                    }
                }
            }
        });
    }
}
