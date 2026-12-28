#!/usr/bin/env python3
"""Audit original alien portrait assets against the current 1.16.5 Omnitrix port."""
import json
import re
import sys
from pathlib import Path

CONTROL_ICONS = {
    "ov_core", "ov_eighth_turn", "ov_full_turn", "ov_half_turn", "ov_quarter_turn",
    "ov_trix_1", "ov_trix_2", "ov_trix_3", "ov_trix_4", "ov_trix_decouple",
    "ov_trix_destruct", "ov_trix_master", "ov_trix_random", "ov_trix_repair",
    "ov_trix_scan", "ov_trix_scanning", "ov_trix_timeout",
}
TEXTURE_CANDIDATES = {
    "ectonurite_true": ["true_ectonurite", "ectonurite"],
    "geochelone_aerio": ["geochelone_aerio_open", "geochelone_aerio_closed", "geochelone_aerio_flying"],
    "gourmand": ["murk_gourmand", "perk_gourmand", "murk_gourmand_full", "perk_gourmand_full"],
    "prypiatosian_a": ["prypiatosian_a", "prypiatosianb"],
    "prypiatosian_b": ["prypiatosianb", "prypiatosian_a"],
}

def arrays(java, field):
    match = re.search(rf"{re.escape(field)}\s*=\s*\{{(.*?)\n\s*\}};", java, re.S)
    if not match:
        raise SystemExit("Missing Java array: " + field)
    return [re.findall(r'"([^"]+)"', part)
            for part in re.findall(r"\{([^{}]*)\}", match.group(1), re.S)]


def method_body(source, signature):
    start = source.find(signature)
    if start < 0:
        raise SystemExit("Missing Java method: " + signature)
    opening = source.find("{", start)
    if opening < 0:
        raise SystemExit("Missing method body: " + signature)
    depth = 0
    for index in range(opening, len(source)):
        if source[index] == "{":
            depth += 1
        elif source[index] == "}":
            depth -= 1
            if depth == 0:
                return source[opening + 1:index]
    raise SystemExit("Unclosed Java method: " + signature)


def switch_case_ids(source):
    return set(re.findall(r'\bcase\s+"([^"]+)"\s*:', source))


def default_tail(source, switch_marker):
    start = source.find(switch_marker)
    if start < 0:
        raise SystemExit("Missing switch: " + switch_marker)
    opening = source.find("{", start)
    if opening < 0:
        raise SystemExit("Missing switch body: " + switch_marker)
    depth = 0
    end = None
    for index in range(opening, len(source)):
        if source[index] == "{":
            depth += 1
        elif source[index] == "}":
            depth -= 1
            if depth == 0:
                end = index
                break
    if end is None:
        raise SystemExit("Unclosed switch: " + switch_marker)
    switch_body = source[opening + 1:end]
    parts = re.split(r"\bdefault\s*:", switch_body, maxsplit=1)
    if len(parts) != 2:
        raise SystemExit("Switch has no explicit default branch: " + switch_marker)
    return parts[1]

