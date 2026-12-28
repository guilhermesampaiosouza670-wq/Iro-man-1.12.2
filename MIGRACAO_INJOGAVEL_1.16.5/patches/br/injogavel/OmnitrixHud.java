package br.injogavel;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Compact Omnitrix panel with DNA portrait, remaining transformation time and cooldown. */
@Mod.EventBusSubscriber(modid = InjogavelMod.MODID, value = Dist.CLIENT)
public final class OmnitrixHud {
    private static volatile boolean visible;
    private static volatile int generation;
    private static volatile int index;
    private static volatile String formId = "";
    private static volatile int ticksRemaining;
    private static volatile int cooldownRemaining;

    private OmnitrixHud() {}

    public static void update(boolean shown, int gen, int selected, String form, int remaining, int cooldown) {
        visible = shown;
        generation = Math.max(0, Math.min(2, gen));
        index = Math.max(0, selected);
        formId = form == null ? "" : form;
        ticksRemaining = Math.max(0, remaining);
        cooldownRemaining = Math.max(0, cooldown);
    }

    public static int getGeneration() { return generation; }
    public static int getIndex() { return index; }

    @SubscribeEvent
    public static void onOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL || !visible) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.currentScreen != null) return;

        int x = 8;
        int y = minecraft.getMainWindow().getScaledHeight() - 78;
        int panelWidth = 204;
        int panelHeight = 68;
        AbstractGui.fill(event.getMatrixStack(), x, y, x + panelWidth, y + panelHeight, 0xB5101714);
        AbstractGui.fill(event.getMatrixStack(), x, y, x + 3, y + panelHeight, 0xFF70D84D);
        AbstractGui.fill(event.getMatrixStack(), x + 8, y + 8, x + 56, y + 56, 0xFF25352C);

        String icon = iconFor(formId);
        String folder = generation == 0 ? "prototype" : "recal";
        ResourceLocation portrait = new ResourceLocation("ben_ten", "textures/gui/" + folder + "/" + icon + ".png");
        TextureManager textureManager = minecraft.getTextureManager();
        textureManager.bindTexture(portrait);
        AbstractGui.blit(event.getMatrixStack(), x + 10, y + 10, 0, 0, 44, 44, 64, 64);

        String tier = generation == 0 ? "PROTÓTIPO" : generation == 1 ? "RECALIBRADO" : "ULTIMATRIX";
        String name = displayName(formId);
        minecraft.fontRenderer.drawStringWithShadow(event.getMatrixStack(), "OMNITRIX • " + tier,
                x + 62, y + 7, 0xFF8FE36B);
        minecraft.fontRenderer.drawStringWithShadow(event.getMatrixStack(), name,
                x + 62, y + 20, 0xFFFFFFFF);

        int total = generation == 0 ? 1200 : generation == 1 ? 1800 : 2400;
        if (ticksRemaining > 0) {
            minecraft.fontRenderer.drawStringWithShadow(event.getMatrixStack(),
                    "Transformado • " + time(ticksRemaining), x + 62, y + 33, 0xFFFFE58A);
            int width = Math.min(126, (int) (126.0F * ticksRemaining / total));
            AbstractGui.fill(event.getMatrixStack(), x + 62, y + 46, x + 190, y + 50, 0xFF334139);
            AbstractGui.fill(event.getMatrixStack(), x + 62, y + 46, x + 62 + width, y + 50, 0xFF8FE36B);
        } else {
            minecraft.fontRenderer.drawStringWithShadow(event.getMatrixStack(),
                    "DNA " + (index + 1) + "/" + (generation == 0 ? 10 : generation == 1 ? 20 : 30)
                    + " • G transformar", x + 62, y + 34, 0xFFE6F0E4);
        }

        String cooldown = cooldownRemaining > 0
                ? "Especial em " + time(cooldownRemaining) + " • O DNA"
                : "Especial pronto: V • Seleção: O";
        minecraft.fontRenderer.drawStringWithShadow(event.getMatrixStack(), cooldown,
                x + 62, y + 55, 0xFFBDE5B2);
    }

    private static String time(int ticks) {
        int seconds = Math.max(0, (ticks + 19) / 20);
        return String.format("%d:%02d", seconds / 60, seconds % 60);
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
            case "arburian_pelarota": return "arburian_pelarota";
            case "crystalsapien": return "crystalsapien";
            default: return id;
        }
    }

    private static String displayName(String id) {
        switch (id) {
            case "pyronite": case "ultimate_pyronite": return "Chama";
            case "tetramand": return "Quatro Braços";
            case "kineceleran": case "ultimate_kineceleran": return "XLR8";
            case "petrosapien": return "Diamante";
            case "ectonurite": case "ultimate_ectonurite": return "Fantasmático";
            case "vulpimancer": return "Besta";
            case "galvanic_mechamorph": case "ultimate_galvanic": return "Ultra T";
            case "galvan": return "Massa Cinzenta";
            case "lepidopterran": return "Insectoide";
            case "piscciss_volan": return "Aquático";
            case "vaxasaurian": case "ultimate_vaxasaurian": return "Enormossauro";
            case "sonorosian": case "ultimate_sonorosian": return "Eco-Eco";
            case "polymorph": return "Gosma";
            case "necrofriggian": case "ultimate_necrofriggian": return "Friagem";
            case "aerophibian": return "Arraia-a-Jato";
            case "crystalsapien": case "ultimate_petorosapien": return "Cromático";
            case "florauna": case "ultimate_florauna": return "Fogo Fátuo";
            case "nanomech": return "Nanomech";
            case "amperi": return "Ameaça";
            case "citrakayah": return "Fasttrack";
            case "ultimate_arburian": return "Bola de Canhão Supremo";
            default: return id;
        }
    }
}
