"""
Ultimate Compression — Resource Checker
=======================================
Compares what the generated models REFERENCE against what is on disk.

  1. Textures referenced by a model but missing  -> magenta/black in game
  2. Textures on disk that no model references   -> stale leftovers
  3. Models referenced by a blockstate but missing
  4. Recipes referencing a uc: item/block that no longer exists

Run from the project root (same place as generate_data.py).
    python check_textures.py
"""

import json
from pathlib import Path

MOD_ID = "uc"


def find_resource_path() -> Path:
    here = Path(__file__).parent
    for folder in [here, here.parent, here.parent.parent]:
        c = folder / "src" / "main" / "resources"
        if c.exists():
            return c
    raise FileNotFoundError("Could not find src/main/resources")


def texture_refs(model: dict):
    for v in model.get("textures", {}).values():
        if isinstance(v, str) and v.startswith(f"{MOD_ID}:"):
            yield v.split("/")[-1]


def main():
    res = find_resource_path()
    models_dir = res / "assets" / MOD_ID / "models" / "block"
    tex_dir    = res / "assets" / MOD_ID / "textures" / "block"
    bs_dir     = res / "assets" / MOD_ID / "blockstates"
    recipe_dir = res / "data" / MOD_ID / "recipe"

    on_disk = {p.stem for p in tex_dir.glob("*.png")} if tex_dir.exists() else set()

    referenced, bad_json = set(), []
    for p in models_dir.glob("*.json"):
        try:
            referenced |= set(texture_refs(json.loads(p.read_text(encoding="utf-8"))))
        except Exception as e:
            bad_json.append((p.name, e))

    model_names = {p.stem for p in models_dir.glob("*.json")}
    bs_missing_model = []
    for p in bs_dir.glob("*.json"):
        try:
            d = json.loads(p.read_text(encoding="utf-8"))
        except Exception as e:
            bad_json.append((p.name, e)); continue
        for variant in d.get("variants", {}).values():
            entries = variant if isinstance(variant, list) else [variant]
            for v in entries:
                m = v.get("model", "")
                if m.startswith(f"{MOD_ID}:block/") and m.split("/")[-1] not in model_names:
                    bs_missing_model.append((p.name, m))

    # recipes pointing at uc ids that no block/item model exists for
    item_models = {p.stem for p in (res / "assets" / MOD_ID / "models" / "item").glob("*.json")}
    known = model_names | item_models
    stale_recipes = []
    for p in recipe_dir.glob("*.json"):
        txt = p.read_text(encoding="utf-8")
        try:
            d = json.loads(txt)
        except Exception as e:
            bad_json.append((p.name, e)); continue
        ids = set()
        def walk(o):
            if isinstance(o, dict):
                for k, v in o.items():
                    if k in ("item", "id") and isinstance(v, str) and v.startswith(f"{MOD_ID}:"):
                        ids.add(v.split(":", 1)[1])
                    else:
                        walk(v)
            elif isinstance(o, list):
                for v in o: walk(v)
        walk(d)
        unknown = {i for i in ids if i not in known and i != "compression_catalyst"}
        if unknown:
            stale_recipes.append((p.name, sorted(unknown)))

    print("=" * 62)
    print("  Ultimate Compression -- Resource Checker")
    print("=" * 62)
    print(f"  models: {len(model_names)}   textures on disk: {len(on_disk)}")

    missing = sorted(referenced - on_disk)
    print(f"\n  [1] MISSING TEXTURES (magenta in game): {len(missing)}")
    for x in missing: print(f"        {x}.png")

    orphans = sorted(on_disk - referenced)
    print(f"\n  [2] STALE TEXTURES (nothing references them): {len(orphans)}")
    for x in orphans: print(f"        {x}.png")

    print(f"\n  [3] BLOCKSTATES POINTING AT A MISSING MODEL: {len(bs_missing_model)}")
    for f, m in bs_missing_model: print(f"        {f} -> {m}")

    print(f"\n  [4] RECIPES REFERENCING UNKNOWN uc IDS: {len(stale_recipes)}")
    for f, ids in stale_recipes: print(f"        {f}: {', '.join(ids)}")

    if bad_json:
        print(f"\n  [!] FILES THAT DO NOT PARSE: {len(bad_json)}")
        for f, e in bad_json: print(f"        {f}: {e}")

    print("\n" + "=" * 62)


if __name__ == "__main__":
    main()