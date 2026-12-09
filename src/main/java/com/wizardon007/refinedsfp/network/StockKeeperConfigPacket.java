package com.wizardon007.refinedsfp.network;

import com.wizardon007.refinedsfp.RefinedSemiconductorFabricationPlant;
import com.wizardon007.refinedsfp.blockentity.StockKeeperBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record StockKeeperConfigPacket(
    BlockPos pos, int slot, int kind, String id, long target, long batch, boolean enabled
) implements CustomPacketPayload {
    public static final Type<StockKeeperConfigPacket> TYPE =
        new Type<>(Identifier.fromNamespaceAndPath(RefinedSemiconductorFabricationPlant.MODID, "stock_keeper_config"));

    public static final StreamCodec<RegistryFriendlyByteBuf, StockKeeperConfigPacket> STREAM_CODEC =
        StreamCodec.of(
            (buf, p) -> {
                buf.writeBlockPos(p.pos);
                buf.writeVarInt(p.slot);
                buf.writeVarInt(p.kind);
                ByteBufCodecs.STRING_UTF8.encode(buf, p.id);
                buf.writeVarLong(p.target);
                buf.writeVarLong(p.batch);
                buf.writeBoolean(p.enabled);
            },
            buf -> new StockKeeperConfigPacket(
                buf.readBlockPos(),
                buf.readVarInt(),
                buf.readVarInt(),
                ByteBufCodecs.STRING_UTF8.decode(buf),
                buf.readVarLong(),
                buf.readVarLong(),
                buf.readBoolean()
            )
        );

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void handle(StockKeeperConfigPacket pkt, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player() instanceof ServerPlayer sp && sp.level().getBlockEntity(pkt.pos) instanceof StockKeeperBlockEntity sk) {
                sk.updateSlotConfig(pkt.slot, pkt.kind, pkt.id, pkt.target, pkt.batch, pkt.enabled);
                StockKeeperSyncPacket.sendTo(sp, sk);
            }
        });
    }
}
