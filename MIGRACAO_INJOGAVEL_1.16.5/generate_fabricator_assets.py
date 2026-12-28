#!/usr/bin/env python3
import csv
import json
import pathlib
import re
import struct
import sys
import zlib

project = pathlib.Path(sys.argv[1]).resolve()
migration = project / "migration"
registry_path = migration / "armor_registry.csv"
legacy_path = migration / "dfheroes_instruction_recipe_index.json"
output_dir = project / "src/main/resources/data/injogavel"
asset_root = project / "src/main/resources/assets/injogavel"
recipes = []
recipe_ids = set()

with registry_path.open(encoding="utf-8-sig", newline="") as handle:
    armor_rows = list(csv.DictReader(handle))
armor_lookup = {(row["suit_id"], row["part"]): row["registry_name"] for row in armor_rows}

def add_recipe(recipe_id, tier, ingredients, result, count=1):
    clean = {str(key): int(value) for key, value in ingredients.items() if int(value) > 0}
    if not clean or any(value < 1 for value in clean.values()):
        raise ValueError(f"Invalid ingredients in {recipe_id}")
    if len(clean) > 14:
        raise ValueError(f"Recipe {recipe_id} has more than 14 ingredient types")
    if recipe_id in recipe_ids:
        raise ValueError(f"Duplicate recipe id {recipe_id}")
    recipe_ids.add(recipe_id)
    recipes.append({
        "id": recipe_id,
        "tier": int(tier),
        "ingredients": clean,
        "result": {"item": result, "count": int(count)}
    })

def item_id(legacy):
    namespace, path = legacy.split(":", 1)
    if namespace in ("lucraftcore", "infinity"):
        return "injogavel:material_" + path
    return legacy

def tier_for(output, requirements):
    namespace, path = output.split(":", 1)
    for tier in (5, 4, 3, 2, 1):
        if path.startswith(f"tier{tier}_"):
            return tier
    ids = [entry["item"] for entry in requirements]
    if namespace == "infinity" or any(token in value for value in ids for token in ("uru", "nether_star")):
        return 5
    if any(token in value for value in ids for token in ("vibranium", "dwarf_star")):
        return 4
    if any(token in value for value in ids for token in ("mv_capacitor", "gold_titanium")):
        return 3
    if any(token in value for value in ids for token in ("advanced_circuit", "tri_polymer")):
        return 2
    return 1

def output_item(legacy_output):
    namespace, path = legacy_output.split(":", 1)
    suffixes = [
        ("_boots", "feet"), ("_helmet", "head"), ("_head", "head"),
        ("_chestplate", "chest"), ("_chest", "chest"),
        ("_legs", "legs"), ("_suit", "chest"), ("_feet", "feet")
    ]
    for suffix, part in suffixes:
        if path.endswith(suffix):
            suit = namespace + ":" + path[:-len(suffix)]
            found = armor_lookup.get((suit, part))
            if found:
                return found
    raise ValueError("No armor registry mapping for " + legacy_output)

with legacy_path.open(encoding="utf-8") as handle:
    legacy_recipes = json.load(handle)

for index, recipe in enumerate(legacy_recipes):
    output = output_item(recipe["output"])
    requirements = {}
    for entry in recipe["requirements"]:
        key = item_id(entry["item"])
        requirements[key] = requirements.get(key, 0) + int(entry["amount"])
    tier = tier_for(recipe["output"], recipe["requirements"])
    core = f"injogavel:fabricator_core_tier_{tier}"
    requirements[core] = requirements.get(core, 0) + 1
    stem = pathlib.Path(recipe["legacy_file"]).stem.lower()
    safe = re.sub(r"[^a-z0-9_]+", "_", stem).strip("_")
    recipe_id = "legacy_" + safe
    if recipe_id in recipe_ids:
        recipe_id += "_" + str(index)
    add_recipe(recipe_id, tier, requirements, output)

