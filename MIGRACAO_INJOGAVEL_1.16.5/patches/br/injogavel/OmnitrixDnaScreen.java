package br.injogavel;

import com.mojang.blaze3d.matrix.MatrixStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.StringTextComponent;

/** Scrollable icon grid for selecting any DNA unlocked by the held controller. */
public final class OmnitrixDnaScreen extends Screen {
    private static final int COLUMNS = 5;
    private static final int CELL_WIDTH = 58;
    private static final int CELL_HEIGHT = 56;
    private static final String[][] IDS = {
        {"pyronite", "tetramand", "kineceleran", "petrosapien", "ectonurite",
         "vulpimancer", "galvanic_mechamorph", "galvan", "lepidopterran", "piscciss_volan"},
        {"pyronite", "tetramand", "kineceleran", "petrosapien", "ectonurite",
         "vulpimancer", "galvanic_mechamorph", "galvan", "lepidopterran", "piscciss_volan",
         "vaxasaurian", "sonorosian", "polymorph", "necrofriggian", "aerophibian",
         "crystalsapien", "florauna", "nanomech", "amperi", "citrakayah"},
        {"pyronite", "tetramand", "kineceleran", "petrosapien", "ectonurite",
         "vulpimancer", "galvanic_mechamorph", "galvan", "lepidopterran", "piscciss_volan",
         "vaxasaurian", "sonorosian", "polymorph", "necrofriggian", "aerophibian",
         "crystalsapien", "florauna", "nanomech", "amperi", "citrakayah",
         "ultimate_vaxasaurian", "ultimate_necrofriggian", "ultimate_petorosapien",
         "ultimate_pyronite", "ultimate_ectonurite", "ultimate_sonorosian",
         "ultimate_galvanic", "ultimate_arburian", "ultimate_kineceleran", "ultimate_florauna"}
    };
    private static final String[][] NAMES = {
        {"Chama", "Quatro Braços", "XLR8", "Diamante", "Fantasmático", "Besta",
         "Ultra T", "Massa Cinzenta", "Insectoide", "Aquático"},
        {"Chama", "Quatro Braços", "XLR8", "Diamante", "Fantasmático", "Besta",
         "Ultra T", "Massa Cinzenta", "Insectoide", "Aquático", "Enormossauro",
         "Eco-Eco", "Gosma", "Friagem", "Arraia-a-Jato", "Cromático", "Fogo Fátuo",
         "Nanomech", "Ameaça", "Fasttrack"},
        {"Chama", "Quatro Braços", "XLR8", "Diamante", "Fantasmático", "Besta",
         "Ultra T", "Massa Cinzenta", "Insectoide", "Aquático", "Enormossauro",
         "Eco-Eco", "Gosma", "Friagem", "Arraia-a-Jato", "Cromático", "Fogo Fátuo",
         "Nanomech", "Ameaça", "Fasttrack", "Enormossauro Supremo",
         "Friagem Supremo", "Cromático Supremo", "Chama Supremo",
         "Fantasmático Supremo", "Eco-Eco Supremo", "Ultra T Supremo",
         "Bola de Canhão Supremo", "XLR8 Supremo", "Fogo Fátuo Supremo"}
    };

    private final int generation;
    private int scrollRows;

    public OmnitrixDnaScreen() {
        super(new StringTextComponent("Seleção de DNA"));
        Minecraft mc = Minecraft.getInstance();
        int main = mc.player == null ? -1 : OmnitrixRegistry.getGeneration(mc.player.getHeldItemMainhand().getItem());
        int off = mc.player == null ? -1 : OmnitrixRegistry.getGeneration(mc.player.getHeldItemOffhand().getItem());
        this.generation = main >= 0 ? main : Math.max(0, off);
    }

