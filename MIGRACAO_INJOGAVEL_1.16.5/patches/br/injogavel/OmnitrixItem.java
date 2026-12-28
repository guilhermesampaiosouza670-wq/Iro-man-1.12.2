package br.injogavel;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.StringTextComponent;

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

    @Override
    public ITextComponent getName(ItemStack stack) {
        switch (generation) {
            case 1: return new StringTextComponent("Omnitrix Recalibrado");
            case 2: return new StringTextComponent("Ultimatrix");
            default: return new StringTextComponent("Omnitrix Protótipo");
        }
    }
}
