package br.injogavel;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;

/** Loads the generated standalone recipe catalogue and checks exact ingredient counts. */
public final class FabricatorRecipeCatalog {
    private static volatile List<RecipeSpec> recipes;

    private FabricatorRecipeCatalog() {}

    private static List<RecipeSpec> load() {
        List<RecipeSpec> result = new ArrayList<>();
        try (InputStream stream = FabricatorRecipeCatalog.class.getResourceAsStream(
                "/data/injogavel/fabricator_recipes.json")) {
            if (stream == null) throw new IllegalStateException("fabricator_recipes.json ausente");
            JsonObject root = new JsonParser().parse(
                    new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
            JsonArray list = root.getAsJsonArray("recipes");
            for (JsonElement element : list) {
                JsonObject recipe = element.getAsJsonObject();
                int tier = recipe.get("tier").getAsInt();
                Map<ResourceLocation, Integer> ingredients = new LinkedHashMap<>();
                for (Map.Entry<String, JsonElement> entry :
                        recipe.getAsJsonObject("ingredients").entrySet()) {
                    ingredients.put(new ResourceLocation(entry.getKey()), entry.getValue().getAsInt());
                }
                JsonObject outputJson = recipe.getAsJsonObject("result");
                ResourceLocation outputId = new ResourceLocation(outputJson.get("item").getAsString());
                Item output = ForgeRegistries.ITEMS.getValue(outputId);
                int count = outputJson.has("count") ? outputJson.get("count").getAsInt() : 1;
                if (output == null || output == net.minecraft.item.Items.AIR || ingredients.isEmpty()
                        || count < 1 || count > 64) {
                    throw new IllegalStateException("Receita inválida: " + recipe.get("id").getAsString());
                }
                result.add(new RecipeSpec(recipe.get("id").getAsString(), tier, ingredients,
                        new ItemStack(output, count)));
            }
        } catch (Exception exception) {
            throw new IllegalStateException("Falha ao carregar catálogo do Fabricator", exception);
        }
        return result;
    }

    private static List<RecipeSpec> recipes() {
        if (recipes == null) {
            synchronized (FabricatorRecipeCatalog.class) {
                if (recipes == null) recipes = load();
            }
        }
        return recipes;
    }

    public static RecipeSpec find(IInventory inventory, int stationTier) {
        for (RecipeSpec recipe : recipes()) {
            if (recipe.tier > stationTier || !recipe.matches(inventory)) continue;
            return recipe;
        }
        return null;
    }

    public static final class RecipeSpec {
        public final String id;
        public final int tier;
        public final Map<ResourceLocation, Integer> ingredients;
        public final ItemStack output;

        private RecipeSpec(String id, int tier, Map<ResourceLocation, Integer> ingredients, ItemStack output) {
            this.id = id;
            this.tier = tier;
            this.ingredients = ingredients;
            this.output = output;
        }

        public boolean matches(IInventory inventory) {
            Map<ResourceLocation, Integer> supplied = new LinkedHashMap<>();
            for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
                ItemStack stack = inventory.getStackInSlot(slot);
                if (stack.isEmpty()) continue;
                ResourceLocation id = ForgeRegistries.ITEMS.getKey(stack.getItem());
                if (id == null || !ingredients.containsKey(id)) return false;
                supplied.put(id, supplied.getOrDefault(id, 0) + stack.getCount());
            }
            if (supplied.size() != ingredients.size()) return false;
            for (Map.Entry<ResourceLocation, Integer> requirement : ingredients.entrySet()) {
                if (supplied.getOrDefault(requirement.getKey(), 0) < requirement.getValue()) return false;
            }
            return true;
        }

        public void consume(IInventory inventory) {
            for (Map.Entry<ResourceLocation, Integer> requirement : ingredients.entrySet()) {
                int remaining = requirement.getValue();
                for (int slot = 0; slot < inventory.getSizeInventory() && remaining > 0; slot++) {
                    ItemStack stack = inventory.getStackInSlot(slot);
                    if (stack.isEmpty() || !requirement.getKey().equals(
                            ForgeRegistries.ITEMS.getKey(stack.getItem()))) continue;
                    int used = Math.min(remaining, stack.getCount());
                    stack.shrink(used);
                    remaining -= used;
                    if (stack.isEmpty()) inventory.setInventorySlotContents(slot, ItemStack.EMPTY);
                }
                if (remaining > 0) throw new IllegalStateException("Ingredientes mudaram durante a fabricação");
            }
            inventory.markDirty();
        }
    }
}
