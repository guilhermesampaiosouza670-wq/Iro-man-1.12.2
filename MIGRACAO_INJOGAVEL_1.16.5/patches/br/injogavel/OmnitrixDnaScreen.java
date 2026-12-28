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
    private static final int CELL_HEIGHT = 66;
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

    // Original portrait entries that are not playable yet. They remain visible but locked.
    private static final String[] CATALOG_ONLY_IDS = {
        "appoplexian",
        "arachnichimp",
        "arburian_pelarota",
        "atrocian",
        "biosovortian",
        "celestialsapien",
        "cerebrocrustacean",
        "chronosapien",
        "conductoid",
        "durasapien",
        "ectonurite_true",
        "effluvosynthian",
        "explosasapien",
        "galilean",
        "gallushi",
        "geochelone_aerio",
        "gimlinopithecus",
        "gourmand",
        "ickthyperambuloid",
        "incursean",
        "loboan",
        "merlinisapien",
        "methanosian",
        "nemuina",
        "nosedeenian",
        "opticoid",
        "orishan",
        "orthopterran",
        "oryctini",
        "planchakule",
        "polar_manzardill",
        "prypiatosian_a",
        "prypiatosian_b",
        "pturbosaurian",
        "segmentasapien",
        "sphoeroid",
        "splixson",
        "talpaedan",
        "talpi_folliculus",
        "telesapien",
        "terratinal_ogre",
        "tetraborean_insecta",
        "thep_khufan",
        "tokustar",
        "transylian",
        "vladat"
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
        this.drawCenteredString(matrixStack, this.font,
                new StringTextComponent("OMNITRIX • SELEÇÃO DE DNA"), this.width / 2, 10, 0xFF9BE875);
        String[] displayIds = displayIds(generation);
        String subtitle = generation == 2
                ? IDS[2].length + " formas jogáveis • " + CATALOG_ONLY_IDS.length + " retratos aguardando porte"
                : "Clique em uma forma • Role para ver todas";
        this.drawCenteredString(matrixStack, this.font,
                new StringTextComponent(subtitle), this.width / 2, 22, 0xFFE4EDE0);

        int rows = (displayIds.length + COLUMNS - 1) / COLUMNS;
        int visibleRows = Math.max(1, (this.height - 54) / CELL_HEIGHT);
        int maxScroll = Math.max(0, rows - visibleRows);
        scrollRows = MathHelper.clamp(scrollRows, 0, maxScroll);
        int gridWidth = COLUMNS * CELL_WIDTH;
        int startX = (this.width - gridWidth) / 2;
        int startY = 36;
        int lastRow = Math.min(rows, scrollRows + visibleRows);

        for (int row = scrollRows; row < lastRow; row++) {
            for (int column = 0; column < COLUMNS; column++) {
                int index = row * COLUMNS + column;
                if (index >= displayIds.length) continue;
                int x = startX + column * CELL_WIDTH;
                int y = startY + (row - scrollRows) * CELL_HEIGHT;
                boolean hover = mouseX >= x && mouseX < x + CELL_WIDTH
                        && mouseY >= y && mouseY < y + CELL_HEIGHT;
                boolean locked = generation == 2 && index >= IDS[generation].length;
                boolean selected = !locked && OmnitrixHud.getGeneration() == generation
                        && OmnitrixHud.getIndex() == index;
                int background = selected ? 0xFF355B35
                        : locked ? (hover ? 0xFF563737 : 0xCC302729)
                        : hover ? 0xFF34433A : 0xCC202A24;
                AbstractGui.fill(matrixStack, x + 1, y + 1, x + CELL_WIDTH - 1, y + CELL_HEIGHT - 1, background);
                String id = displayIds[index];
                String icon = locked ? id : iconFor(id);
                String folder = locked ? "completedomnitrix" : (generation == 0 ? "prototype" : "recal");
                ResourceLocation texture = new ResourceLocation("ben_ten",
                        "textures/gui/" + folder + "/" + icon + ".png");
                this.minecraft.getTextureManager().bindTexture(texture);
                this.blit(matrixStack, x + 8, y + 2, 0, 0, 42, 42, 64, 64);
                if (locked) {
                    AbstractGui.fill(matrixStack, x + 8, y + 2, x + 50, y + 44, 0x55000000);
                }
                String labelText = locked ? catalogueName(id) : NAMES[generation][index];
                String label = this.font.trimStringToWidth(labelText, CELL_WIDTH - 4);
                this.drawCenteredString(matrixStack, this.font, new StringTextComponent(label),
                        x + CELL_WIDTH / 2, y + 45, 0xFFFFFFFF);
                if (locked) {
                    AbstractGui.fill(matrixStack, x + 3, y + 56, x + CELL_WIDTH - 3, y + 64, 0xCC6A3030);
                    this.drawCenteredString(matrixStack, this.font, new StringTextComponent("EM PORTE"),
                            x + CELL_WIDTH / 2, y + 56, 0xFFFFE5E5);
                }
            }
        }
        super.render(matrixStack, mouseX, mouseY, partialTicks);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0) {
            String[] displayIds = displayIds(generation);
            int rows = (displayIds.length + COLUMNS - 1) / COLUMNS;
            int visibleRows = Math.max(1, (this.height - 54) / CELL_HEIGHT);
            int startX = (this.width - COLUMNS * CELL_WIDTH) / 2;
            int startY = 36;
            int row = (int) ((mouseY - startY) / CELL_HEIGHT) + scrollRows;
            int column = (int) ((mouseX - startX) / CELL_WIDTH);
            if (row >= scrollRows && row < Math.min(rows, scrollRows + visibleRows)
                    && column >= 0 && column < COLUMNS) {
                int selected = row * COLUMNS + column;
                if (selected >= 0 && selected < displayIds.length
                        && mouseX >= startX + column * CELL_WIDTH
                        && mouseX < startX + (column + 1) * CELL_WIDTH
                        && mouseY >= startY + (row - scrollRows) * CELL_HEIGHT
                        && mouseY < startY + (row - scrollRows + 1) * CELL_HEIGHT) {
                    if (generation == 2 && selected >= IDS[generation].length) {
                        Minecraft mc = Minecraft.getInstance();
                        if (mc.player != null) {
                            mc.player.sendStatusMessage(new StringTextComponent(
                                    "Este retrato original está catalogado, mas o DNA ainda não foi portado para uma forma jogável."), true);
                        }
                        return true;
                    }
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
        String[] displayIds = displayIds(generation);
        int rows = (displayIds.length + COLUMNS - 1) / COLUMNS;
        int visibleRows = Math.max(1, (this.height - 54) / CELL_HEIGHT);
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

    private static String[] displayIds(int generation) {
        if (generation != 2) return IDS[generation];
        String[] all = new String[IDS[2].length + CATALOG_ONLY_IDS.length];
        System.arraycopy(IDS[2], 0, all, 0, IDS[2].length);
        System.arraycopy(CATALOG_ONLY_IDS, 0, all, IDS[2].length, CATALOG_ONLY_IDS.length);
        return all;
    }

    private static String catalogueName(String id) {
        StringBuilder name = new StringBuilder();
        for (String part : id.split("_")) {
            if (part.isEmpty()) continue;
            if (name.length() > 0) name.append(' ');
            name.append(Character.toUpperCase(part.charAt(0))).append(part.substring(1));
        }
        return name.toString();
    }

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