def main(project):
    project = Path(project)
    resources = project / "src/main/resources/assets/ben_ten/textures"
    java = project / "src/main/java/br/injogavel"
    handler = (java / "OmnitrixHandler.java").read_text(encoding="utf-8")
    screen = (java / "OmnitrixDnaScreen.java").read_text(encoding="utf-8")
    sync = (java / "OmnitrixHudSyncHandler.java").read_text(encoding="utf-8")
    network = (java / "AbilityNetwork.java").read_text(encoding="utf-8")

    screen_ids = arrays(screen, "IDS")
    server_ids = arrays(sync, "FORM_IDS")
    if screen_ids != server_ids:
        raise SystemExit("Client DNA selector and server DNA catalog are different.")

    declared = re.findall(r'new Form\("([^"]+)"', handler)
    if len(declared) != len(set(declared)):
        raise SystemExit("Duplicate Form IDs in OmnitrixHandler.")
    declared_set = set(declared)
    for generation, entries in enumerate(screen_ids):
        missing = [entry for entry in entries if entry not in declared_set]
        if missing:
            raise SystemExit("DNA entries missing from OmnitrixHandler: " + json.dumps(missing))

    max_entries = max(len(entries) for entries in screen_ids)
    bound = re.search(r"message\.action\s*>=\s*100\s*&&\s*message\.action\s*<\s*(\d+)", network)
    if not bound or int(bound.group(1)) != 100 + max_entries:
        raise SystemExit("AbilityNetwork selection bound does not match Omnitrix catalog size.")

    alias_block = re.search(r"private static String iconFor\(String id\)\s*\{(.*?)\n\s*\}", screen, re.S)
    if not alias_block:
        raise SystemExit("OmnitrixDnaScreen.iconFor was not found.")
    aliases = dict(re.findall(r'case\s+"([^"]+)"\s*:\s*return\s+"([^"]+)"', alias_block.group(1)))
    if 'String folder = locked ? "completedomnitrix"' not in screen:
        raise SystemExit("Locked DNA entries are not routed to the original Completed Omnitrix portrait folder.")
    for generation, entries in enumerate(screen_ids):
        folder = "prototype" if generation == 0 else "recal"
        for entry in entries:
            icon = aliases.get(entry, entry)
            if not (resources / "gui" / folder / (icon + ".png")).is_file():
                raise SystemExit("Missing selector icon: " + str(generation) + "/" + entry)
    generated = project / "src/main/resources/assets/injogavel/textures/entity/omnitrix"
    missing_generated = [entry for entry in declared if not (generated / (entry + ".png")).is_file()]
    if missing_generated:
        raise SystemExit("Missing generated body textures: " + json.dumps(missing_generated))

    portraits = sorted(p.stem for p in (resources / "gui/completedomnitrix").glob("*.png")
                       if p.stem not in CONTROL_ICONS)
    if len(portraits) != 66:
        raise SystemExit("Expected 66 original portrait entries, found " + str(len(portraits)))

    base_forms = sorted({entry for entry in declared if not entry.startswith("ultimate_")})
    ultimate_forms = sorted({entry for entry in declared if entry.startswith("ultimate_")})
    missing_base = sorted(set(portraits) - set(base_forms))
    catalog_match = re.search(r"CATALOG_ONLY_IDS\s*=\s*\{(.*?)\};", screen, re.S)
    if not catalog_match:
        raise SystemExit("The full DNA portrait catalog is not declared in OmnitrixDnaScreen.")
    catalog_only = re.findall(r'"([^"]+)"', catalog_match.group(1))
    if len(catalog_only) != len(set(catalog_only)):
        raise SystemExit("Duplicate entries exist in CATALOG_ONLY_IDS.")
    if sorted(catalog_only) != missing_base:
        raise SystemExit("The full DNA catalog does not exactly cover the portraits without playable forms.")
    if 'locked ? "completedomnitrix"' not in screen:
        raise SystemExit("Locked catalogue portraits are not using the original Completed Omnitrix artwork.")
    for portrait in catalog_only:
        if not (resources / "gui/completedomnitrix" / (portrait + ".png")).is_file():
            raise SystemExit("Missing locked-catalogue portrait: " + portrait)
    texture_issues = []
    body_textures = resources / "models/ben"
    for portrait in portraits:
        candidates = TEXTURE_CANDIDATES.get(portrait, [portrait])
        if not any((body_textures / (candidate + ".png")).is_file() for candidate in candidates):
            texture_issues.append({"portrait": portrait, "candidates": candidates})


    special_handler = (java / "OmnitrixSpecialAbilityHandler.java").read_text(encoding="utf-8")
    guard_body = method_body(handler, "private static boolean hasGameplayProfile(String id)")
    apply_body = method_body(handler, "private static void apply(ServerPlayerEntity player, Form form)")
    special_body = method_body(special_handler, "public static void activate(ServerPlayerEntity player)")

    guard_ids = switch_case_ids(guard_body)
    apply_ids = switch_case_ids(apply_body)
    special_ids = switch_case_ids(special_body)
    missing_guard = sorted(declared_set - guard_ids)
    missing_apply = sorted(declared_set - apply_ids)
    missing_special = sorted(declared_set - special_ids)
    if missing_guard or missing_apply or missing_special:
        raise SystemExit(
            "Omnitrix profiles lack explicit gameplay mappings: " +
            json.dumps({
                "profile_guard": missing_guard,
                "transformation_effects": missing_apply,
                "signature_ability": missing_special
            }, ensure_ascii=False)
        )

    apply_default = default_tail(apply_body, "switch (form.id)")
    if re.search(r"\beffect\s*\(", apply_default):
        raise SystemExit("Generic fallback effects are forbidden in OmnitrixHandler.apply().")
    special_default = default_tail(special_body, "switch (form)")
    if re.search(r"\b(?:buff|dash|growPlants)\s*\(", special_default) or "return;" not in special_default:
        raise SystemExit("Missing signature powers must stop safely; generic fallback powers are forbidden.")

    flight_body = method_body(handler, "private static boolean hasFlight(String id)")
    flight_ids = switch_case_ids(flight_body)
    required_flight = {
        "ectonurite", "lepidopterran", "necrofriggian", "aerophibian",
        "ultimate_necrofriggian", "ultimate_ectonurite"
    }
    missing_flight = sorted(required_flight - flight_ids)
    revert_body = method_body(handler, "private static void revert(ServerPlayerEntity player, String message)")
    if missing_flight or "restoreFlightState(player, data);" not in revert_body:
        raise SystemExit(
            "Omnitrix flight profiles or flight-state restoration are incomplete: " +
            json.dumps({"missing_flight_profiles": missing_flight}, ensure_ascii=False)
        )

    power_audit = {
        "registered_profiles": len(declared_set),
        "profiles_with_explicit_gameplay_guard": len(declared_set - set(missing_guard)),
        "profiles_with_explicit_transformation_effect_cases": len(declared_set - set(missing_apply)),
        "profiles_with_explicit_signature_power_cases": len(declared_set - set(missing_special)),
        "generic_fallback_effects_disabled": True,
        "generic_fallback_signature_powers_disabled": True,
        "true_flight_profiles": len(required_flight) - len(missing_flight),
        "flight_state_restored_on_revert": True,
        "note": "Static Java source coverage only; does not prove that effects are unique, balanced, animated, or visually tested in Minecraft."
    }

    report = {
        "source": "Matterfall's Ben 10 Addon asset snapshot 1.5.42",
        "source_minecraft": "1.12.2",
        "target_minecraft": "1.16.5 Forge 36.2.42",
        "alien_portrait_entry_count": len(portraits),
        "alien_portrait_ids": portraits,
        "selectable_base_form_count": len(base_forms),
        "selectable_base_form_ids": base_forms,
        "portrait_entries_without_playable_base_form_count": len(missing_base),
        "portrait_entries_without_playable_base_form_ids": missing_base,
        "catalogue_only_portrait_entries_visible_in_ultimatrix_count": len(catalog_only),
        "catalogue_only_portrait_entries_visible_in_ultimatrix_ids": catalog_only,
        "registered_ultimate_profile_count": len(ultimate_forms),
        "registered_ultimate_profile_ids": ultimate_forms,
        "profile_power_audit": power_audit,
        "dna_options_by_controller": [len(entries) for entries in screen_ids],
        "original_portrait_entries_without_body_texture_count": len(texture_issues),
        "original_portrait_entries_without_body_texture": texture_issues,
        "notes": [
            "The 66 portrait entries can include alternate forms or variants; they are not asserted to be 66 distinct species.",
            "There are 20 selectable base forms and 10 registered Ultimate profile IDs in the current source.",
            "All 66 original Completed Omnitrix portrait entries are now displayed in the Ultimatrix screen; 46 without a playable 1.16.5 profile are visibly locked and cannot be selected.",
            "A selector entry alone does not count as complete: original 3D rig, animations, passive powers and signature abilities must also be ported and tested.",
            "The current alien renderer uses PlayerModel with added cuboid anatomy; it is not a set of complete original alien rigs.",
            "The current code reuses player walk/run animation and adds procedural idle/wing motion; complete per-alien flight and transformation rigs remain open.",
            "The 284 original power-definition JSON files are not included in this expanded source snapshot; only their inventory/count metadata is present."
        ]
    }
    out = project / "migration"
    out.mkdir(parents=True, exist_ok=True)
    (out / "alien_catalog_audit.json").write_text(
        json.dumps(report, ensure_ascii=False, indent=2) + "\n", encoding="utf-8")

    lines = [
        "# Auditoria do catálogo de aliens — Matterfall's Ben 10 Addon 1.5.42",
        "",
        "> Inventário dos recursos que estão no snapshot atual; não representa conclusão do porte.",
        "",
        "- Entradas de retrato no Completed Omnitrix: **{}**.".format(len(portraits)),
        "- Formas-base selecionáveis hoje: **{}**.".format(len(base_forms)),
        "- Entradas de retrato sem perfil-base selecionável: **{}**.".format(len(missing_base)),
        "- Retratos adicionais visíveis no catálogo do Ultimatrix, bloqueados até o porte: **{}**.".format(len(catalog_only)),
        "- IDs de perfis Ultimate registrados: **{}**.".format(len(ultimate_forms)),
        "- Perfis com mapeamento explícito de transformação/efeito/poder especial: **{}/{}/{} de {}**.".format(power_audit["profiles_with_explicit_gameplay_guard"], power_audit["profiles_with_explicit_transformation_effect_cases"], power_audit["profiles_with_explicit_signature_power_cases"], power_audit["registered_profiles"]),
        "- Poderes genéricos de reserva: **desativados e validados pelo auditor**.",
        "- Opções por controlador: **{}**.".format(", ".join(map(str, (len(x) for x in screen_ids)))),
        "- Retratos com textura corporal correspondente: **{}/{}**.".format(len(portraits) - len(texture_issues), len(portraits)),
        "",
        "## Entradas ainda sem perfil-base selecionável",
        ""
    ]
    lines.extend("- {}".format(entry) for entry in missing_base)
    lines += ["", "## Retratos sem textura corporal correspondente", ""]
    if texture_issues:
        lines.extend("- {} — candidatos: {}".format(item["portrait"], ", ".join(item["candidates"]))
                     for item in texture_issues)
    else:
        lines.append("Nenhum dos 66 retratos ficou sem correspondência de textura corporal no snapshot.")
    lines += ["", "## Limites confirmados no código atual", ""]
    lines.extend("- " + note for note in report["notes"])
    lines.append("")
    (out / "ALIEN_CATALOG_AUDIT_PTBR.md").write_text("\n".join(lines), encoding="utf-8")
    print(json.dumps({
        "portrait_entries": len(portraits),
        "playable_base_forms": len(base_forms),
        "portrait_entries_without_base_profile": len(missing_base),
        "ultimate_profiles": len(ultimate_forms),
        "texture_misses": len(texture_issues),
        "selector_sizes": [len(entries) for entries in screen_ids],
        "catalog_only_portraits": len(catalog_only),
        "power_profile_audit": power_audit
    }, ensure_ascii=False))

if __name__ == "__main__":
    if len(sys.argv) != 2:
        raise SystemExit("Usage: audit_omnitrix_catalog.py <expanded-project-dir>")
    main(Path(sys.argv[1]))
