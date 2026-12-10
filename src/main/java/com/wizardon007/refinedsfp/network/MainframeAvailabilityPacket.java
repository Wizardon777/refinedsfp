package com.wizardon007.refinedsfp.network;
import com.wizardon007.refinedsfp.RefinedSemiconductorFabricationPlant;
import com.wizardon007.refinedsfp.client.PatternGridSideOverlay;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.neoforged.neoforge.network.handling.IPayloadContext;
public record MainframeAvailabilityPacket(boolean available, int usedSlots, int totalSlots) implements CustomPacketPayload {
    public static final Type<MainframeAvailabilityPacket> TYPE = new Type<>(Identifier.fromNamespaceAndPath(RefinedSemiconductorFabricationPlant.MODID, "mainframe_availability"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MainframeAvailabilityPacket> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.BOOL, MainframeAvailabilityPacket::available, ByteBufCodecs.VAR_INT, MainframeAvailabilityPacket::usedSlots, ByteBufCodecs.VAR_INT, MainframeAvailabilityPacket::totalSlots, MainframeAvailabilityPacket::new);
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    public static void handle(MainframeAvailabilityPacket pkt, IPayloadContext ctx) { ctx.enqueueWork(() -> PatternGridSideOverlay.setMainframeStatus(pkt.available(), pkt.usedSlots(), pkt.totalSlots())); }
}
