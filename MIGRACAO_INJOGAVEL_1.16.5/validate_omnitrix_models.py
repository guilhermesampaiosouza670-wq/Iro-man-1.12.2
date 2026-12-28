#!/usr/bin/env python3
"""Verify that the three original Omnitrix controllers are real item geometries."""
import json
import pathlib
import sys

EXPECTED = {
    "prototype_omnitrix": 60,
    "recalibrated_omnitrix": 52,
    "ultimatrix_controller": 54,
}

def main(project):
    root = pathlib.Path(project).resolve()
    model_dir = root / "src/main/resources/assets/injogavel/models/item"
    assets = root / "src/main/resources/assets"
    report = {}
    for model_name, expected_elements in EXPECTED.items():
        path = model_dir / (model_name + ".json")
        if not path.is_file():
            raise SystemExit("Missing original Omnitrix 3D model: " + model_name)
        model = json.loads(path.read_text(encoding="utf-8"))
        elements = model.get("elements", [])
        if len(elements) != expected_elements:
            raise SystemExit("{}: expected {} geometry elements, found {}".format(
                model_name, expected_elements, len(elements)))
        textures = model.get("textures", {})
        for value in textures.values():
            if not isinstance(value, str) or ":" not in value or value.startswith("#"):
                continue
            namespace, texture_path = value.split(":", 1)
            resolved = assets / namespace / "textures" / (texture_path + ".png")
            if not resolved.is_file():
                raise SystemExit("Missing original model texture for {}: {}".format(
                    model_name, value))
        for element in elements:
            if not {"from", "to", "faces"}.issubset(element):
                raise SystemExit("Invalid cuboid geometry in " + model_name)
        report[model_name] = len(elements)
    print(json.dumps({
        "original_omnitrix_3d_models": len(report),
        "geometry_elements": report,
        "all_referenced_textures_present": True
    }, ensure_ascii=False))

if __name__ == "__main__":
    if len(sys.argv) != 2:
        raise SystemExit("Usage: validate_omnitrix_models.py <project-dir>")
    main(sys.argv[1])
