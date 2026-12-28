package br.injogavel;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.BoneMealItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.potion.Effect;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.StringTextComponent;

/** Server-authoritative non-combat signature abilities for Omnitrix DNA profiles. */
public final class OmnitrixSpecialAbilityHandler {
    private static final String ACTIVE_FORM = "injogavel_omnitrix_active_form";
    private static final String GENERATION = "injogavel_omnitrix_generation";
    private static final String COOLDOWN = "injogavel_omnitrix_special_cooldown";

    private OmnitrixSpecialAbilityHandler() {}

    public static void activate(ServerPlayerEntity player) {
        CompoundNBT data = player.getPersistentData();
        if (!data.contains(ACTIVE_FORM)) {
            tell(player, "Transforme-se primeiro. Pressione G para ativar o DNA.");
            return;
        }
        long now = player.world.getGameTime();
        long until = data.getLong(COOLDOWN);
        if (now < until) {
            tell(player, "Poder especial recarregando: " + ((until - now + 19L) / 20L) + "s.");
            return;
        }
        String form = data.getString(ACTIVE_FORM);
        int generation = data.getInt(GENERATION);
        int tierBoost = generation >= 2 ? 2 : generation == 1 ? 1 : 0;
        int cooldown = 320;
        switch (form) {
            case "pyronite": case "ultimate_pyronite":
                buff(player, Effects.FIRE_RESISTANCE, 220, 0);
                buff(player, Effects.HASTE, 180, tierBoost);
                buff(player, Effects.SLOW_FALLING, 120, 0);
                tell(player, "Energia térmica estabilizada."); cooldown = 360; break;
            case "tetramand": case "vaxasaurian": case "ultimate_vaxasaurian":
                buff(player, Effects.RESISTANCE, 220, 1 + tierBoost);
                buff(player, Effects.ABSORPTION, 220, 1 + tierBoost);
                buff(player, Effects.JUMP_BOOST, 180, 1 + tierBoost);
                tell(player, "Estrutura titânica estabilizada."); cooldown = 400; break;
            case "kineceleran": case "citrakayah": case "ultimate_kineceleran":
                if (!dash(player, generation >= 2 ? 14 : generation == 1 ? 12 : 10)) return;
                buff(player, Effects.SPEED, 140, 2 + tierBoost);
                tell(player, "Arrancada supersônica."); cooldown = 280; break;
            case "petrosapien": case "crystalsapien": case "ultimate_petorosapien":
                buff(player, Effects.RESISTANCE, 260, 2 + tierBoost);
                buff(player, Effects.ABSORPTION, 260, 2 + tierBoost);
                tell(player, "Armadura cristalina estabilizada."); cooldown = 420; break;
            case "ectonurite": case "necrofriggian": case "ultimate_necrofriggian": case "ultimate_ectonurite":
                buff(player, Effects.INVISIBILITY, 160, 0);
                buff(player, Effects.SLOW_FALLING, 200, 0);
                buff(player, Effects.NIGHT_VISION, 160, 0);
                tell(player, "Camuflagem fantasmagórica ativada."); cooldown = 400; break;
            case "vulpimancer": case "arburian_pelarota": case "ultimate_arburian":
                buff(player, Effects.SPEED, 200, 1 + tierBoost);
                buff(player, Effects.NIGHT_VISION, 220, 0);
                buff(player, Effects.JUMP_BOOST, 160, 1);
                tell(player, "Sentidos ampliados e rastreamento ativados."); cooldown = 360; break;
            case "galvanic_mechamorph": case "ultimate_galvanic":
                buff(player, Effects.HASTE, 220, 2 + tierBoost);
                buff(player, Effects.RESISTANCE, 200, 1 + tierBoost);
                buff(player, Effects.ABSORPTION, 180, 1);
                tell(player, "Interface tecnológica ativada."); cooldown = 360; break;
            case "galvan": case "nanomech":
                buff(player, Effects.HASTE, 240, 2 + tierBoost);
                buff(player, Effects.SPEED, 220, 1 + tierBoost);
                buff(player, Effects.ABSORPTION, 180, 1);
                tell(player, "Sobrecarga de microtecnologia ativada."); cooldown = 340; break;
            case "lepidopterran": case "aerophibian":
                buff(player, Effects.SLOW_FALLING, 260, 0);
                buff(player, Effects.JUMP_BOOST, 200, 2 + tierBoost);
                buff(player, Effects.LEVITATION, 35, 0);
                tell(player, "Impulso aéreo ativado."); cooldown = 360; break;
            case "piscciss_volan":
                buff(player, Effects.WATER_BREATHING, 320, 0);
                buff(player, Effects.DOLPHINS_GRACE, 320, 2);
                buff(player, Effects.CONDUIT_POWER, 240, 0);
                tell(player, "Domínio submerso ativado."); cooldown = 360; break;
            case "sonorosian": case "ultimate_sonorosian":
                buff(player, Effects.NIGHT_VISION, 220, 0);
                buff(player, Effects.SPEED, 180, 1);
                buff(player, Effects.SLOW_FALLING, 180, 0);
                tell(player, "Percepção sônica ampliada."); cooldown = 380; break;
            case "polymorph":
                buff(player, Effects.INVISIBILITY, 200, 0);
                buff(player, Effects.RESISTANCE, 200, 1 + tierBoost);
                buff(player, Effects.REGENERATION, 160, 1);
                tell(player, "Forma fluida estabilizada."); cooldown = 360; break;
            case "florauna": case "ultimate_florauna":
                buff(player, Effects.REGENERATION, 260, 1 + tierBoost);
                buff(player, Effects.SLOW_FALLING, 220, 0);
                buff(player, Effects.JUMP_BOOST, 180, 1);
                growPlants(player);
                tell(player, "Energia vital e vegetação estimuladas."); cooldown = 420; break;
            case "amperi":
                buff(player, Effects.SPEED, 220, 2 + tierBoost);
                buff(player, Effects.HASTE, 180, 1 + tierBoost);
                buff(player, Effects.RESISTANCE, 160, 1);
                tell(player, "Mobilidade elétrica estabilizada."); cooldown = 360; break;
            default:
                buff(player, Effects.RESISTANCE, 180, 1 + tierBoost);
                buff(player, Effects.SPEED, 180, 1);
                tell(player, "Poder especial de suporte ativado."); cooldown = 360; break;
        }
        data.putLong(COOLDOWN, now + cooldown);
    }

