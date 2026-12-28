#!/usr/bin/env python3
"""Validate original per-piece armor flags and every referenced texture."""
import json
import pathlib
import sys

EXPECTED = {
    "parts": 1463,
    "openable": 132,
    "glow": 360,
    "explicit_scale": 400,
    "open_textures": 138,
    "glow_textures": 362,
    "glow_open_textures": 92,
}

def main(project):
    root = pathlib.Path(project).resolve()
    metadata_path = root / "src/main/resources/data/injogavel/armor_part_metadata.json"
    if not metadata_path.is_file():
        raise SystemExit("Original armor metadata file is missing.")
    data = json.loads(metadata_path.read_text(encoding="utf-8"))
    parts = data.get("parts", {})
    counts = {
        "parts": len(parts),
        "openable": sum(bool(p.get("openable")) for p in parts.values()),
        "glow": sum(bool(p.get("glow")) for p in parts.values()),
        "explicit_scale": sum(p.get("armor_model_scale") is not None for p in parts.values()),
        "open_textures": sum(bool(p.get("open_texture")) for p in parts.values()),
        "glow_textures": sum(bool(p.get("glow_texture")) for p in parts.values()),
        "glow_open_textures": sum(bool(p.get("glow_open_texture")) for p in parts.values()),
    }
    for key, expected in EXPECTED.items():
        if counts[key] != expected:
            raise SystemExit("Armor metadata count mismatch for {}: expected {}, found {}".format(
                key, expected, counts[key]))

    texture_refs = set()
    for legacy_id, part in parts.items():
        if "|" not in legacy_id:
            raise SystemExit("Invalid suit/part key: " + legacy_id)
        scale = part.get("armor_model_scale")
        if scale is not None and (float(scale) < 0.0 or float(scale) > 4.0):
            raise SystemExit("Out-of-range model scale for " + legacy_id)
        for field in ("normal_texture", "open_texture", "glow_texture", "glow_open_texture"):
            ref = part.get(field)
            if ref:
                texture_refs.add(ref)

    missing = []
    for ref in sorted(texture_refs):
        if ":" not in ref:
            missing.append(ref)
            continue
        namespace, texture_path = ref.split(":", 1)
        path = root / "src/main/resources/assets" / namespace / (texture_path + ".png")
        if not path.is_file():
            missing.append(ref)
    if missing:
        raise SystemExit("Missing original armor texture variants: " + json.dumps(missing[:50], ensure_ascii=False))

    print(json.dumps({
        "armor_parts": counts["parts"],
        "openable_parts": counts["openable"],
        "glowing_parts": counts["glow"],
        "explicit_model_scales": counts["explicit_scale"],
        "unique_referenced_textures": len(texture_refs),
        "missing_texture_variants": 0
    }, ensure_ascii=False))

if __name__ == "__main__":
    if len(sys.argv) != 2:
        raise SystemExit("Usage: validate_armor_part_metadata.py <project-dir>")
    main(sys.argv[1])
