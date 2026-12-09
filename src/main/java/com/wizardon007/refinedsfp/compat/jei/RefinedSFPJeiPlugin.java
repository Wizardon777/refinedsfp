package com.wizardon007.refinedsfp.compat.jei;

import com.wizardon007.refinedsfp.RefinedSemiconductorFabricationPlant;
import com.wizardon007.refinedsfp.registry.ModBlocks;
import com.wizardon007.refinedsfp.registry.ModFluids;
import com.wizardon007.refinedsfp.registry.ModItems;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.helpers.IGuiHelper;
import mezz.jei.api.recipe.types.IRecipeType;
import mezz.jei.api.registration.IRecipeCatalystRegistration;
import mezz.jei.api.registration.IRecipeCategoryRegistration;
import mezz.jei.api.registration.IRecipeRegistration;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;

import java.util.List;

@JeiPlugin
public class RefinedSFPJeiPlugin implements IModPlugin {

    public static final IRecipeType<MachineJeiRecipe> ENRICHMENT_TYPE =
        IRecipeType.create(RefinedSemiconductorFabricationPlant.MODID, "enrichment", MachineJeiRecipe.class);
    public static final IRecipeType<MachineJeiRecipe> IONIZER_TYPE =
        IRecipeType.create(RefinedSemiconductorFabricationPlant.MODID, "water_ionizer", MachineJeiRecipe.class);
    public static final IRecipeType<MachineJeiRecipe> CMP_TYPE =
        IRecipeType.create(RefinedSemiconductorFabricationPlant.MODID, "cmp", MachineJeiRecipe.class);
    public static final IRecipeType<MachineJeiRecipe> GATE_FORMER_TYPE =
        IRecipeType.create(RefinedSemiconductorFabricationPlant.MODID, "gate_former", MachineJeiRecipe.class);
    public static final IRecipeType<MachineJeiRecipe> PACKAGER_TYPE =
        IRecipeType.create(RefinedSemiconductorFabricationPlant.MODID, "packager", MachineJeiRecipe.class);

    @Override
    public Identifier getPluginUid() {
        return Identifier.fromNamespaceAndPath(RefinedSemiconductorFabricationPlant.MODID, "jei_plugin");
    }

    @Override
    public void registerCategories(IRecipeCategoryRegistration registration) {
        IGuiHelper guiHelper = registration.getJeiHelpers().getGuiHelper();
        registration.addRecipeCategories(
            new MachineRecipeCategory(guiHelper, ENRICHMENT_TYPE, ModBlocks.ENRICHMENT_CHAMBER.get()),
            new MachineRecipeCategory(guiHelper, IONIZER_TYPE, ModBlocks.WATER_IONIZER.get()),
            new MachineRecipeCategory(guiHelper, CMP_TYPE, ModBlocks.CHEMICAL_MECHANICAL_POLISHER.get()),
            new MachineRecipeCategory(guiHelper, GATE_FORMER_TYPE, ModBlocks.GATE_AND_JUNCTION_FORMER.get()),
            new MachineRecipeCategory(guiHelper, PACKAGER_TYPE, ModBlocks.METALLIZATION_PACKAGER.get()),
            new MainframeMultiblockCategory(guiHelper)
        );
    }

