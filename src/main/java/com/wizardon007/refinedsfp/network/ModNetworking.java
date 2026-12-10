package com.wizardon007.refinedsfp.network;

import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class ModNetworking {
    private ModNetworking() {}

    public static void register(IEventBus modEventBus) {
        MainframeExportPacket.registerEvents();
        modEventBus.addListener((RegisterPayloadHandlersEvent event) -> {
            PayloadRegistrar registrar = event.registrar("1");
            registrar.playToServer(StockKeeperConfigPacket.TYPE, StockKeeperConfigPacket.STREAM_CODEC, StockKeeperConfigPacket::handle);
            registrar.playToClient(StockKeeperSyncPacket.TYPE, StockKeeperSyncPacket.STREAM_CODEC, StockKeeperSyncPacket::handle);
            registrar.playToClient(PowerMonitorSyncPacket.TYPE, PowerMonitorSyncPacket.STREAM_CODEC, PowerMonitorSyncPacket::handle);
            registrar.playToServer(MainframeExportPacket.TYPE, MainframeExportPacket.STREAM_CODEC, MainframeExportPacket::handle);
            registrar.playToClient(MainframeAvailabilityPacket.TYPE, MainframeAvailabilityPacket.STREAM_CODEC, MainframeAvailabilityPacket::handle);
            registrar.playToClient(MainframeCraftablesSyncPacket.TYPE, MainframeCraftablesSyncPacket.STREAM_CODEC, MainframeCraftablesSyncPacket::handle);
        });
    }
}
