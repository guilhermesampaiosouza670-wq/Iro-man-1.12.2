package br.injogavel;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.util.ResourceLocation;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;
import net.minecraftforge.registries.ForgeRegistries;

/** Original per-piece flags and texture variants from the supplied suitset JSON files. */
public final class SuitPartMetadata {
    private static final Map<String, Part> PARTS;
    private static final Map<String, String> MATERIAL_SOUNDS;

    static {
        Map<String, Part> parts = new LinkedHashMap<>();
        Map<String, String> sounds = new LinkedHashMap<>();
        try (InputStream stream = SuitPartMetadata.class.getResourceAsStream("/data/injogavel/armor_part_metadata.json")) {
            if (stream != null) {
                JsonObject root = new JsonParser().parse(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
                JsonObject partObject = root.getAsJsonObject("parts");
                for (Map.Entry<String, JsonElement> entry : partObject.entrySet()) {
                    JsonArray values = entry.getValue().getAsJsonArray();
                    parts.put(entry.getKey(), new Part(
                            values.get(0).getAsBoolean(),
                            values.get(1).getAsBoolean(),
                            stringOrNull(values.get(2)),
                            stringOrNull(values.get(3)),
                            stringOrNull(values.get(4)),
                            values.get(5).isJsonNull() ? 1.0F : values.get(5).getAsFloat()
                    ));
                }
                JsonObject materials = root.getAsJsonObject("materials");
                for (Map.Entry<String, JsonElement> entry : materials.entrySet()) {
                    sounds.put(entry.getKey(), entry.getValue().getAsJsonArray().get(0).getAsString());
                }
            }
        } catch (Exception ignored) {
            // Missing metadata must not prevent the mod from loading; base armor still works.
        }
        PARTS = Collections.unmodifiableMap(parts);
        MATERIAL_SOUNDS = Collections.unmodifiableMap(sounds);
    }

    private SuitPartMetadata() {}

    private static String stringOrNull(JsonElement element) {
        return element == null || element.isJsonNull() ? null : element.getAsString();
    }

    public static Part forPart(String legacySuitId, String part) {
        return PARTS.get(legacySuitId + "|" + part);
    }

    public static SoundEvent equipSound(String materialName) {
        String prefix = InjogavelMod.MODID + ":";
        String registryId = materialName.startsWith(prefix) ? materialName.substring(prefix.length()) : materialName;
        String soundId = MATERIAL_SOUNDS.get(registryId);
        if (soundId == null) return SoundEvents.ITEM_ARMOR_EQUIP_IRON;
        if (soundId.equals("item.armor.equip_genericc") || soundId.equals("item.armor.equip_generics")) {
            soundId = "item.armor.equip_generic";
        }
        SoundEvent sound = ForgeRegistries.SOUND_EVENTS.getValue(new ResourceLocation(soundId));
        return sound == null ? SoundEvents.ITEM_ARMOR_EQUIP_IRON : sound;
    }

    public static final class Part {
        public final boolean openable;
        public final boolean glow;
        public final String openTexture;
        public final String glowTexture;
        public final String glowOpenTexture;
        public final float modelScale;

        private Part(boolean openable, boolean glow, String openTexture,
                String glowTexture, String glowOpenTexture, float modelScale) {
            this.openable = openable;
            this.glow = glow;
            this.openTexture = openTexture;
            this.glowTexture = glowTexture;
            this.glowOpenTexture = glowOpenTexture;
            this.modelScale = modelScale;
        }
    }
}
