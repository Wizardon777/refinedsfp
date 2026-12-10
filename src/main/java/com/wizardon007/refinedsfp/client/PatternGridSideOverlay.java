package com.wizardon007.refinedsfp.client;

import com.refinedmods.refinedstorage.common.api.support.resource.PlatformResourceKey;
import com.refinedmods.refinedstorage.common.api.autocrafting.PatternProviderItem;
import com.refinedmods.refinedstorage.common.autocrafting.patterngrid.PatternGridScreen;
import com.refinedmods.refinedstorage.common.support.amount.AbstractAmountScreen;
import com.refinedmods.refinedstorage.common.autocrafting.patterngrid.AlternativesScreen;
import com.refinedmods.refinedstorage.common.support.containermenu.ResourceSlot;
import com.refinedmods.refinedstorage.common.support.resource.FluidResource;
import com.refinedmods.refinedstorage.common.support.resource.ItemResource;
import com.wizardon007.refinedsfp.network.MainframeExportPacket;
import com.wizardon007.refinedsfp.network.SetPatternInputSidesPayload;
import net.minecraft.client.gui.components.Button;
import com.wizardon007.refinedsfp.registry.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import org.jetbrains.annotations.Nullable;

import java.lang.reflect.Field;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public class PatternGridSideOverlay {

    private static int guiInt(net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> s, String name) {
        try {
            var f = net.minecraft.client.gui.screens.inventory.AbstractContainerScreen.class.getDeclaredField(name);
            f.setAccessible(true);
            return f.getInt(s);
        } catch (ReflectiveOperationException e) {
            return 0;
        }
    }
    private static int leftPos(net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> s) { return guiInt(s, "leftPos"); }
    private static int topPos(net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> s) { return guiInt(s, "topPos"); }
    private static int imageWidth(net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> s) { return guiInt(s, "imageWidth"); }
    private static int imageHeight(net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> s) { return guiInt(s, "imageHeight"); }

    private static final String[] SIDE_LABELS = {"X", "D", "U", "N", "S", "W", "E"};
    private static final String[] SIDE_NAMES = {"Default", "Down", "Up", "North", "South", "West", "East"};
    private static final Map<String, Integer> CURRENT_SIDES = new HashMap<>();
    private static boolean pendingSync = false;
    private static boolean mainframeAvailable = false;
    private static int mainframeUsed = 0;
    private static int mainframeTotal = 0;

    @SuppressWarnings("unchecked")
    public static void addCraftables(List<PlatformResourceKey> keys) {
        if (keys == null || keys.isEmpty()) return;
        var player = Minecraft.getInstance().player;
        if (player == null) return;
        if (player.containerMenu instanceof com.refinedmods.refinedstorage.common.grid.AbstractGridContainerMenu gridMenu) {
            var repo = gridMenu.getRepository();
            try {
                Field f = repo.getClass().getDeclaredField("stickyResources");
                f.setAccessible(true);
                java.util.Set<com.refinedmods.refinedstorage.api.resource.ResourceKey> sticky =
                    (java.util.Set<com.refinedmods.refinedstorage.api.resource.ResourceKey>) f.get(repo);
                try {
                    sticky.addAll(keys);
                } catch (UnsupportedOperationException e) {
                    var mutable = new java.util.HashSet<>(sticky);
                    mutable.addAll(keys);
                    f.set(repo, mutable);
                }
                repo.sort();
            } catch (ReflectiveOperationException ignored) {}
        }
    }

    public static void setMainframeStatus(boolean available, int used, int total) {
        mainframeAvailable = available; mainframeUsed = used; mainframeTotal = total;
    }

    private static int[] getExportButtonBounds(PatternGridScreen pgs) {
        try {
            Field f = PatternGridScreen.class.getDeclaredField("createPatternButton");
            f.setAccessible(true);
            if (f.get(pgs) instanceof Button b) return new int[]{b.getX(), b.getY() + b.getHeight() + 22, b.getWidth(), 14};
        } catch (Exception ignored) {}
        return new int[]{leftPos(pgs) + 152, topPos(pgs) + imageHeight(pgs) - 98, 16, 14};
    }

    public static String getKeyId(PlatformResourceKey key) {
        if (key instanceof ItemResource ir) return BuiltInRegistries.ITEM.getKey(ir.item()).toString();
        if (key instanceof FluidResource fr) return BuiltInRegistries.FLUID.getKey(fr.fluid()).toString();
        return key.toString();
    }

    @Nullable
    private static ResourceSlot getProcessingInputSlot(AbstractAmountScreen<?, ?> screen) {
        try {
            Field slotF = screen.getClass().getDeclaredField("slot");
            slotF.setAccessible(true);
            if (slotF.get(screen) instanceof ResourceSlot rs && !rs.isEmpty() && rs.getResource() != null) {
                if (screen instanceof AlternativesScreen) return rs;
                Field parentF = AbstractAmountScreen.class.getDeclaredField("parent");
                parentF.setAccessible(true);
                if (parentF.get(screen) instanceof PatternGridScreen pgs) {
                    int idx = pgs.getMenu().getResourceSlots().indexOf(rs);
                    if (idx >= 0 && idx < 9) return rs;
                }
            }
        } catch (Exception ignored) {}
        return null;
    }

    @SubscribeEvent
    public static void onScreenInit(ScreenEvent.Init.Post event) {
        if (event.getScreen() instanceof PatternGridScreen) {
            if (!pendingSync) { CURRENT_SIDES.clear(); lastSentSides = Map.of(); }
            pendingSync = false;
            ClientPacketDistributor.sendToServer(new SetPatternInputSidesPayload(new HashMap<>(CURRENT_SIDES)));
        }
    }

    private static Map<String, Integer> lastSentSides = Map.of();

    private static boolean isProcessingMode(PatternGridScreen pgs) {
        try {
            Field f = PatternGridScreen.class.getDeclaredField("renderer");
            f.setAccessible(true);
            Object r = f.get(pgs);
            return r != null && r.getClass().getSimpleName().startsWith("Processing");
        } catch (Exception e) {
            return false;
        }
    }

    @SubscribeEvent
    public static void onScreenRender(ScreenEvent.Render.Post event) {
        if (event.getScreen() instanceof PatternGridScreen pgs) {
            if (mainframeAvailable && !isProcessingMode(pgs)) {
                GuiGraphicsExtractor gfx = event.getGuiGraphics();
                var font = Minecraft.getInstance().font;
                int[] b = getExportButtonBounds(pgs);
                int bx = b[0], by = b[1], bw = b[2], bh = b[3];
                int mx = event.getMouseX(), my = event.getMouseY();
                boolean hov = mx >= bx && mx < bx + bw && my >= by && my < by + bh;
                gfx.fill(bx, by, bx + bw, by + bh, 0xFF000000);
                gfx.fill(bx + 1, by + 1, bx + bw - 1, by + bh - 1, hov ? 0xFF2E8B57 : 0xFF1F633E);
                gfx.fill(bx + 1, by + 1, bx + bw - 2, by + 2, 0xFF55FF99);
                gfx.text(font, "M", bx + (bw - font.width("M")) / 2 + 1, by + (bh - 8) / 2, 0xFFFFFFFF, true);
                if (hov) {
                    gfx.setComponentTooltipForNextFrame(font, List.of(
                        Component.literal("Export to AI Mainframe").withStyle(ChatFormatting.GREEN),
                        Component.literal("Encodes & sends pattern directly (" + mainframeUsed + "/" + mainframeTotal + ")").withStyle(ChatFormatting.GRAY)
                    ), mx, my);
                    gfx.extractDeferredElements(mx, my, event.getPartialTick());
                }

            }
            if (!isProcessingMode(pgs)) return;
            var inputs = pgs.getMenu().getResourceSlots();
            boolean anyInput = false;
            for (int i = 0; i < Math.min(9, inputs.size()); i++) {
                if (!inputs.get(i).isDisabled() && !inputs.get(i).isEmpty()) { anyInput = true; break; }
            }
            if (!anyInput && !CURRENT_SIDES.isEmpty()) {
                CURRENT_SIDES.clear();
                lastSentSides = Map.of();
            }
            if (!CURRENT_SIDES.isEmpty()) {
                var font = Minecraft.getInstance().font;
                for (int i = 0; i < Math.min(9, inputs.size()); i++) {
                    var rs = inputs.get(i);
                    if (!rs.isDisabled() && !rs.isEmpty() && rs.getResource() != null) {
                        int s = CURRENT_SIDES.getOrDefault(getKeyId(rs.getResource()), 0);
                        if (s > 0 && s < SIDE_LABELS.length) {
                            var gfx = event.getGuiGraphics();
                            float scale = 0.50f;
                            float bx = (leftPos(pgs) + rs.x + 12) / scale;
                            float by = (topPos(pgs) + rs.y + 1) / scale;
                            gfx.pose().pushMatrix();
                            gfx.pose().scale(scale, scale);
                            gfx.text(font, SIDE_LABELS[s], (int) bx, (int) by, 0xFF55FF99, true);
                            gfx.pose().popMatrix();
                        }
                    }
                }
                for (var slot : pgs.getMenu().slots) {
                    if (slot.hasItem() && slot.getItem().getItem() instanceof PatternProviderItem) {
                        var existing = slot.getItem().get(ModDataComponents.INPUT_SIDES.get());
                        if (!CURRENT_SIDES.equals(existing)) {
                            slot.getItem().set(ModDataComponents.INPUT_SIDES.get(), Map.copyOf(CURRENT_SIDES));
                            if (!CURRENT_SIDES.equals(lastSentSides)) {
                                lastSentSides = Map.copyOf(CURRENT_SIDES);
                                ClientPacketDistributor.sendToServer(new SetPatternInputSidesPayload(new HashMap<>(CURRENT_SIDES)));
                            }
                        }
                    }
                }
            }
            return;
        }
        if (!(event.getScreen() instanceof AbstractAmountScreen<?, ?> screen)) return;
        ResourceSlot slot = getProcessingInputSlot(screen);
        if (slot == null) return;

        GuiGraphicsExtractor gfx = event.getGuiGraphics();
        var font = Minecraft.getInstance().font;
        int mx = event.getMouseX(), my = event.getMouseY();
        String keyId = getKeyId(slot.getResource());
        int curSide = CURRENT_SIDES.getOrDefault(keyId, 0);

        int pw = imageWidth(screen);
        int px = leftPos(screen);
        int py = topPos(screen) + imageHeight(screen) + 3;
        int ph = 34;

        gfx.fill(px + 2, py + 1, px + pw - 2, py + ph - 1, 0xFFC6C6C6);
        gfx.fill(px + 1, py + 2, px + pw - 1, py + ph - 2, 0xFFC6C6C6);
        gfx.fill(px + 2, py, px + pw - 2, py + 1, 0xFF000000);
        gfx.fill(px + 2, py + ph - 1, px + pw - 2, py + ph, 0xFF000000);
        gfx.fill(px, py + 2, px + 1, py + ph - 2, 0xFF000000);
        gfx.fill(px + pw - 1, py + 2, px + pw, py + ph - 2, 0xFF000000);
        gfx.fill(px + 2, py + 1, px + pw - 3, py + 3, 0xFFFFFFFF);
        gfx.fill(px + 1, py + 2, px + 3, py + ph - 3, 0xFFFFFFFF);
        gfx.fill(px + 3, py + ph - 3, px + pw - 2, py + ph - 1, 0xFF555555);
        gfx.fill(px + pw - 3, py + 3, px + pw - 1, py + ph - 2, 0xFF555555);
        gfx.text(font, "Input side", px + 7, py + 4, 0xFF404040, false);

        int startX = px + (pw - (7 * 18 - 1)) / 2;
        int ry = py + 13;
        for (int s = 0; s < 7; s++) {
            int sx = startX + s * 18;
            boolean sel = (curSide == s), hov = mx >= sx && mx < sx + 17 && my >= ry && my < ry + 17;
            gfx.fill(sx, ry, sx + 17, ry + 17, sel ? 0xFF388E5A : (hov ? 0xFF7A7A7A : 0xFF5E5E5E));
            gfx.fill(sx, ry, sx + 16, ry + 1, sel ? 0xFF7BE0A4 : 0xFF9A9A9A);
            gfx.fill(sx, ry, sx + 1, ry + 16, sel ? 0xFF7BE0A4 : 0xFF9A9A9A);
            gfx.fill(sx + 1, ry + 16, sx + 17, ry + 17, 0xFF2B2B2B);
            gfx.fill(sx + 16, ry + 1, sx + 17, ry + 17, 0xFF2B2B2B);
            String lbl = SIDE_LABELS[s];
            gfx.text(font, lbl, sx + (17 - font.width(lbl)) / 2, ry + 5, 0xFFFFFFFF, true);
            if (hov) {
                gfx.setTooltipForNextFrame(font, List.of(
                    Component.literal("Input Side: " + SIDE_NAMES[s]).withStyle(ChatFormatting.AQUA)
                ), Optional.empty(), mx, my);
            }
        }
    }

    @SubscribeEvent
    public static void onMouseClick(ScreenEvent.MouseButtonPressed.Pre event) {
        if (event.getScreen() instanceof PatternGridScreen pgs && event.getButton() == 0 && mainframeAvailable && !isProcessingMode(pgs)) {
            int[] b = getExportButtonBounds(pgs);
            double mx = event.getMouseX(), my = event.getMouseY();
            if (mx >= b[0] && mx < b[0] + b[2] && my >= b[1] && my < b[1] + b[3]) {
                ClientPacketDistributor.sendToServer(MainframeExportPacket.INSTANCE);
                event.setCanceled(true);
                return;
            }
        }
        if (!(event.getScreen() instanceof AbstractAmountScreen<?, ?> screen) || event.getButton() != 0) return;
        ResourceSlot slot = getProcessingInputSlot(screen);
        if (slot == null) return;

        int pw = imageWidth(screen);
        int px = leftPos(screen);
        int py = topPos(screen) + imageHeight(screen) + 3;
        int startX = px + (pw - (7 * 18 - 1)) / 2;
        int ry = py + 13;
        double mx = event.getMouseX(), my = event.getMouseY();

        if (my >= ry && my < ry + 17) {
            String keyId = getKeyId(slot.getResource());
            for (int s = 0; s < 7; s++) {
                int sx = startX + s * 18;
                if (mx >= sx && mx < sx + 17) {
                    if (s == 0) CURRENT_SIDES.remove(keyId);
                    else CURRENT_SIDES.put(keyId, s);
                    pendingSync = true; lastSentSides = Map.of();
                    event.setCanceled(true);
                    return;
                }
            }
        }
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        var sides = event.getItemStack().get(ModDataComponents.INPUT_SIDES.get());
        if (sides != null && !sides.isEmpty()) {
            event.getToolTip().add(Component.literal("Input Sides:").withStyle(ChatFormatting.AQUA));
            for (var e : sides.entrySet()) {
                int s = e.getValue();
                if (s > 0 && s < SIDE_NAMES.length) {
                    String shortName = e.getKey().contains(":") ? e.getKey().substring(e.getKey().indexOf(':') + 1) : e.getKey();
                    event.getToolTip().add(Component.literal("  " + shortName + " -> " + SIDE_NAMES[s]).withStyle(ChatFormatting.GRAY));
                }
            }
        }
    }
}
