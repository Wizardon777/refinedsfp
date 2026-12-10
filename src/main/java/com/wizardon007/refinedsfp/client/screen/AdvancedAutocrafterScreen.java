package com.wizardon007.refinedsfp.client.screen;

import com.wizardon007.refinedsfp.blockentity.AdvancedAutocrafterBlockEntity;
import com.wizardon007.refinedsfp.menu.AdvancedAutocrafterMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

import java.util.List;
import java.util.Optional;

public class AdvancedAutocrafterScreen extends AbstractContainerScreen<AdvancedAutocrafterMenu> {
    private static final Identifier BTN_BASE = Identifier.fromNamespaceAndPath("refinedstorage", "widget/side_button/base");
    private static final Identifier BTN_HOVER = Identifier.fromNamespaceAndPath("refinedstorage", "widget/side_button/hovered");
    private static final Identifier ICON_PRIORITY = Identifier.fromNamespaceAndPath("refinedstorage", "widget/side_button/priority");
    private static final Identifier ICON_VIS_YES = Identifier.fromNamespaceAndPath("refinedstorage", "widget/side_button/autocrafter/visible_to_the_autocrafter_manager/yes");
    private static final Identifier ICON_VIS_NO = Identifier.fromNamespaceAndPath("refinedstorage", "widget/side_button/autocrafter/visible_to_the_autocrafter_manager/no");
    private static final Identifier ICON_IMP_ON = Identifier.fromNamespaceAndPath("refinedstorage", "widget/side_button/disk_interface_transfer_mode/insert_into_network");
    private static final Identifier ICON_IMP_OFF = Identifier.fromNamespaceAndPath("refinedstorage", "widget/side_button/disk_interface_transfer_mode/extract_from_network");

    private static final Identifier[] LOCK_ICONS = {
        Identifier.fromNamespaceAndPath("refinedstorage", "widget/side_button/autocrafter/lock_mode/never"),
        Identifier.fromNamespaceAndPath("refinedstorage", "widget/side_button/autocrafter/lock_mode/lock_until_redstone_pulse_is_received"),
        Identifier.fromNamespaceAndPath("refinedstorage", "widget/side_button/autocrafter/lock_mode/lock_until_connected_machine_is_empty"),
        Identifier.fromNamespaceAndPath("refinedstorage", "widget/side_button/autocrafter/lock_mode/lock_until_all_outputs_are_received"),
        Identifier.fromNamespaceAndPath("refinedstorage", "widget/side_button/autocrafter/lock_mode/lock_until_high_redstone_signal"),
        Identifier.fromNamespaceAndPath("refinedstorage", "widget/side_button/autocrafter/lock_mode/lock_until_low_redstone_signal")
    };

    private static final String[] LOCK_NAMES = {
        "Never",
        "Lock until redstone pulse received",
        "Lock until connected machine is empty",
        "Lock until all outputs are received",
        "Lock until high redstone signal",
        "Lock until low redstone signal"
    };