    @Override
    public void render(MatrixStack matrixStack, int mouseX, int mouseY, float partialTicks) {
        this.renderBackground(matrixStack);
        AbstractGui.fill(matrixStack, 0, 0, this.width, this.height, 0xE8111810);
        this.drawCenteredString(matrixStack, this.fontRenderer,
                new StringTextComponent("OMNITRIX • SELEÇÃO DE DNA"), this.width / 2, 10, 0xFF9BE875);
        this.drawCenteredString(matrixStack, this.fontRenderer,
                new StringTextComponent("Clique em uma forma • Role para ver todas"),
                this.width / 2, 22, 0xFFE4EDE0);

        int rows = (IDS[generation].length + COLUMNS - 1) / COLUMNS;
        int visibleRows = Math.max(1, (this.height - 64) / CELL_HEIGHT);
        int maxScroll = Math.max(0, rows - visibleRows);
        scrollRows = MathHelper.clamp(scrollRows, 0, maxScroll);
        int gridWidth = COLUMNS * CELL_WIDTH;
        int startX = (this.width - gridWidth) / 2;
        int startY = 40;
        int lastRow = Math.min(rows, scrollRows + visibleRows);

        for (int row = scrollRows; row < lastRow; row++) {
            for (int column = 0; column < COLUMNS; column++) {
                int index = row * COLUMNS + column;
                if (index >= IDS[generation].length) continue;
                int x = startX + column * CELL_WIDTH;
                int y = startY + (row - scrollRows) * CELL_HEIGHT;
                boolean hover = mouseX >= x && mouseX < x + CELL_WIDTH
                        && mouseY >= y && mouseY < y + CELL_HEIGHT;
                boolean selected = OmnitrixHud.getGeneration() == generation && OmnitrixHud.getIndex() == index;
                int background = selected ? 0xFF355B35 : hover ? 0xFF34433A : 0xCC202A24;
                AbstractGui.fill(matrixStack, x + 1, y + 1, x + CELL_WIDTH - 1, y + CELL_HEIGHT - 1, background);
                String icon = iconFor(IDS[generation][index]);
                String folder = generation == 0 ? "prototype" : "recal";
                ResourceLocation texture = new ResourceLocation("ben_ten",
                        "textures/gui/" + folder + "/" + icon + ".png");
                this.minecraft.getTextureManager().bindTexture(texture);
                this.blit(matrixStack, x + 8, y + 2, 0, 0, 42, 42, 64, 64);
                String label = this.fontRenderer.trimStringToWidth(NAMES[generation][index], CELL_WIDTH - 4);
                this.drawCenteredString(matrixStack, this.fontRenderer, new StringTextComponent(label),
                        x + CELL_WIDTH / 2, y + 44, 0xFFFFFFFF);
            }
        }
        super.render(matrixStack, mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            int rows = (IDS[generation].length + COLUMNS - 1) / COLUMNS;
            int visibleRows = Math.max(1, (this.height - 64) / CELL_HEIGHT);
            int startX = (this.width - COLUMNS * CELL_WIDTH) / 2;
            int startY = 40;
            int row = (int) ((mouseY - startY) / CELL_HEIGHT) + scrollRows;
            int column = (int) ((mouseX - startX) / CELL_WIDTH);
            if (row >= scrollRows && row < Math.min(rows, scrollRows + visibleRows)
                    && column >= 0 && column < COLUMNS) {
                int selected = row * COLUMNS + column;
                if (selected >= 0 && selected < IDS[generation].length
                        && mouseX >= startX + column * CELL_WIDTH
                        && mouseX < startX + (column + 1) * CELL_WIDTH
                        && mouseY >= startY + (row - scrollRows) * CELL_HEIGHT
                        && mouseY < startY + (row - scrollRows + 1) * CELL_HEIGHT) {
                    AbilityNetwork.sendToServer(100 + selected);
                    Minecraft.getInstance().displayGuiScreen(null);
                    return true;
                }
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double delta) {
        int rows = (IDS[generation].length + COLUMNS - 1) / COLUMNS;
        int visibleRows = Math.max(1, (this.height - 64) / CELL_HEIGHT);
        scrollRows = MathHelper.clamp(scrollRows - (int) Math.signum(delta), 0, Math.max(0, rows - visibleRows));
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == 256) {
            Minecraft.getInstance().displayGuiScreen(null);
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    @Override
    public boolean isPauseScreen() { return false; }

    private static String iconFor(String id) {
        switch (id) {
            case "ultimate_vaxasaurian": return "vaxasaurian";
            case "ultimate_necrofriggian": return "necrofriggian";
            case "ultimate_petorosapien": return "petrosapien";
            case "ultimate_pyronite": return "pyronite";
            case "ultimate_ectonurite": return "ectonurite";
            case "ultimate_sonorosian": return "sonorosian";
            case "ultimate_galvanic": return "galvanic_mechamorph";
            case "ultimate_arburian": return "arburian_pelarota";
            case "ultimate_kineceleran": return "kineceleran";
            case "ultimate_florauna": return "florauna";
            case "crystalsapien": return "crystalsapien";
            default: return id;
        }
    }
}
