package com.wizardon007.refinedsfp.client.screen;

import com.refinedmods.refinedstorage.common.storage.FilterModeSideButtonWidget;
import com.refinedmods.refinedstorage.common.support.AbstractBaseScreen;
import com.refinedmods.refinedstorage.common.support.containermenu.PropertyTypes;
import com.refinedmods.refinedstorage.common.support.widget.FuzzyModeSideButtonWidget;
import com.refinedmods.refinedstorage.common.support.widget.RedstoneModeSideButtonWidget;
import com.refinedmods.refinedstorage.common.util.IdentifierUtil;
import com.wizardon007.refinedsfp.blockentity.HighSpeedImporterBlockEntity;
import com.wizardon007.refinedsfp.menu.HighSpeedImporterMenu;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.Rect2i;
import java.util.ArrayList;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;

import java.util.List;
import java.util.Optional;

public class HighSpeedImporterScreen extends AbstractBaseScreen<HighSpeedImporterMenu> {
    private static final Identifier DUMMY_TEX = Identifier.withDefaultNamespace("textures/gui/container/generic_54.png");

    public HighSpeedImporterScreen(HighSpeedImporterMenu menu, Inventory inv, Component title) {
        super(menu, inv, title, 176, 204);
        this.inventoryLabelY = 111;
    }

    @Override protected Identifier getTexture() { return DUMMY_TEX; }

    @SuppressWarnings("unchecked")
    private void addExclusionZone(Rect2i zone) {
        try {
            var f = AbstractBaseScreen.class.getDeclaredField("exclusionZones");
            f.setAccessible(true);
            ((List<Rect2i>) f.get(this)).add(zone);
        } catch (ReflectiveOperationException ignored) {}
    }

    @Override
    protected void init() {
        super.init();
        addExclusionZone(new Rect2i(this.leftPos - 22, 0, 22, this.topPos + 92));
        addExclusionZone(new Rect2i(this.leftPos + 179, 0, 30, this.topPos + 92));
        addSideButton(new RedstoneModeSideButtonWidget(getMenu().getProperty(PropertyTypes.REDSTONE_MODE)));
        addSideButton(new FilterModeSideButtonWidget(
            getMenu().getProperty(PropertyTypes.FILTER_MODE),
            IdentifierUtil.createTranslation("gui", "importer.filter_mode.allow.help"),
            IdentifierUtil.createTranslation("gui", "importer.filter_mode.block.help")
        ));
        addSideButton(new FuzzyModeSideButtonWidget(
            getMenu().getProperty(PropertyTypes.FUZZY_MODE),
            () -> FuzzyModeSideButtonWidget.Type.EXTRACTING_SOURCE
        ));
    }

    @Override
    protected void extractLabels(GuiGraphicsExtractor gfx, int mouseX, int mouseY) {
        gfx.text(this.font, this.title, this.titleLabelX, this.titleLabelY, 0xFF404040, false);
        String cap = menu.getUnlockedSlots() + " Slots";
        gfx.text(this.font, cap, this.imageWidth - 7 - this.font.width(cap), this.titleLabelY, 0xFF1F6E43, false);
        gfx.text(this.font, this.playerInventoryTitle, this.inventoryLabelX, this.inventoryLabelY, 0xFF404040, false);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor gfx, int mouseX, int mouseY, float partialTick) {
        this.extractTransparentBackground(gfx);
        int x = this.leftPos, y = this.topPos;
        drawRoundedPanel(gfx, x, y, imageWidth, imageHeight, 0xFFC6C6C6);
        drawRoundedPanel(gfx, x + 179, y, 26, 90, 0xFFC6C6C6);

        int unlocked = menu.getUnlockedSlots();
        for (int i = 0; i < this.menu.slots.size(); i++) {
            Slot s = this.menu.slots.get(i);
            if (i < HighSpeedImporterBlockEntity.MAX_FILTER_SLOTS && i >= unlocked) {
                drawLockedSlotBox(gfx, x + s.x - 1, y + s.y - 1);
            } else {
                drawSlotBox(gfx, x + s.x - 1, y + s.y - 1);
            }
        }
        renderResourceSlots(gfx);
    }

    @Override
    protected void extractTooltip(GuiGraphicsExtractor gfx, int mouseX, int mouseY) {
        super.extractTooltip(gfx, mouseX, mouseY);
        int mx = mouseX - this.leftPos, my = mouseY - this.topPos;
        if (mx >= 183 && mx < 201 && my >= 6 && my < 24 && menu.getSlot(HighSpeedImporterBlockEntity.MAX_FILTER_SLOTS).getItem().isEmpty()) {
            gfx.setTooltipForNextFrame(this.font, List.of(
                Component.literal("AI Processor Slot").withStyle(ChatFormatting.WHITE),
                Component.literal("Insert up to 4 AI Processors").withStyle(ChatFormatting.GRAY),
                Component.literal("+9 filter slots per processor").withStyle(ChatFormatting.GREEN)
            ), Optional.empty(), mouseX, mouseY);
        }
    }

    static void drawSlotBox(GuiGraphicsExtractor g, int x, int y) {
        g.fill(x, y, x + 17, y + 1, 0xFF373737);
        g.fill(x, y + 1, x + 1, y + 17, 0xFF373737);
        g.fill(x + 1, y + 17, x + 18, y + 18, 0xFFFFFFFF);
        g.fill(x + 17, y + 1, x + 18, y + 17, 0xFFFFFFFF);
        g.fill(x + 1, y + 1, x + 17, y + 17, 0xFF8B8B8B);
    }

    static void drawLockedSlotBox(GuiGraphicsExtractor g, int x, int y) {
        g.fill(x, y, x + 17, y + 1, 0xFF2B2B2B);
        g.fill(x, y + 1, x + 1, y + 17, 0xFF2B2B2B);
        g.fill(x + 1, y + 17, x + 18, y + 18, 0xFF9A9A9A);
        g.fill(x + 17, y + 1, x + 18, y + 17, 0xFF9A9A9A);
        g.fill(x + 1, y + 1, x + 17, y + 17, 0xFF565656);
    }

    static void drawRoundedPanel(GuiGraphicsExtractor g, int x, int y, int w, int h, int fill) {
        g.fill(x + 2, y + 2, x + w - 2, y + h - 2, fill);
        g.fill(x + 2, y, x + w - 2, y + 1, 0xFF000000);
        g.fill(x + 2, y + h - 1, x + w - 2, y + h, 0xFF000000);
        g.fill(x, y + 2, x + 1, y + h - 2, 0xFF000000);
        g.fill(x + w - 1, y + 2, x + w, y + h - 2, 0xFF000000);
        g.fill(x + 1, y + 1, x + 2, y + 2, 0xFF000000);
        g.fill(x + w - 2, y + 1, x + w - 1, y + 2, 0xFF000000);
        g.fill(x + 1, y + h - 2, x + 2, y + h - 1, 0xFF000000);
        g.fill(x + w - 2, y + h - 2, x + w - 1, y + h - 1, 0xFF000000);
        g.fill(x + 2, y + 1, x + w - 2, y + 2, 0xFFFFFFFF);
        g.fill(x + 1, y + 2, x + 2, y + h - 2, 0xFFFFFFFF);
        g.fill(x + 2, y + 2, x + 3, y + 3, 0xFFFFFFFF);
        g.fill(x + 2, y + h - 2, x + w - 2, y + h - 1, 0xFF555555);
        g.fill(x + w - 2, y + 2, x + w - 1, y + h - 2, 0xFF555555);
        g.fill(x + w - 3, y + h - 3, x + w - 2, y + h - 2, 0xFF555555);
    }
}
