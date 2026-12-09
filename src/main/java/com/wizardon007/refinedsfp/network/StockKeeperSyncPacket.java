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
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.ArrayList;
import java.util.List;

public record StockKeeperSyncPacket(BlockPos pos, boolean online, List<SlotSnapshot> entries) implements CustomPacketPayload {
    public record SlotSnapshot(int kind, String id, long target, long batch, boolean enabled, long currentStock, int status, String diagnostic) {}

    public static final Type<StockKeeperSyncPacket> TYPE =
        new Type<>(Identifier.fromNamespaceAndPath(RefinedSemiconductorFabricationPlant.MODID, "stock_keeper_sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, StockKeeperSyncPacket> STREAM_CODEC =
        StreamCodec.of(
            (buf, pkt) -> {
                buf.writeBlockPos(pkt.pos);
                buf.writeBoolean(pkt.online);
                buf.writeVarInt(pkt.entries.size());
                for (SlotSnapshot s : pkt.entries) {
                    buf.writeVarInt(s.kind);
                    ByteBufCodecs.STRING_UTF8.encode(buf, s.id);
                    buf.writeVarLong(s.target);
                    buf.writeVarLong(s.batch);
                    buf.writeBoolean(s.enabled);
                    buf.writeVarLong(s.currentStock);
                    buf.writeVarInt(s.status);
                    ByteBufCodecs.STRING_UTF8.encode(buf, s.diagnostic);
                }
            },
            buf -> {
                BlockPos pos = buf.readBlockPos();
                boolean online = buf.readBoolean();
                int count = buf.readVarInt();
                List<SlotSnapshot> list = new ArrayList<>(count);
                for (int i = 0; i < count; i++) {
                    list.add(new SlotSnapshot(
                        buf.readVarInt(),
                        ByteBufCodecs.STRING_UTF8.decode(buf),
                        buf.readVarLong(),
                        buf.readVarLong(),
                        buf.readBoolean(),
                        buf.readVarLong(),
                        buf.readVarInt(),
                        ByteBufCodecs.STRING_UTF8.decode(buf)
                    ));
                }
                return new StockKeeperSyncPacket(pos, online, list);
            }
        );

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void sendTo(ServerPlayer player, StockKeeperBlockEntity sk) {
        List<SlotSnapshot> list = new ArrayList<>(StockKeeperBlockEntity.SLOT_COUNT);
        for (int i = 0; i < StockKeeperBlockEntity.SLOT_COUNT; i++) {
            var e = sk.getSlot(i);
            list.add(new SlotSnapshot(e.kind, e.id, e.target, e.batch, e.enabled, e.currentStock, e.status, e.diagnostic));
        }
        PacketDistributor.sendToPlayer(player, new StockKeeperSyncPacket(sk.getBlockPos(), sk.networkOnline, list));
    }

    public static void handle(StockKeeperSyncPacket pkt, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player() != null && ctx.player().level().getBlockEntity(pkt.pos) instanceof StockKeeperBlockEntity sk) {
                sk.networkOnline = pkt.online;
                for (int i = 0; i < Math.min(StockKeeperBlockEntity.SLOT_COUNT, pkt.entries.size()); i++) {
                    SlotSnapshot s = pkt.entries.get(i);
                    var e = sk.getSlot(i);
                    e.kind = s.kind; e.id = s.id; e.target = s.target; e.batch = s.batch;
                    e.enabled = s.enabled; e.currentStock = s.currentStock; e.status = s.status; e.diagnostic = s.diagnostic;
                }
            }
        });
    }
}
