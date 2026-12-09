package com.wizardon007.refinedsfp.network;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class ModNetworking {
    private ModNetworking() {}

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener((RegisterPayloadHandlersEvent event) -> {
            PayloadRegistrar registrar = event.registrar("1");
            registrar.playToServer(StockKeeperConfigPacket.TYPE, StockKeeperConfigPacket.STREAM_CODEC, StockKeeperConfigPacket::handle);
            registrar.playToClient(StockKeeperSyncPacket.TYPE, StockKeeperSyncPacket.STREAM_CODEC, StockKeeperSyncPacket::handle);
        });
    }
}
