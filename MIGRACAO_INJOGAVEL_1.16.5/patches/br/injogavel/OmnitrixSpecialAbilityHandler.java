package br.injogavel;

import java.util.List;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.item.BoneMealItem;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.potion.Effect;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.DamageSource;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.StringTextComponent;

/** Server-authoritative signature moves for the available Omnitrix DNA profiles. */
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
        int cooldown = 300;
        switch (form) {
            case "pyronite": case "ultimate_pyronite":
                for (MonsterEntity target : nearby(player, 6.0D)) target.setFire(generation >= 2 ? 8 : 5);
                buff(player, Effects.FIRE_RESISTANCE, 160, 0);
                buff(player, Effects.STRENGTH, 160, generation >= 2 ? 2 : 1);
                tell(player, "Explosão térmica ativada."); cooldown = 360; break;
            case "tetramand": case "vaxasaurian": case "ultimate_vaxasaurian":
                shockwave(player, generation >= 2 ? 9.0F : 6.0F, generation >= 2 ? 8.0D : 6.0D);
                tell(player, "Impacto titânico liberado."); cooldown = 400; break;
            case "kineceleran": case "citrakayah": case "ultimate_kineceleran":
                if (!dash(player, generation >= 2 ? 14 : 10)) return;
                buff(player, Effects.SPEED, 100, generation >= 2 ? 4 : 2);
                tell(player, "Arrancada supersônica."); cooldown = 280; break;
            case "petrosapien": case "crystalsapien": case "ultimate_petorosapien":
                buff(player, Effects.RESISTANCE, 240, generation >= 2 ? 3 : 2);
                buff(player, Effects.ABSORPTION, 240, generation >= 2 ? 4 : 2);
                tell(player, "Armadura cristalina ativada."); cooldown = 420; break;
            case "ectonurite": case "necrofriggian": case "ultimate_necrofriggian": case "ultimate_ectonurite":
                buff(player, Effects.INVISIBILITY, 140, 0);
                buff(player, Effects.SLOW_FALLING, 140, 0);
                for (MonsterEntity target : nearby(player, 8.0D)) {
                    target.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 100, 2, true, false));
                    target.addPotionEffect(new EffectInstance(Effects.WEAKNESS, 100, 0, true, false));
                }
                tell(player, "Véu fantasmagórico ativado."); cooldown = 400; break;
            case "vulpimancer": case "arburian_pelarota": case "ultimate_arburian":
                mark(player, 20.0D, 180); buff(player, Effects.SPEED, 180, 2);
                buff(player, Effects.NIGHT_VISION, 180, 0);
                tell(player, "Rastreamento predatório ativado."); break;
            case "galvanic_mechamorph": case "ultimate_galvanic":
                for (MonsterEntity target : nearby(player, 7.0D)) {
                    target.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 120, 2, true, false));
                    target.addPotionEffect(new EffectInstance(Effects.GLOWING, 120, 0, true, false));
                }
                buff(player, Effects.HASTE, 180, 3); buff(player, Effects.RESISTANCE, 180, 1);
                tell(player, "Interface tecnológica ativada."); cooldown = 360; break;
            case "galvan": case "nanomech":
                buff(player, Effects.HASTE, 220, 3); buff(player, Effects.SPEED, 220, 1);
                buff(player, Effects.ABSORPTION, 160, 1);
                tell(player, "Sobrecarga de microtecnologia ativada."); break;
            case "lepidopterran": case "aerophibian":
                buff(player, Effects.SLOW_FALLING, 240, 0); buff(player, Effects.JUMP_BOOST, 180, 3);
                buff(player, Effects.LEVITATION, 35, 0);
                tell(player, "Impulso aéreo ativado."); cooldown = 360; break;
            case "piscciss_volan":
                buff(player, Effects.WATER_BREATHING, 300, 0); buff(player, Effects.DOLPHINS_GRACE, 300, 2);
                buff(player, Effects.CONDUIT_POWER, 200, 0);
                tell(player, "Domínio submerso ativado."); cooldown = 360; break;
            case "sonorosian": case "ultimate_sonorosian":
                for (MonsterEntity target : nearby(player, 9.0D)) {
                    target.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 120, 2, true, false));
                    target.addPotionEffect(new EffectInstance(Effects.GLOWING, 120, 0, true, false));
                }
                tell(player, "Pulso sônico liberado."); cooldown = 380; break;
            case "polymorph":
                buff(player, Effects.INVISIBILITY, 180, 0); buff(player, Effects.RESISTANCE, 180, 2);
                buff(player, Effects.REGENERATION, 140, 1);
                tell(player, "Forma líquida estabilizada."); cooldown = 360; break;
            case "florauna": case "ultimate_florauna":
                buff(player, Effects.REGENERATION, 240, 2); buff(player, Effects.STRENGTH, 180, 1);
                growPlants(player);
                tell(player, "Energia vital restaurada e vegetação estimulada."); cooldown = 420; break;
            case "amperi":
                for (MonsterEntity target : nearby(player, 7.0D)) {
                    target.addPotionEffect(new EffectInstance(Effects.WEAKNESS, 140, 1, true, false));
                    target.addPotionEffect(new EffectInstance(Effects.GLOWING, 140, 0, true, false));
                }
                buff(player, Effects.SPEED, 160, 2); buff(player, Effects.RESISTANCE, 120, 1);
                tell(player, "Surto elétrico liberado."); cooldown = 360; break;
            default:
                buff(player, Effects.STRENGTH, 160, generation >= 2 ? 2 : 1);
                buff(player, Effects.RESISTANCE, 160, 1);
                tell(player, "Poder especial da forma ativado."); cooldown = 360; break;
        }
        data.putLong(COOLDOWN, now + cooldown);
    }

    private static List<MonsterEntity> nearby(ServerPlayerEntity player, double radius) {
        return player.world.getEntitiesWithinAABB(MonsterEntity.class,
                player.getBoundingBox().grow(radius), LivingEntity::isAlive);
    }
    private static void mark(ServerPlayerEntity player, double radius, int duration) {
        for (MonsterEntity target : nearby(player, radius))
            target.addPotionEffect(new EffectInstance(Effects.GLOWING, duration, 0, true, false));
    }
    private static void shockwave(ServerPlayerEntity player, float damage, double radius) {
        for (MonsterEntity target : nearby(player, radius)) {
            target.attackEntityFrom(DamageSource.causePlayerDamage(player), damage);
            double dx = target.getPosX() - player.getPosX();
            double dz = target.getPosZ() - player.getPosZ();
            double length = Math.max(0.25D, Math.sqrt(dx * dx + dz * dz));
            target.setMotion(dx / length * 1.35D, 0.72D, dz / length * 1.35D);
        }
    }
    private static boolean dash(ServerPlayerEntity player, int distance) {
        Vector3d look = player.getLookVec();
        AxisAlignedBB box = player.getBoundingBox();
        for (int step = distance; step >= 2; step--) {
            double dx = look.x * step, dy = look.y * step * 0.35D, dz = look.z * step;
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
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) for (int y = -1; y <= 1; y++)
            BoneMealItem.applyBonemeal(new ItemStack(net.minecraft.item.Items.BONE_MEAL),
                    player.world, center.add(x, y, z), player);
    }
    private static void buff(ServerPlayerEntity player, Effect effect, int duration, int amplifier) {
        player.addPotionEffect(new EffectInstance(effect, duration, amplifier, true, false));
    }
    private static void tell(ServerPlayerEntity player, String text) {
        player.sendStatusMessage(new StringTextComponent("§2[OMNITRIX] §f" + text), true);
    }
}
