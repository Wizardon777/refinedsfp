package com.wizardon007.refinedsfp.network;

import com.wizardon007.refinedsfp.RefinedSemiconductorFabricationPlant;
import com.wizardon007.refinedsfp.blockentity.NetworkPowerMonitorBlockEntity;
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

public record PowerMonitorSyncPacket(
    BlockPos pos, boolean online, long totalFePerTick, long storedFe, long capacityFe, int totalNodes, List<DeviceEntry> entries
) implements CustomPacketPayload {
    public record DeviceEntry(String name, int count, long fePerTick) {}

    public static final Type<PowerMonitorSyncPacket> TYPE =
        new Type<>(Identifier.fromNamespaceAndPath(RefinedSemiconductorFabricationPlant.MODID, "power_monitor_sync"));

    public static final StreamCodec<RegistryFriendlyByteBuf, PowerMonitorSyncPacket> STREAM_CODEC = StreamCodec.of(
        (buf, pkt) -> {
            buf.writeBlockPos(pkt.pos);
            buf.writeBoolean(pkt.online);
            buf.writeVarLong(pkt.totalFePerTick);
            buf.writeVarLong(pkt.storedFe);
            buf.writeVarLong(pkt.capacityFe);
            buf.writeVarInt(pkt.totalNodes);
            buf.writeVarInt(pkt.entries.size());
            for (DeviceEntry d : pkt.entries) {
                ByteBufCodecs.STRING_UTF8.encode(buf, d.name);
                buf.writeVarInt(d.count);
                buf.writeVarLong(d.fePerTick);
            }
        },
        buf -> {
            BlockPos pos = buf.readBlockPos();
            boolean online = buf.readBoolean();
            long totalFe = buf.readVarLong();
            long stored = buf.readVarLong();
            long cap = buf.readVarLong();
            int nodes = buf.readVarInt();
            int size = buf.readVarInt();
            List<DeviceEntry> list = new ArrayList<>(size);
            for (int i = 0; i < size; i++) {
                list.add(new DeviceEntry(ByteBufCodecs.STRING_UTF8.decode(buf), buf.readVarInt(), buf.readVarLong()));
            }
            return new PowerMonitorSyncPacket(pos, online, totalFe, stored, cap, nodes, list);
        }
    );

    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }

    public static void sendTo(ServerPlayer player, NetworkPowerMonitorBlockEntity be) {
        var r = be.buildReport();
        PacketDistributor.sendToPlayer(player, new PowerMonitorSyncPacket(
            be.getBlockPos(), r.online(), r.totalFePerTick(), r.storedFe(), r.capacityFe(), r.totalNodes(), r.breakdown()
        ));
    }

    public static void handle(PowerMonitorSyncPacket pkt, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player() != null && ctx.player().level().getBlockEntity(pkt.pos) instanceof NetworkPowerMonitorBlockEntity be) {
                be.clientOnline = pkt.online;
                be.clientTotalFePerTick = pkt.totalFePerTick;
                be.clientStoredFe = pkt.storedFe;
                be.clientCapacityFe = pkt.capacityFe;
                be.clientTotalNodes = pkt.totalNodes;
                be.clientBreakdown = pkt.entries;
            }
        });
    }
}
