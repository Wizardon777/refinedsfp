package com.wizardon007.refinedsfp.compat.jei;

import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.neoforge.NeoForgeTypes;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import mezz.jei.api.recipe.category.IRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;

public class MachineRecipeCategory implements IRecipeCategory<MachineJeiRecipe> {
    private final IRecipeType<MachineJeiRecipe> recipeType;
    private final Component title;
    private final IDrawable icon;

    public MachineRecipeCategory(IGuiHelper guiHelper, IRecipeType<MachineJeiRecipe> recipeType, Block workstation) {
        this.recipeType = recipeType;
        this.title = workstation.getName();
        this.icon = guiHelper.createDrawableItemStack(new ItemStack(workstation));
    }

    @Override
    public IRecipeType<MachineJeiRecipe> getRecipeType() {
        return recipeType;
    }

    @Override
    public Component getTitle() {
        return title;
    }

    @Override
    public int getWidth() {
        return 140;
    }

    @Override
    public int getHeight() {
        return 46;
    }

    @Override
    public IDrawable getIcon() {
        return icon;
    }

    @Override
    public void setRecipe(IRecipeLayoutBuilder builder, MachineJeiRecipe recipe, IFocusGroup focuses) {
        if (!recipe.input1().isEmpty()) {
            builder.addSlot(RecipeIngredientRole.INPUT, 6, 8)
                .add(recipe.input1());
        }
        if (!recipe.input2().isEmpty()) {
            builder.addSlot(RecipeIngredientRole.INPUT, 28, 8)
                .add(recipe.input2());
        }
        if (!recipe.fluidInput().isEmpty()) {
            builder.addSlot(RecipeIngredientRole.INPUT, 50, 8)
                .add(NeoForgeTypes.FLUID_STACK, recipe.fluidInput())
                .setFluidRenderer(1000, false, 16, 16);
        }
        if (!recipe.output().isEmpty()) {
            builder.addSlot(RecipeIngredientRole.OUTPUT, 106, 8)
                .add(recipe.output());
        }
        if (!recipe.fluidOutput().isEmpty()) {
            builder.addSlot(RecipeIngredientRole.OUTPUT, 106, 8)
                .add(NeoForgeTypes.FLUID_STACK, recipe.fluidOutput())
                .setFluidRenderer(1000, false, 16, 16);
        }
    }

    @Override
    public void draw(MachineJeiRecipe recipe, IRecipeSlotsView recipeSlotsView, GuiGraphicsExtractor gfx, double mouseX, double mouseY) {
        // Draw dark slot frames
        if (!recipe.input1().isEmpty()) drawSlotBg(gfx, 5, 7);
        if (!recipe.input2().isEmpty()) drawSlotBg(gfx, 27, 7);
        if (!recipe.fluidInput().isEmpty()) drawSlotBg(gfx, 49, 7);
        drawSlotBg(gfx, 105, 7);

        // Progress arrow bar
        gfx.fill(74, 14, 96, 18, 0xFF555555);
        gfx.fill(92, 11, 96, 21, 0xFF555555);

        // Time & RF label at bottom
        String info = String.format("%.1fs | %,d RF (%d RF/t)", recipe.seconds(), recipe.totalRf(), recipe.rfPerTick());
        gfx.text(Minecraft.getInstance().font, info, 6, 33, 0xFF404040, false);
    }

    private void drawSlotBg(GuiGraphicsExtractor gfx, int x, int y) {
        gfx.fill(x, y, x + 18, y + 18, 0xFF8B8B8B);
        gfx.fill(x, y, x + 17, y + 1, 0xFF373737);
        gfx.fill(x, y, x + 1, y + 17, 0xFF373737);
    }
}
