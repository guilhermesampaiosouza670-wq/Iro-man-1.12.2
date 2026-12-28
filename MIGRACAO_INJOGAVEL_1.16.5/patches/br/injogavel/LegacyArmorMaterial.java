package br.injogavel;

import net.minecraft.inventory.EquipmentSlotType;
import net.minecraft.item.IArmorMaterial;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.SoundEvent;
import net.minecraft.util.SoundEvents;

/** Armor material implemented with the MCP names used by Forge 1.16.5. */
public final class LegacyArmorMaterial implements IArmorMaterial {
    private static final int[] SLOT_DURABILITY = {13, 15, 16, 11};

    private final String name;
    private final int durability;
    private final int[] defense;
    private final int enchantability;
    private final float toughness;

    public LegacyArmorMaterial(String name, int durability, int[] defense, int enchantability, float toughness) {
        this.name = name;
        this.durability = durability;
        this.defense = defense.clone();
        this.enchantability = enchantability;
        this.toughness = toughness;
    }

    @Override
    public int getDurability(EquipmentSlotType slot) {
        return SLOT_DURABILITY[Math.min(3, slot.getIndex())] * durability;
    }

    @Override
    public int getDamageReductionAmount(EquipmentSlotType slot) {
        return defense[Math.min(3, slot.getIndex())];
    }

    @Override
    public int getEnchantability() {
        return enchantability;
    }

    @Override
    public SoundEvent getSoundEvent() {
        return SuitPartMetadata.equipSound(name);
    }

    @Override
    public Ingredient getRepairMaterial() {
        return Ingredient.EMPTY;
    }

    @Override
    public String getName() {
        return name;
    }

    @Override
    public float getToughness() {
        return toughness;
    }

    @Override
    public float getKnockbackResistance() {
        return 0.0F;
    }
}