    @Override
    public void registerRecipes(IRecipeRegistration registration) {
        registration.addRecipes(MainframeMultiblockCategory.MAINFRAME_TYPE, List.of(new MainframeMultiblockCategory.MainframeGuide()));

        // 1. Enrichment Chamber Recipes
        registration.addRecipes(ENRICHMENT_TYPE, List.of(
            new MachineJeiRecipe(
                new ItemStack(Items.QUARTZ),
                new ItemStack(Items.IRON_INGOT),
                FluidStack.EMPTY,
                rsStack("quartz_enriched_iron", 2),
                FluidStack.EMPTY,
                100, 40
            ),
            new MachineJeiRecipe(
                new ItemStack(Items.QUARTZ),
                new ItemStack(Items.COPPER_INGOT),
                FluidStack.EMPTY,
                rsStack("quartz_enriched_copper", 2),
                FluidStack.EMPTY,
                100, 40
            ),
            new MachineJeiRecipe(
                new ItemStack(Items.QUARTZ),
                new ItemStack(Items.GLASS),
                FluidStack.EMPTY,
                new ItemStack(ModBlocks.QUARTZ_ENRICHED_GLASS.get(), 1),
                FluidStack.EMPTY,
                100, 40
            )
        ));

        // 2. Water Ionizer Recipe
        registration.addRecipes(IONIZER_TYPE, List.of(
            new MachineJeiRecipe(
                ItemStack.EMPTY,
                ItemStack.EMPTY,
                new FluidStack(Fluids.WATER, 1000),
                ItemStack.EMPTY,
                new FluidStack(ModFluids.IONIZED_WATER_SOURCE.get(), 500),
                200, 50
            )
        ));

        // 3. Chemical-Mechanical Polisher Recipes
        registration.addRecipes(CMP_TYPE, List.of(
            new MachineJeiRecipe(
                new ItemStack(ModItems.DIAMOND_SAW.get()),
                new ItemStack(ModItems.MONOCRYSTALLINE_CRYSTAL_INGOT.get()),
                new FluidStack(ModFluids.IONIZED_WATER_SOURCE.get(), 250),
                new ItemStack(ModItems.SILICON_WAFER.get(), 2),
                FluidStack.EMPTY,
                160, 60
            ),
            new MachineJeiRecipe(
                new ItemStack(ModItems.DIAMOND_SAW.get()),
                new ItemStack(ModItems.BINNED_WAFER.get()),
                FluidStack.EMPTY,
                new ItemStack(ModItems.PROCESSOR_DIE.get(), 2),
                FluidStack.EMPTY,
                160, 60
            )
        ));

        // 4. Gate and Junction Former Recipe
        registration.addRecipes(GATE_FORMER_TYPE, List.of(
            new MachineJeiRecipe(
                new ItemStack(ModItems.SILICON_WAFER.get()),
                new ItemStack(Items.COPPER_INGOT),
                FluidStack.EMPTY,
                new ItemStack(ModItems.BINNED_WAFER.get(), 1),
                FluidStack.EMPTY,
                160, 50
            )
        ));

        // 5. Metallization Packager Recipes
        registration.addRecipes(PACKAGER_TYPE, List.of(
            new MachineJeiRecipe(
                new ItemStack(ModItems.PROCESSOR_DIE.get()),
                new ItemStack(Items.IRON_INGOT),
                FluidStack.EMPTY,
                rsStack("basic_processor", 1),
                FluidStack.EMPTY,
                200, 60
            ),
            new MachineJeiRecipe(
                new ItemStack(ModItems.PROCESSOR_DIE.get()),
                new ItemStack(Items.GOLD_INGOT),
                FluidStack.EMPTY,
                rsStack("improved_processor", 1),
                FluidStack.EMPTY,
                200, 60
            ),
            new MachineJeiRecipe(
                new ItemStack(ModItems.PROCESSOR_DIE.get()),
                new ItemStack(Items.DIAMOND),
                FluidStack.EMPTY,
                rsStack("advanced_processor", 1),
                FluidStack.EMPTY,
                200, 60
            ),
            new MachineJeiRecipe(
                rsStack("advanced_processor", 1),
                new ItemStack(Items.EMERALD),
                FluidStack.EMPTY,
                new ItemStack(ModItems.AI_PROCESSOR.get()),
                FluidStack.EMPTY,
                200, 60
            )
        ));

        // Hide Processor Binding & raw RS Silicon from JEI ingredient list
        java.util.List<ItemStack> hiddenItems = new java.util.ArrayList<>();
        for (String hiddenId : new String[]{"processor_binding", "silicon", "raw_basic_processor", "raw_improved_processor", "raw_advanced_processor"}) {
            ItemStack stack = rsStack(hiddenId, 1);
            if (!stack.isEmpty()) hiddenItems.add(stack);
        }
        if (!hiddenItems.isEmpty()) {
            registration.getIngredientManager().removeIngredientsAtRuntime(VanillaTypes.ITEM_STACK, hiddenItems);
        }
    }

