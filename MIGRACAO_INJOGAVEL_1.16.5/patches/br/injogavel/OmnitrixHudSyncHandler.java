package br.injogavel;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.particles.ParticleTypes;
import net.minecraft.util.SoundCategory;
import net.minecraft.util.SoundEvents;
import net.minecraft.util.text.StringTextComponent;
import net.minecraft.world.server.ServerWorld;

/** Selects DNA from the client screen and synchronizes the transformation HUD. */
public final class OmnitrixHudSyncHandler {
    private static final String INDEX = "injogavel_omnitrix_index";
    private static final String GENERATION = "injogavel_omnitrix_generation";
    private static final String ACTIVE_FORM = "injogavel_omnitrix_active_form";
    private static final String END_TIME = "injogavel_omnitrix_end_time";
    private static final String SPECIAL_COOLDOWN = "injogavel_omnitrix_special_cooldown";
    private static final String HUD_VISIBLE = "injogavel_omnitrix_hud_visible";
    private static final String HUD_STATE = "injogavel_omnitrix_hud_state";
    private static final String LAST_EFFECT_FORM = "injogavel_omnitrix_last_effect_form";

    private static final String[][] FORM_IDS = {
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

    private OmnitrixHudSyncHandler() {}

    /** Ensures the first R press selects DNA 1 instead of skipping to DNA 2. */
    public static void prepareSelection(ServerPlayerEntity player) {
        int generation = heldGeneration(player);
        if (generation < 0) return;
        CompoundNBT data = player.getPersistentData();
        if (!data.contains(GENERATION) || data.getInt(GENERATION) != generation) {
            data.putInt(GENERATION, generation);
            data.putInt(INDEX, -1);
        }
    }

    public static void selectForm(ServerPlayerEntity player, int index) {
        if (!OmnitrixHandler.isHoldingController(player)) {
            player.sendStatusMessage(new StringTextComponent("§2[OMNITRIX] §fSegure um controlador para escolher o DNA."), true);
            return;
        }
        CompoundNBT data = player.getPersistentData();
        if (data.contains(ACTIVE_FORM)) {
            player.sendStatusMessage(new StringTextComponent("§2[OMNITRIX] §fReverta a transformação antes de trocar o DNA."), true);
            return;
        }
        int generation = heldGeneration(player);
        if (generation < 0 || index < 0 || index >= FORM_IDS[generation].length) return;
        data.putInt(GENERATION, generation);
        data.putInt(INDEX, index);
        player.sendStatusMessage(new StringTextComponent("§2[OMNITRIX] §fDNA selecionado: "
                + displayName(FORM_IDS[generation][index]) + " (" + (index + 1) + "/" + FORM_IDS[generation].length + ")."), true);
        sendState(player, true);
    }

    public static void tick(ServerPlayerEntity player) {
        CompoundNBT data = player.getPersistentData();
        String activeForm = data.getString(ACTIVE_FORM);
        String previousForm = data.getString(LAST_EFFECT_FORM);
        if (!activeForm.equals(previousForm)) {
            if (!activeForm.isEmpty()) transformationEffect(player, true);
            else if (!previousForm.isEmpty()) transformationEffect(player, false);
            data.putString(LAST_EFFECT_FORM, activeForm);
        }

        boolean active = !activeForm.isEmpty();
        boolean holding = OmnitrixHandler.isHoldingController(player);
        boolean visible = active || holding;
        if (!visible) {
            if (data.getBoolean(HUD_VISIBLE)) {
                AbilityNetwork.sendHudState(player, false, 0, 0, "", 0, 0);
                data.putBoolean(HUD_VISIBLE, false);
                data.remove(HUD_STATE);
            }
            return;
        }

        int generation = active ? data.getInt(GENERATION) : heldGeneration(player);
        if (generation < 0 || generation >= FORM_IDS.length) generation = 0;
        int index = Math.floorMod(data.getInt(INDEX), FORM_IDS[generation].length);
        String selectedForm = active ? activeForm : FORM_IDS[generation][index];
        long now = player.world.getGameTime();
        int remaining = active ? (int) Math.max(0L, data.getLong(END_TIME) - now) : 0;
        int cooldown = (int) Math.max(0L, data.getLong(SPECIAL_COOLDOWN) - now);
        String fingerprint = generation + "|" + index + "|" + selectedForm + "|" + active;
        boolean changed = !fingerprint.equals(data.getString(HUD_STATE));
        if (changed || now % 10L == 0L) {
            AbilityNetwork.sendHudState(player, true, generation, index, selectedForm, remaining, cooldown);
            data.putString(HUD_STATE, fingerprint);
            data.putBoolean(HUD_VISIBLE, true);
        }
    }

    private static void sendState(ServerPlayerEntity player, boolean visible) {
        CompoundNBT data = player.getPersistentData();
        int generation = data.getInt(GENERATION);
        if (generation < 0 || generation >= FORM_IDS.length) generation = heldGeneration(player);
        if (generation < 0) generation = 0;
        int index = Math.floorMod(data.getInt(INDEX), FORM_IDS[generation].length);
        boolean active = data.contains(ACTIVE_FORM);
        String form = active ? data.getString(ACTIVE_FORM) : FORM_IDS[generation][index];
        int remaining = active ? (int) Math.max(0L, data.getLong(END_TIME) - player.world.getGameTime()) : 0;
        int cooldown = (int) Math.max(0L, data.getLong(SPECIAL_COOLDOWN) - player.world.getGameTime());
        AbilityNetwork.sendHudState(player, visible, generation, index, form, remaining, cooldown);
        data.putBoolean(HUD_VISIBLE, visible);
    }

    private static int heldGeneration(ServerPlayerEntity player) {
        int main = OmnitrixRegistry.getGeneration(player.getHeldItemMainhand().getItem());
        return main >= 0 ? main : OmnitrixRegistry.getGeneration(player.getHeldItemOffhand().getItem());
    }

    private static void transformationEffect(ServerPlayerEntity player, boolean activated) {
        if (!(player.world instanceof ServerWorld)) return;
        ServerWorld world = (ServerWorld) player.world;
        double x = player.getPosX();
        double y = player.getPosY() + 0.9D;
        double z = player.getPosZ();
        if (activated) {
            world.spawnParticle(ParticleTypes.PORTAL, x, y, z, 28, 0.45D, 0.7D, 0.45D, 0.12D);
            world.spawnParticle(ParticleTypes.END_ROD, x, y, z, 10, 0.3D, 0.6D, 0.3D, 0.04D);
            world.playSound(null, player.getPosition(), SoundEvents.ITEM_TOTEM_USE,
                    SoundCategory.PLAYERS, 0.55F, 1.25F);
        } else {
            world.spawnParticle(ParticleTypes.PORTAL, x, y, z, 18, 0.3D, 0.5D, 0.3D, 0.08D);
            world.playSound(null, player.getPosition(), SoundEvents.BLOCK_BEACON_DEACTIVATE,
                    SoundCategory.PLAYERS, 0.45F, 1.4F);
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
