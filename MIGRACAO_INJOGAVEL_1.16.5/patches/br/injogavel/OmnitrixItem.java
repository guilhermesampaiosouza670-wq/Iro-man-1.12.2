package br.injogavel;

import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.ItemStack;

/** Wearable/held Omnitrix controller. DNA transformation is handled server-side. */
public final class OmnitrixItem extends Item {
    private final int generation;

    public OmnitrixItem(int generation) {
        super(new Item.Properties().group(ItemGroup.COMBAT).maxStackSize(1));
        this.generation = generation;
    }

    public int getGeneration() {
        return generation;
    }

    @Override
    public boolean hasEffect(ItemStack stack) {
        return true;
    }

}
