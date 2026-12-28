#!/usr/bin/env python3
"""Validate generated Fabricator recipes against the mod's actual registrations."""
import json
import pathlib
import re
import sys

project = pathlib.Path(sys.argv[1]).resolve()
resources = project / "src/main/resources/data/injogavel"
suit_registry = (project / "src/main/java/br/injogavel/SuitRegistry.java").read_text(encoding="utf-8")
fabricator_registry = (project / "src/main/java/br/injogavel/FabricatorRegistry.java").read_text(encoding="utf-8")
omnitrix_registry = (project / "src/main/java/br/injogavel/OmnitrixRegistry.java").read_text(encoding="utf-8")
suit_power = (project / "src/main/java/br/injogavel/SuitPowerHandler.java").read_text(encoding="utf-8")
omnitrix_special = (project / "src/main/java/br/injogavel/OmnitrixSpecialAbilityHandler.java").read_text(encoding="utf-8")
omnitrix_restore = (project / "src/main/java/br/injogavel/OmnitrixEffectRestoreHandler.java").read_text(encoding="utf-8")
key_bindings = (project / "src/main/java/br/injogavel/ClientKeyBindings.java").read_text(encoding="utf-8")
ability_network = (project / "src/main/java/br/injogavel/AbilityNetwork.java").read_text(encoding="utf-8")
hud_sync = (project / "src/main/java/br/injogavel/OmnitrixHudSyncHandler.java").read_text(encoding="utf-8")
hud = (project / "src/main/java/br/injogavel/OmnitrixHud.java").read_text(encoding="utf-8")
dna_screen = (project / "src/main/java/br/injogavel/OmnitrixDnaScreen.java").read_text(encoding="utf-8")
suit_power = (project / "src/main/java/br/injogavel/SuitPowerHandler.java").read_text(encoding="utf-8")
omnitrix_handler = (project / "src/main/java/br/injogavel/OmnitrixHandler.java").read_text(encoding="utf-8")
key_bindings = (project / "src/main/java/br/injogavel/ClientKeyBindings.java").read_text(encoding="utf-8")
ability_network = (project / "src/main/java/br/injogavel/AbilityNetwork.java").read_text(encoding="utf-8")

registered = {"injogavel:" + item for item in re.findall(
    r'new PartSpec\("[^"]+",\s*"([a-z0-9_]+)"', suit_registry)}
registered.update("injogavel:" + item for item in re.findall(
    r'material\("([a-z0-9_]+)"\)', fabricator_registry))
registered.update("injogavel:" + item for item in re.findall(
    r'registerMaterial\("([a-z0-9_]+)"', fabricator_registry))
registered.update("injogavel:fabricator_tier_" + str(tier) for tier in range(1, 6))
registered.update("injogavel:" + item for item in re.findall(
    r'ITEMS\.register\("([a-z0-9_]+)"', omnitrix_registry))

catalog_path = resources / "fabricator_recipes.json"
catalog = json.loads(catalog_path.read_text(encoding="utf-8"))
recipes = catalog.get("recipes", [])
if len(recipes) < 500:
    raise SystemExit(f"Expected at least 500 catalog entries; found {len(recipes)}")

recipe_ids = set()
for recipe in recipes:
    recipe_id = recipe.get("id")
    if not recipe_id or recipe_id in recipe_ids:
        raise SystemExit(f"Missing or duplicate recipe id: {recipe_id}")
    recipe_ids.add(recipe_id)
    tier = int(recipe.get("tier", 0))
    ingredients = recipe.get("ingredients", {})
    result = recipe.get("result", {}).get("item", "")
    if tier not in range(1, 6):
        raise SystemExit(f"Invalid Fabricator tier in {recipe_id}: {tier}")
    if not ingredients or len(ingredients) > 14:
        raise SystemExit(f"Invalid ingredient slot count in {recipe_id}: {len(ingredients)}")
    if result not in registered:
        raise SystemExit(f"Recipe output is not registered by the mod: {recipe_id} -> {result}")
    for item_id, amount in ingredients.items():
        if int(amount) < 1 or int(amount) > 64:
            raise SystemExit(f"Invalid ingredient amount in {recipe_id}: {item_id} x{amount}")
        if item_id.startswith("minecraft:"):
            continue
        if item_id not in registered:
            raise SystemExit(f"Recipe ingredient is not registered by the mod: {recipe_id} -> {item_id}")

crafting_dir = resources / "recipes"
for path in crafting_dir.glob("*.json"):
    recipe = json.loads(path.read_text(encoding="utf-8"))
    result_id = recipe.get("result", {}).get("item", "")
    if result_id not in registered:
        raise SystemExit(f"Crafting-table recipe output is not registered: {path.name} -> {result_id}")
    for ingredient in recipe.get("key", {}).values():
        item_id = ingredient.get("item", "")
        if item_id.startswith("minecraft:") or item_id in registered:
            continue
        raise SystemExit(f"Unknown crafting-table ingredient in {path.name}: {item_id}")

expected_powers = [
    "lucraftcore:energy_blast", "heroesexpansion:photon_blast",
    "heroesexpansion:lightning_attack", "heroesexpansion:lightning_strike",
    "lucraftcore:fire_punch", "heroesexpansion:heat_vision",
    "heroesexpansion:black_hole", "speedsterheroes:blade",
    "speedsterheroes:lightning_throw", "speedsterheroes:arm_vortex",
    "lucraftcore:set_punch", "heroesexpansion:freeze_breath",
    "heroesexpansion:grab_entity", "speedsterheroes:wall_running"
]
for power in expected_powers:
    if suit_power.count('"' + power + '"') < 2:
        raise SystemExit(f"Ability is missing its activation or support registration: {power}")