    @Override
    public void registerGuiHandlers(mezz.jei.api.registration.IGuiHandlerRegistration registration) {
        registration.addGhostIngredientHandler(com.wizardon007.refinedsfp.client.screen.StockKeeperScreen.class, new mezz.jei.api.gui.handlers.IGhostIngredientHandler<com.wizardon007.refinedsfp.client.screen.StockKeeperScreen>() {
            @Override
            public <I> java.util.List<Target<I>> getTargetsTyped(com.wizardon007.refinedsfp.client.screen.StockKeeperScreen screen, mezz.jei.api.ingredients.ITypedIngredient<I> ingredient, boolean doStart) {
                Object val = ingredient.getIngredient();
                if (!(val instanceof ItemStack) && !(val instanceof FluidStack)) return java.util.List.of();
                java.util.List<Target<I>> targets = new java.util.ArrayList<>();
                for (int i = 0; i != com.wizardon007.refinedsfp.blockentity.StockKeeperBlockEntity.SLOT_COUNT; i++) {
                    final int idx = i;
                    int sx = screen.getGuiLeft() + 8 + (i % 2) * 78;
                    int sy = screen.getGuiTop() + 18 + (i / 2) * 18;
                    targets.add(new Target<I>() {
                        @Override public net.minecraft.client.renderer.Rect2i getArea() { return new net.minecraft.client.renderer.Rect2i(sx, sy, 76, 17); }
                        @Override public void accept(I ing) {
                            if (ing instanceof ItemStack st && !st.isEmpty()) {
                                String id = net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(st.getItem()).toString();
                                screen.sendSlotUpdate(idx, com.wizardon007.refinedsfp.blockentity.StockKeeperBlockEntity.KIND_ITEM, id, 64L, 16L, true);
                            } else if (ing instanceof FluidStack fs && !fs.isEmpty()) {
                                String id = net.minecraft.core.registries.BuiltInRegistries.FLUID.getKey(fs.getFluid()).toString();
                                screen.sendSlotUpdate(idx, com.wizardon007.refinedsfp.blockentity.StockKeeperBlockEntity.KIND_FLUID, id, 1000L, 1000L, true);
                            }
                        }
                    });
                }
                return targets;
            }
            @Override public void onComplete() {}
        });
        registration.addGuiContainerHandler(com.wizardon007.refinedsfp.client.screen.MachineScreen.class, new mezz.jei.api.gui.handlers.IGuiContainerHandler<com.wizardon007.refinedsfp.client.screen.MachineScreen>() {
            @Override
            public java.util.List<net.minecraft.client.renderer.Rect2i> getGuiExtraAreas(com.wizardon007.refinedsfp.client.screen.MachineScreen s) {
                java.util.List<net.minecraft.client.renderer.Rect2i> areas = new java.util.ArrayList<>();
                areas.add(new net.minecraft.client.renderer.Rect2i(s.getGuiLeftPos() + s.getGuiXSize() + 4, s.getGuiTopPos() + 6, 26, 82));
                areas.add(new net.minecraft.client.renderer.Rect2i(s.getGuiLeftPos() - 20, s.getGuiTopPos() + 6, 18, 18));
                if (s.isConfigOpen()) areas.add(new net.minecraft.client.renderer.Rect2i(s.getGuiLeftPos() - 72, s.getGuiTopPos() + 26, 70, 100));
                return areas;
            }
        });
    }

    @Override
    public void registerRecipeCatalysts(IRecipeCatalystRegistration registration) {
        registration.addCraftingStation(ENRICHMENT_TYPE, new ItemStack(ModBlocks.ENRICHMENT_CHAMBER.get()));
        registration.addCraftingStation(IONIZER_TYPE, new ItemStack(ModBlocks.WATER_IONIZER.get()));
        registration.addCraftingStation(CMP_TYPE, new ItemStack(ModBlocks.CHEMICAL_MECHANICAL_POLISHER.get()));
        registration.addCraftingStation(GATE_FORMER_TYPE, new ItemStack(ModBlocks.GATE_AND_JUNCTION_FORMER.get()));
        registration.addCraftingStation(PACKAGER_TYPE, new ItemStack(ModBlocks.METALLIZATION_PACKAGER.get()));
        registration.addCraftingStation(MainframeMultiblockCategory.MAINFRAME_TYPE, new ItemStack(ModBlocks.PHOTONIC_CORE.get()));
    }

    private static ItemStack rsStack(String path, int count) {
        Item item = BuiltInRegistries.ITEM.getValue(Identifier.fromNamespaceAndPath("refinedstorage", path));
        return item != null ? new ItemStack(item, count) : ItemStack.EMPTY;
    }
}
