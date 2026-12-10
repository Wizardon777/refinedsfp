package com.wizardon007.refinedsfp.network;

import com.refinedmods.refinedstorage.common.api.support.resource.PlatformResourceKey;
import com.refinedmods.refinedstorage.common.support.resource.ResourceCodecs;
import com.wizardon007.refinedsfp.RefinedSemiconductorFabricationPlant;
import com.wizardon007.refinedsfp.client.PatternGridSideOverlay;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.List;

public record MainframeCraftablesSyncPacket(List<PlatformResourceKey> keys) implements CustomPacketPayload {
    public static final Type<MainframeCraftablesSyncPacket> TYPE =
        new Type<>(Identifier.fromNamespaceAndPath(RefinedSemiconductorFabricationPlant.MODID, "mainframe_craftables_sync"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MainframeCraftablesSyncPacket> STREAM_CODEC =
        StreamCodec.composite(
            ResourceCodecs.STREAM_CODEC.apply(ByteBufCodecs.list()),
            MainframeCraftablesSyncPacket::keys,
            MainframeCraftablesSyncPacket::new
        );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(MainframeCraftablesSyncPacket pkt, IPayloadContext ctx) {
        ctx.enqueueWork(() -> PatternGridSideOverlay.addCraftables(pkt.keys()));
    }
}
