package br.injogavel;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.AbstractGui;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.ResourceLocation;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/** Compact Omnitrix panel with DNA portrait, remaining transformation time and cooldown. */
@Mod.EventBusSubscriber(modid = InjogavelMod.MODID, value = Dist.CLIENT)
public final class OmnitrixHud {
    private static final Map<UUID, HudState> STATES = new ConcurrentHashMap<>();

    private OmnitrixHud() {}

    public static void update(UUID playerId, boolean shown, int gen, int selected,
            String form, int remaining, int cooldown) {
        if (playerId == null) return;
        if (!shown) {
            STATES.remove(playerId);
            return;
        }
        STATES.put(playerId, new HudState(gen, selected, form, remaining, cooldown));
    }

    public static boolean isTransformed(UUID playerId) {
        HudState state = STATES.get(playerId);
        return state != null && state.ticksRemaining > 0;
    }

    public static String getActiveForm(UUID playerId) {
        HudState state = STATES.get(playerId);
        return state == null || state.ticksRemaining <= 0 ? "" : state.formId;
    }

    public static int getGeneration() {
        Minecraft mc = Minecraft.getInstance();
        HudState state = mc.player == null ? null : STATES.get(mc.player.getUniqueID());
        return state == null ? 0 : state.generation;
    }

    public static int getIndex() {
        Minecraft mc = Minecraft.getInstance();
        HudState state = mc.player == null ? null : STATES.get(mc.player.getUniqueID());
        return state == null ? 0 : state.index;
    }

    private static final class HudState {
        private final int generation;
        private final int index;
        private final String formId;
        private final int ticksRemaining;
        private final int cooldownRemaining;
        private HudState(int generation, int index, String formId, int ticksRemaining, int cooldownRemaining) {
            this.generation = Math.max(0, Math.min(2, generation));
            this.index = Math.max(0, index);
            this.formId = formId == null ? "" : formId;
            this.ticksRemaining = Math.max(0, ticksRemaining);
            this.cooldownRemaining = Math.max(0, cooldownRemaining);
        }
    }

    @SubscribeEvent
    public static void onOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) return;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null || minecraft.currentScreen != null) return;
        HudState state = STATES.get(minecraft.player.getUniqueID());
        if (state == null) return;

        int x = 8;
        int y = minecraft.getMainWindow().getScaledHeight() - 78;
        int panelWidth = 204;
        int panelHeight = 68;
        AbstractGui.fill(event.getMatrixStack(), x, y, x + panelWidth, y + panelHeight, 0xB5101714);
        AbstractGui.fill(event.getMatrixStack(), x, y, x + 3, y + panelHeight, 0xFF70D84D);
        AbstractGui.fill(event.getMatrixStack(), x + 8, y + 8, x + 56, y + 56, 0xFF25352C);

        String icon = iconFor(state.formId);
        String folder = state.generation == 0 ? "prototype" : "recal";
        ResourceLocation portrait = new ResourceLocation("ben_ten", "textures/gui/" + folder + "/" + icon + ".png");
        TextureManager textureManager = minecraft.getTextureManager();
        textureManager.bindTexture(portrait);
        AbstractGui.blit(event.getMatrixStack(), x + 10, y + 10, 0, 0, 44, 44, 64, 64);

        String tier = state.generation == 0 ? "PROTÓTIPO" : state.generation == 1 ? "RECALIBRADO" : "ULTIMATRIX";
        String name = displayName(state.formId);
        minecraft.fontRenderer.drawStringWithShadow(event.getMatrixStack(), "OMNITRIX • " + tier,
                x + 62, y + 7, 0xFF8FE36B);
        minecraft.fontRenderer.drawStringWithShadow(event.getMatrixStack(), name,
                x + 62, y + 20, 0xFFFFFFFF);

        int total = state.generation == 0 ? 1200 : state.generation == 1 ? 1800 : 2400;
        if (state.ticksRemaining > 0) {
            minecraft.fontRenderer.drawStringWithShadow(event.getMatrixStack(),
                    "Transformado • " + time(state.ticksRemaining), x + 62, y + 33, 0xFFFFE58A);
            int width = Math.min(126, (int) (126.0F * state.ticksRemaining / total));
            AbstractGui.fill(event.getMatrixStack(), x + 62, y + 46, x + 190, y + 50, 0xFF334139);
            AbstractGui.fill(event.getMatrixStack(), x + 62, y + 46, x + 62 + width, y + 50, 0xFF8FE36B);
        } else {
            minecraft.fontRenderer.drawStringWithShadow(event.getMatrixStack(),
                    "DNA " + (state.index + 1) + "/" + (state.generation == 0 ? 10 : state.generation == 1 ? 20 : 30)
                    + " • G transformar", x + 62, y + 34, 0xFFE6F0E4);
        }

        String cooldown = state.cooldownRemaining > 0
                ? "Especial em " + time(state.cooldownRemaining) + " • O DNA"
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
