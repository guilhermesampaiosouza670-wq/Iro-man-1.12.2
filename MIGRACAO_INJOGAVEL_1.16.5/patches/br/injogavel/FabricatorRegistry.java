package br.injogavel;

import java.util.LinkedHashMap;
import java.util.Map;

import net.minecraft.block.AbstractBlock;
import net.minecraft.block.Block;
import net.minecraft.block.CraftingTableBlock;
import net.minecraft.block.material.Material;
import net.minecraft.inventory.container.ContainerType;
import net.minecraft.item.BlockItem;
import net.minecraft.item.Item;
import net.minecraft.item.ItemGroup;
import net.minecraft.item.Items;
import net.minecraftforge.common.extensions.IForgeContainerType;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.RegistryObject;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.IForgeRegistry;

public final class FabricatorRegistry {
    public static final DeferredRegister<Block> BLOCKS =
            DeferredRegister.create(ForgeRegistries.BLOCKS, InjogavelMod.MODID);
    public static final DeferredRegister<Item> ITEMS =
            DeferredRegister.create(ForgeRegistries.ITEMS, InjogavelMod.MODID);
    public static final DeferredRegister<ContainerType<?>> CONTAINERS =
            DeferredRegister.create(ForgeRegistries.CONTAINERS, InjogavelMod.MODID);

    private static final Map<Integer, RegistryObject<Block>> FABRICATORS = new LinkedHashMap<>();
    public static final RegistryObject<ContainerType<FabricatorMenu>> FABRICATOR_MENU =
            CONTAINERS.register("fabricator", () -> IForgeContainerType.create(FabricatorMenu::new));

    public static final RegistryObject<Block> FABRICATOR_TIER_1 = registerFabricator(1);
    public static final RegistryObject<Block> FABRICATOR_TIER_2 = registerFabricator(2);
    public static final RegistryObject<Block> FABRICATOR_TIER_3 = registerFabricator(3);
    public static final RegistryObject<Block> FABRICATOR_TIER_4 = registerFabricator(4);
    public static final RegistryObject<Block> FABRICATOR_TIER_5 = registerFabricator(5);

    public static final RegistryObject<Item> CORE_TIER_1 = material("fabricator_core_tier_1");
    public static final RegistryObject<Item> CORE_TIER_2 = material("fabricator_core_tier_2");
    public static final RegistryObject<Item> CORE_TIER_3 = material("fabricator_core_tier_3");
    public static final RegistryObject<Item> CORE_TIER_4 = material("fabricator_core_tier_4");
    public static final RegistryObject<Item> CORE_TIER_5 = material("fabricator_core_tier_5");

    public static final RegistryObject<Item> MARK85_COMPONENT_A = material("mark85_joias_component_a");
    public static final RegistryObject<Item> MARK85_COMPONENT_B = material("mark85_joias_component_b");

    private static final Map<String, RegistryObject<Item>> MATERIALS = new LinkedHashMap<>();

    static {
        registerMaterial("material_advanced_circuit");
        registerMaterial("material_block_dwarf_star_alloy");
        registerMaterial("material_block_uru");
        registerMaterial("material_ingot_uru");
        registerMaterial("material_ingot_vibranium");
        registerMaterial("material_mv_capacitor");
        registerMaterial("material_plate_gold_titanium_alloy");
        registerMaterial("material_plate_uru");
        registerMaterial("material_plate_vibranium");
        registerMaterial("material_tri_polymer_black");
        registerMaterial("material_tri_polymer_blue");
        registerMaterial("material_tri_polymer_red");
        registerMaterial("material_mind_stone");
        registerMaterial("material_power_stone");
        registerMaterial("material_reality_stone");
        registerMaterial("material_soul_stone");
        registerMaterial("material_space_stone");
        registerMaterial("material_time_stone");
    }

    private FabricatorRegistry() {}

    private static RegistryObject<Block> registerFabricator(int tier) {
        String id = "fabricator_tier_" + tier;
        RegistryObject<Block> block = BLOCKS.register(id, () ->
                new FabricatorBlock(tier, AbstractBlock.Properties.create(Material.IRON)
                        .hardnessAndResistance(4.5F + tier, 8.0F + tier)));
        FABRICATORS.put(tier, block);
        ITEMS.register(id, () -> new BlockItem(block.get(),
                new Item.Properties().group(ItemGroup.DECORATIONS)));
        return block;
    }

    private static RegistryObject<Item> material(String id) {
        return ITEMS.register(id, () -> new Item(new Item.Properties().group(ItemGroup.MATERIALS)));
    }

    private static void registerMaterial(String id) {
        MATERIALS.put(id.substring("material_".length()), material(id));
    }

    public static RegistryObject<Item> materialItem(String legacyId) {
        String path = legacyId.substring(legacyId.indexOf(':') + 1);
        return MATERIALS.get(path);
    }

    public static Block blockForTier(int tier) {
        RegistryObject<Block> block = FABRICATORS.get(Math.max(1, Math.min(5, tier)));
        return block == null ? FABRICATOR_TIER_1.get() : block.get();
    }

    public static Item coreForTier(int tier) {
        switch (Math.max(1, Math.min(5, tier))) {
            case 2: return CORE_TIER_2.get();
            case 3: return CORE_TIER_3.get();
            case 4: return CORE_TIER_4.get();
            case 5: return CORE_TIER_5.get();
            default: return CORE_TIER_1.get();
        }
    }

    public static void register(IEventBus bus) {
        BLOCKS.register(bus);
        ITEMS.register(bus);
        CONTAINERS.register(bus);
    }
}