if "OmnitrixSpecialAbilityHandler.activate(player)" not in ability_network:
    raise SystemExit("Omnitrix special-ability packet is not connected to its server handler.")
if "GLFW.GLFW_KEY_V" not in key_bindings or "AbilityNetwork.sendToServer(2)" not in key_bindings:
    raise SystemExit("Omnitrix V keybind is not registered and routed to the server.")
if "GLFW.GLFW_KEY_O" not in key_bindings or "new OmnitrixDnaScreen()" not in key_bindings:
    raise SystemExit("Omnitrix DNA selection key O is missing.")
if "RenderGameOverlayEvent.Post" not in hud or "textures/gui/" not in hud:
    raise SystemExit("Omnitrix portrait HUD is missing.")
if "OmnitrixHudSyncHandler.tick" not in suit_power or "sendHudState" not in hud_sync:
    raise SystemExit("Omnitrix HUD state is not synchronized from the server.")
if "AbilityNetwork.sendToServer(100 + selected)" not in dna_screen:
    raise SystemExit("DNA screen selection is not routed back to the server.")
if "registerMessage(1, HudMessage.class" not in ability_network:
    raise SystemExit("Omnitrix HUD server-to-client packet is not registered.")
if "OmnitrixEffectRestoreHandler.toggle(player)" not in suit_power or "OmnitrixEffectRestoreHandler.afterTick" not in suit_power:
    raise SystemExit("Omnitrix potion-effect restoration is not connected to transform/revert and timeout.")
if "OmnitrixHandler.activateOrRevert(player)" not in omnitrix_restore or "restore(player)" not in omnitrix_restore:
    raise SystemExit("Omnitrix potion-effect snapshot/restore helper is incomplete.")
if "public static void activate(ServerPlayerEntity player)" not in omnitrix_special:
    raise SystemExit("Omnitrix signature-move handler is missing its activation entry point.")

for label, source in [("suit powers", suit_power), ("Omnitrix special moves", omnitrix_special)]:
    forbidden = ["attackEntityFrom(", "setFire(", "beamAttack(", "pulseAttack(", "shockwave("]
    found = [token for token in forbidden if token in source]
    if found:
        raise SystemExit(f"Non-combat build contains attack routines in {label}: {found}")
if "MonsterEntity" in omnitrix_special:
    raise SystemExit("Omnitrix special moves must not target hostile entities in this non-combat build.")

print(f"Validated {len(recipes)} Fabricator recipes, {len(list(crafting_dir.glob('*.json')))} crafting-table recipes and {len(expected_powers)} non-combat active registrations.")

alien_layer = (project / "src/main/java/br/injogavel/OmnitrixAlienLayer.java").read_text(encoding="utf-8")
client_setup = (project / "src/main/java/br/injogavel/OmnitrixClientSetup.java").read_text(encoding="utf-8")
render_events = (project / "src/main/java/br/injogavel/OmnitrixRenderEvents.java").read_text(encoding="utf-8")
if "TRACKING_ENTITY_AND_SELF" not in ability_network or "writeUniqueId" not in ability_network or "readUniqueId" not in ability_network:
    raise SystemExit("Omnitrix form state is not synchronized to tracking clients.")
if "getActiveForm" not in alien_layer or "ModelRenderer" not in alien_layer or "getEntityCutoutNoCull" not in alien_layer:
    raise SystemExit("Modular 3D alien render layer is incomplete.")
if "textures/entity/omnitrix/" not in alien_layer or "addLayer(new OmnitrixAlienLayer" not in client_setup:
    raise SystemExit("Omnitrix 3D layer or its texture resource path is not registered.")
hidden_parts = (
    "bipedHead.showModel = false", "bipedHeadwear.showModel = false",
    "bipedBody.showModel = false", "bipedRightArm.showModel = false",
    "bipedLeftArm.showModel = false", "bipedRightLeg.showModel = false",
    "bipedLeftLeg.showModel = false"
)
restored_parts = tuple(part.replace(" = false", " = true") for part in hidden_parts)
if not all(part in render_events for part in hidden_parts):
    raise SystemExit("Vanilla player model is not hidden during transformation.")
if not all(part in render_events for part in restored_parts):
    raise SystemExit("Vanilla player model is not restored after transformation.")
texture_dir = project / "src/main/resources/assets/injogavel/textures/entity/omnitrix"
expected_textures = [
    "pyronite", "tetramand", "kineceleran", "petrosapien", "ectonurite",
    "vulpimancer", "galvanic_mechamorph", "galvan", "lepidopterran", "piscciss_volan",
    "vaxasaurian", "sonorosian", "polymorph", "necrofriggian", "aerophibian",
    "crystalsapien", "florauna", "nanomech", "amperi", "citrakayah",
    "ultimate_vaxasaurian", "ultimate_necrofriggian", "ultimate_petorosapien",
    "ultimate_pyronite", "ultimate_ectonurite", "ultimate_sonorosian",
    "ultimate_galvanic", "ultimate_arburian", "ultimate_kineceleran", "ultimate_florauna"
]
for texture_name in expected_textures:
    texture_file = texture_dir / (texture_name + ".png")
    if not texture_file.is_file():
        raise SystemExit("Missing Omnitrix texture: " + texture_name)
    data = texture_file.read_bytes()
    if data[:8] != b"\x89PNG\r\n\x1a\n" or int.from_bytes(data[16:20], "big") != 64 or int.from_bytes(data[20:24], "big") != 64:
        raise SystemExit("Invalid 64x64 PNG Omnitrix texture: " + texture_name)
if len(list(texture_dir.glob("*.png"))) != 30:
    raise SystemExit("Expected exactly 30 Omnitrix 3D form textures.")

print(f"Registered standalone item/block IDs checked: {len(registered)}")
