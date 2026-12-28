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
        if (OmnitrixHandler.isHoldingController(player)) { OmnitrixHandler.activateOrRevert(player); return; }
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
            default:
                return -1;
        }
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
                || "the-fifth-world:bonemeal_area".equals(id);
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
            default: return id;
        }
    }

    private static void tell(ServerPlayerEntity player, String text) {
        player.sendStatusMessage(new StringTextComponent("§b[INJOGAVEL] §f" + text), true);
    }
}
