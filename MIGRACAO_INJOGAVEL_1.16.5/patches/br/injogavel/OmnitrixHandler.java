package br.injogavel;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.text.StringTextComponent;

/**
 * Omnitrix DNA selector and timed transformation effects.
 * The pack contains alien textures and selection artwork, but no complete 3D alien rigs;
 * this module therefore applies distinct gameplay forms without claiming a mesh replacement.
 */
public final class OmnitrixHandler {
    private static final String INDEX = "injogavel_omnitrix_index";
    private static final String GENERATION = "injogavel_omnitrix_generation";
    private static final String ACTIVE_FORM = "injogavel_omnitrix_active_form";
    private static final String END_TIME = "injogavel_omnitrix_end_time";
    private static final String FLIGHT_SNAPSHOT_VALID = "injogavel_omnitrix_flight_snapshot_valid";
    private static final String FLIGHT_PREVIOUS_ALLOW = "injogavel_omnitrix_flight_previous_allow";
    private static final String FLIGHT_PREVIOUS_FLYING = "injogavel_omnitrix_flight_previous_flying";

    private static final Form[] PROTOTYPE = {
        new Form("pyronite", "Chama", "pyronite"),
        new Form("tetramand", "Quatro Braços", "tetramand"),
        new Form("kineceleran", "XLR8", "kineceleran_mask"),
        new Form("petrosapien", "Diamante", "petrosapien"),
        new Form("ectonurite", "Fantasmático", "ectonurite"),
        new Form("vulpimancer", "Besta", "vulpimancer"),
        new Form("galvanic_mechamorph", "Ultra T", "galvanic_mechamorph"),
        new Form("galvan", "Massa Cinzenta", "galvan"),
        new Form("lepidopterran", "Insectoide", "lepidopterran"),
        new Form("piscciss_volan", "Aquático", "piscciss_volan")
    };

    private static final Form[] RECALIBRATED = {
        PROTOTYPE[0], PROTOTYPE[1], PROTOTYPE[2], PROTOTYPE[3], PROTOTYPE[4],
        PROTOTYPE[5], PROTOTYPE[6], PROTOTYPE[7], PROTOTYPE[8], PROTOTYPE[9],
        new Form("vaxasaurian", "Enormossauro", "vaxasaurian"),
        new Form("sonorosian", "Eco-Eco", "sonorosian"),
        new Form("polymorph", "Gosma", "polymorph"),
        new Form("necrofriggian", "Friagem", "necrofriggian"),
        new Form("aerophibian", "Arraia-a-Jato", "aerophibian"),
        new Form("crystalsapien", "Cromático", "crystalsapien"),
        new Form("florauna", "Fogo Fátuo", "florauna"),
        new Form("nanomech", "Nanomech", "ov_nanomech"),
        new Form("amperi", "Ameaça", "amperi"),
        new Form("citrakayah", "Fasttrack", "citrakayah")
    };

    private static final Form[] ULTIMATRIX = {
        RECALIBRATED[0], RECALIBRATED[1], RECALIBRATED[2], RECALIBRATED[3],
        RECALIBRATED[4], RECALIBRATED[5], RECALIBRATED[6], RECALIBRATED[7],
        RECALIBRATED[8], RECALIBRATED[9], RECALIBRATED[10], RECALIBRATED[11],
        RECALIBRATED[12], RECALIBRATED[13], RECALIBRATED[14], RECALIBRATED[15],
        RECALIBRATED[16], RECALIBRATED[17], RECALIBRATED[18], RECALIBRATED[19],
        new Form("ultimate_vaxasaurian", "Enormossauro Supremo", "vaxasaurian_giant"),
        new Form("ultimate_necrofriggian", "Friagem Supremo", "necrofriggian_flying_test"),
        new Form("ultimate_petorosapien", "Diamante Supremo", "crystalsapien"),
        new Form("ultimate_pyronite", "Chama Supremo", "pyronite_extinguished"),
        new Form("ultimate_ectonurite", "Fantasmático Supremo", "true_ectonurite"),
        new Form("ultimate_sonorosian", "Eco-Eco Supremo", "sonorosian_scream"),
        new Form("ultimate_galvanic", "Ultra T Supremo", "galvanic_mechamorph_golem"),
        new Form("ultimate_arburian", "Bola de Canhão Supremo", "arburian_pelarota_ball"),
        new Form("ultimate_kineceleran", "XLR8 Supremo", "ov_kineceleran_mask"),
        new Form("ultimate_florauna", "Fogo Fátuo Supremo", "ov_florauna")
    };

