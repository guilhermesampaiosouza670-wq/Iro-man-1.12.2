package br.injogavel;

import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

/** Independent Omnitrix devices; their generation controls the available DNA menu. */
public final class OmnitrixRegistry {
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, InjogavelMod.MODID);

    public static final RegistryObject<Item> PROTOTYPE =
            ITEMS.register("prototype_omnitrix", () -> new OmnitrixItem(0));
    public static final RegistryObject<Item> RECALIBRATED =
            ITEMS.register("recalibrated_omnitrix", () -> new OmnitrixItem(1));
    public static final RegistryObject<Item> ULTIMATRIX =
            ITEMS.register("ultimatrix_controller", () -> new OmnitrixItem(2));

    private OmnitrixRegistry() {}

    public static void register(IEventBus bus) {
        ITEMS.register(bus);
    }

    public static int getGeneration(Item item) {
        return item instanceof OmnitrixItem ? ((OmnitrixItem) item).getGeneration() : -1;
    }
}
