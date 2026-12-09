package com.wizardon007.refinedsfp.client.screen;

import com.wizardon007.refinedsfp.blockentity.StockKeeperBlockEntity;
import com.wizardon007.refinedsfp.client.AmountMathCalculator;
import net.minecraft.client.input.KeyEvent;
import org.lwjgl.glfw.GLFW;
import com.wizardon007.refinedsfp.menu.StockKeeperMenu;
import com.wizardon007.refinedsfp.network.StockKeeperConfigPacket;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;


public class StockKeeperScreen extends AbstractContainerScreen<StockKeeperMenu> {
    private int selectedSlot = 0;
    private EditBox targetBox;
    private EditBox batchBox;

    public StockKeeperScreen(StockKeeperMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, 256, 280);
        this.inventoryLabelX = 48;
        this.inventoryLabelY = 187;
    }

    @Override
    protected void init() {
        super.init();
        int px = this.leftPos + 166;
        targetBox = new EditBox(this.font, px + 4, this.topPos + 74, 76, 14, Component.literal("Target"));
        batchBox = new EditBox(this.font, px + 4, this.topPos + 106, 76, 14, Component.literal("Batch"));
        targetBox.setFilter(StockKeeperScreen::isValidMathInput);
        batchBox.setFilter(StockKeeperScreen::isValidMathInput);
        addRenderableWidget(targetBox);
        addRenderableWidget(batchBox);

        addRenderableWidget(Button.builder(Component.literal("Apply"), b -> applyTextBoxes()).bounds(px + 4, this.topPos + 126, 38, 16).build());
        addRenderableWidget(Button.builder(Component.literal("Clear"), b -> clearSelected()).bounds(px + 44, this.topPos + 126, 38, 16).build());
        addRenderableWidget(Button.builder(Component.literal("+16"), b -> adjustValues(16, 0)).bounds(px + 4, this.topPos + 146, 38, 14).build());
        addRenderableWidget(Button.builder(Component.literal("+64"), b -> adjustValues(64, 0)).bounds(px + 44, this.topPos + 146, 38, 14).build());
        addRenderableWidget(Button.builder(Component.literal("+1k"), b -> adjustValues(1000, 1000)).bounds(px + 4, this.topPos + 163, 38, 14).build());
        addRenderableWidget(Button.builder(Component.literal("Toggle"), b -> toggleSelected()).bounds(px + 44, this.topPos + 163, 38, 14).build());
        loadBoxesFromSelected();
    }

    public void loadBoxesFromSelected() {
        var sk = menu.getBlockEntity();
        if (sk == null || targetBox == null || batchBox == null) return;
        var e = sk.getSlot(selectedSlot);
        targetBox.setValue(String.valueOf(e.target));
        batchBox.setValue(String.valueOf(e.batch));
    }

    public void sendSlotUpdate(int slotIdx, int kind, String id, long target, long batch, boolean enabled) {
        var sk = menu.getBlockEntity();
        if (sk == null || !sk.networkOnline) return;
        sk.updateSlotConfig(slotIdx, kind, id, target, batch, enabled);
        ClientPacketDistributor.sendToServer(new StockKeeperConfigPacket(sk.getBlockPos(), slotIdx, kind, id, target, batch, enabled));
        if (slotIdx == selectedSlot) loadBoxesFromSelected();
    }

    private static boolean isValidMathInput(String s) {
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (!(Character.isDigit(c) || c == '+' || c == '-' || c == '*' || c == '/' || c == '(' || c == ')' || c == '.' || c == ' '
                || c == 'k' || c == 'K' || c == 'm' || c == 'M' || c == 's' || c == 'S')) {
                return false;
            }
        }
        return true;
    }

    private static long parseMathLong(String raw, long fallback) {
        String s = raw == null ? "" : raw.trim();
        if (s.isEmpty()) return fallback;
        var eval = AmountMathCalculator.evaluate(s);
        if (eval.isPresent() && eval.getAsDouble() >= 1.0) {
            return Math.max(1L, Math.round(eval.getAsDouble()));
        }
        return fallback;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        int key = event.key();
        if ((key == GLFW.GLFW_KEY_ENTER || key == GLFW.GLFW_KEY_KP_ENTER || key == GLFW.GLFW_KEY_EQUAL)
            && ((targetBox != null && targetBox.isFocused()) || (batchBox != null && batchBox.isFocused()))) {
            applyTextBoxes();
            return true;
        }
        return super.keyPressed(event);
    }

    private void applyTextBoxes() {
        var sk = menu.getBlockEntity();
        if (sk == null) return;
        var e = sk.getSlot(selectedSlot);
        long t = parseMathLong(targetBox.getValue(), e.target);
        long b = parseMathLong(batchBox.getValue(), e.batch);
        sendSlotUpdate(selectedSlot, e.kind, e.id, t, b, e.enabled);
    }

    private void adjustValues(long dTarget, long dBatch) {
        var sk = menu.getBlockEntity();
        if (sk == null) return;
        var e = sk.getSlot(selectedSlot);
        sendSlotUpdate(selectedSlot, e.kind, e.id, e.target + dTarget, e.batch + dBatch, e.enabled);
    }

    private void toggleSelected() {
        var sk = menu.getBlockEntity();
        if (sk == null) return;
        var e = sk.getSlot(selectedSlot);
        sendSlotUpdate(selectedSlot, e.kind, e.id, e.target, e.batch, !e.enabled);
    }

    private void clearSelected() {
        sendSlotUpdate(selectedSlot, StockKeeperBlockEntity.KIND_EMPTY, "", 64L, 16L, true);
    }
    public int getSlotAt(double mouseX, double mouseY) {
        for (int i = 0; i < StockKeeperBlockEntity.SLOT_COUNT; i++) {
            int col = i % 2, row = i / 2;
            int sx = this.leftPos + 8 + col * 78;
            int sy = this.topPos + 18 + row * 18;
            if (mouseX >= sx && mouseX < sx + 76 && mouseY >= sy && mouseY < sy + 17) return i;
        }
        return -1;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        int idx = getSlotAt(event.x(), event.y());
        if (idx >= 0) {
            if (menu.getBlockEntity() == null || !menu.getBlockEntity().networkOnline) return true;
            selectedSlot = idx;
            var sk = menu.getBlockEntity();
            if (sk != null) {
                var e = sk.getSlot(idx);
                int sx = this.leftPos + 8 + (idx % 2) * 78;
                if (event.x() >= sx + 60) {
                    sendSlotUpdate(idx, e.kind, e.id, e.target, e.batch, !e.enabled);
                    return true;
                }
                ItemStack carried = this.menu.getCarried();
                if (!carried.isEmpty()) {
                    if (carried.getItem() instanceof net.minecraft.world.item.BucketItem bucket && bucket.content != Fluids.EMPTY && event.button() == 1) {
                        String fid = BuiltInRegistries.FLUID.getKey(bucket.content).toString();
                        sendSlotUpdate(idx, StockKeeperBlockEntity.KIND_FLUID, fid, 1000L, 1000L, true);
                    } else {
                        String iid = BuiltInRegistries.ITEM.getKey(carried.getItem()).toString();
                        sendSlotUpdate(idx, StockKeeperBlockEntity.KIND_ITEM, iid, 64L, 16L, true);
                    }
                    return true;
                }
            }
            loadBoxesFromSelected();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    private void drawMathHint(GuiGraphicsExtractor gfx, EditBox box, int hx, int hy) {
        if (box == null || !AmountMathCalculator.isMathExpression(box.getValue())) return;
        var eval = AmountMathCalculator.evaluate(box.getValue());
        if (eval.isPresent() && eval.getAsDouble() >= 0) {
            gfx.text(this.font, "=" + Math.round(eval.getAsDouble()), hx, hy, 0xFF1B6B3F, false);
        } else {
            gfx.text(this.font, "=?", hx, hy, 0xFFAA2222, false);
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor gfx, int mouseX, int mouseY) {
        gfx.text(this.font, this.title, this.titleLabelX, this.titleLabelY, 0xFF404040, false);
        gfx.text(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 0xFF404040, false);
        var sk = menu.getBlockEntity();
        if (sk == null) return;

        int px = 166;
        var sel = sk.getSlot(selectedSlot);
        int dispStatus = sk.networkOnline ? sel.status : StockKeeperBlockEntity.STATUS_OFFLINE;
        gfx.text(this.font, "Slot #" + (selectedSlot + 1), px + 4, 20, 0xFF202020, false);
        gfx.text(this.font, statusLabel(dispStatus), px + 4, 31, statusColor(dispStatus), false);
        if (!sel.diagnostic.isEmpty()) {
            var lines = this.font.split(Component.literal(sel.diagnostic), 78);
            for (int l = 0; l < Math.min(2, lines.size()); l++) {
                gfx.text(this.font, lines.get(l), px + 4, 41 + l * 9, 0xFF552222, false);
            }
        }
        gfx.text(this.font, "Target:", px + 4, 64, 0xFF404040, false);
        drawMathHint(gfx, targetBox, px + 42, 64);
        gfx.text(this.font, "Batch:", px + 4, 96, 0xFF404040, false);
        drawMathHint(gfx, batchBox, px + 38, 96);

        for (int i = 0; i < StockKeeperBlockEntity.SLOT_COUNT; i++) {
            var e = sk.getSlot(i);
            int sx = 8 + (i % 2) * 78;
            int sy = 18 + (i / 2) * 18;
            if (e.kind == StockKeeperBlockEntity.KIND_ITEM && !e.id.isEmpty()) {
                Item item = BuiltInRegistries.ITEM.getValue(Identifier.parse(e.id));
                if (item != null && item != Items.AIR) gfx.item(new ItemStack(item), sx + 1, sy);
            } else if (e.kind == StockKeeperBlockEntity.KIND_FLUID && !e.id.isEmpty()) {
                Fluid fl = BuiltInRegistries.FLUID.getValue(Identifier.parse(e.id));
                if (fl != null && fl != Fluids.EMPTY && fl.getBucket() != Items.AIR) gfx.item(new ItemStack(fl.getBucket()), sx + 1, sy);
            }
            String txt = e.kind == StockKeeperBlockEntity.KIND_EMPTY ? "-" : compactNum(e.currentStock) + "/" + compactNum(e.target);
            gfx.text(this.font, txt, sx + 19, sy + 5, sk.networkOnline ? 0xFF222222 : 0xFF555555, false);
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor gfx, int mouseX, int mouseY, float partialTick) {
        this.extractTransparentBackground(gfx);
        int x = this.leftPos, y = this.topPos;
        drawRoundedPanel(gfx, x, y, imageWidth, imageHeight, 0xFFC6C6C6);
        // Right inspector panel
        gfx.fill(x + 164, y + 18, x + 249, y + 182, 0xFFB2B2B2);
        gfx.fill(x + 164, y + 18, x + 249, y + 19, 0xFF6E6E6E);
        gfx.fill(x + 164, y + 18, x + 165, y + 182, 0xFF6E6E6E);
        gfx.fill(x + 164, y + 181, x + 249, y + 182, 0xFFFFFFFF);
        gfx.fill(x + 248, y + 18, x + 249, y + 182, 0xFFFFFFFF);

        // Player inventory slots with proper vanilla-style 3D bevels
        for (Slot s : this.menu.slots) {
            drawSlotBox(gfx, x + s.x - 1, y + s.y - 1);
        }

        // 18 Stock Keeper filter cards
        var sk = menu.getBlockEntity();
        boolean online = sk != null && sk.networkOnline;
        for (int i = 0; i < StockKeeperBlockEntity.SLOT_COUNT; i++) {
            int sx = x + 8 + (i % 2) * 78;
            int sy = y + 18 + (i / 2) * 18;
            int cardBg = !online ? 0xFF7A7A7A : ((i == selectedSlot) ? 0xFF9EC2B3 : 0xFFA6A6A6);
            gfx.fill(sx, sy, sx + 76, sy + 17, cardBg);
            gfx.fill(sx, sy, sx + 76, sy + 1, i == selectedSlot ? 0xFF2B6E4E : 0xFF6E6E6E);
            gfx.fill(sx, sy + 16, sx + 76, sy + 17, 0xFFDFDFDF);
            // Recessed 16x16 icon socket on left of each card
            drawSlotBox(gfx, sx, sy - 1);
            // Status indicator bar + vertical rocker switch (top half green = ON, bottom half red = OFF)
            int st = !online ? StockKeeperBlockEntity.STATUS_OFFLINE : (sk != null ? sk.getSlot(i).status : 0);
            boolean en = online && sk != null && sk.getSlot(i).enabled;
            gfx.fill(sx + 59, sy + 2, sx + 61, sy + 15, statusColor(st));
            int tx = sx + 63, ty = sy + 2, tw = 10, th = 13;
            gfx.fill(tx, ty, tx + tw, ty + th, 0xFF3A3A3A);
            if (en) {
                gfx.fill(tx + 1, ty + 1, tx + tw - 1, ty + 6, 0xFF2ECC71);
                gfx.fill(tx + 1, ty + 7, tx + tw - 1, ty + th - 1, 0xFF555555);
            } else {
                gfx.fill(tx + 1, ty + 1, tx + tw - 1, ty + 6, 0xFF555555);
                gfx.fill(tx + 1, ty + 7, tx + tw - 1, ty + th - 1, 0xFFE74C3C);
            }
        }
    }

    private void drawRoundedPanel(GuiGraphicsExtractor gfx, int px, int py, int pw, int ph, int bg) {
        gfx.fill(px + 2, py + 1, px + pw - 2, py + ph - 1, bg);
        gfx.fill(px + 1, py + 2, px + pw - 1, py + ph - 2, bg);
        gfx.fill(px + 2, py, px + pw - 2, py + 1, 0xFF000000);
        gfx.fill(px + 2, py + ph - 1, px + pw - 2, py + ph, 0xFF000000);
        gfx.fill(px, py + 2, px + 1, py + ph - 2, 0xFF000000);
        gfx.fill(px + pw - 1, py + 2, px + pw, py + ph - 2, 0xFF000000);
        gfx.fill(px + 2, py + 1, px + pw - 3, py + 3, 0xFFFFFFFF);
        gfx.fill(px + 1, py + 2, px + 3, py + ph - 3, 0xFFFFFFFF);
        gfx.fill(px + 3, py + ph - 3, px + pw - 2, py + ph - 1, 0xFF555555);
        gfx.fill(px + pw - 3, py + 3, px + pw - 1, py + ph - 2, 0xFF555555);
    }

    private void drawSlotBox(GuiGraphicsExtractor gfx, int sx, int sy) {
        gfx.fill(sx, sy, sx + 18, sy + 18, 0xFF8B8B8B);
        gfx.fill(sx, sy, sx + 17, sy + 1, 0xFF373737);
        gfx.fill(sx, sy, sx + 1, sy + 17, 0xFF373737);
        gfx.fill(sx + 1, sy + 17, sx + 18, sy + 18, 0xFFFFFFFF);
        gfx.fill(sx + 17, sy + 1, sx + 18, sy + 18, 0xFFFFFFFF);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor gfx, int mouseX, int mouseY, float partialTick) {
        boolean online = menu.getBlockEntity() != null && menu.getBlockEntity().networkOnline;
        for (var child : this.children()) {
            if (child instanceof net.minecraft.client.gui.components.AbstractWidget w) w.active = online;
        }
        super.extractRenderState(gfx, mouseX, mouseY, partialTick);
        this.extractTooltip(gfx, mouseX, mouseY);
        int idx = getSlotAt(mouseX, mouseY);
        var sk = menu.getBlockEntity();
        if (idx >= 0 && sk != null) {
            var e = sk.getSlot(idx);
            if (!e.id.isEmpty()) {
                java.util.List<Component> tips = new java.util.ArrayList<>();
                tips.add(Component.literal(e.id + (e.kind == StockKeeperBlockEntity.KIND_FLUID ? " (Fluid)" : "")));
                tips.add(Component.literal("Stock: " + e.currentStock + " / " + e.target + " (Batch: " + e.batch + ")"));
                if (!e.diagnostic.isEmpty()) tips.add(Component.literal(e.diagnostic));
                gfx.setComponentTooltipForNextFrame(this.font, tips, mouseX, mouseY);
            }
        }
    }

    private static String compactNum(long n) {
        if (n >= 1_000_000) return (n / 1_000_000) + "M";
        if (n >= 1_000) return (n / 1_000) + "k";
        return String.valueOf(n);
    }

    private static String statusLabel(int st) {
        return switch (st) {
            case StockKeeperBlockEntity.STATUS_STOCKED -> "STOCKED";
            case StockKeeperBlockEntity.STATUS_CRAFTING -> "CRAFTING";
            case StockKeeperBlockEntity.STATUS_MISSING -> "MISSING";
            case StockKeeperBlockEntity.STATUS_NO_PATTERN -> "NO PATTERN";
            case StockKeeperBlockEntity.STATUS_DISABLED -> "PAUSED";
            case StockKeeperBlockEntity.STATUS_OFFLINE -> "OFFLINE";
            default -> "EMPTY";
        };
    }

    private static int statusColor(int st) {
        return switch (st) {
            case StockKeeperBlockEntity.STATUS_STOCKED -> 0xFF1F8A44;
            case StockKeeperBlockEntity.STATUS_CRAFTING -> 0xFF16789E;
            case StockKeeperBlockEntity.STATUS_MISSING -> 0xFFB82929;
            case StockKeeperBlockEntity.STATUS_NO_PATTERN -> 0xFFB87A14;
            default -> 0xFF555555;
        };
    }
}