# Standalone replacements for materials that used to come from LucraftCore/Infinity.
material_recipes = [
    ("material_advanced_circuit", 1, {"minecraft:gold_ingot":4,"minecraft:redstone":4,"minecraft:repeater":1}),
    ("material_tri_polymer_black", 1, {"minecraft:slime_ball":2,"minecraft:black_wool":2,"minecraft:coal":2}),
    ("material_tri_polymer_blue", 1, {"minecraft:slime_ball":2,"minecraft:blue_wool":2,"minecraft:lapis_lazuli":2}),
    ("material_tri_polymer_red", 1, {"minecraft:slime_ball":2,"minecraft:red_wool":2,"minecraft:redstone":2}),
    ("material_mv_capacitor", 2, {"minecraft:redstone_block":3,"minecraft:gold_ingot":4,"minecraft:diamond":1}),
    ("material_plate_gold_titanium_alloy", 2, {"minecraft:iron_ingot":4,"minecraft:gold_ingot":4}),
    ("material_block_dwarf_star_alloy", 3, {"minecraft:iron_block":6,"minecraft:gold_block":2,"minecraft:nether_star":1}),
    ("material_ingot_vibranium", 3, {"minecraft:gold_ingot":4,"minecraft:diamond":2,"minecraft:emerald":2}),
    ("material_plate_vibranium", 4, {"injogavel:material_ingot_vibranium":4}),
    ("material_block_uru", 5, {"minecraft:diamond_block":4,"minecraft:nether_star":1}),
    ("material_ingot_uru", 5, {"minecraft:gold_ingot":4,"minecraft:nether_star":1}),
    ("material_plate_uru", 5, {"injogavel:material_ingot_uru":4}),
    ("material_mind_stone", 5, {"minecraft:ender_eye":2,"minecraft:diamond":2,"minecraft:nether_star":1}),
    ("material_power_stone", 5, {"minecraft:netherite_ingot":2,"minecraft:redstone_block":2,"minecraft:nether_star":1}),
    ("material_reality_stone", 5, {"minecraft:glowstone_dust":4,"minecraft:redstone_block":2,"minecraft:nether_star":1}),
    ("material_soul_stone", 5, {"minecraft:golden_apple":1,"minecraft:ghast_tear":2,"minecraft:nether_star":1}),
    ("material_space_stone", 5, {"minecraft:ender_pearl":4,"minecraft:ender_eye":1,"minecraft:nether_star":1}),
    ("material_time_stone", 5, {"minecraft:clock":1,"minecraft:diamond":2,"minecraft:nether_star":1})
]
for material, tier, ingredients in material_recipes:
    ingredients = dict(ingredients)
    core = f"injogavel:fabricator_core_tier_{tier}"
    ingredients[core] = ingredients.get(core, 0) + 1
    add_recipe("craft_" + material, tier, ingredients, "injogavel:" + material)

# Progressive cores. Higher cores require the previous tier's core.
core_ingredients = [
    (1, 1, {"minecraft:iron_ingot":8,"minecraft:redstone_block":1,"minecraft:crafting_table":1}),
    (2, 1, {"injogavel:fabricator_core_tier_1":1,"minecraft:diamond":8,"minecraft:gold_ingot":8,"minecraft:redstone_block":2}),
    (3, 2, {"injogavel:fabricator_core_tier_2":1,"minecraft:diamond_block":2,"minecraft:emerald_block":2,"minecraft:obsidian":8}),
    (4, 3, {"injogavel:fabricator_core_tier_3":1,"minecraft:netherite_ingot":4,"minecraft:diamond_block":2,"minecraft:nether_star":1}),
    (5, 4, {"injogavel:fabricator_core_tier_4":1,"minecraft:netherite_block":1,"minecraft:nether_star":2,"minecraft:dragon_breath":4})
]
for core_tier, station_tier, ingredients in core_ingredients:
    add_recipe(f"craft_fabricator_core_tier_{core_tier}", station_tier, ingredients,
               f"injogavel:fabricator_core_tier_{core_tier}")