    private OmnitrixHandler() {}

    public static boolean isHoldingController(ServerPlayerEntity player) {
        return OmnitrixRegistry.getGeneration(player.getHeldItemMainhand().getItem()) >= 0
                || OmnitrixRegistry.getGeneration(player.getHeldItemOffhand().getItem()) >= 0;
    }

    private static int heldGeneration(ServerPlayerEntity player) {
        int main = OmnitrixRegistry.getGeneration(player.getHeldItemMainhand().getItem());
        return main >= 0 ? main : OmnitrixRegistry.getGeneration(player.getHeldItemOffhand().getItem());
    }

    private static Form[] forms(int generation) {
        if (generation == 1) return RECALIBRATED;
        if (generation >= 2) return ULTIMATRIX;
        return PROTOTYPE;
    }

    public static void cycleForm(ServerPlayerEntity player) {
        CompoundNBT data = player.getPersistentData();
        if (data.contains(ACTIVE_FORM)) {
            tell(player, "Desative a transformação atual antes de trocar o DNA.");
            return;
        }
        int generation = heldGeneration(player);
        if (generation < 0) return;
        Form[] forms = forms(generation);
        int index;
        if (data.getInt(GENERATION) != generation) {
            index = 0;
            data.putInt(GENERATION, generation);
        } else {
            index = (data.getInt(INDEX) + 1) % forms.length;
        }
        data.putInt(INDEX, index);
        Form selected = forms[index];
        tell(player, "DNA selecionado: " + selected.name + " (" + (index + 1) + "/" + forms.length + ").");
    }

    public static void activateOrRevert(ServerPlayerEntity player) {
        CompoundNBT data = player.getPersistentData();
        if (data.contains(ACTIVE_FORM)) {
            revert(player, "Transformação encerrada.");
            return;
        }
        int generation = heldGeneration(player);
        if (generation < 0) {
            tell(player, "Segure um Omnitrix, Omnitrix Recalibrado ou Ultimatrix.");
            return;
        }
        Form[] forms = forms(generation);
        int index = Math.floorMod(data.getInt(INDEX), forms.length);
        Form selected = forms[index];
        if (!hasGameplayProfile(selected.id)) {
            tell(player, "Este DNA ainda não possui um conjunto de poderes próprio portado.");
            return;
        }
        data.putInt(GENERATION, generation);
        if (hasFlight(selected.id)) captureFlightState(player, data);
        data.putString(ACTIVE_FORM, selected.id);
        int duration = generation == 0 ? 1200 : generation == 1 ? 1800 : 2400;
        data.putLong(END_TIME, player.world.getGameTime() + duration);
        apply(player, selected);
        tell(player, "Transformação: " + selected.name + ". Duração: " + (duration / 20) + " segundos.");
    }

    public static void tick(ServerPlayerEntity player) {
        CompoundNBT data = player.getPersistentData();
        if (!data.contains(ACTIVE_FORM)) return;
        if (player.world.getGameTime() >= data.getLong(END_TIME)) {
            revert(player, "O tempo do Omnitrix acabou. DNA revertido.");
            return;
        }
        Form form = findForm(data.getString(ACTIVE_FORM));
        if (form != null) {
            if (hasFlight(form.id)) enableFlight(player);
            apply(player, form);
        }
    }

    private static Form findForm(String id) {
        for (Form form : PROTOTYPE) if (form.id.equals(id)) return form;
        for (Form form : RECALIBRATED) if (form.id.equals(id)) return form;
        for (Form form : ULTIMATRIX) if (form.id.equals(id)) return form;
        return null;
    }

