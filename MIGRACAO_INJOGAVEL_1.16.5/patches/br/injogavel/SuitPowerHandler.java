package br.injogavel;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.monster.MonsterEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.potion.Effect;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.vector.Vector3d;
import net.minecraft.util.text.StringTextComponent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingKnockBackEvent;
import net.minecraftforge.event.entity.living.PotionEvent.PotionApplicableEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Server-authoritative suit passives and active mobility/defence utilities. */
public final class SuitPowerHandler {
    private static final String ACTIVE_SUIT = "injogavel_active_suit";
    private static final String ACTIVE_INDEX = "injogavel_active_index";
    private static final String FLIGHT_ACTIVE = "injogavel_flight_active";
    private static final String COOLDOWNS = "injogavel_cooldowns";
    private static final String STEP_ASSIST = "injogavel_step_assist";

    private SuitPowerHandler() {}

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.world.isRemote) return;
        PlayerEntity player = event.player;
        OmnitrixHandler.tick((ServerPlayerEntity) player);
        OmnitrixEffectRestoreHandler.afterTick((ServerPlayerEntity) player);
        Map<SuitRegistry.SuitDefinition, Integer> equipped = equippedSuits(player);
        Map<Effect, Integer> activeEffects = new HashMap<>();
        boolean flightAvailable = false;
        boolean stepAssist = false;
        boolean wallClimb = false;

        for (Map.Entry<SuitRegistry.SuitDefinition, Integer> entry : equipped.entrySet()) {
            SuitRegistry.SuitDefinition suit = entry.getKey();
            if (entry.getValue() < suit.requiredParts) continue;
            for (SuitRegistry.PowerSpec power : suit.powers) {
                Effect effect = passiveEffect(power.id);
                if (effect != null) {
                    int amp = amplifier(power.id, power.amount);
                    activeEffects.put(effect, Math.max(activeEffects.getOrDefault(effect, 0), amp));
                }
                if ("lucraftcore:flight".equals(power.id)) flightAvailable = true;
                if ("lucraftcore:step_assist".equals(power.id)) stepAssist = true;
                if ("heroesexpansion:wall_crawling".equals(power.id)
                        || "speedsterheroes:wall_running".equals(power.id)) wallClimb = true;
            }
        }
        for (Map.Entry<Effect, Integer> effect : activeEffects.entrySet()) {
            player.addPotionEffect(new EffectInstance(effect.getKey(), 60, effect.getValue(), true, false));
        }
        if (stepAssist) {
            player.stepHeight = 1.0F;
            player.getPersistentData().putBoolean(STEP_ASSIST, true);
        } else if (player.getPersistentData().getBoolean(STEP_ASSIST)) {
            player.stepHeight = 0.6F;
            player.getPersistentData().remove(STEP_ASSIST);
        }
        if (wallClimb && player.isSneaking() && player.collidedHorizontally && !player.isOnGround()) {
            Vector3d motion = player.getMotion();
            player.setMotion(motion.x, Math.max(motion.y, 0.16D), motion.z);
            player.fallDistance = 0.0F;
        }

        if (!flightAvailable && player.getPersistentData().getBoolean(FLIGHT_ACTIVE)) {
            ServerPlayerEntity serverPlayer = (ServerPlayerEntity) player;
            setFlight(serverPlayer, false);
            player.getPersistentData().putBoolean(FLIGHT_ACTIVE, false);
            tell(serverPlayer, "Propulsores desligados: vista uma armadura compatível.");
        }
    }

    @SubscribeEvent
    public static void onPotionApplicable(PotionApplicableEvent event) {
        if (!(event.getEntityLiving() instanceof PlayerEntity)) return;
        PlayerEntity player = (PlayerEntity) event.getEntityLiving();
        if (!player.world.isRemote && hasPower(player, "the-fifth-world:potion_immunity")
                && !event.getPotionEffect().getPotion().isBeneficial()) {
            event.setResult(Event.Result.DENY);
        }
    }

    @SubscribeEvent
    public static void onKnockback(LivingKnockBackEvent event) {
        if (!(event.getEntityLiving() instanceof PlayerEntity)) return;
        PlayerEntity player = (PlayerEntity) event.getEntityLiving();
        if (!player.world.isRemote && hasPower(player, "lucraftcore:knockback_resistance")) {
            event.setStrength(event.getStrength() * 0.35F);
        }
    }

    public static void cycleAbility(ServerPlayerEntity player) {
        if (OmnitrixHandler.isHoldingController(player)) { OmnitrixHandler.cycleForm(player); return; }
        SuitRegistry.SuitDefinition suit = equippedSuit(player);
        if (suit == null) {
            tell(player, "Vista um conjunto completo para selecionar habilidades.");
            return;
        }
        List<String> abilities = availableAbilities(suit);
        if (abilities.isEmpty()) {
            tell(player, suit.name + " não possui habilidade ativa compatível.");
            return;
        }
        CompoundNBT data = player.getPersistentData();
        if (!suit.legacyId.equals(data.getString(ACTIVE_SUIT))) {
            data.putString(ACTIVE_SUIT, suit.legacyId);
            data.putInt(ACTIVE_INDEX, 0);
        } else {
            data.putInt(ACTIVE_INDEX, (data.getInt(ACTIVE_INDEX) + 1) % abilities.size());
        }
        int index = Math.floorMod(data.getInt(ACTIVE_INDEX), abilities.size());
        tell(player, "Selecionada: " + abilityName(abilities.get(index))
                + " (" + (index + 1) + "/" + abilities.size() + ").");
    }

    public static void activateAbility(ServerPlayerEntity player) {
        if (OmnitrixHandler.isHoldingController(player)) { OmnitrixEffectRestoreHandler.toggle(player); return; }
        SuitRegistry.SuitDefinition suit = equippedSuit(player);
        if (suit == null) {
            tell(player, "Vista um conjunto completo antes de ativar uma habilidade.");
            return;
        }
        List<String> abilities = availableAbilities(suit);
        if (abilities.isEmpty()) {
            tell(player, "Este conjunto não possui habilidades ativas compatíveis.");
            return;
        }
        CompoundNBT data = player.getPersistentData();
        if (!suit.legacyId.equals(data.getString(ACTIVE_SUIT))) {
            data.putString(ACTIVE_SUIT, suit.legacyId);
            data.putInt(ACTIVE_INDEX, 0);
        }
        String ability = abilities.get(Math.floorMod(data.getInt(ACTIVE_INDEX), abilities.size()));
        String key = ability.replace(':', '_');
        CompoundNBT cooldowns = data.getCompound(COOLDOWNS);
        long now = player.world.getGameTime();
        long until = cooldowns.getLong(key);
        if (now < until) {
            tell(player, abilityName(ability) + " recarregando: " + ((until - now + 19L) / 20L) + "s.");
            return;
        }
        int cooldown = activate(player, ability);
        if (cooldown >= 0) {
            cooldowns.putLong(key, now + cooldown);
            data.put(COOLDOWNS, cooldowns);
        }
    }

    private static int activate(ServerPlayerEntity player, String ability) {
        switch (ability) {
            case "lucraftcore:flight": {
                boolean enabled = !player.getPersistentData().getBoolean(FLIGHT_ACTIVE);
                setFlight(player, enabled);
                player.getPersistentData().putBoolean(FLIGHT_ACTIVE, enabled);
                tell(player, enabled ? "Propulsores ativados." : "Propulsores desligados.");
                return 40;
            }
            case "heroesexpansion:force_field":
                player.addPotionEffect(new EffectInstance(Effects.RESISTANCE, 220, 1, true, true));
                player.addPotionEffect(new EffectInstance(Effects.ABSORPTION, 220, 2, true, true));
                tell(player, "Campo de força ativado por 11 segundos.");
                return 600;
            case "heroesexpansion:precision":
                player.addPotionEffect(new EffectInstance(Effects.HASTE, 240, 1, true, true));
                player.addPotionEffect(new EffectInstance(Effects.SPEED, 240, 0, true, true));
                tell(player, "Modo de precisão ativado.");
                return 360;
            case "heroesexpansion:spider_sense": {
                List<MonsterEntity> nearby = player.world.getEntitiesWithinAABB(
                        MonsterEntity.class, player.getBoundingBox().grow(14.0D), LivingEntity::isAlive);
                for (MonsterEntity monster : nearby) {
                    monster.addPotionEffect(new EffectInstance(Effects.GLOWING, 100, 0, true, false));
                }
                player.addPotionEffect(new EffectInstance(Effects.NIGHT_VISION, 120, 0, true, false));
                tell(player, "Sentido-aranha: criaturas hostis próximas destacadas.");
                return 240;
            }
            case "heroesexpansion:web_wings":
                player.addPotionEffect(new EffectInstance(Effects.SLOW_FALLING, 240, 0, true, true));
                player.addPotionEffect(new EffectInstance(Effects.JUMP_BOOST, 160, 1, true, true));
                tell(player, "Asas de teia ativadas.");
                return 300;
            case "heroesexpansion:energy_absorption":
                player.addPotionEffect(new EffectInstance(Effects.ABSORPTION, 240, 2, true, true));
                player.addPotionEffect(new EffectInstance(Effects.REGENERATION, 160, 1, true, true));
                tell(player, "Absorção de energia ativada.");
                return 400;
            case "heroesexpansion:kinetic_energy_absorption":
                player.addPotionEffect(new EffectInstance(Effects.RESISTANCE, 180, 1, true, true));
                player.addPotionEffect(new EffectInstance(Effects.ABSORPTION, 180, 1, true, true));
                tell(player, "Absorção cinética ativada.");
                return 360;
            case "speedsterheroes:water_running":
                player.addPotionEffect(new EffectInstance(Effects.DOLPHINS_GRACE, 300, 1, true, true));
                player.addPotionEffect(new EffectInstance(Effects.WATER_BREATHING, 300, 0, true, true));
                tell(player, "Mobilidade aquática ativada.");
                return 400;
            case "heroesexpansion:x_ray":
                return xRay(player);
            case "speedsterheroes:phasing":
                player.addPotionEffect(new EffectInstance(Effects.INVISIBILITY, 100, 0, true, false));
                player.addPotionEffect(new EffectInstance(Effects.RESISTANCE, 100, 1, true, true));
                player.addPotionEffect(new EffectInstance(Effects.SLOW_FALLING, 100, 0, true, false));
                tell(player, "Fase evasiva ativada. A habilidade não atravessa blocos.");
                return 360;
            case "speedsterheroes:time_remnant":
                player.addPotionEffect(new EffectInstance(Effects.SPEED, 140, 2, true, true));
                player.addPotionEffect(new EffectInstance(Effects.INVISIBILITY, 100, 0, true, false));
                player.addPotionEffect(new EffectInstance(Effects.RESISTANCE, 100, 0, true, true));
                tell(player, "Rastro temporal ativado.");
                return 360;
            case "heroesexpansion:portal":
                return blink(player, 16) ? 240 : -1;
            case "speedsterheroes:dimension_breach":
                return blink(player, 24) ? 400 : -1;
            case "lucraftcore:size_change":
                player.addPotionEffect(new EffectInstance(Effects.STRENGTH, 240, 2, true, true));
                player.addPotionEffect(new EffectInstance(Effects.RESISTANCE, 240, 1, true, true));
                player.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 240, 0, true, true));
                tell(player, "Modo de força ampliada ativado (sem alterar o modelo do jogador).");
                return 420;
            case "lucraftcore:toggle_power":
                if (hasPower(player, "lucraftcore:flight")) {
                    boolean enabled = !player.getPersistentData().getBoolean(FLIGHT_ACTIVE);
                    setFlight(player, enabled);
                    player.getPersistentData().putBoolean(FLIGHT_ACTIVE, enabled);
                    tell(player, enabled ? "Voo ativado." : "Voo desligado.");
                } else {
                    player.addPotionEffect(new EffectInstance(Effects.RESISTANCE, 160, 1, true, true));
                    tell(player, "Defesa auxiliar ativada.");
                }
                return 240;
            case "the-fifth-world:bonemeal_area":
                return boneMealArea(player);
            case "lucraftcore:teleport":
                return blink(player, 6) ? 160 : -1;
            case "lucraftcore:energy_blast":
                return beamAttack(player, 5.0F, 12.0D, 2.2D, 0, false, 260);
            case "heroesexpansion:photon_blast":
                return beamAttack(player, 7.0F, 16.0D, 2.4D, 0, true, 320);
            case "heroesexpansion:lightning_attack":
            case "speedsterheroes:lightning_throw":
                return beamAttack(player, 6.0F, 14.0D, 2.5D, 0, true, 300);
            case "heroesexpansion:lightning_strike":
                return pulseAttack(player, 7.0F, 6.5D, 1.0D, false, 360);
            case "lucraftcore:fire_punch":
                return beamAttack(player, 8.0F, 5.0D, 3.0D, 5, false, 320);
            case "heroesexpansion:heat_vision":
                return beamAttack(player, 8.0F, 18.0D, 1.6D, 4, false, 340);
            case "heroesexpansion:black_hole":
                return blackHole(player);
            case "speedsterheroes:blade":
                return beamAttack(player, 9.0F, 4.5D, 2.8D, 0, false, 280);
            case "speedsterheroes:arm_vortex":
                return pulseAttack(player, 7.0F, 5.0D, 1.25D, false, 320);
            case "lucraftcore:set_punch":
                return pulseAttack(player, 11.0F, 5.5D, 1.5D, false, 420);
            case "heroesexpansion:freeze_breath":
                return freezeBreath(player);
            case "heroesexpansion:grab_entity":
                return grabNearestHostile(player);
            case "speedsterheroes:wall_running":
                player.addPotionEffect(new EffectInstance(Effects.SPEED, 180, 2, true, true));
                player.addPotionEffect(new EffectInstance(Effects.JUMP_BOOST, 180, 1, true, true));
                tell(player, "Corrida em paredes ativada: pressione Shift ao tocar uma parede.");
                return 360;
            default:
                return -1;
        }
    }

    private static List<MonsterEntity> targetsInFront(ServerPlayerEntity player, double range, double width) {
        List<MonsterEntity> result = new ArrayList<>();
        double lx = player.getLookVec().x;
        double ly = player.getLookVec().y;
        double lz = player.getLookVec().z;
        double ox = player.getPosX();
        double oy = player.getPosY() + player.getEyeHeight();
        double oz = player.getPosZ();
        List<MonsterEntity> candidates = player.world.getEntitiesWithinAABB(
                MonsterEntity.class, player.getBoundingBox().grow(range), LivingEntity::isAlive);
        double widthSquared = width * width;
        for (MonsterEntity target : candidates) {
            double dx = target.getPosX() - ox;
            double dy = target.getPosY() + target.getHeight() * 0.5D - oy;
            double dz = target.getPosZ() - oz;
            double along = dx * lx + dy * ly + dz * lz;
            if (along <= 0.0D || along > range) continue;
            double distanceSquared = dx * dx + dy * dy + dz * dz;
            double sideSquared = Math.max(0.0D, distanceSquared - along * along);
            if (sideSquared <= widthSquared) result.add(target);
        }
        return result;
    }

    private static int beamAttack(ServerPlayerEntity player, float damage, double range,
            double width, int fireSeconds, boolean reveal, int cooldown) {
        List<MonsterEntity> targets = targetsInFront(player, range, width);
        for (MonsterEntity target : targets) {
            target.attackEntityFrom(net.minecraft.util.DamageSource.causePlayerDamage(player), damage);
            if (fireSeconds > 0) target.setFire(fireSeconds);
            if (reveal) target.addPotionEffect(new EffectInstance(Effects.GLOWING, 100, 0, true, false));
        }
        tell(player, "Rajada atingiu " + targets.size() + " criatura(s)."
                + (fireSeconds > 0 ? " Efeito térmico aplicado." : ""));
        return cooldown;
    }

    private static int pulseAttack(ServerPlayerEntity player, float damage, double radius,
            double knockback, boolean fire, int cooldown) {
        List<MonsterEntity> targets = player.world.getEntitiesWithinAABB(
                MonsterEntity.class, player.getBoundingBox().grow(radius), LivingEntity::isAlive);
        for (MonsterEntity target : targets) {
            target.attackEntityFrom(net.minecraft.util.DamageSource.causePlayerDamage(player), damage);
            if (fire) target.setFire(4);
            double dx = target.getPosX() - player.getPosX();
            double dz = target.getPosZ() - player.getPosZ();
            double length = Math.max(0.25D, Math.sqrt(dx * dx + dz * dz));
            target.setMotion(dx / length * knockback, 0.55D, dz / length * knockback);
        }
        tell(player, "Onda de impacto atingiu " + targets.size() + " criatura(s).");
        return cooldown;
    }

    private static int blackHole(ServerPlayerEntity player) {
        List<MonsterEntity> targets = player.world.getEntitiesWithinAABB(
                MonsterEntity.class, player.getBoundingBox().grow(10.0D), LivingEntity::isAlive);
        for (MonsterEntity target : targets) {
            double dx = player.getPosX() - target.getPosX();
            double dy = player.getPosY() + 0.7D - target.getPosY();
            double dz = player.getPosZ() - target.getPosZ();
            double length = Math.max(1.0D, Math.sqrt(dx * dx + dy * dy + dz * dz));
            target.setMotion(dx / length * 0.85D, Math.max(0.2D, dy / length * 0.85D), dz / length * 0.85D);
            target.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 100, 2, true, false));
            target.attackEntityFrom(net.minecraft.util.DamageSource.causePlayerDamage(player), 3.0F);
        }
        tell(player, "Campo gravitacional puxou " + targets.size() + " criatura(s).");
        return 440;
    }

    private static int freezeBreath(ServerPlayerEntity player) {
        List<MonsterEntity> targets = targetsInFront(player, 12.0D, 2.4D);
        for (MonsterEntity target : targets) {
            target.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 160, 4, true, false));
            target.addPotionEffect(new EffectInstance(Effects.WEAKNESS, 100, 1, true, false));
            target.attackEntityFrom(net.minecraft.util.DamageSource.causePlayerDamage(player), 2.0F);
        }
        tell(player, "Sopro congelante imobilizou " + targets.size() + " criatura(s).");
        return 400;
    }

    private static int grabNearestHostile(ServerPlayerEntity player) {
        List<MonsterEntity> targets = targetsInFront(player, 12.0D, 2.2D);
        MonsterEntity nearest = null;
        double nearestDistance = Double.MAX_VALUE;
        for (MonsterEntity target : targets) {
            double dx = target.getPosX() - player.getPosX();
            double dy = target.getPosY() - player.getPosY();
            double dz = target.getPosZ() - player.getPosZ();
            double distance = dx * dx + dy * dy + dz * dz;
            if (distance < nearestDistance) {
                nearestDistance = distance;
                nearest = target;
            }
        }
        if (nearest == null) {
            tell(player, "Nenhuma criatura na direção do olhar.");
            return -1;
        }
        nearest.setMotion(0.0D, 0.35D, 0.0D);
        nearest.addPotionEffect(new EffectInstance(Effects.LEVITATION, 45, 0, true, false));
        nearest.addPotionEffect(new EffectInstance(Effects.SLOWNESS, 80, 3, true, false));
        tell(player, "Alvo suspenso pela habilidade de captura.");
        return 340;
    }

    private static int boneMealArea(ServerPlayerEntity player) {
        int grown = 0;
        BlockPos center = player.getPosition();
        for (int x = -2; x <= 2; x++) {
            for (int z = -2; z <= 2; z++) {
                for (int y = -1; y <= 1; y++) {
                    BlockPos target = center.add(x, y, z);
                    boolean applied = net.minecraft.item.BoneMealItem.applyBonemeal(
                            new ItemStack(net.minecraft.item.Items.BONE_MEAL), player.world, target, player);
                    if (applied) grown++;
                }
            }
        }
        tell(player, "Crescimento vegetal aplicado em " + grown + " bloco(s).");
        return grown > 0 ? 400 : -1;
    }

    private static int xRay(ServerPlayerEntity player) {
        List<MonsterEntity> nearby = player.world.getEntitiesWithinAABB(
                MonsterEntity.class, player.getBoundingBox().grow(24.0D), LivingEntity::isAlive);
        for (MonsterEntity monster : nearby) {
            monster.addPotionEffect(new EffectInstance(Effects.GLOWING, 180, 0, true, false));
        }
        player.addPotionEffect(new EffectInstance(Effects.NIGHT_VISION, 200, 0, true, false));
        tell(player, "Visão de raio X: " + nearby.size() + " ameaça(s) detectada(s).");
        return 300;
    }

    private static boolean blink(ServerPlayerEntity player, int maxDistance) {
        Vector3d look = player.getLookVec();
        AxisAlignedBB box = player.getBoundingBox();
        for (int distance = maxDistance; distance >= 2; distance--) {
            double dx = look.x * distance;
            double dy = look.y * distance * 0.5D;
            double dz = look.z * distance;
            if (player.world.hasNoCollisions(player, box.offset(dx, dy, dz))) {
                player.setPosition(player.getPosX() + dx, player.getPosY() + dy, player.getPosZ() + dz);
                player.fallDistance = 0.0F;
                tell(player, "Salto espacial realizado.");
                return true;
            }
        }
        tell(player, "Não há espaço livre para teleporte nessa direção.");
        return false;
    }

    private static void setFlight(ServerPlayerEntity player, boolean enabled) {
        player.abilities.allowFlying = enabled || player.isCreative() || player.isSpectator();
        player.abilities.isFlying = enabled;
        player.sendPlayerAbilities();
    }

    private static Map<SuitRegistry.SuitDefinition, Integer> equippedSuits(PlayerEntity player) {
        Map<SuitRegistry.SuitDefinition, Integer> equipped = new IdentityHashMap<>();
        EquipmentSlotType[] slots = {EquipmentSlotType.HEAD, EquipmentSlotType.CHEST,
                EquipmentSlotType.LEGS, EquipmentSlotType.FEET};
        for (EquipmentSlotType slot : slots) {
            ItemStack stack = player.getItemStackFromSlot(slot);
            SuitRegistry.SuitDefinition suit = SuitRegistry.suitFor(stack.getItem());
            if (suit != null) equipped.put(suit, equipped.getOrDefault(suit, 0) + 1);
        }
        return equipped;
    }

    private static SuitRegistry.SuitDefinition equippedSuit(PlayerEntity player) {
        for (Map.Entry<SuitRegistry.SuitDefinition, Integer> entry : equippedSuits(player).entrySet()) {
            if (entry.getValue() >= entry.getKey().requiredParts) return entry.getKey();
        }
        return null;
    }

    private static boolean hasPower(PlayerEntity player, String id) {
        SuitRegistry.SuitDefinition suit = equippedSuit(player);
        if (suit == null) return false;
        for (SuitRegistry.PowerSpec power : suit.powers) if (id.equals(power.id)) return true;
        return false;
    }

    private static List<String> availableAbilities(SuitRegistry.SuitDefinition suit) {
        List<String> result = new ArrayList<>();
        for (SuitRegistry.PowerSpec power : suit.powers) {
            if (isSupported(power.id) && !result.contains(power.id)) result.add(power.id);
        }
        return result;
    }

    private static boolean isSupported(String id) {
        return "lucraftcore:flight".equals(id)
                || "heroesexpansion:force_field".equals(id)
                || "heroesexpansion:precision".equals(id)
                || "heroesexpansion:spider_sense".equals(id)
                || "heroesexpansion:web_wings".equals(id)
                || "heroesexpansion:energy_absorption".equals(id)
                || "heroesexpansion:kinetic_energy_absorption".equals(id)
                || "speedsterheroes:water_running".equals(id)
                || "lucraftcore:teleport".equals(id)
                || "heroesexpansion:x_ray".equals(id)
                || "speedsterheroes:phasing".equals(id)
                || "speedsterheroes:time_remnant".equals(id)
                || "heroesexpansion:portal".equals(id)
                || "speedsterheroes:dimension_breach".equals(id)
                || "lucraftcore:size_change".equals(id)
                || "lucraftcore:toggle_power".equals(id)
                || "the-fifth-world:bonemeal_area".equals(id)
                || "lucraftcore:energy_blast".equals(id)
                || "heroesexpansion:photon_blast".equals(id)
                || "heroesexpansion:lightning_attack".equals(id)
                || "heroesexpansion:lightning_strike".equals(id)
                || "lucraftcore:fire_punch".equals(id)
                || "heroesexpansion:heat_vision".equals(id)
                || "heroesexpansion:black_hole".equals(id)
                || "speedsterheroes:blade".equals(id)
                || "speedsterheroes:lightning_throw".equals(id)
                || "speedsterheroes:arm_vortex".equals(id)
                || "lucraftcore:set_punch".equals(id)
                || "heroesexpansion:freeze_breath".equals(id)
                || "heroesexpansion:grab_entity".equals(id)
                || "speedsterheroes:wall_running".equals(id);
    }

    private static Effect passiveEffect(String id) {
        switch (id) {
            case "lucraftcore:strength":
            case "lucraftcore:punch": return Effects.STRENGTH;
            case "lucraftcore:resistance": return Effects.RESISTANCE;
            case "lucraftcore:fire_resistance": return Effects.FIRE_RESISTANCE;
            case "lucraftcore:sprint":
            case "speedsterheroes:super_speed": return Effects.SPEED;
            case "lucraftcore:jump_boost": return Effects.JUMP_BOOST;
            case "lucraftcore:fall_resistance":
            case "lucraftcore:slowfall":
            case "heroesexpansion:web_wings": return Effects.SLOW_FALLING;
            case "lucraftcore:health": return Effects.HEALTH_BOOST;
            case "lucraftcore:healing": return Effects.REGENERATION;
            case "lucraftcore:invisibility": return Effects.INVISIBILITY;
            case "lucraftcore:water_breathing":
            case "lucraftcore:tough_lungs": return Effects.WATER_BREATHING;
            case "lucraftcore:night_vision": return Effects.NIGHT_VISION;
            case "speedsterheroes:water_running": return Effects.DOLPHINS_GRACE;
            default: return null;
        }
    }

    private static int amplifier(String id, double amount) {
        if (id.equals("lucraftcore:fire_resistance") || id.equals("lucraftcore:invisibility")
                || id.equals("lucraftcore:water_breathing") || id.equals("lucraftcore:tough_lungs")
                || id.equals("lucraftcore:night_vision") || id.equals("heroesexpansion:web_wings")
                || id.equals("speedsterheroes:water_running")) return 0;
        return Math.max(0, Math.min(4, (int) Math.floor(Math.max(0.0D, amount) / 5.0D)));
    }

    private static String abilityName(String id) {
        switch (id) {
            case "lucraftcore:flight": return "Voo";
            case "heroesexpansion:force_field": return "Campo de força";
            case "heroesexpansion:precision": return "Precisão";
            case "heroesexpansion:spider_sense": return "Sentido-aranha";
            case "heroesexpansion:web_wings": return "Asas de teia";
            case "heroesexpansion:energy_absorption": return "Absorção de energia";
            case "heroesexpansion:kinetic_energy_absorption": return "Absorção cinética";
            case "speedsterheroes:water_running": return "Mobilidade aquática";
            case "lucraftcore:teleport": return "Salto espacial";
            case "heroesexpansion:x_ray": return "Visão de raio X";
            case "speedsterheroes:phasing": return "Fase evasiva";
            case "speedsterheroes:time_remnant": return "Rastro temporal";
            case "heroesexpansion:portal": return "Portal";
            case "speedsterheroes:dimension_breach": return "Ruptura dimensional";
            case "lucraftcore:size_change": return "Força ampliada";
            case "lucraftcore:toggle_power": return "Alternar poder";
            case "the-fifth-world:bonemeal_area": return "Crescimento vegetal";
            case "lucraftcore:energy_blast": return "Rajada de energia";
            case "heroesexpansion:photon_blast": return "Rajada fotônica";
            case "heroesexpansion:lightning_attack": return "Ataque elétrico";
            case "heroesexpansion:lightning_strike": return "Descarga elétrica em área";
            case "lucraftcore:fire_punch": return "Soco flamejante";
            case "heroesexpansion:heat_vision": return "Visão de calor";
            case "heroesexpansion:black_hole": return "Campo gravitacional";
            case "speedsterheroes:blade": return "Lâmina veloz";
            case "speedsterheroes:lightning_throw": return "Arremesso elétrico";
            case "speedsterheroes:arm_vortex": return "Vórtice de braços";
            case "lucraftcore:set_punch": return "Soco de impacto";
            case "heroesexpansion:freeze_breath": return "Sopro congelante";
            case "heroesexpansion:grab_entity": return "Captura de alvo";
            case "speedsterheroes:wall_running": return "Corrida em paredes";
            default: return id;
        }
    }

    private static void tell(ServerPlayerEntity player, String text) {
        player.sendStatusMessage(new StringTextComponent("§b[INJOGAVEL] §f" + text), true);
    }
}