# The first machine is craftable in a regular vanilla crafting table.
crafting_dir = project / "src/main/resources/data/injogavel/recipes"
crafting_dir.mkdir(parents=True, exist_ok=True)
first_station = {
    "type": "minecraft:crafting_shaped",
    "pattern": ["III", "ICI", "III"],
    "key": {
        "I": {"item": "minecraft:iron_block"},
        "C": {"item": "minecraft:crafting_table"}
    },
    "result": {"item": "injogavel:fabricator_tier_1"}
}
(crafting_dir / "fabricator_tier_1.json").write_text(
    json.dumps(first_station, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

# The three Omnitrix controllers are craftable progression items, not creative-only tokens.
# Higher generations consume the previous controller and higher-tier materials.
omnitrix_recipes = {
    "prototype_omnitrix": {
        "pattern": ["ACA", "BDB", "AEA"],
        "key": {
            "A": {"item": "injogavel:material_tri_polymer_blue"},
            "B": {"item": "minecraft:redstone"},
            "C": {"item": "injogavel:material_advanced_circuit"},
            "D": {"item": "minecraft:clock"},
            "E": {"item": "minecraft:iron_ingot"}
        }
    },
    "recalibrated_omnitrix": {
        "pattern": ["ABA", "CDC", "EFE"],
        "key": {
            "A": {"item": "injogavel:material_plate_gold_titanium_alloy"},
            "B": {"item": "injogavel:material_mv_capacitor"},
            "C": {"item": "injogavel:material_advanced_circuit"},
            "D": {"item": "injogavel:prototype_omnitrix"},
            "E": {"item": "minecraft:diamond"},
            "F": {"item": "injogavel:fabricator_core_tier_2"}
        }
    },
    "ultimatrix_controller": {
        "pattern": ["ABA", "CDC", "EFE"],
        "key": {
            "A": {"item": "injogavel:material_plate_uru"},
            "B": {"item": "injogavel:material_block_uru"},
            "C": {"item": "injogavel:material_advanced_circuit"},
            "D": {"item": "injogavel:recalibrated_omnitrix"},
            "E": {"item": "minecraft:nether_star"},
            "F": {"item": "injogavel:fabricator_core_tier_5"}
        }
    }
}
for controller, definition in omnitrix_recipes.items():
    recipe = {
        "type": "minecraft:crafting_shaped",
        "pattern": definition["pattern"],
        "key": definition["key"],
        "result": {"item": "injogavel:" + controller}
    }
    (crafting_dir / (controller + ".json")).write_text(
        json.dumps(recipe, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

# Each next bench is assembled at the previous tier, using its new core.
station_recipes = [
    (2, 1, {"injogavel:fabricator_tier_1":1,"injogavel:fabricator_core_tier_2":1,"minecraft:diamond_block":4}),
    (3, 2, {"injogavel:fabricator_tier_2":1,"injogavel:fabricator_core_tier_3":1,"minecraft:emerald_block":4}),
    (4, 3, {"injogavel:fabricator_tier_3":1,"injogavel:fabricator_core_tier_4":1,"minecraft:netherite_ingot":4}),
    (5, 4, {"injogavel:fabricator_tier_4":1,"injogavel:fabricator_core_tier_5":1,"minecraft:nether_star":4})
]
for station_tier, crafting_tier, ingredients in station_recipes:
    add_recipe(f"craft_fabricator_tier_{station_tier}", crafting_tier,
               ingredients, f"injogavel:fabricator_tier_{station_tier}")

output_dir.mkdir(parents=True, exist_ok=True)
(output_dir / "fabricator_recipes.json").write_text(
    json.dumps({"recipes": recipes}, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

# Generate distinct 32x32 pixel-art machine faces without external image libraries.
def png_chunk(kind, data):
    return struct.pack(">I", len(data)) + kind + data + struct.pack(">I", zlib.crc32(kind + data) & 0xffffffff)

def write_png(path, pixels, width=32, height=32):
    rows = []
    for y in range(height):
        row = bytearray([0])
        for x in range(width):
            row.extend(pixels[y][x])
        rows.append(bytes(row))
    raw = b"".join(rows)
    data = b"\x89PNG\r\n\x1a\n"
    data += png_chunk(b"IHDR", struct.pack(">2I5B", width, height, 8, 6, 0, 0, 0))
    data += png_chunk(b"IDAT", zlib.compress(raw, 9))
    data += png_chunk(b"IEND", b"")
    path.parent.mkdir(parents=True, exist_ok=True)
    path.write_bytes(data)

tier_colors = {
    1:(70,210,220,255),
    2:(255,190,55,255),
    3:(75,145,255,255),
    4:(100,235,155,255),
    5:(220,85,255,255)
}
for tier, core in tier_colors.items():
    top = [[(32,39,49,255) for _ in range(32)] for _ in range(32)]
    side = [[(48,57,68,255) for _ in range(32)] for _ in range(32)]
    # Top plating with beveled borders and circuit channels.
    for y in range(2,30):
        for x in range(2,30):
            edge = x in (2,3,28,29) or y in (2,3,28,29)
            top[y][x] = (108,121,137,255) if edge else (55,67,82,255)
    for y in range(7,25):
        for x in range(7,25):
            if x in (7,8,23,24) or y in (7,8,23,24):
                top[y][x] = (19,25,34,255)
            else:
                top[y][x] = (75,88,105,255)
    r,g,b,a = core
    # Glowing central power core.
    for y in range(11,21):
        for x in range(11,21):
            if x in (11,20) or y in (11,20):
                top[y][x] = (230,236,244,255)
            elif 13 <= x <= 18 and 13 <= y <= 18:
                top[y][x] = (r,g,b,255)
            else:
                top[y][x] = (min(255,r+35),min(255,g+35),min(255,b+35),255)
    # Four corner bolts and circuit tracks.
    for x,y in [(5,5),(26,5),(5,26),(26,26)]:
        top[y][x]=(205,213,224,255)
        top[y][x+1]=(25,31,41,255)
        top[y+1][x]=(25,31,41,255)
    for i in range(4,11):
        top[15][i]=(r,g,b,255)
        top[16][31-i]=(r,g,b,255)
        top[i][15]=(r,g,b,255)
        top[31-i][16]=(r,g,b,255)
    # Repeated side panels, seams and small status lights.
    for y in range(32):
        for x in range(32):
            if y in (0,1,30,31):
                side[y][x]=(25,31,41,255)
            elif y in (9,10,21,22):
                side[y][x]=(31,39,50,255)
            elif x in (0,31):
                side[y][x]=(20,26,35,255)
    for x in range(5,27,7):
        side[5][x]=(195,204,216,255)
        side[26][x]=(195,204,216,255)
    side[15][15]=(r,g,b,255)
    side[15][16]=(r,g,b,255)
    textures = asset_root / "textures/block"
    write_png(textures / f"fabricator_tier_{tier}_top.png", top)
    write_png(textures / f"fabricator_tier_{tier}_side.png", side)

tier_block_tier = {1:1,2:2,3:3,4:4,5:5}
for tier in range(1,6):
    block_id=f"fabricator_tier_{tier}"
    blockstates=asset_root / "blockstates"
    models_block=asset_root / "models/block"
    models_item=asset_root / "models/item"
    blockstates.mkdir(parents=True, exist_ok=True)
    models_block.mkdir(parents=True, exist_ok=True)
    models_item.mkdir(parents=True, exist_ok=True)
    (blockstates / f"{block_id}.json").write_text(json.dumps(
        {"variants":{"":{"model":f"injogavel:block/{block_id}"}}},indent=2)+"\n",encoding="utf-8")
    (models_block / f"{block_id}.json").write_text(json.dumps({
        "parent":"minecraft:block/cube",
        "textures":{
            "particle":f"injogavel:block/{block_id}_side",
            "down":f"injogavel:block/{block_id}_side",
            "up":f"injogavel:block/{block_id}_top",
            "north":f"injogavel:block/{block_id}_side",
            "south":f"injogavel:block/{block_id}_side",
            "east":f"injogavel:block/{block_id}_side",
            "west":f"injogavel:block/{block_id}_side"
        }},indent=2)+"\n",encoding="utf-8")
    (models_item / f"{block_id}.json").write_text(json.dumps(
        {"parent":f"injogavel:block/{block_id}"},indent=2)+"\n",encoding="utf-8")

item_icons = {
    "material_advanced_circuit":"minecraft:item/repeater",
    "material_block_dwarf_star_alloy":"minecraft:block/iron_block",
    "material_block_uru":"minecraft:block/netherite_block",
    "material_ingot_uru":"minecraft:item/netherite_ingot",
    "material_ingot_vibranium":"minecraft:item/diamond",
    "material_mv_capacitor":"minecraft:item/redstone",
    "material_plate_gold_titanium_alloy":"minecraft:item/gold_ingot",
    "material_plate_uru":"minecraft:item/netherite_ingot",
    "material_plate_vibranium":"minecraft:item/diamond",
    "material_tri_polymer_black":"minecraft:item/coal",
    "material_tri_polymer_blue":"minecraft:item/lapis_lazuli",
    "material_tri_polymer_red":"minecraft:item/redstone",
    "material_mind_stone":"minecraft:item/ender_eye",
    "material_power_stone":"minecraft:item/nether_star",
    "material_reality_stone":"minecraft:item/glowstone_dust",
    "material_soul_stone":"minecraft:item/ghast_tear",
    "material_space_stone":"minecraft:item/ender_pearl",
    "material_time_stone":"minecraft:item/clock",
    "fabricator_core_tier_1":"minecraft:item/iron_ingot",
    "fabricator_core_tier_2":"minecraft:item/diamond",
    "fabricator_core_tier_3":"minecraft:item/emerald",
    "fabricator_core_tier_4":"minecraft:item/netherite_ingot",
    "fabricator_core_tier_5":"minecraft:item/nether_star",
    "mark85_joias_component_a":"minecraft:item/nether_star",
    "mark85_joias_component_b":"minecraft:item/diamond"
}
for item_name, texture in item_icons.items():
    (models_item / f"{item_name}.json").write_text(json.dumps(
        {"parent":"item/generated","textures":{"layer0":texture}},indent=2)+"\n",encoding="utf-8")

pt = {
    "block.injogavel.fabricator_tier_1":"Fabricator Tier I",
    "block.injogavel.fabricator_tier_2":"Fabricator Tier II",
    "block.injogavel.fabricator_tier_3":"Fabricator Tier III",
    "block.injogavel.fabricator_tier_4":"Fabricator Tier IV",
    "block.injogavel.fabricator_tier_5":"Fabricator Tier V",
    "key.categories.injogavel":"INJOGAVEL REBORN",
    "key.injogavel.cycle":"Selecionar próxima habilidade / DNA",
    "key.injogavel.activate":"Ativar habilidade / transformar",
    "key.injogavel.special":"Ativar poder especial da transformação",
    "key.injogavel.dna_screen":"Abrir seleção visual de DNA"
}
en = {
    "block.injogavel.fabricator_tier_1":"Fabricator Tier I",
    "block.injogavel.fabricator_tier_2":"Fabricator Tier II",
    "block.injogavel.fabricator_tier_3":"Fabricator Tier III",
    "block.injogavel.fabricator_tier_4":"Fabricator Tier IV",
    "block.injogavel.fabricator_tier_5":"Fabricator Tier V",
    "key.categories.injogavel":"INJOGAVEL REBORN",
    "key.injogavel.cycle":"Select next ability / DNA",
    "key.injogavel.activate":"Activate ability / transform",
    "key.injogavel.special":"Activate current alien special ability",
    "key.injogavel.dna_screen":"Open DNA selection screen"
}
for name, translations in (("pt_br",pt),("en_us",en)):
    lang_path=asset_root / "lang" / f"{name}.json"
    lang_path.parent.mkdir(parents=True,exist_ok=True)
    data={}
    if lang_path.exists():
        data=json.loads(lang_path.read_text(encoding="utf-8"))
    data.update(translations)
    for item_name in item_icons:
        data[f"item.injogavel.{item_name}"]=item_name.replace("material_","").replace("_"," ").title()
    lang_path.write_text(json.dumps(data,ensure_ascii=False,indent=2)+"\n",encoding="utf-8")

print(f"Generated {len(recipes)} count-aware fabrication recipes, 5 tiered benches and 25 item models.")
