package br.injogavel;

import net.minecraft.entity.Entity;
import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.ArmorItem;
import net.minecraft.item.IArmorMaterial;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

public final class SuitArmorItem extends ArmorItem {
    private static final String OPEN_TAG = "injogavel_helmet_open";
    private final String texture;
    private final SuitRegistry.SuitDefinition suit;
    private final String part;
    private final SuitPartMetadata.Part metadata;

    public SuitArmorItem(IArmorMaterial material, EquipmentSlotType slot, Item.Properties properties,
            String texture, SuitRegistry.SuitDefinition suit, String part) {
        super(material, slot, properties);
        this.texture = texture;
        this.suit = suit;
        this.part = part;
        this.metadata = SuitPartMetadata.forPart(suit.legacyId, part);
    }

    @Override
    public String getArmorTexture(ItemStack stack, Entity entity, EquipmentSlotType slot, String type) {
        if (type != null && type.equals("overlay")) return null;
        if (metadata != null && metadata.openable && stack != null && stack.hasTag()
                && stack.getTag().getBoolean(OPEN_TAG) && metadata.openTexture != null) {
            return metadata.openTexture;
        }
        return texture;
    }

    public SuitRegistry.SuitDefinition getSuit() { return suit; }
    public String getPart() { return part; }
    public boolean isOpenable() { return metadata != null && metadata.openable; }
    public boolean hasGlowTexture() { return metadata != null && metadata.glow && metadata.glowTexture != null; }
    public String getGlowTexture(ItemStack stack) {
        if (metadata == null || !metadata.glow) return null;
        if (stack != null && stack.hasTag() && stack.getTag().getBoolean(OPEN_TAG)
                && metadata.glowOpenTexture != null) return metadata.glowOpenTexture;
        return metadata.glowTexture;
    }
    public float getOriginalModelScale() { return metadata == null ? 1.0F : metadata.modelScale; }
    public static boolean isHelmetOpen(ItemStack stack) {
        return stack != null && stack.hasTag() && stack.getTag().getBoolean(OPEN_TAG);
    }
    public static void setHelmetOpen(ItemStack stack, boolean open) {
        if (stack != null) stack.getOrCreateTag().putBoolean(OPEN_TAG, open);
    }
}
