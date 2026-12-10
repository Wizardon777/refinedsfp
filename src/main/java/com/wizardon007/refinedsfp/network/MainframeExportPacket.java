package com.wizardon007.refinedsfp.network;
import com.refinedmods.refinedstorage.api.network.Network;
import com.refinedmods.refinedstorage.common.autocrafting.patterngrid.*;
import com.wizardon007.refinedsfp.RefinedSemiconductorFabricationPlant;
import com.wizardon007.refinedsfp.blockentity.PhotonicCoreBlockEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Container;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.player.PlayerContainerEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.Nullable;
import java.lang.reflect.Field;
import java.util.Objects;
public record MainframeExportPacket() implements CustomPacketPayload {
    public static final MainframeExportPacket INSTANCE = new MainframeExportPacket();
    public static final Type<MainframeExportPacket> TYPE = new Type<>(Identifier.fromNamespaceAndPath(RefinedSemiconductorFabricationPlant.MODID, "mainframe_export"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MainframeExportPacket> STREAM_CODEC = StreamCodec.unit(INSTANCE);
    @Override public Type<? extends CustomPacketPayload> type() { return TYPE; }
    @Nullable private static Network getGridNetwork(PatternGridContainerMenu menu) {
        try {
            Field f = PatternGridContainerMenu.class.getDeclaredField("patternGrid"); f.setAccessible(true);
            if (f.get(menu) instanceof PatternGridBlockEntity grid) return grid.getContainerProvider().getContainers().stream().map(c -> c.getNode().getNetwork()).filter(Objects::nonNull).findFirst().orElse(null);
        } catch (Exception ignored) {}
        return null;
    }
    @Nullable private static Container getPatternOutput(PatternGridContainerMenu menu) {
        try { Field f = PatternGridContainerMenu.class.getDeclaredField("patternOutput"); f.setAccessible(true); if (f.get(menu) instanceof Container c) return c; } catch (Exception ignored) {}
        return null;
    }
    public static void syncForPlayer(ServerPlayer sp, PatternGridContainerMenu menu) {
        PhotonicCoreBlockEntity ctrl = PhotonicCoreBlockEntity.findOnNetwork(sp.level(), getGridNetwork(menu));
        PacketDistributor.sendToPlayer(sp, ctrl != null ? new MainframeAvailabilityPacket(true, ctrl.countUsedSlots(), ctrl.getActiveSlotCount()) : new MainframeAvailabilityPacket(false, 0, 0));
    }
    public static void registerEvents() {
        NeoForge.EVENT_BUS.addListener((PlayerContainerEvent.Open e) -> { if (e.getEntity() instanceof ServerPlayer sp && e.getContainer() instanceof PatternGridContainerMenu m) syncForPlayer(sp, m); });
    }
    public static void handle(MainframeExportPacket pkt, IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (!(ctx.player() instanceof ServerPlayer sp) || !(sp.containerMenu instanceof PatternGridContainerMenu menu)) return;
            PhotonicCoreBlockEntity ctrl = PhotonicCoreBlockEntity.findOnNetwork(sp.level(), getGridNetwork(menu));
            if (ctrl == null) { sp.sendSystemMessage(Component.literal("No AI Mainframe with free slots on network.").withStyle(ChatFormatting.RED), true); syncForPlayer(sp, menu); return; }
            Container out = getPatternOutput(menu);
            if (out == null) return;
            if (out.getItem(0).isEmpty()) menu.createPattern();
            ItemStack encoded = out.getItem(0);
            if (encoded.isEmpty()) { sp.sendSystemMessage(Component.literal("Insert a Blank Pattern and recipe first.").withStyle(ChatFormatting.YELLOW), true); return; }
            if (ctrl.tryInsertPattern(encoded)) {
                if (encoded.getItem() instanceof com.refinedmods.refinedstorage.common.api.autocrafting.PatternProviderItem ppi) {
                    ppi.getPattern(encoded, sp.level()).ifPresent(pat -> {
                        java.util.List<com.refinedmods.refinedstorage.common.api.support.resource.PlatformResourceKey> outputs =
                            pat.layout().outputs().stream()
                                .map(com.refinedmods.refinedstorage.api.resource.ResourceAmount::resource)
                                .filter(com.refinedmods.refinedstorage.common.api.support.resource.PlatformResourceKey.class::isInstance)
                                .map(com.refinedmods.refinedstorage.common.api.support.resource.PlatformResourceKey.class::cast)
                                .toList();
                        if (!outputs.isEmpty()) {
                            var syncPkt = new MainframeCraftablesSyncPacket(outputs);
                            for (ServerPlayer viewer : sp.level().players()) {
                                if (viewer.containerMenu instanceof com.refinedmods.refinedstorage.common.grid.AbstractGridContainerMenu) {
                                    PacketDistributor.sendToPlayer(viewer, syncPkt);
                                }
                            }
                        }
                    });
                }
                out.setItem(0, ItemStack.EMPTY); menu.broadcastChanges();
                sp.sendSystemMessage(Component.literal("Exported to AI Mainframe (" + ctrl.countUsedSlots() + "/" + ctrl.getActiveSlotCount() + ")").withStyle(ChatFormatting.GREEN), true);
                syncForPlayer(sp, menu);
            }
        });
    }
}