    private static boolean dash(ServerPlayerEntity player, int distance) {
        Vector3d look = player.getLookVec();
        AxisAlignedBB box = player.getBoundingBox();
        for (int step = distance; step >= 2; step--) {
            double dx = look.x * step;
            double dy = look.y * step * 0.30D;
            double dz = look.z * step;
            if (player.world.hasNoCollisions(player, box.offset(dx, dy, dz))) {
                player.setPosition(player.getPosX() + dx, player.getPosY() + dy, player.getPosZ() + dz);
                player.fallDistance = 0.0F;
                return true;
            }
        }
        tell(player, "Não há espaço livre para a arrancada.");
        return false;
    }

    private static void growPlants(ServerPlayerEntity player) {
        BlockPos center = player.getPosition();
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) for (int y = -1; y <= 1; y++) {
            BoneMealItem.applyBonemeal(new ItemStack(net.minecraft.item.Items.BONE_MEAL),
                    player.world, center.add(x, y, z), player);
        }
    }

    private static void buff(ServerPlayerEntity player, Effect effect, int duration, int amplifier) {
        player.addPotionEffect(new EffectInstance(effect, duration, amplifier, true, false));
    }

    private static void tell(ServerPlayerEntity player, String text) {
        player.sendStatusMessage(new StringTextComponent("§2[OMNITRIX] §f" + text), true);
    }
}
