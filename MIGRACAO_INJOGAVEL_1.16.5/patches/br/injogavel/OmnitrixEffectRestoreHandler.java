package br.injogavel;

import net.minecraft.entity.player.ServerPlayerEntity;
import net.minecraft.nbt.CompoundNBT;
import net.minecraft.nbt.ListNBT;
import net.minecraft.potion.Effect;
import net.minecraft.potion.EffectInstance;
import net.minecraft.potion.Effects;

/** Preserves potion effects already present before a temporary Omnitrix form. */
public final class OmnitrixEffectRestoreHandler {
    private static final String ACTIVE_FORM = "injogavel_omnitrix_active_form";
    private static final String SNAPSHOT = "injogavel_omnitrix_effect_snapshot";
    private static final Effect[] MANAGED_EFFECTS = {
        Effects.FIRE_RESISTANCE, Effects.STRENGTH, Effects.RESISTANCE, Effects.JUMP_BOOST,
        Effects.SPEED, Effects.HASTE, Effects.ABSORPTION, Effects.INVISIBILITY,
        Effects.SLOW_FALLING, Effects.NIGHT_VISION, Effects.WATER_BREATHING,
        Effects.DOLPHINS_GRACE, Effects.REGENERATION, Effects.SLOWNESS, Effects.WEAKNESS,
        Effects.GLOWING, Effects.LEVITATION, Effects.CONDUIT_POWER
    };
    private OmnitrixEffectRestoreHandler() {}

    public static void toggle(ServerPlayerEntity player) {
        CompoundNBT data = player.getPersistentData();
        if (data.contains(ACTIVE_FORM)) {
            OmnitrixHandler.activateOrRevert(player);
            restore(player);
            return;
        }
        save(player);
        OmnitrixHandler.activateOrRevert(player);
        if (!data.contains(ACTIVE_FORM)) data.remove(SNAPSHOT);
    }

    public static void afterTick(ServerPlayerEntity player) {
        CompoundNBT data = player.getPersistentData();
        if (!data.contains(ACTIVE_FORM) && data.contains(SNAPSHOT)) restore(player);
    }

    private static void save(ServerPlayerEntity player) {
        ListNBT snapshot = new ListNBT();
        for (int index = 0; index < MANAGED_EFFECTS.length; index++) {
            EffectInstance current = player.getActivePotionEffect(MANAGED_EFFECTS[index]);
            if (current == null) continue;
            CompoundNBT entry = new CompoundNBT();
            entry.putInt("index", index);
            entry.putInt("duration", current.getDuration());
            entry.putInt("amplifier", current.getAmplifier());
            entry.putBoolean("ambient", current.isAmbient());
            entry.putBoolean("particles", current.doesShowParticles());
            entry.putBoolean("icon", current.isShowIcon());
            snapshot.add(entry);
        }
        player.getPersistentData().put(SNAPSHOT, snapshot);
    }

    private static void restore(ServerPlayerEntity player) {
        CompoundNBT data = player.getPersistentData();
        if (!data.contains(SNAPSHOT)) return;
        ListNBT snapshot = data.getList(SNAPSHOT, 10);
        for (Effect effect : MANAGED_EFFECTS) player.removePotionEffect(effect);
        for (int index = 0; index < snapshot.size(); index++) {
            CompoundNBT entry = snapshot.getCompound(index);
            int effectIndex = entry.getInt("index");
            if (effectIndex < 0 || effectIndex >= MANAGED_EFFECTS.length) continue;
            player.addPotionEffect(new EffectInstance(MANAGED_EFFECTS[effectIndex],
                    entry.getInt("duration"), entry.getInt("amplifier"),
                    entry.getBoolean("ambient"), entry.getBoolean("particles"),
                    entry.getBoolean("icon")));
        }
        data.remove(SNAPSHOT);
    }
}