    private static boolean hasGameplayProfile(String id) {
        switch (id) {
            case "pyronite": case "tetramand": case "kineceleran": case "petrosapien":
            case "ectonurite": case "vulpimancer": case "galvanic_mechamorph": case "galvan":
            case "lepidopterran": case "piscciss_volan": case "vaxasaurian": case "sonorosian":
            case "polymorph": case "necrofriggian": case "aerophibian": case "crystalsapien":
            case "florauna": case "nanomech": case "amperi": case "citrakayah":
            case "ultimate_vaxasaurian": case "ultimate_necrofriggian":
            case "ultimate_petorosapien": case "ultimate_pyronite": case "ultimate_ectonurite":
            case "ultimate_sonorosian": case "ultimate_galvanic": case "ultimate_arburian":
            case "ultimate_kineceleran": case "ultimate_florauna":
                return true;
            default:
                return false;
        }
    }

    private static boolean hasFlight(String id) {
        switch (id) {
            case "ectonurite":
            case "lepidopterran":
            case "necrofriggian":
            case "aerophibian":
            case "ultimate_necrofriggian":
            case "ultimate_ectonurite":
                return true;
            default:
                return false;
        }
    }

    private static void captureFlightState(ServerPlayerEntity player, CompoundNBT data) {
        if (data.getBoolean(FLIGHT_SNAPSHOT_VALID)) return;
        data.putBoolean(FLIGHT_PREVIOUS_ALLOW, player.abilities.allowFlying);
        data.putBoolean(FLIGHT_PREVIOUS_FLYING, player.abilities.isFlying);
        data.putBoolean(FLIGHT_SNAPSHOT_VALID, true);
    }

    private static void enableFlight(ServerPlayerEntity player) {
        if (!player.abilities.allowFlying) {
            player.abilities.allowFlying = true;
            player.sendPlayerAbilities();
        }
    }

    private static void restoreFlightState(ServerPlayerEntity player, CompoundNBT data) {
        if (!data.getBoolean(FLIGHT_SNAPSHOT_VALID)) return;
        boolean allow = data.getBoolean(FLIGHT_PREVIOUS_ALLOW) || player.isCreative() || player.isSpectator();
        player.abilities.allowFlying = allow;
        player.abilities.isFlying = allow && data.getBoolean(FLIGHT_PREVIOUS_FLYING);
        player.sendPlayerAbilities();
        data.remove(FLIGHT_SNAPSHOT_VALID);
        data.remove(FLIGHT_PREVIOUS_ALLOW);
        data.remove(FLIGHT_PREVIOUS_FLYING);
    }

    private static void apply(ServerPlayerEntity player, Form form) {
        switch (form.id) {
            case "pyronite":
            case "ultimate_pyronite":
                effect(player, Effects.FIRE_RESISTANCE, 80, 0);
                effect(player, Effects.STRENGTH, 80, 1);
                break;
            case "tetramand":
            case "vaxasaurian":
            case "ultimate_vaxasaurian":
                effect(player, Effects.STRENGTH, 80, 3);
                effect(player, Effects.RESISTANCE, 80, 1);
                effect(player, Effects.JUMP_BOOST, 80, 1);
                break;
            case "kineceleran":
            case "citrakayah":
            case "ultimate_kineceleran":
                effect(player, Effects.SPEED, 80, 3);
                effect(player, Effects.JUMP_BOOST, 80, 1);
                effect(player, Effects.HASTE, 80, 1);
                break;
            case "petrosapien":
            case "crystalsapien":
            case "ultimate_petorosapien":
                effect(player, Effects.RESISTANCE, 80, 3);
                effect(player, Effects.ABSORPTION, 80, 2);
                effect(player, Effects.STRENGTH, 80, 1);
                break;
            case "ectonurite":
            case "necrofriggian":
            case "ultimate_necrofriggian":
            case "ultimate_ectonurite":
                effect(player, Effects.INVISIBILITY, 80, 0);
                effect(player, Effects.SLOW_FALLING, 80, 0);
                effect(player, Effects.NIGHT_VISION, 80, 0);
                effect(player, Effects.RESISTANCE, 80, 0);
                break;
            case "vulpimancer":
            case "arburian_pelarota":
            case "ultimate_arburian":
                effect(player, Effects.SPEED, 80, 2);
                effect(player, Effects.STRENGTH, 80, 1);
                effect(player, Effects.NIGHT_VISION, 80, 0);
                break;
            case "galvanic_mechamorph":
            case "ultimate_galvanic":
                effect(player, Effects.HASTE, 80, 3);
                effect(player, Effects.RESISTANCE, 80, 1);
                effect(player, Effects.NIGHT_VISION, 80, 0);
                break;
            case "galvan":
            case "nanomech":
                effect(player, Effects.HASTE, 80, 2);
                effect(player, Effects.SPEED, 80, 1);
                effect(player, Effects.NIGHT_VISION, 80, 0);
                break;
            case "lepidopterran":
            case "aerophibian":
                effect(player, Effects.SLOW_FALLING, 80, 0);
                effect(player, Effects.JUMP_BOOST, 80, 2);
                effect(player, Effects.SPEED, 80, 1);
                effect(player, Effects.WATER_BREATHING, 80, 0);
                break;
            case "piscciss_volan":
                effect(player, Effects.DOLPHINS_GRACE, 80, 2);
                effect(player, Effects.WATER_BREATHING, 80, 0);
                effect(player, Effects.STRENGTH, 80, 1);
                break;
            case "sonorosian":
            case "ultimate_sonorosian":
                effect(player, Effects.HASTE, 80, 2);
                effect(player, Effects.SPEED, 80, 1);
                effect(player, Effects.RESISTANCE, 80, 0);
                break;
            case "polymorph":
                effect(player, Effects.INVISIBILITY, 80, 0);
                effect(player, Effects.RESISTANCE, 80, 1);
                effect(player, Effects.SLOW_FALLING, 80, 0);
                break;
            case "florauna":
            case "ultimate_florauna":
                effect(player, Effects.REGENERATION, 80, 1);
                effect(player, Effects.STRENGTH, 80, 1);
                effect(player, Effects.JUMP_BOOST, 80, 1);
                break;
            case "amperi":
                effect(player, Effects.SPEED, 80, 2);
                effect(player, Effects.STRENGTH, 80, 1);
                effect(player, Effects.FIRE_RESISTANCE, 80, 0);
                break;
            default:
                // Unknown DNA must never receive generic placeholder powers.
                break;
        }
    }

