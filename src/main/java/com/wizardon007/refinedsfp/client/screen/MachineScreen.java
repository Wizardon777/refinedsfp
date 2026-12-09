package com.wizardon007.refinedsfp.client.screen;

import com.wizardon007.refinedsfp.RefinedSemiconductorFabricationPlant;
import com.wizardon007.refinedsfp.menu.MachineMenu;
import com.wizardon007.refinedsfp.util.SideMode;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.resources.model.sprite.SpriteId;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import java.util.List;

public class MachineScreen extends AbstractContainerScreen<MachineMenu> {
    private static final SpriteId WATER_STILL = new SpriteId(TextureAtlas.LOCATION_BLOCKS, Identifier.withDefaultNamespace("block/water_still"));
    private static final Identifier COG_SPRITE = Identifier.fromNamespaceAndPath(RefinedSemiconductorFabricationPlant.MODID, "icon/cog");
    private boolean configOpen = false;
    private int selectedRelSide = -1;

    public MachineScreen(MachineMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
    }

    private void sendBtn(int id) {
        if (this.minecraft != null && this.minecraft.gameMode != null) this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, id);
    }

    private SpriteId faceSprite(int rel) {
        String path = switch (rel) {
            case 0 -> "block/" + menu.getMachineBlockId() + "_front";
            case 1 -> "block/machine_back";
            case 2 -> "block/machine_left";
            case 3 -> "block/machine_right";
            case 4 -> "block/machine_top";
            default -> "block/machine_bottom";
        };
        return new SpriteId(TextureAtlas.LOCATION_BLOCKS, Identifier.fromNamespaceAndPath(RefinedSemiconductorFabricationPlant.MODID, path));
    }
    public boolean isConfigOpen() { return configOpen; }
    public int getGuiLeftPos() { return this.leftPos; }
    public int getGuiTopPos() { return this.topPos; }
    public int getGuiXSize() { return this.imageWidth; }

    @Override
    public void extractBackground(GuiGraphicsExtractor gfx, int mouseX, int mouseY, float partialTick) {
        this.extractTransparentBackground(gfx);
        int x = this.leftPos, y = this.topPos;
        drawRoundedPanel(gfx, x, y, imageWidth, imageHeight, 0xFFC6C6C6);
        drawRoundedPanel(gfx, x + imageWidth + 4, y + 6, 26, 82, 0xFFC6C6C6);
        for (Slot slot : this.menu.slots) drawSlotBox(gfx, x + slot.x - 1, y + slot.y - 1);
        drawRsEnergyBar(gfx, x + 10, y + 18, 12, 52, menu.getEnergy(), menu.getMaxEnergy());
        if (menu.isCMP()) drawFluidTank(gfx, x + 28, y + 18, 12, 52, menu.getPrimaryFluid(), 10_000, 0xFF7DF9FF);
        else if (menu.isWaterIonizer()) {
            drawFluidTank(gfx, x + 52, y + 18, 14, 52, menu.getPrimaryFluid(), 10_000, 0xFF3F76E4);
            drawFluidTank(gfx, x + 112, y + 18, 14, 52, menu.getSecondaryFluid(), 10_000, 0xFF7DF9FF);
        }
        if (menu.isWaterIonizer()) drawNotchedProgressBar(gfx, x + 76, y + 38, 26, 10, menu.getProgress(), menu.getMaxProgress());
        else drawNotchedProgressBar(gfx, x + 96, y + 38, 20, 10, menu.getProgress(), menu.getMaxProgress());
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
    private void drawHighlightBox(GuiGraphicsExtractor gfx, int bx, int by, int w, int h, int col) {
        gfx.fill(bx - 1, by - 1, bx + w + 1, by, col);
        gfx.fill(bx - 1, by + h, bx + w + 1, by + h + 1, col);
        gfx.fill(bx - 1, by, bx, by + h, col);
        gfx.fill(bx + w, by, bx + w + 1, by + h, col);
    }

    private void highlightSlot(GuiGraphicsExtractor gfx, int slotIndex, int col) {
        if (slotIndex >= 0 && slotIndex < this.menu.slots.size()) {
            Slot s = this.menu.slots.get(slotIndex);
            drawHighlightBox(gfx, this.leftPos + s.x - 1, this.topPos + s.y - 1, 18, 18, col);
        }
    }

    private void drawRecessedFrame(GuiGraphicsExtractor gfx, int bx, int by, int w, int h) {
        gfx.fill(bx - 1, by - 1, bx + w, by, 0xFF373737);
        gfx.fill(bx - 1, by - 1, bx, by + h, 0xFF373737);
        gfx.fill(bx, by + h, bx + w + 1, by + h + 1, 0xFFFFFFFF);
        gfx.fill(bx + w, by, bx + w + 1, by + h + 1, 0xFFFFFFFF);
        gfx.fill(bx, by, bx + w, by + h, 0xFF8B8B8B);
    }

    private void drawRsEnergyBar(GuiGraphicsExtractor gfx, int bx, int by, int w, int h, int val, int max) {
        drawRecessedFrame(gfx, bx, by, w, h);
        if (val <= 0 || max <= 0) return;
        int filled = Math.min(h, (int) ((long) val * h / max));
        for (int row = 0; row < filled; row++) {
            int y = by + h - filled + row;
            boolean b = (row % 2 == 0);
            for (int c = 0; c < w; c++) gfx.fill(bx + c, y, bx + c + 1, y + 1, (c == 0) ? (b ? 0xFF28D8F0 : 0xFF1CB8D0) : (c >= w - 2 ? (b ? 0xFF148AA4 : 0xFF0E748C) : (b ? 0xFF1CA8C4 : 0xFF148FA8)));
        }
    }

    private void drawFluidTank(GuiGraphicsExtractor gfx, int bx, int by, int w, int h, int val, int max, int tint) {
        drawRecessedFrame(gfx, bx, by, w, h);
        if (val > 0 && max > 0) {
            int rem = Math.min(h, (int) ((long) val * h / max)), dy = by + h;
            var sp = gfx.getSprite(WATER_STILL);
            while (rem > 0) { int sh = Math.min(16, rem); dy -= sh; gfx.blitSprite(RenderPipelines.GUI_TEXTURED, sp, bx, dy, w, sh, tint); rem -= sh; }
        }
    }

    private void drawNotchedProgressBar(GuiGraphicsExtractor gfx, int bx, int by, int w, int h, int val, int max) {
        drawRecessedFrame(gfx, bx, by, w, h);
        int tot = Math.max(1, (w - 1) / 3), lit = (val > 0 && max > 0) ? Math.min(tot, (int) Math.ceil((double) val * tot / max)) : 0;
        for (int i = 0; i < tot; i++) gfx.fill(bx + 1 + i * 3, by + 1, bx + 3 + i * 3, by + h - 1, (i < lit) ? 0xFF28C8E8 : 0xFF6E6E6E);
    }
    private void drawRsSideButton(GuiGraphicsExtractor gfx, int bx, int by, int w, int h, boolean active, boolean hovered) {
        int bg = active ? 0xFF5E7B8A : (hovered ? 0xFF868686 : 0xFF747474);
        int top = active ? 0xFF86A6B8 : (hovered ? 0xFFB0B0B0 : 0xFF9E9E9E);
        int bot = active ? 0xFF3E5460 : 0xFF525252;
        gfx.fill(bx, by, bx + w, by + h, 0xFF2E2E2E);
        gfx.fill(bx + 1, by + 1, bx + w - 1, by + h - 1, bg);
        gfx.fill(bx + 1, by + 1, bx + w - 2, by + 2, top);
        gfx.fill(bx + 1, by + 1, bx + 2, by + h - 2, top);
        gfx.fill(bx + 2, by + h - 2, bx + w - 1, by + h - 1, bot);
        gfx.fill(bx + w - 2, by + 2, bx + w - 1, by + h - 1, bot);
    }

    private void drawBtn(GuiGraphicsExtractor gfx, int bx, int by, int bw, int bh, int bg, String txt, float scale) {
        gfx.fill(bx, by, bx + bw, by + bh, bg);
        gfx.fill(bx, by, bx + bw, by + 1, 0xFFFFFFFF);
        gfx.fill(bx, by, bx + 1, by + bh, 0xFFFFFFFF);
        gfx.fill(bx, by + bh - 1, bx + bw, by + bh, 0xFF373737);
        gfx.fill(bx + bw - 1, by, bx + bw, by + bh, 0xFF373737);
        gfx.pose().pushMatrix();
        gfx.pose().scale(scale, scale);
        int tx = Math.round((bx + (bw - this.font.width(txt) * scale) / 2.0F) / scale), ty = Math.round((by + (bh - 8.0F * scale) / 2.0F) / scale);
        gfx.text(this.font, txt, tx, ty, 0xFFFFFFFF, true);
        gfx.pose().popMatrix();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor gfx, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(gfx, mouseX, mouseY, partialTick);
        int x = this.leftPos, y = this.topPos;
        int tx = x - 20, ty = y + 6;
        drawRsSideButton(gfx, tx, ty, 18, 18, configOpen, isHovering(-20, 6, 18, 18, mouseX, mouseY));
        gfx.blitSprite(RenderPipelines.GUI_TEXTURED, COG_SPRITE, tx + 4, ty + 4, 10, 10);

        if (configOpen) {
            int px = x - 72, py = y + 26, pw = 70, ph = 100;
            drawRoundedPanel(gfx, px, py, pw, ph, 0xFFC6C6C6);
            int[] rels = {4, 2, 0, 3, 5, 1}, gx = {25, 5, 25, 45, 25, 45}, gy = {6, 26, 26, 26, 46, 46};
            String[] names = {"Top", "Left", "Front", "Right", "Bottom", "Back"};
            for (int i = 0; i < 6; i++) {
                SideMode m = menu.getSideMode(rels[i]);
                int bx = px + gx[i], by = py + gy[i];
                gfx.fill(bx, by, bx + 20, by + 18, m.color);
                gfx.blitSprite(RenderPipelines.GUI_TEXTURED, gfx.getSprite(faceSprite(rels[i])), bx + 2, by + 1, 16, 16);
                if (isHovering(-72 + gx[i], 26 + gy[i], 20, 18, mouseX, mouseY)) gfx.setComponentTooltipForNextFrame(this.font, List.of(Component.literal(names[i] + ": " + m.label)), mouseX, mouseY);
            }
            drawBtn(gfx, px + 5, py + 68, 60, 12, menu.isAutoInput() ? 0xFF2B65EC : 0xFF5A5A5A, "Auto-In: " + (menu.isAutoInput() ? "ON" : "OFF"), 0.72F);
            drawBtn(gfx, px + 5, py + 83, 60, 12, menu.isAutoOutput() ? 0xFFE67E22 : 0xFF5A5A5A, "Auto-Out: " + (menu.isAutoOutput() ? "ON" : "OFF"), 0.72F);

            SideMode active = selectedRelSide >= 0 ? menu.getSideMode(selectedRelSide) : SideMode.NONE;
            if (active != SideMode.NONE) {
                if (menu.isWaterIonizer()) {
                    if (active.allowsInput()) drawHighlightBox(gfx, x + 51, y + 17, 16, 54, SideMode.INPUT.color);
                    if (active.allowsOutput()) drawHighlightBox(gfx, x + 111, y + 17, 16, 54, SideMode.OUTPUT.color);
                } else {
                    if (active.allowsInput()) { highlightSlot(gfx, 0, SideMode.INPUT.color); highlightSlot(gfx, 1, SideMode.INPUT.color); }
                    if (menu.isCMP() && active.allowsInput()) drawHighlightBox(gfx, x + 27, y + 17, 14, 54, SideMode.INPUT.color);
                    if (active.allowsOutput()) highlightSlot(gfx, 2, SideMode.OUTPUT.color);
                }
            }
        }

        this.extractTooltip(gfx, mouseX, mouseY);
        if (isHovering(-20, 6, 18, 18, mouseX, mouseY)) gfx.setComponentTooltipForNextFrame(this.font, List.of(Component.literal("Side & Auto-I/O Config")), mouseX, mouseY);
        if (isHovering(10, 18, 12, 52, mouseX, mouseY)) gfx.setComponentTooltipForNextFrame(this.font, List.of(Component.literal(menu.getEnergy() + " / " + menu.getMaxEnergy() + " RF")), mouseX, mouseY);
        if (menu.isCMP() && isHovering(28, 18, 12, 52, mouseX, mouseY)) gfx.setComponentTooltipForNextFrame(this.font, List.of(Component.literal("Ionized Water: " + menu.getPrimaryFluid() + " / 10000 mB")), mouseX, mouseY);
        else if (menu.isWaterIonizer() && isHovering(52, 18, 14, 52, mouseX, mouseY)) gfx.setComponentTooltipForNextFrame(this.font, List.of(Component.literal("Water: " + menu.getPrimaryFluid() + " / 10000 mB")), mouseX, mouseY);
        else if (menu.isWaterIonizer() && isHovering(112, 18, 14, 52, mouseX, mouseY)) gfx.setComponentTooltipForNextFrame(this.font, List.of(Component.literal("Ionized Water: " + menu.getSecondaryFluid() + " / 10000 mB")), mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            double mx = event.x(), my = event.y();
            if (isHovering(-20, 6, 18, 18, mx, my)) { configOpen = !configOpen; return true; }
            if (configOpen) {
                int ox = -72, oy = 26;
                int[] rels = {4, 2, 0, 3, 5, 1}, gx = {25, 5, 25, 45, 25, 45}, gy = {6, 26, 26, 26, 46, 46};
                for (int i = 0; i < 6; i++) if (isHovering(ox + gx[i], oy + gy[i], 20, 18, mx, my)) { selectedRelSide = rels[i]; sendBtn(rels[i]); return true; }
                if (isHovering(ox + 5, oy + 68, 60, 12, mx, my)) { sendBtn(6); return true; }
                if (isHovering(ox + 5, oy + 83, 60, 12, mx, my)) { sendBtn(7); return true; }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }
}
