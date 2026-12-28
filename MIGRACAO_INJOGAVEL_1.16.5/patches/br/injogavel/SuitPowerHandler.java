package br.injogavel;

import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;

import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.potion.Effect;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;

/** Applies mapped vanilla passive effects while enough pieces of a suit are worn. */
public final class SuitPowerHandler {
    private SuitPowerHandler() {}

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        PlayerEntity player = event.player;
        if (player.world.isRemote) {
            return;
        }

        Map<SuitRegistry.SuitDefinition, Integer> equipped = new IdentityHashMap<>();
        EquipmentSlotType[] slots = {
            EquipmentSlotType.HEAD,
            EquipmentSlotType.CHEST,
            EquipmentSlotType.LEGS,
            EquipmentSlotType.FEET
        };

        for (EquipmentSlotType slot : slots) {
            ItemStack stack = player.getItemStackFromSlot(slot);
            SuitRegistry.SuitDefinition suit = SuitRegistry.suitFor(stack.getItem());
            if (suit != null) {
                equipped.put(suit, equipped.getOrDefault(suit, 0) + 1);
            }
        }

        Map<Effect, Integer> active = new HashMap<>();
        for (Map.Entry<SuitRegistry.SuitDefinition, Integer> entry : equipped.entrySet()) {
            SuitRegistry.SuitDefinition suit = entry.getKey();
            if (entry.getValue() < suit.requiredParts) {
                continue;
            }
            for (SuitRegistry.PowerSpec power : suit.powers) {
                Effect effect = passiveEffect(power.id);
                if (effect == null) {
                    continue;
                }
                int amplifier = amplifier(power.id, power.amount);
                active.put(effect, Math.max(active.getOrDefault(effect, 0), amplifier));
            }
        }

        for (Map.Entry<Effect, Integer> effect : active.entrySet()) {
            player.addPotionEffect(new EffectInstance(effect.getKey(), 60, effect.getValue()));
        }
    }

    private static Effect passiveEffect(String id) {
        switch (id) {
            case "lucraftcore:strength":
            case "lucraftcore:punch":
                return Effects.STRENGTH;
            case "lucraftcore:resistance":
                return Effects.RESISTANCE;
            case "lucraftcore:fire_resistance":
                return Effects.FIRE_RESISTANCE;
            case "lucraftcore:sprint":
            case "speedsterheroes:super_speed":
                return Effects.SPEED;
            case "lucraftcore:jump_boost":
                return Effects.JUMP_BOOST;
            case "lucraftcore:fall_resistance":
            case "lucraftcore:slowfall":
                return Effects.SLOW_FALLING;
            case "lucraftcore:health":
                return Effects.HEALTH_BOOST;
            case "lucraftcore:healing":
                return Effects.REGENERATION;
            case "lucraftcore:invisibility":
                return Effects.INVISIBILITY;
            case "lucraftcore:water_breathing":
            case "lucraftcore:tough_lungs":
                return Effects.WATER_BREATHING;
            case "lucraftcore:night_vision":
                return Effects.NIGHT_VISION;
            default:
                return null;
        }
    }

    private static int amplifier(String id, double amount) {
        if (id.equals("lucraftcore:fire_resistance")
                || id.equals("lucraftcore:invisibility")
                || id.equals("lucraftcore:water_breathing")
                || id.equals("lucraftcore:tough_lungs")
                || id.equals("lucraftcore:night_vision")) {
            return 0;
        }
        return Math.max(0, Math.min(4, (int) Math.floor(Math.max(0.0D, amount) / 5.0D)));
    }
}
