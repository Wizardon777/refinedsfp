package com.wizardon007.refinedsfp.client.screen;

import com.wizardon007.refinedsfp.blockentity.NetworkPowerMonitorBlockEntity;
import com.wizardon007.refinedsfp.menu.NetworkPowerMonitorMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import java.text.NumberFormat;
import java.util.Locale;

public class NetworkPowerMonitorScreen extends AbstractContainerScreen<NetworkPowerMonitorMenu> {
    private int scrollOffset = 0;
    private static final int VISIBLE_ROWS = 9;

    public NetworkPowerMonitorScreen(NetworkPowerMonitorMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, 240, 214);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor g, int mouseX, int mouseY) {
        g.text(this.font, this.title, 8, 7, 0xFF404040, false);
    }

    private void drawRoundedPanel(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        int bg = 0xFFC6C6C6;
        int border = 0xFF000000;
        int light = 0xFFFFFFFF;
        int dark = 0xFF555555;

        // Main body with 3px rounded corner cutouts
        g.fill(x + 3, y + 1, x + w - 3, y + h - 1, bg);
        g.fill(x + 1, y + 3, x + w - 1, y + h - 3, bg);
        g.fill(x + 2, y + 2, x + w - 2, y + h - 2, bg);

        // Outer 1px black rounded outline
        g.fill(x + 3, y, x + w - 3, y + 1, border);
        g.fill(x + 3, y + h - 1, x + w - 3, y + h, border);
        g.fill(x, y + 3, x + 1, y + h - 3, border);
        g.fill(x + w - 1, y + 3, x + w, y + h - 3, border);
        g.fill(x + 1, y + 2, x + 2, y + 3, border);
        g.fill(x + 2, y + 1, x + 3, y + 2, border);
        g.fill(x + w - 2, y + 2, x + w - 1, y + 3, border);
        g.fill(x + w - 3, y + 1, x + w - 2, y + 2, border);
        g.fill(x + 1, y + h - 3, x + 2, y + h - 2, border);
        g.fill(x + 2, y + h - 2, x + 3, y + h - 1, border);
        g.fill(x + w - 2, y + h - 3, x + w - 1, y + h - 2, border);
        g.fill(x + w - 3, y + h - 2, x + w - 2, y + h - 1, border);

        // Inner top/left white highlight
        g.fill(x + 3, y + 1, x + w - 3, y + 3, light);
        g.fill(x + 1, y + 3, x + 3, y + h - 3, light);
        g.fill(x + 2, y + 2, x + 4, y + 4, light);

        // Inner bottom/right dark shadow
        g.fill(x + 3, y + h - 3, x + w - 3, y + h - 1, dark);
        g.fill(x + w - 3, y + 3, x + w - 1, y + h - 3, dark);
        g.fill(x + w - 4, y + h - 4, x + w - 2, y + h - 2, dark);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        int x = this.leftPos, y = this.topPos;
        drawRoundedPanel(g, x, y, imageWidth, imageHeight);

        NetworkPowerMonitorBlockEntity be = this.menu.getBlockEntity();
        boolean online = be != null && be.clientOnline;
        long totalFe = be != null ? be.clientTotalFePerTick : 0L;
        long stored = be != null ? be.clientStoredFe : 0L;
        long cap = be != null ? be.clientCapacityFe : 0L;
        int nodes = be != null ? be.clientTotalNodes : 0;
        NumberFormat nf = NumberFormat.getIntegerInstance(Locale.US);

        g.fill(x + 8, y + 20, x + imageWidth - 8, y + 66, 0xFF1A1F29);
        g.text(this.font, online ? "Status: ONLINE (" + nodes + " nodes)" : "Status: OFFLINE", x + 13, y + 24, online ? 0xFF55FF88 : 0xFFFF5555, false);
        g.text(this.font, "Total Drain: " + nf.format(totalFe) + " FE/t", x + 13, y + 36, 0xFF55FFFF, false);

        int bx = x + 13, by = y + 48, bw = imageWidth - 26, bh = 13;
        // Classic RS inset slot frame (#373737 top/left, #FFFFFF bottom/right, #0B0E14 interior)
        g.fill(bx - 1, by - 1, bx + bw, by, 0xFF373737);
        g.fill(bx - 1, by - 1, bx, by + bh, 0xFF373737);
        g.fill(bx, by + bh, bx + bw + 1, by + bh + 1, 0xFFFFFFFF);
        g.fill(bx + bw, by, bx + bw + 1, by + bh + 1, 0xFFFFFFFF);
        g.fill(bx, by, bx + bw, by + bh, 0xFF0B0E14);
        if (cap > 0) {
            int filled = (int) Math.min(bw, (stored * bw) / cap);
            if (filled > 0) {
                // RS cyan-teal horizontal energy bar with top specular highlight & vertical 2px segment ticks
                g.fill(bx, by, bx + filled, by + bh, 0xFF0F8299);
                g.fill(bx, by, bx + filled, by + 2, 0xFF28C6E0);
                g.fill(bx, by + 2, bx + filled, by + 4, 0xFF19A4BE);
                for (int tx = bx + 1; tx < bx + filled; tx += 2) {
                    g.fill(tx, by, tx + 1, by + bh, 0xFF0B6E84);
                    g.fill(tx, by, tx + 1, by + 2, 0xFF1FB3CC);
                }
            }
        }
        g.text(this.font, nf.format(stored) + " / " + nf.format(cap) + " FE", bx + 4, by + 3, 0xFFFFFFFF, true);

        g.fill(x + 8, y + 71, x + imageWidth - 8, y + 83, 0xFF2B3240);
        g.text(this.font, "Consumer", x + 12, y + 73, 0xFFD0D8E8, false);
        g.text(this.font, "Qty", x + 142, y + 73, 0xFFD0D8E8, false);
        g.text(this.font, "FE/t", x + 172, y + 73, 0xFFD0D8E8, false);

        g.fill(x + 8, y + 83, x + imageWidth - 8, y + 206, 0xFF141820);
        if (be != null && !be.clientBreakdown.isEmpty()) {
            int maxScroll = Math.max(0, be.clientBreakdown.size() - VISIBLE_ROWS);
            if (scrollOffset > maxScroll) scrollOffset = maxScroll;
            for (int i = 0; i < VISIBLE_ROWS; i++) {
                int idx = scrollOffset + i;
                if (idx >= be.clientBreakdown.size()) break;
                var d = be.clientBreakdown.get(idx);
                int ry = y + 85 + i * 13;
                if (i % 2 == 1) g.fill(x + 9, ry - 1, x + imageWidth - 9, ry + 11, 0xFF1B202B);
                String name = d.name().length() > 21 ? d.name().substring(0, 20) + "…" : d.name();
                g.text(this.font, name, x + 12, ry + 1, 0xFFEAEAEA, false);
                g.text(this.font, "x" + d.count(), x + 142, ry + 1, 0xFFAAAAAA, false);
                g.text(this.font, nf.format(d.fePerTick()), x + 172, ry + 1, 0xFFFFCC55, false);
            }
        } else {
            g.text(this.font, online ? "No active power consumers" : "Connect to RS network", x + 14, y + 90, 0xFF888888, false);
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        NetworkPowerMonitorBlockEntity be = this.menu.getBlockEntity();
        if (be != null) {
            int maxScroll = Math.max(0, be.clientBreakdown.size() - VISIBLE_ROWS);
            scrollOffset = Math.max(0, Math.min(maxScroll, scrollOffset - (int) Math.signum(scrollY)));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(g, mouseX, mouseY, partialTick);
        this.extractTooltip(g, mouseX, mouseY);
    }
}
