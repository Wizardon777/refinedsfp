from pathlib import Path

# 1. Override getExclusionZones() in HighSpeedImporterScreen & HighSpeedExporterScreen
for screen_path in [
    "src/main/java/com/wizardon007/refinedsfp/client/screen/HighSpeedImporterScreen.java",
    "src/main/java/com/wizardon007/refinedsfp/client/screen/HighSpeedExporterScreen.java",
]:
    p = Path(screen_path)
    s = p.read_text()
    if "getExclusionZones" not in s:
        s = s.replace(
            "import net.minecraft.client.gui.GuiGraphicsExtractor;",
            "import net.minecraft.client.gui.GuiGraphicsExtractor;\nimport net.minecraft.client.renderer.Rect2i;\nimport java.util.ArrayList;"
        ).replace(
            "@Override protected Identifier getTexture() { return DUMMY_TEX; }",
            """@Override protected Identifier getTexture() { return DUMMY_TEX; }

    @Override
    public List<Rect2i> getExclusionZones() {
        List<Rect2i> zones = new ArrayList<>(super.getExclusionZones());
        zones.add(new Rect2i(this.leftPos + 179, this.topPos - 2, 30, 96));
        return zones;
    }"""
        )
        p.write_text(s)

# 2. Register exact-class handler for AdvancedAutocrafterScreen in RefinedSFPJeiPlugin
jp = Path("src/main/java/com/wizardon007/refinedsfp/compat/jei/RefinedSFPJeiPlugin.java")
js = jp.read_text()
old_block = """        mezz.jei.api.gui.handlers.IGuiContainerHandler<net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?>> sideAndUpgradeHandler = new mezz.jei.api.gui.handlers.IGuiContainerHandler<>() {
            @Override
            public java.util.List<net.minecraft.client.renderer.Rect2i> getGuiExtraAreas(net.minecraft.client.gui.screens.inventory.AbstractContainerScreen<?> s) {
                return java.util.List.of(
                    new net.minecraft.client.renderer.Rect2i(leftPos(s) - 22, topPos(s) + 4, 22, 86),
                    new net.minecraft.client.renderer.Rect2i(leftPos(s) + 179, topPos(s) - 2, 30, 96)
                );
            }
        };
        registration.addGenericGuiContainerHandler(com.wizardon007.refinedsfp.client.screen.HighSpeedImporterScreen.class, sideAndUpgradeHandler);
        registration.addGenericGuiContainerHandler(com.wizardon007.refinedsfp.client.screen.HighSpeedExporterScreen.class, sideAndUpgradeHandler);
        registration.addGenericGuiContainerHandler(com.wizardon007.refinedsfp.client.screen.AdvancedAutocrafterScreen.class, sideAndUpgradeHandler);"""

new_block = """        registration.addGuiContainerHandler(com.wizardon007.refinedsfp.client.screen.AdvancedAutocrafterScreen.class, new mezz.jei.api.gui.handlers.IGuiContainerHandler<>() {
            @Override
            public java.util.List<net.minecraft.client.renderer.Rect2i> getGuiExtraAreas(com.wizardon007.refinedsfp.client.screen.AdvancedAutocrafterScreen s) {
                return java.util.List.of(
                    new net.minecraft.client.renderer.Rect2i(s.getGuiLeft() - 22, s.getGuiTop() + 4, 22, 86),
                    new net.minecraft.client.renderer.Rect2i(s.getGuiLeft() + 179, s.getGuiTop() - 2, 30, 96)
                );
            }
        });"""

assert old_block in js
jp.write_text(js.replace(old_block, new_block))
print("Fixed JEI exclusion zones!")
