package com.wizardon007.refinedsfp.client.screen;

import com.wizardon007.refinedsfp.menu.MainframeMenu;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

public class MainframeScreen extends AbstractContainerScreen<MainframeMenu> {
    private boolean draggingScrollbar = false;

    public MainframeScreen(MainframeMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, 194, 222);
        this.inventoryLabelY = 129;
    }

    private void sendScroll(int row) {
        int clamped = Math.max(0, Math.min(menu.getMaxScrollRow(), row));
        menu.setScrollRow(clamped);
        if (this.minecraft != null && this.minecraft.gameMode != null) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, 1000 + clamped);
        }
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor gfx, int mouseX, int mouseY) {
        gfx.text(this.font, this.title, this.titleLabelX, this.titleLabelY, 0xFF404040, false);
        String info = menu.getUsedSlots() + "/" + menu.getTotalSlots() + " | " + menu.getParallelThreads() + "x Speed";
        gfx.text(this.font, info, this.imageWidth - 7 - this.font.width(info), this.titleLabelY, 0xFF1F6E43, false);
        gfx.text(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 0xFF404040, false);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor gfx, int mouseX, int mouseY, float partialTick) {
        this.extractTransparentBackground(gfx);
        int x = this.leftPos, y = this.topPos;
        drawRoundedPanel(gfx, x, y, imageWidth, imageHeight, 0xFFC6C6C6);
        for (Slot slot : this.menu.slots) drawSlotBox(gfx, x + slot.x - 1, y + slot.y - 1);

        int sbX = x + 174, sbY = y + 19, sbW = 12, sbH = 108;
        gfx.fill(sbX - 1, sbY - 1, sbX + sbW, sbY, 0xFF373737);
        gfx.fill(sbX - 1, sbY - 1, sbX, sbY + sbH, 0xFF373737);
        gfx.fill(sbX, sbY + sbH, sbX + sbW + 1, sbY + sbH + 1, 0xFFFFFFFF);
        gfx.fill(sbX + sbW, sbY, sbX + sbW + 1, sbY + sbH + 1, 0xFFFFFFFF);
        gfx.fill(sbX, sbY, sbX + sbW, sbY + sbH, 0xFF8B8B8B);

        int maxScroll = menu.getMaxScrollRow();
        int thumbH = maxScroll == 0 ? sbH : Math.max(15, (int) ((double) MainframeMenu.VISIBLE_ROWS / menu.getTotalRows() * sbH));
        int thumbY = maxScroll == 0 ? sbY : sbY + (int) ((double) menu.getScrollRow() / maxScroll * (sbH - thumbH));
        gfx.fill(sbX, thumbY, sbX + sbW, thumbY + thumbH, maxScroll == 0 ? 0xFF9A9A9A : 0xFFC6C6C6);
        gfx.fill(sbX, thumbY, sbX + sbW - 1, thumbY + 1, 0xFFFFFFFF);
        gfx.fill(sbX, thumbY, sbX + 1, thumbY + thumbH - 1, 0xFFFFFFFF);
        gfx.fill(sbX, thumbY + thumbH - 1, sbX + sbW, thumbY + thumbH, 0xFF555555);
        gfx.fill(sbX + sbW - 1, thumbY, sbX + sbW, thumbY + thumbH, 0xFF555555);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor gfx, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(gfx, mouseX, mouseY, partialTick);
        this.extractTooltip(gfx, mouseX, mouseY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (menu.getMaxScrollRow() > 0) {
            sendScroll(menu.getScrollRow() - (int) Math.signum(scrollY));
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0 && isHovering(174, 19, 12, 108, event.x(), event.y())) {
            draggingScrollbar = true;
            updateScrollFromMouse(event.y());
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        if (draggingScrollbar && event.button() == 0) {
            updateScrollFromMouse(event.y());
            return true;
        }
        return super.mouseDragged(event, dragX, dragY);
    }

    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (event.button() == 0) draggingScrollbar = false;
        return super.mouseReleased(event);
    }

    private void updateScrollFromMouse(double mouseY) {
        int maxScroll = menu.getMaxScrollRow();
        if (maxScroll <= 0) return;
        double rel = (mouseY - (this.topPos + 19)) / 108.0;
        sendScroll((int) Math.round(rel * maxScroll));
    }

    private void drawRoundedPanel(GuiGraphicsExtractor gfx, int px, int py, int pw, int ph, int bg) {
        gfx.fill(px + 2, py + 1, px + pw - 2, py + ph - 1, bg);
        gfx.fill(px + 1, py + 2, px + pw - 1, py + ph - 2, bg);
        gfx.fill(px + 2, py, px + pw - 2, py + 1, 0xFF000000);
        gfx.fill(px + 2, py + ph - 1, px + pw - 2, py + ph, 0xFF000000);
        gfx.fill(px, py + 2, px + 1, py + ph - 2, 0xFF000000);
        gfx.fill(px + pw - 1, py + 2, px + pw, py + ph - 2, 0xFF000000);
        gfx.fill(px + 1, py + 1, px + 2, py + 2, 0xFF000000);
        gfx.fill(px + pw - 2, py + 1, px + pw - 1, py + 2, 0xFF000000);
        gfx.fill(px + 1, py + ph - 2, px + 2, py + ph - 1, 0xFF000000);
        gfx.fill(px + pw - 2, py + ph - 2, px + pw - 1, py + ph - 1, 0xFF000000);
        gfx.fill(px + 2, py + 1, px + pw - 3, py + 3, 0xFFFFFFFF);
        gfx.fill(px + 1, py + 2, px + 3, py + ph - 3, 0xFFFFFFFF);
        gfx.fill(px + 3, py + ph - 3, px + pw - 2, py + ph - 1, 0xFF555555);
        gfx.fill(px + pw - 3, py + 3, px + pw - 1, py + ph - 2, 0xFF555555);
    }

    private void drawSlotBox(GuiGraphicsExtractor gfx, int sx, int sy) {
        gfx.fill(sx, sy, sx + 18, sy + 18, 0xFF8B8B8B);
        gfx.fill(sx, sy, sx + 17, sy + 1, 0xFF727272);
        gfx.fill(sx, sy, sx + 1, sy + 17, 0xFF727272);
        gfx.fill(sx + 1, sy + 17, sx + 18, sy + 18, 0xFFFFFFFF);
        gfx.fill(sx + 17, sy + 1, sx + 18, sy + 18, 0xFFFFFFFF);
    }
}