    public AdvancedAutocrafterScreen(AdvancedAutocrafterMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, 176, 204);
        this.inventoryLabelY = 111;
    }

    private void sendBtn(int id) {
        if (this.minecraft != null && this.minecraft.gameMode != null) {
            this.minecraft.gameMode.handleInventoryButtonClick(this.menu.containerId, id);
        }
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x() - this.leftPos;
        double my = event.y() - this.topPos;
        boolean shift = (event.modifiers() & 1) != 0;
        if (mx >= -21 && mx < -3) {
            if (my >= 6 && my < 24 && event.button() == 0) { sendBtn(2); return true; }
            if (my >= 27 && my < 45) {
                if (event.button() == 0) { sendBtn(shift ? 5 : 3); return true; }
                if (event.button() == 1) { sendBtn(shift ? 6 : 4); return true; }
            }
            if (my >= 48 && my < 66 && event.button() == 0) { sendBtn(7); return true; }
            if (my >= 69 && my < 87 && event.button() == 0) { sendBtn(1); return true; }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor gfx, int mouseX, int mouseY) {
        gfx.text(this.font, this.title, this.titleLabelX, this.titleLabelY, 0xFF404040, false);
        String cap = menu.getUnlockedSlots() + " Slots";
        gfx.text(this.font, cap, this.imageWidth - 7 - this.font.width(cap), this.titleLabelY, 0xFF1F6E43, false);
        gfx.text(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 0xFF404040, false);
    }

    private void drawSideButton(GuiGraphicsExtractor gfx, int bx, int by, boolean hov, Identifier icon) {
        gfx.blitSprite(RenderPipelines.GUI_TEXTURED, hov ? BTN_HOVER : BTN_BASE, bx, by, 18, 18);
        gfx.blitSprite(RenderPipelines.GUI_TEXTURED, icon, bx + 1, by + 1, 16, 16);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor gfx, int mouseX, int mouseY, float partialTick) {
        this.extractTransparentBackground(gfx);
        int x = this.leftPos, y = this.topPos;
        drawRoundedPanel(gfx, x, y, imageWidth, imageHeight, 0xFFC6C6C6);
        drawRoundedPanel(gfx, x + 179, y, 26, 90, 0xFFC6C6C6);

        int mx = mouseX - x, my = mouseY - y;
        boolean overX = mx >= -21 && mx < -3;
        int lm = Math.max(0, Math.min(LOCK_ICONS.length - 1, menu.getLockMode()));
        drawSideButton(gfx, x - 21, y + 6, overX && my >= 6 && my < 24, LOCK_ICONS[lm]);
        drawSideButton(gfx, x - 21, y + 27, overX && my >= 27 && my < 45, ICON_PRIORITY);
        drawSideButton(gfx, x - 21, y + 48, overX && my >= 48 && my < 66, menu.isVisibleInManager() ? ICON_VIS_YES : ICON_VIS_NO);
        drawSideButton(gfx, x - 21, y + 69, overX && my >= 69 && my < 87, menu.isImportMode() ? ICON_IMP_ON : ICON_IMP_OFF);

        int unlocked = menu.getUnlockedSlots();
        for (int i = 0; i < this.menu.slots.size(); i++) {
            Slot s = this.menu.slots.get(i);
            if (i < AdvancedAutocrafterBlockEntity.MAX_PATTERNS && i >= unlocked) drawLockedSlotBox(gfx, x + s.x - 1, y + s.y - 1);
            else drawSlotBox(gfx, x + s.x - 1, y + s.y - 1);
        }
    }
    @Override
    public void extractRenderState(GuiGraphicsExtractor gfx, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(gfx, mouseX, mouseY, partialTick);
        this.extractTooltip(gfx, mouseX, mouseY);
        int mx = mouseX - this.leftPos, my = mouseY - this.topPos;
        if (mx >= -21 && mx < -3) {
            if (my >= 6 && my < 24) {
                int lm = Math.max(0, Math.min(LOCK_NAMES.length - 1, menu.getLockMode()));
                gfx.setTooltipForNextFrame(this.font, List.of(
                    Component.literal("Locking Mode").withStyle(ChatFormatting.WHITE),
                    Component.literal(LOCK_NAMES[lm]).withStyle(ChatFormatting.GRAY)
                ), Optional.empty(), mouseX, mouseY);
            } else if (my >= 27 && my < 45) {
                gfx.setTooltipForNextFrame(this.font, List.of(
                    Component.literal("Priority").withStyle(ChatFormatting.WHITE),
                    Component.literal(String.valueOf(menu.getPriorityValue())).withStyle(ChatFormatting.GRAY),
                    Component.literal("Left/Right-click (+/-1, Shift +/-10)").withStyle(ChatFormatting.DARK_GRAY)
                ), Optional.empty(), mouseX, mouseY);
            } else if (my >= 48 && my < 66) {
                gfx.setTooltipForNextFrame(this.font, List.of(
                    Component.literal("Visible to the Autocrafter Manager").withStyle(ChatFormatting.WHITE),
                    Component.literal(menu.isVisibleInManager() ? "Yes" : "No").withStyle(ChatFormatting.GRAY)
                ), Optional.empty(), mouseX, mouseY);
            } else if (my >= 69 && my < 87) {
                gfx.setTooltipForNextFrame(this.font, List.of(
                    Component.literal("Import Mode").withStyle(ChatFormatting.WHITE),
                    Component.literal(menu.isImportMode() ? "ON" : "OFF")
                        .withStyle(menu.isImportMode() ? ChatFormatting.GREEN : ChatFormatting.GRAY)
                ), Optional.empty(), mouseX, mouseY);
            }
        } else if (this.hoveredSlot != null && !this.hoveredSlot.hasItem()) {
            int idx = this.hoveredSlot.index;
            if (idx == AdvancedAutocrafterBlockEntity.MAX_PATTERNS) {
                gfx.setTooltipForNextFrame(this.font, List.of(
                    Component.literal("Capacity Expansion").withStyle(ChatFormatting.AQUA),
                    Component.literal("Insert up to 4 AI Processors (+9 slots each)").withStyle(ChatFormatting.GRAY)
                ), Optional.empty(), mouseX, mouseY);
            } else if (idx > AdvancedAutocrafterBlockEntity.MAX_PATTERNS && idx <= AdvancedAutocrafterBlockEntity.MAX_PATTERNS + 3) {
                gfx.setTooltipForNextFrame(this.font, List.of(
                    Component.literal("Speed Upgrade Slot").withStyle(ChatFormatting.AQUA),
                    Component.literal("Base 2x speed + up to 3 Speed Upgrades").withStyle(ChatFormatting.GRAY)
                ), Optional.empty(), mouseX, mouseY);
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

    private void drawLockedSlotBox(GuiGraphicsExtractor gfx, int sx, int sy) {
        gfx.fill(sx, sy, sx + 18, sy + 18, 0xFF6B6B6B);
        gfx.fill(sx, sy, sx + 17, sy + 1, 0xFF4A4A4A);
        gfx.fill(sx, sy, sx + 1, sy + 17, 0xFF4A4A4A);
    }
}