    private static void effect(ServerPlayerEntity player, net.minecraft.potion.Effect effect, int duration, int amplifier) {
        player.addPotionEffect(new EffectInstance(effect, duration, amplifier, true, false));
    }

    private static void revert(ServerPlayerEntity player, String message) {
        CompoundNBT data = player.getPersistentData();
        restoreFlightState(player, data);
        String formId = data.getString(ACTIVE_FORM);
        Form form = findForm(formId);
        if (form != null) {
            switch (form.id) {
                case "pyronite": case "ultimate_pyronite": player.removePotionEffect(Effects.FIRE_RESISTANCE); break;
                case "petrosapien": case "crystalsapien": case "ultimate_petorosapien":
                case "tetramand": case "vaxasaurian": case "ultimate_vaxasaurian":
                case "galvanic_mechamorph": case "ultimate_galvanic":
                    player.removePotionEffect(Effects.RESISTANCE);
                    player.removePotionEffect(Effects.STRENGTH);
                    player.removePotionEffect(Effects.ABSORPTION);
                    break;
                default:
                    player.removePotionEffect(Effects.INVISIBILITY);
                    player.removePotionEffect(Effects.SLOW_FALLING);
                    player.removePotionEffect(Effects.NIGHT_VISION);
                    player.removePotionEffect(Effects.SPEED);
                    player.removePotionEffect(Effects.HASTE);
                    player.removePotionEffect(Effects.JUMP_BOOST);
                    player.removePotionEffect(Effects.WATER_BREATHING);
                    player.removePotionEffect(Effects.DOLPHINS_GRACE);
                    player.removePotionEffect(Effects.REGENERATION);
                    player.removePotionEffect(Effects.FIRE_RESISTANCE);
                    player.removePotionEffect(Effects.STRENGTH);
                    player.removePotionEffect(Effects.RESISTANCE);
                    player.removePotionEffect(Effects.ABSORPTION);
                    break;
            }
        }
        data.remove(ACTIVE_FORM);
        data.remove(END_TIME);
        tell(player, message);
    }

    private static void tell(ServerPlayerEntity player, String text) {
        player.sendStatusMessage(new StringTextComponent("§2[OMNITRIX] §f" + text), true);
    }

    private static final class Form {
        final String id;
        final String name;
        final String textureId;

        Form(String id, String name, String textureId) {
            this.id = id;
            this.name = name;
            this.textureId = textureId;
        }
    }
}

