package com.wizardon007.refinedsfp.compat.jei;

import com.wizardon007.refinedsfp.RefinedSemiconductorFabricationPlant;
import com.wizardon007.refinedsfp.registry.ModBlocks;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.item.ItemStack;

public class MainframeMultiblockCategory implements IRecipeCategory<MainframeMultiblockCategory.MainframeGuide> {
    public record MainframeGuide() {}

    public static final IRecipeType<MainframeGuide> MAINFRAME_TYPE =
        IRecipeType.create(RefinedSemiconductorFabricationPlant.MODID, "ai_mainframe_guide", MainframeGuide.class);

    private final IDrawable icon;

    public MainframeMultiblockCategory(IGuiHelper guiHelper) {
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(ModBlocks.PHOTONIC_CORE.get()));
    }

    @Override public IRecipeType<MainframeGuide> getRecipeType() { return MAINFRAME_TYPE; }
    @Override public Component getTitle() { return Component.literal("AI Mainframe Multiblock"); }
    @Override public int getWidth() { return 164; }
    @Override public int getHeight() { return 166; }
    @Override public IDrawable getIcon() { return icon; }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, MainframeGuide recipe, IFocusGroup focuses) {
        builder.addSlot(RecipeIngredientRole.INPUT, 6, 8)
            .add(new ItemStack(ModBlocks.PHOTONIC_CORE.get()));
        builder.addSlot(RecipeIngredientRole.INPUT, 6, 29)
            .add(new ItemStack(ModBlocks.MAINFRAME_CASING.get()));
        builder.addSlot(RecipeIngredientRole.INPUT, 6, 50)
            .add(new ItemStack(ModBlocks.QUARTZ_ENRICHED_GLASS.get()));
        builder.addSlot(RecipeIngredientRole.INPUT, 6, 71)
            .add(new ItemStack(ModBlocks.NEURAL_CO_PROCESSOR.get()));
    }

    @Override
    public void draw(MainframeGuide recipe, IRecipeSlotsView slotsView, GuiGraphicsExtractor gfx, double mouseX, double mouseY) {
        var font = Minecraft.getInstance().font;

        for (int i = 0; i < 4; i++) {
            int sy = 7 + i * 21;
            gfx.fill(5, sy, 23, sy + 18, 0xFF8B8B8B);
            gfx.fill(5, sy, 22, sy + 1, 0xFF373737);
            gfx.fill(5, sy, 6, sy + 17, 0xFF373737);
            gfx.fill(6, sy + 17, 23, sy + 18, 0xFFFFFFFF);
            gfx.fill(22, sy + 1, 23, sy + 18, 0xFFFFFFFF);
        }

        // Top 3D 3x3x3 Multiblock viewport
        int vx = 27, vy = 5, vw = 132, vh = 84;
        gfx.fill(vx, vy, vx + vw, vy + vh, 0xFF1A2026);
        gfx.fill(vx, vy, vx + vw, vy + 1, 0xFF4A5560);
        gfx.fill(vx, vy + vh - 1, vx + vw, vy + vh, 0xFF4A5560);
        gfx.fill(vx, vy, vx + 1, vy + vh, 0xFF4A5560);
        gfx.fill(vx + vw - 1, vy, vx + vw, vy + vh, 0xFF4A5560);

        ItemStack casing = new ItemStack(ModBlocks.MAINFRAME_CASING.get());
        ItemStack glass = new ItemStack(ModBlocks.QUARTZ_ENRICHED_GLASS.get());
        ItemStack core = new ItemStack(ModBlocks.PHOTONIC_CORE.get());

        // Render full 3x3x3 isometric cube back-to-front (x=0..2, z=0..2, y=0..2)
        int originX = vx + vw / 2 - 8;
        int originY = vy + 39;
        for (int y = 0; y < 3; y++) {
            for (int x = 0; x < 3; x++) {
                for (int z = 0; z < 3; z++) {
                    boolean edgeX = (x == 0 || x == 2);
                    boolean edgeY = (y == 0 || y == 2);
                    boolean edgeZ = (z == 0 || z == 2);
                    int edges = (edgeX ? 1 : 0) + (edgeY ? 1 : 0) + (edgeZ ? 1 : 0);

                    ItemStack block;
                    if (x == 1 && y == 1 && z == 1) {
                        block = core;
                    } else if (edges >= 2) {
                        block = casing;
                    } else {
                        block = glass;
                    }

                    int sx = originX + (x - z) * 12;
                    int sy = originY + (x + z) * 6 - y * 12;
                    gfx.fakeItem(block, sx, sy);
                }
            }
        }

        // Bottom recessed description card containing all build & usage info
        int bx = 4, by = 92, bw = 156, bh = 71;
        gfx.fill(bx, by, bx + bw, by + bh, 0xFFB8B8B8);
        gfx.fill(bx, by, bx + bw - 1, by + 1, 0xFF555555);
        gfx.fill(bx, by, bx + 1, by + bh - 1, 0xFF555555);
        gfx.fill(bx + 1, by + bh - 1, bx + bw, by + bh, 0xFFFFFFFF);
        gfx.fill(bx + bw - 1, by + 1, bx + bw, by + bh, 0xFFFFFFFF);

        String[] lines = {
            "Size: 3x3x3 to 9x9x9 Cuboid",
            "Frame: Casing | Walls: Glass/Casing",
            "Core: +81 slots | Co-Proc: +4x Speed",
            "Connect RS cable to any face"
        };
        int ty = by + 5;
        for (int i = 0; i < lines.length; i++) {
            int col = (i == 0 || i == 3) ? 0xFF1B6B3F : 0xFF262626;
            for (FormattedCharSequence seq : font.split(Component.literal(lines[i]), bw - 10)) {
                gfx.text(font, seq, bx + 5, ty, col, false);
                ty += 9;
            }
            ty += 1;
        }
    }
}
