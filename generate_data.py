"""
Ultimate Compression — Data Generator
======================================
Generates everything the mod needs except textures.

  1. Blockstate JSONs
  2. Block model JSONs
  3. Block item model JSONs
  4. Standalone item model JSONs
  5. Recipe JSONs (blocks + items)
  6. Loot table JSONs
  7. Language file
  8. Block tags (additive — never removes manually added entries)

Recipe conflict note:
  Some items (iron ingot, diamond etc.) already have vanilla 9x3x3 recipes.
  These use an 8-around-1 pattern with a UC Compressor item in the center.
  Non-conflicting items use the standard 9x3x3 pattern.
  The compressor item itself is crafted from iron + redstone.

No external dependencies — uses only Python standard library.

Usage:
    python generate_data.py
"""

import json
from pathlib import Path

# =============================================================================
# MINECRAFT VERSION — the only line that differs between project folders.
#
# The rest of this script is identical everywhere: the version decides which
# materials exist and which JSON format is written. To move to a new version,
# copy this file over and change this line.
# =============================================================================

MC_VERSION = "1.21.10"

MC = tuple(int(part) for part in MC_VERSION.split("."))

RECIPE_ITEM_OBJECTS = MC < (1, 21, 2)    # ingredients as {"item": id} instead of "id"
CLIENT_ITEM_JSONS   = MC >= (1, 21, 4)   # assets/<mod>/items/*.json exist
HAS_CUTOUT_MIPPED   = MC < (1, 21, 11)   # removed in 1.21.11, plain cutout replaces it
HAS_RENDER_TYPE     = MC < (26, 1)       # 26.1+ picks the layer from the texture itself
NEW_LOOT_FORMAT     = MC >= (26, 3)      # "condition"/"type" instead of "conditions"/"condition"

# =============================================================================
# CONFIGURATION
# =============================================================================

MOD_ID        = "uc"
TIER_PREFIXES = ["compressed", "double_compressed"]
TIER_LABELS   = ["Compressed", "Double Compressed"]

TAB_DISPLAY_NAME = "Ultimate Compression"

STANDARD_MATERIALS = [
    # Vanilla blocks
    "stone", "cobblestone", "dirt", "grass_block", "sand", "gravel",
    "netherrack", "soul_sand", "soul_soil", "blackstone", "deepslate",
    "calcite", "tuff", "obsidian", "basalt", "glowstone", "magma_block", 
    # Stone variants
    "andesite", "diorite", "granite", "cobbled_deepslate",
    # Ore blocks
    "iron_block", "gold_block", "diamond_block", "emerald_block",
    "lapis_block", "redstone_block", "coal_block", "copper_block",
    "netherite_block", "amethyst_block", "raw_iron_block", "raw_gold_block",
    "raw_copper_block",
    # Planks
    "oak_planks", "spruce_planks", "birch_planks", "jungle_planks",
    "acacia_planks", "dark_oak_planks", "mangrove_planks", "cherry_planks",
    "crimson_planks", "warped_planks",
    # Wool
    "black_wool", "white_wool", "red_wool", "green_wool", "blue_wool",
    "yellow_wool", "purple_wool", "orange_wool", "cyan_wool",
    "light_gray_wool", "gray_wool", "pink_wool", "magenta_wool",
    "brown_wool", "light_blue_wool", "lime_wool",
    # Concrete powder
    "black_concrete_powder", "white_concrete_powder", "red_concrete_powder",
    "green_concrete_powder", "blue_concrete_powder", "yellow_concrete_powder",
    "purple_concrete_powder", "orange_concrete_powder", "cyan_concrete_powder",
    "light_gray_concrete_powder", "gray_concrete_powder", "pink_concrete_powder",
    "magenta_concrete_powder", "brown_concrete_powder", "light_blue_concrete_powder",
    "lime_concrete_powder",
    # Concrete
    "black_concrete", "white_concrete", "red_concrete", "green_concrete",
    "blue_concrete", "yellow_concrete", "purple_concrete", "orange_concrete",
    "cyan_concrete", "light_gray_concrete", "gray_concrete", "pink_concrete",
    "magenta_concrete", "brown_concrete", "light_blue_concrete", "lime_concrete",
    # Misc
    "red_sand",
    # Natural blocks
    "sandstone", "red_sandstone", "ice", "packed_ice", "blue_ice", "clay", 
    "snow_block", "moss_block", "end_stone",
    # Processed Stone
    "smooth_stone", "stone_bricks", "mossy_stone_bricks", "cracked_stone_bricks", 
    "chiseled_stone_bricks", "mossy_cobblestone", "polished_andesite", "polished_diorite", 
    "polished_granite", "polished_deepslate", "deepslate_bricks", "deepslate_tiles", 
    "chiseled_deepslate", "polished_tuff", "tuff_bricks", "polished_blackstone", 
    "polished_blackstone_bricks", "gilded_blackstone", "smooth_basalt", "polished_basalt",
    # Oxidized Copper Blocks
    "exposed_copper", "weathered_copper", "oxidized_copper", "cut_copper", "exposed_cut_copper", 
    "weathered_cut_copper", "oxidized_cut_copper", 
    # Processed Nether Blocks
    "nether_bricks", "red_nether_bricks", "nether_wart_block", "warped_wart_block", "shroomlight", 
    "crying_obsidian", "bone_block", "smooth_quartz", "quartz_bricks", 
    # (Processed) End Blocks
    "purpur_block", "end_stone_bricks",
    # Dirt Family
    "coarse_dirt", "rooted_dirt", "mud", "packed_mud", "mud_bricks", 
    "dripstone_block", "sculk",
    # Misc Blocks
    "sponge", "honeycomb_block", "slime_block", 
    "prismarine", "prismarine_bricks", "dark_prismarine", "sea_lantern", "bamboo_mosaic",
]

TOP_BOTTOM_MATERIALS = [
    "sandstone", "red_sandstone", "podzol", "mycelium", "grass_block", "dried_kelp_block", 
    "honey_block", "quartz_block", "chiseled_tuff", "chiseled_quartz_block",
]

LOG_MATERIALS = [
    "oak_log", "spruce_log", "birch_log", "jungle_log", "acacia_log",
    "dark_oak_log", "mangrove_log", "cherry_log", "bamboo_block", 
    "crimson_stem", "warped_stem", "basalt", "polished_basalt", "bone_block",
    "hay_block", "purpur_pillar", "pearlescent_froglight", "verdant_froglight",
    "ochre_froglight",
]

GLASS_MATERIALS = {
    "glass", "tinted_glass",
    "white_stained_glass", "orange_stained_glass", "magenta_stained_glass",
    "light_blue_stained_glass", "yellow_stained_glass", "lime_stained_glass",
    "pink_stained_glass", "gray_stained_glass", "light_gray_stained_glass",
    "cyan_stained_glass", "purple_stained_glass", "blue_stained_glass",
    "brown_stained_glass", "green_stained_glass", "red_stained_glass",
    "black_stained_glass",
}

LEAVES_MATERIALS = {
    "oak_leaves", "spruce_leaves", "birch_leaves", "jungle_leaves",
    "acacia_leaves", "dark_oak_leaves", "mangrove_leaves", "cherry_leaves",
    "azalea_leaves", "flowering_azalea_leaves",
}

TERRACOTTA_MATERIALS = {
    "terracotta",
    "white_terracotta", "orange_terracotta", "magenta_terracotta",
    "light_blue_terracotta", "yellow_terracotta", "lime_terracotta",
    "pink_terracotta", "gray_terracotta", "light_gray_terracotta",
    "cyan_terracotta", "purple_terracotta", "blue_terracotta",
    "brown_terracotta", "green_terracotta", "red_terracotta",
    "black_terracotta",
}

# -------------------------------------------------------------------------
# Blocks added by newer Minecraft versions.
# -------------------------------------------------------------------------
if MC >= (1, 21, 4):
    STANDARD_MATERIALS += [
        "pale_moss_block", "pale_oak_planks",
        "resin_block", "resin_bricks", "chiseled_resin_bricks",
    ]
    LOG_MATERIALS    += ["pale_oak_log"]
    LEAVES_MATERIALS |= {"pale_oak_leaves"}

if MC >= (26, 2):
    STANDARD_MATERIALS += [
        "cinnabar", "polished_cinnabar", "cinnabar_bricks", "chiseled_cinnabar",
        "sulfur", "potent_sulfur", "polished_sulfur", "sulfur_bricks", "chiseled_sulfur",
    ]

if MC >= (26, 3):
    STANDARD_MATERIALS += ["poplar_planks"]
    LOG_MATERIALS      += ["poplar_log"]
    LEAVES_MATERIALS   |= {"yellow_poplar_leaves", "red_poplar_leaves", "orange_poplar_leaves"}

if MC >= (26, 4):
    STANDARD_MATERIALS += [
        "polished_calcite", "polished_calcite_bricks",
        "packed_ice_bricks", "chiseled_packed_ice", "snow_bricks",
    ]
    LOG_MATERIALS += ["calcite_pillar"]

MODEL_PARENTS = {m: "minecraft:block/leaves" for m in LEAVES_MATERIALS}

# Custom Block Models
def _box(frm, to, faces):
    return {"from": frm, "to": to, "faces": faces}


def model_dried_kelp(name, tier_index):
    """Mirrored UV on south/east so the ribbon wraps symmetrically."""
    side = f"{MOD_ID}:block/{name}"
    top  = f"{MOD_ID}:block/{name}_top"
    return {
        "parent": "minecraft:block/block",
        "textures": {"particle": side, "down": top, "up": top,
                     "north": side, "south": side, "east": side, "west": side},
        "elements": [_box([0, 0, 0], [16, 16, 16], {
            "down":  {"texture": "#down",  "cullface": "down"},
            "up":    {"texture": "#up",    "cullface": "up"},
            "north": {"texture": "#north", "cullface": "north"},
            "south": {"uv": [16, 0, 0, 16], "texture": "#south", "cullface": "south"},
            "west":  {"texture": "#west",  "cullface": "west"},
            "east":  {"uv": [16, 0, 0, 16], "texture": "#east",  "cullface": "east"},
        })]
    }


def model_grass(name, tier_index):
    """Tinted top + tinted side overlay, dirt bottom — as vanilla grass."""
    side    = f"{MOD_ID}:block/{name}"
    top     = f"{MOD_ID}:block/{name}_top"
    overlay = f"{MOD_ID}:block/{name}_overlay"
    bottom  = f"{MOD_ID}:block/{registry_name('dirt', tier_index)}"
    return {
        "parent": "minecraft:block/block",
        "textures": {"particle": bottom, "bottom": bottom,
                     "top": top, "side": side, "overlay": overlay},
        "elements": [
            _box([0, 0, 0], [16, 16, 16], {
                "down":  {"texture": "#bottom", "cullface": "down"},
                "up":    {"texture": "#top", "cullface": "up", "tintindex": 0},
                "north": {"texture": "#side", "cullface": "north"},
                "south": {"texture": "#side", "cullface": "south"},
                "west":  {"texture": "#side", "cullface": "west"},
                "east":  {"texture": "#side", "cullface": "east"},
            }),
            _box([0, 0, 0], [16, 16, 16], {
                d: {"texture": "#overlay", "tintindex": 0, "cullface": d}
                for d in ("north", "south", "west", "east")
            }),
        ]
    }


def model_slime(name, tier_index):
    """Inner cube inside a translucent shell — the vanilla slime look."""
    tex = f"{MOD_ID}:block/{name}"
    inner = {d: {"uv": [3, 3, 13, 13], "texture": "#texture"}
             for d in ("down", "up", "north", "south", "west", "east")}
    outer = {d: {"uv": [0, 0, 16, 16], "texture": "#texture", "cullface": d}
             for d in ("down", "up", "north", "south", "west", "east")}
    return {
        "parent": "minecraft:block/block",
        "textures": {"particle": tex, "texture": tex},
        "elements": [_box([3, 3, 3], [13, 13, 13], inner),
                     _box([0, 0, 0], [16, 16, 16], outer)]
    }


def model_honey(name, tier_index):
    """Translucent outer shell with an inset core, as vanilla honey."""
    side   = f"{MOD_ID}:block/{name}"
    top    = f"{MOD_ID}:block/{name}_top"
    bottom = f"{MOD_ID}:block/{name}_bottom"
    return {
        "parent": "minecraft:block/block",
        "textures": {"particle": top, "down": bottom, "up": top, "side": side},
        "elements": [
            _box([0, 0, 0], [16, 16, 16], {
                d: {"texture": "#down", "cullface": d}
                for d in ("down", "up", "north", "south", "west", "east")
            }),
            _box([1, 1, 1], [15, 15, 15], {
                "down":  {"uv": [1, 1, 15, 15], "texture": "#down"},
                "up":    {"uv": [1, 1, 15, 15], "texture": "#up"},
                "north": {"uv": [1, 1, 15, 15], "texture": "#side"},
                "south": {"uv": [1, 1, 15, 15], "texture": "#side"},
                "west":  {"uv": [1, 1, 15, 15], "texture": "#side"},
                "east":  {"uv": [1, 1, 15, 15], "texture": "#side"},
            }),
        ]
    }

CUSTOM_MODELS = {
    "dried_kelp_block": model_dried_kelp,
    "grass_block":      model_grass,
    "slime_block":      model_slime,
    "honey_block":      model_honey,
}

RENDER_TYPES = {
    "glass":        "minecraft:cutout",
    "tinted_glass": "minecraft:translucent",
}

for _c in ["white", "orange", "magenta", "light_blue", "yellow", "lime",
           "pink", "gray", "light_gray", "cyan", "purple", "blue",
           "brown", "green", "red", "black"]:
    RENDER_TYPES[f"{_c}_stained_glass"] = "minecraft:translucent"
for _m in LEAVES_MATERIALS:
    RENDER_TYPES[_m] = "minecraft:cutout_mipped"

RENDER_TYPES["slime_block"] = "minecraft:translucent"
RENDER_TYPES["honey_block"] = "minecraft:translucent"
RENDER_TYPES["grass_block"] = "minecraft:cutout_mipped"

if not HAS_CUTOUT_MIPPED:
    RENDER_TYPES = {m: t.replace("cutout_mipped", "cutout") for m, t in RENDER_TYPES.items()}
if not HAS_RENDER_TYPE:
    RENDER_TYPES = {}

# 26.1+: vanilla marks clear and stained glass as translucent on the texture.
# Tinted glass is detected automatically and has no flag.
FORCE_TRANSLUCENT = GLASS_MATERIALS - {"tinted_glass"} if not HAS_RENDER_TYPE else set()

# -------------------------------------------------------------------------
# Inventory tints (1.21.4+), same values as the vanilla items/*.json files.
# Leaves that are not listed (cherry, azalea, pale oak, poplar) have coloured
# textures already and must not get a tint.
# Placed blocks are tinted by UCClientSetup, not here.
# -------------------------------------------------------------------------
ITEM_TINTS = {
    "oak_leaves":      {"type": "minecraft:constant", "value": -12012264},
    "jungle_leaves":   {"type": "minecraft:constant", "value": -12012264},
    "acacia_leaves":   {"type": "minecraft:constant", "value": -12012264},
    "dark_oak_leaves": {"type": "minecraft:constant", "value": -12012264},
    "birch_leaves":    {"type": "minecraft:constant", "value": -8345771},
    "spruce_leaves":   {"type": "minecraft:constant", "value": -10380959},
    "mangrove_leaves": {"type": "minecraft:constant", "value": -7158200},
    "grass_block":     {"type": "minecraft:grass", "downfall": 1.0, "temperature": 0.5},
}

STANDARD_MATERIALS += (sorted(GLASS_MATERIALS) + sorted(LEAVES_MATERIALS) + sorted(TERRACOTTA_MATERIALS))
ALL_MATERIALS = STANDARD_MATERIALS + TOP_BOTTOM_MATERIALS + LOG_MATERIALS

# -------------------------------------------------------------------------
# Items that already have a vanilla 9-in-3x3 recipe.
# -------------------------------------------------------------------------
VANILLA_CONFLICTS = {
    "iron_ingot", "gold_ingot", "copper_ingot", "diamond", "emerald",
    "lapis_lazuli", "redstone", "coal", "netherite_ingot",
    "iron_nugget", "gold_nugget", "quartz", "bone", "string",
    "raw_iron", "raw_gold", "raw_copper", "wheat", "slime_ball", 
    "bone_meal", "dried_kelp", "nether_wart", "bamboo", "melon_slice",
}
if MC >= (1, 21, 4):
    VANILLA_CONFLICTS |= {"resin_clump"}
if MC >= (1, 21, 9):
    VANILLA_CONFLICTS |= {"copper_nugget"}

# -------------------------------------------------------------------------
# Blocks that already have a vanilla 9-in-3x3 recipe.
# These use the 8-around-catalyst pattern to avoid conflicts.
# -------------------------------------------------------------------------
BLOCK_VANILLA_CONFLICTS = {
    "ice", "packed_ice"
}
if MC >= (26, 2):
    BLOCK_VANILLA_CONFLICTS |= {"sulfur"}


COMPRESSED_ITEMS = [
    { "name": "compressed_raw_iron",        "base": "raw_iron",        "burn": 0 },
    { "name": "compressed_raw_gold",        "base": "raw_gold",        "burn": 0 },
    { "name": "compressed_raw_copper",      "base": "raw_copper",      "burn": 0 },
    { "name": "compressed_iron_ingot",      "base": "iron_ingot",      "burn": 0 },
    { "name": "compressed_gold_ingot",      "base": "gold_ingot",      "burn": 0 },
    { "name": "compressed_copper_ingot",    "base": "copper_ingot",    "burn": 0 },
    { "name": "compressed_netherite_ingot", "base": "netherite_ingot", "burn": 0 },
    { "name": "compressed_diamond",         "base": "diamond",         "burn": 0 },
    { "name": "compressed_emerald",         "base": "emerald",         "burn": 0 },
    { "name": "compressed_amethyst_shard",  "base": "amethyst_shard",  "burn": 0 },
    { "name": "compressed_quartz",          "base": "quartz",          "burn": 0 },
    { "name": "compressed_lapis",           "base": "lapis_lazuli",    "burn": 0 },
    { "name": "compressed_redstone",        "base": "redstone",        "burn": 0 },
    { "name": "compressed_flint",           "base": "flint",           "burn": 0 },
    { "name": "compressed_stick",           "base": "stick",           "burn": 0 },
    { "name": "compressed_leather",         "base": "leather",         "burn": 0 },
    { "name": "compressed_bone",            "base": "bone",            "burn": 0 },
    { "name": "compressed_string",          "base": "string",          "burn": 0 },
    { "name": "compressed_feather",         "base": "feather",         "burn": 0 },
    { "name": "compressed_iron_nugget",     "base": "iron_nugget",     "burn": 0 },
    { "name": "compressed_gold_nugget",     "base": "gold_nugget",     "burn": 0 },
    { "name": "compressed_coal",            "base": "coal",            "burn": 14400 },
    { "name": "compressed_blaze_rod",       "base": "blaze_rod",       "burn": 11200 },
    { "name": "compressed_charcoal",        "base": "charcoal",        "burn": 14400 },
    { "name": "compressed_gunpowder",       "base": "gunpowder",       "burn": 0 },
    { "name": "compressed_rotten_flesh",    "base": "rotten_flesh",    "burn": 0 },
    { "name": "compressed_arrow",           "base": "arrow",           "burn": 0 },
    { "name": "compressed_bone_meal",       "base": "bone_meal",       "burn": 0 },
    { "name": "compressed_spider_eye",      "base": "spider_eye",      "burn": 0 },
    { "name": "compressed_ender_pearl",     "base": "ender_pearl",     "burn": 0 },
    { "name": "compressed_blaze_powder",    "base": "blaze_powder",    "burn": 0 },
    { "name": "compressed_slime_ball",      "base": "slime_ball",      "burn": 0 },
    { "name": "compressed_phantom_membrane","base": "phantom_membrane", "burn": 0 },
    { "name": "compressed_ghast_tear",      "base": "ghast_tear",      "burn": 0 },
    { "name": "compressed_echo_shard",      "base": "echo_shard",      "burn": 0 },
    { "name": "compressed_shulker_shell",   "base": "shulker_shell",   "burn": 0 },
    { "name": "compressed_breeze_rod",      "base": "breeze_rod",      "burn": 0 },
    { "name": "compressed_netherite_scrap", "base": "netherite_scrap", "burn": 0 },
    { "name": "compressed_paper",           "base": "paper",           "burn": 0 },
    { "name": "compressed_sugar",           "base": "sugar",           "burn": 0 },
    { "name": "compressed_sugar_cane",      "base": "sugar_cane",      "burn": 0 },
    { "name": "compressed_wheat",           "base": "wheat",           "burn": 0 },
    { "name": "compressed_wheat_seeds",     "base": "wheat_seeds",     "burn": 0 },
    { "name": "compressed_carrot",          "base": "carrot",          "burn": 0 },
    { "name": "compressed_potato",          "base": "potato",          "burn": 0 },
    { "name": "compressed_beetroot",        "base": "beetroot",        "burn": 0 },
    { "name": "compressed_melon_slice",     "base": "melon_slice",     "burn": 0 },
    { "name": "compressed_kelp",            "base": "kelp",            "burn": 0 },
    { "name": "compressed_dried_kelp",      "base": "dried_kelp",      "burn": 0 },
    { "name": "compressed_nether_wart",     "base": "nether_wart",     "burn": 0 },
    { "name": "compressed_cocoa_beans",     "base": "cocoa_beans",     "burn": 0 },
    { "name": "compressed_bamboo",          "base": "bamboo",          "burn": 0 },
    { "name": "compressed_sweet_berries",   "base": "sweet_berries",   "burn": 0 },
    { "name": "compressed_glow_berries",    "base": "glow_berries",    "burn": 0 },
    { "name": "compressed_white_dye",       "base": "white_dye",       "burn": 0 },
    { "name": "compressed_light_gray_dye",  "base": "light_gray_dye",  "burn": 0 },
    { "name": "compressed_gray_dye",        "base": "gray_dye",        "burn": 0 },
    { "name": "compressed_black_dye",       "base": "black_dye",       "burn": 0 },
    { "name": "compressed_brown_dye",       "base": "brown_dye",       "burn": 0 },
    { "name": "compressed_red_dye",         "base": "red_dye",         "burn": 0 },
    { "name": "compressed_orange_dye",      "base": "orange_dye",      "burn": 0 },
    { "name": "compressed_yellow_dye",      "base": "yellow_dye",      "burn": 0 },
    { "name": "compressed_lime_dye",        "base": "lime_dye",        "burn": 0 },
    { "name": "compressed_green_dye",       "base": "green_dye",       "burn": 0 },
    { "name": "compressed_cyan_dye",        "base": "cyan_dye",        "burn": 0 },
    { "name": "compressed_light_blue_dye",  "base": "light_blue_dye",  "burn": 0 },
    { "name": "compressed_blue_dye",        "base": "blue_dye",        "burn": 0 },
    { "name": "compressed_purple_dye",      "base": "purple_dye",      "burn": 0 },
    { "name": "compressed_magenta_dye",     "base": "magenta_dye",     "burn": 0 },
    { "name": "compressed_pink_dye",        "base": "pink_dye",        "burn": 0 },
    { "name": "compressed_clay_ball",       "base": "clay_ball",       "burn": 0 },
    { "name": "compressed_brick",           "base": "brick",           "burn": 0 },
    { "name": "compressed_nether_brick",    "base": "nether_brick",    "burn": 0 },
    { "name": "compressed_snowball",        "base": "snowball",        "burn": 0 },
    { "name": "compressed_honeycomb",       "base": "honeycomb",       "burn": 0 },
    { "name": "compressed_rabbit_hide",     "base": "rabbit_hide",     "burn": 0 },
    { "name": "compressed_ink_sac",         "base": "ink_sac",         "burn": 0 },
    { "name": "compressed_glow_ink_sac",    "base": "glow_ink_sac",    "burn": 0 },
    { "name": "compressed_egg",             "base": "egg",             "burn": 0 },
]

# Items added by newer Minecraft versions.
if MC >= (1, 21, 4):
    COMPRESSED_ITEMS += [
        { "name": "compressed_resin_clump",   "base": "resin_clump",   "burn": 0 },
        { "name": "compressed_resin_brick",   "base": "resin_brick",   "burn": 0 },
    ]
if MC >= (1, 21, 5):
    COMPRESSED_ITEMS += [
        { "name": "compressed_blue_egg",      "base": "blue_egg",      "burn": 0 },
        { "name": "compressed_brown_egg",     "base": "brown_egg",     "burn": 0 },
    ]
if MC >= (1, 21, 9):
    COMPRESSED_ITEMS += [
        { "name": "compressed_copper_nugget", "base": "copper_nugget", "burn": 0 },
    ]
if MC >= (26, 4):
    COMPRESSED_ITEMS += [
        { "name": "compressed_ice_ball",      "base": "ice_ball",      "burn": 0 },
    ]

# -------------------------------------------------------------------------
# SMELTING RECIPES — compressed raw ores that can be smelted/blasted
# into their compressed ingot counterpart.
# "input"    : the compressed raw item
# "output"   : the compressed ingot/result
# "xp"       : experience per smelt (vanilla iron/gold = 0.7, copper = 0.7)
# "time"     : smelting time in ticks (furnace default = 200, blast = 100)
# -------------------------------------------------------------------------
SMELTING_RECIPES = [
    { "input": "compressed_raw_iron",   "output": "compressed_iron_ingot",   "xp": 6.3, "time": 200 },
    { "input": "compressed_raw_gold",   "output": "compressed_gold_ingot",   "xp": 6.3, "time": 200 },
    { "input": "compressed_raw_copper", "output": "compressed_copper_ingot", "xp": 6.3, "time": 200 },
    { "input": "compressed_coal_ore",   "output": "compressed_coal",         "xp": 0.9, "time": 200 },
    { "input": "compressed_iron_ore",   "output": "compressed_iron_ingot",   "xp": 0.9, "time": 200 },
    { "input": "compressed_gold_ore",   "output": "compressed_gold_ingot",   "xp": 0.9, "time": 200 },
    { "input": "compressed_copper_ore", "output": "compressed_copper_ingot", "xp": 0.9, "time": 200 },
    { "input": "compressed_diamond_ore", "output": "compressed_diamond",     "xp": 0.9, "time": 200 },
    { "input": "compressed_emerald_ore", "output": "compressed_emerald",     "xp": 0.9, "time": 200 },
    { "input": "compressed_lapis_ore", "output": "compressed_lapis",         "xp": 0.9, "time": 200 },
    { "input": "compressed_redstone_ore", "output": "compressed_redstone",   "xp": 0.9, "time": 200 },
    { "input": "compressed_nether_quartz_ore", "output": "compressed_quartz",     "xp": 0.9, "time": 200 },
    { "input": "compressed_nether_gold_ore", "output": "compressed_gold_ingot",    "xp": 0.9, "time": 200 },

]

LOWERCASE_WORDS = {"a", "an", "the", "of", "in", "on", "at", "and", "or"}

COMPRESSOR_ID = f"{MOD_ID}:compression_catalyst"

# =============================================================================
# TOOL TIER SETS
# A block must be in EXACTLY ONE tier tag — being in multiple causes the
# highest tier to win, making lower tier tools unable to mine it.
# =============================================================================

# Diamond pickaxe minimum
NEEDS_DIAMOND = {
    "obsidian", "netherite_block", "diamond_block", "emerald_block", "crying_obsidian"
}

# Iron pickaxe minimum
NEEDS_IRON = {
    "iron_block", "gold_block", "copper_block", "lapis_block",
    "redstone_block", "coal_block", "amethyst_block",
    "raw_iron_block", "raw_gold_block", "raw_copper_block",
}

# Materials that drop without any tool — no requiresCorrectToolForDrops
# Must match NO_TOOL_REQUIRED in UCBlocks.java
NO_TOOL_MATS = {
    "dirt", "grass_block", "grass_block", "sand", "gravel", "soul_sand", "soul_soil", "red_sand",
    "oak_log", "spruce_log", "birch_log", "jungle_log", "acacia_log",
    "dark_oak_log", "mangrove_log", "cherry_log", "bamboo_block",
    "crimson_stem", "warped_stem",
    "oak_planks", "spruce_planks", "birch_planks", "jungle_planks",
    "acacia_planks", "dark_oak_planks", "mangrove_planks", "cherry_planks",
    "crimson_planks", "warped_planks",
    "black_wool", "white_wool", "red_wool", "green_wool", "blue_wool",
    "yellow_wool", "purple_wool", "orange_wool", "cyan_wool",
    "light_gray_wool", "gray_wool", "pink_wool", "magenta_wool",
    "brown_wool", "light_blue_wool", "lime_wool",
    "black_concrete_powder", "white_concrete_powder", "red_concrete_powder",
    "green_concrete_powder", "blue_concrete_powder", "yellow_concrete_powder",
    "purple_concrete_powder", "orange_concrete_powder", "cyan_concrete_powder",
    "light_gray_concrete_powder", "gray_concrete_powder", "pink_concrete_powder",
    "magenta_concrete_powder", "brown_concrete_powder", "light_blue_concrete_powder",
    "lime_concrete_powder", "ice", "packed_ice", "blue_ice", "clay", 
    "snow_block", "moss_block", "coarse_dirt", "rooted_dirt", "podzol", "mycelium", 
    "mud", "packed_mud", "glowstone", "sculk", "hay_block", "dried_kelp_block", 
    "sponge", "honeycomb_block", "slime_block", "honey_block", "sea_lantern", 
    "pearlescent_froglight", "verdant_froglight", "ochre_froglight", "bamboo_mosaic"
}

NO_TOOL_MATS |= GLASS_MATERIALS | LEAVES_MATERIALS

if MC >= (1, 21, 4):
    NO_TOOL_MATS |= {"pale_moss_block", "pale_oak_log", "pale_oak_planks", "resin_block"}
if MC >= (26, 3):
    NO_TOOL_MATS |= {"poplar_log", "poplar_planks"}
if MC >= (26, 4):
    NO_TOOL_MATS |= {"packed_ice_bricks", "chiseled_packed_ice", "snow_bricks"}

# Everything else that needs a tool defaults to needs_stone_tool:
# stone, cobblestone, deepslate, blackstone, calcite, tuff,
# andesite, diorite, granite, cobbled_deepslate, grass_block etc.

# =============================================================================
# PATH DETECTION
# =============================================================================

def find_resource_path() -> Path:
    script_dir = Path(__file__).parent
    for folder in [script_dir, script_dir.parent, script_dir.parent.parent]:
        candidate = folder / "src" / "main" / "resources"
        if candidate.exists():
            return candidate
    raise FileNotFoundError(
        "Could not find src/main/resources. "
        "Run this script from your mod project root."
    )

# =============================================================================
# SHARED HELPERS
# =============================================================================

def write_json(path: Path, data: dict):
    path.parent.mkdir(parents=True, exist_ok=True)
    with open(path, "w", encoding="utf-8") as f:
        json.dump(data, f, indent=4)


def read_existing_tag(path: Path) -> list:
    """Read existing tag file values, or empty list if missing."""
    if path.exists():
        with open(path, "r", encoding="utf-8") as f:
            return json.load(f).get("values", [])
    return []


def write_tag_merged(path: Path, new_ids: list):
    """
    Merge new_ids into existing tag file without removing anything.
    Preserves manually added entries. Deduplicates and sorts for readability.
    """
    path.parent.mkdir(parents=True, exist_ok=True)
    existing = read_existing_tag(path)
    merged   = sorted(set(existing) | set(new_ids))
    write_json(path, {"replace": False, "values": merged})


def registry_name(material: str, tier_index: int) -> str:
    return f"{TIER_PREFIXES[tier_index]}_{material}"


def item_id(material: str, tier_index: int | None) -> str:
    if tier_index is None:
        return f"minecraft:{material}"
    return f"{MOD_ID}:{registry_name(material, tier_index)}"


def ingredient(item: str):
    """Recipe ingredient: an object in 1.21.1, a plain id string from 1.21.2."""
    return {"item": item} if RECIPE_ITEM_OBJECTS else item


def write_client_item(resource_path: Path, name: str, model: str, tint: dict | None = None):
    """1.21.4+: assets/<mod>/items/<name>.json points the item at its model."""
    if not CLIENT_ITEM_JSONS:
        return
    data = {"type": "minecraft:model", "model": model}
    if tint is not None:
        data["tints"] = [tint]
    write_json(resource_path / "assets" / MOD_ID / "items" / f"{name}.json", {"model": data})


def to_title_case(snake_str: str) -> str:
    words = snake_str.split("_")
    return " ".join(
        w.capitalize() if i == 0 or w not in LOWERCASE_WORDS else w
        for i, w in enumerate(words)
    )

# =============================================================================
# 1. BLOCKSTATES
# =============================================================================

def generate_blockstates(resource_path: Path) -> int:
    out_base = resource_path / "assets" / MOD_ID / "blockstates"
    count = 0
    for material in STANDARD_MATERIALS + TOP_BOTTOM_MATERIALS:
        for tier_index in range(len(TIER_PREFIXES)):
            name = registry_name(material, tier_index)
            write_json(out_base / f"{name}.json", {
                "variants": { "": { "model": f"{MOD_ID}:block/{name}" } }
            })
            count += 1
    for material in LOG_MATERIALS:
        for tier_index in range(len(TIER_PREFIXES)):
            name  = registry_name(material, tier_index)
            model = f"{MOD_ID}:block/{name}"
            write_json(out_base / f"{name}.json", {
                "variants": {
                    "axis=x": { "model": model, "x": 90, "y": 90 },
                    "axis=y": { "model": model },
                    "axis=z": { "model": model, "x": 90 }
                }
            })
            count += 1
    return count

# =============================================================================
# 2. BLOCK MODELS
# =============================================================================

def generate_block_models(resource_path: Path) -> int:
    out_base = resource_path / "assets" / MOD_ID / "models" / "block"
    count = 0
    for material in STANDARD_MATERIALS:
        for tier_index in range(len(TIER_PREFIXES)):
            name = registry_name(material, tier_index)
            if material in CUSTOM_MODELS:
                model = CUSTOM_MODELS[material](name, tier_index)
            else:
                texture = f"{MOD_ID}:block/{name}"
                if material in FORCE_TRANSLUCENT:
                    texture = {"force_translucent": True, "sprite": texture}
                model = {
                    "parent": MODEL_PARENTS.get(material, "minecraft:block/cube_all"),
                    "textures": { "all": texture }
                }
            if material in RENDER_TYPES:
                model["render_type"] = RENDER_TYPES[material]
            write_json(out_base / f"{name}.json", model)
            count += 1
    for material in TOP_BOTTOM_MATERIALS:
        for tier_index in range(len(TIER_PREFIXES)):
            name = registry_name(material, tier_index)
            side = f"{MOD_ID}:block/{name}"
            top  = f"{MOD_ID}:block/{name}_top"

            if material in CUSTOM_MODELS:
                model = CUSTOM_MODELS[material](name, tier_index)
            else:
                model = {
                    "parent": "minecraft:block/cube",
                    "textures": {
                        "particle": side,
                        "down": top, "up": top,
                        "north": side, "south": side,
                        "east": side, "west": side,
                    }
                }
            if material in RENDER_TYPES:
                model["render_type"] = RENDER_TYPES[material]
            write_json(out_base / f"{name}.json", model)
            count += 1
    for material in LOG_MATERIALS:
        for tier_index in range(len(TIER_PREFIXES)):
            name = registry_name(material, tier_index)
            side = f"{MOD_ID}:block/{name}"
            end  = f"{MOD_ID}:block/{name}_top"
            write_json(out_base / f"{name}.json", {
                "parent": "minecraft:block/cube",
                "textures": {
                    "particle": side,
                    "down": end, "up": end,
                    "north": side, "south": side,
                    "east": side, "west": side,
                }
            })
            count += 1
    return count

# =============================================================================
# 3. ITEM MODELS
# =============================================================================

def generate_item_models_blocks(resource_path: Path) -> int:
    out_base = resource_path / "assets" / MOD_ID / "models" / "item"
    count = 0
    for material in ALL_MATERIALS:
        for tier_index in range(len(TIER_PREFIXES)):
            name = registry_name(material, tier_index)
            write_json(out_base / f"{name}.json", {
                "parent": f"{MOD_ID}:block/{name}"
            })
            write_client_item(resource_path, name, f"{MOD_ID}:block/{name}",
                              ITEM_TINTS.get(material))
            count += 1
    return count


def generate_item_models_standalone(resource_path: Path) -> int:
    out_base = resource_path / "assets" / MOD_ID / "models" / "item"
    count = 0
    for entry in COMPRESSED_ITEMS:
        name = entry["name"]
        write_json(out_base / f"{name}.json", {
            "parent": "minecraft:item/generated",
            "textures": { "layer0": f"{MOD_ID}:item/{name}" }
        })
        write_client_item(resource_path, name, f"{MOD_ID}:item/{name}")
        count += 1
    write_json(out_base / "compression_catalyst.json", {
        "parent": "minecraft:item/generated",
        "textures": { "layer0": f"{MOD_ID}:item/compression_catalyst" }
    })
    write_client_item(resource_path, "compression_catalyst", f"{MOD_ID}:item/compression_catalyst")
    count += 1
    return count

# =============================================================================
# 4. RECIPES
# =============================================================================

def make_standard_compress(input_id: str, output_id: str) -> dict:
    return {
        "type": "minecraft:crafting_shaped",
        "pattern": ["###", "###", "###"],
        "key": { "#": ingredient(input_id) },
        "result": { "id": output_id, "count": 1 }
    }


def make_compressor_compress(input_id: str, output_id: str) -> dict:
    return {
        "type": "minecraft:crafting_shaped",
        "pattern": ["###", "#C#", "###"],
        "key": {
            "#": ingredient(input_id),
            "C": ingredient(COMPRESSOR_ID)
        },
        "result": { "id": output_id, "count": 1 }
    }


def make_decompress(input_id: str, output_id: str, count: int = 9) -> dict:
    return {
        "type": "minecraft:crafting_shapeless",
        "ingredients": [ingredient(input_id)],
        "result": { "id": output_id, "count": count }
    }


def make_compressor_recipe() -> dict:
    return {
        "type": "minecraft:crafting_shaped",
        "pattern": ["RRR", "RIR", "RRR"],
        "key": {
            "R": ingredient("minecraft:redstone"),
            "I": ingredient("minecraft:iron_ingot")
        },
        "result": { "id": COMPRESSOR_ID, "count": 1 }
    }


def generate_block_recipes(resource_path: Path) -> int:
    out_base = resource_path / "data" / MOD_ID / "recipe"
    count = 0
    for material in ALL_MATERIALS:
        # Use catalyst pattern for blocks with vanilla 9-in-3x3 conflicts
        if material in BLOCK_VANILLA_CONFLICTS:
            write_json(out_base / f"compress_{material}.json",
                       make_compressor_compress(item_id(material, None), item_id(material, 0)))
            write_json(out_base / f"decompress_{material}.json",
                       make_decompress(item_id(material, 0), item_id(material, None), 8))
        else:
            write_json(out_base / f"compress_{material}.json",
                       make_standard_compress(item_id(material, None), item_id(material, 0)))
            write_json(out_base / f"decompress_{material}.json",
                       make_decompress(item_id(material, 0), item_id(material, None)))
        # Double compress never conflicts — always 9-in-3x3
        write_json(out_base / f"compress_double_{material}.json",
                   make_standard_compress(item_id(material, 0), item_id(material, 1)))
        write_json(out_base / f"decompress_double_{material}.json",
                   make_decompress(item_id(material, 1), item_id(material, 0)))
        count += 4
    return count


def generate_item_recipes(resource_path: Path) -> int:
    out_base = resource_path / "data" / MOD_ID / "recipe"
    count = 0
    write_json(out_base / "compression_catalyst.json", make_compressor_recipe())
    count += 1
    for entry in COMPRESSED_ITEMS:
        name    = entry["name"]
        base    = entry["base"]
        base_id = f"minecraft:{base}"
        comp_id = f"{MOD_ID}:{name}"
        if base in VANILLA_CONFLICTS:
            write_json(out_base / f"{name}.json",
                       make_compressor_compress(base_id, comp_id))
        else:
            write_json(out_base / f"{name}.json",
                       make_standard_compress(base_id, comp_id))
        decompress_count = 8 if base in VANILLA_CONFLICTS else 9
        write_json(out_base / f"decompress_{name}.json",
                   make_decompress(comp_id, base_id, decompress_count))
        count += 2
    return count

# =============================================================================
# SMELTING / BLASTING RECIPES
# =============================================================================

def make_smelting_recipe(input_id: str, output_id: str, xp: float, time: int) -> dict:
    return {
        "type": "minecraft:smelting",
        "ingredient": ingredient(input_id),
        "result": {"id": output_id, "count": 1},
        "experience": xp,
        "cookingtime": time
    }


def make_blasting_recipe(input_id: str, output_id: str, xp: float, time: int) -> dict:
    return {
        "type": "minecraft:blasting",
        "ingredient": ingredient(input_id),
        "result": {"id": output_id, "count": 1},
        "experience": xp,
        "cookingtime": time
    }


def generate_smelting_recipes(resource_path: Path) -> int:
    out_base = resource_path / "data" / MOD_ID / "recipe"
    count = 0
    for entry in SMELTING_RECIPES:
        input_id  = f"{MOD_ID}:{entry['input']}"
        output_id = f"{MOD_ID}:{entry['output']}"
        xp        = entry["xp"]
        time      = entry["time"]
        # Furnace recipe
        write_json(out_base / f"smelt_{entry['input']}.json",
                   make_smelting_recipe(input_id, output_id, xp, time))
        # Blast furnace recipe (half the time)
        write_json(out_base / f"blast_{entry['input']}.json",
                   make_blasting_recipe(input_id, output_id, xp, time // 2))
        count += 2
    return count


# =============================================================================
# 5. LOOT TABLES
# =============================================================================

def make_block_loot(block_id: str) -> dict:
    """Drops itself. 26.3 renamed the condition keys; the old ones are ignored there."""
    entries = [{ "type": "minecraft:item", "name": block_id }]
    if NEW_LOOT_FORMAT:
        pool = {
            "rolls": 1,
            "entries": entries,
            "condition": { "type": "minecraft:survives_explosion" }
        }
    else:
        pool = {
            "rolls": 1,
            "bonus_rolls": 0,
            "entries": entries,
            "conditions": [{ "condition": "minecraft:survives_explosion" }]
        }
    return { "type": "minecraft:block", "pools": [pool] }


def generate_loot_tables(resource_path: Path) -> int:
    out_base = resource_path / "data" / MOD_ID / "loot_table" / "blocks"
    count = 0
    for material in ALL_MATERIALS:
        for tier_index in range(len(TIER_PREFIXES)):
            name = registry_name(material, tier_index)
            write_json(out_base / f"{name}.json", make_block_loot(f"{MOD_ID}:{name}"))
            count += 1
    return count

# =============================================================================
# 6. LANGUAGE FILE
# =============================================================================

def generate_lang(resource_path: Path) -> int:
    out_path = resource_path / "assets" / MOD_ID / "lang" / "en_us.json"
    if out_path.exists():
        with open(out_path, "r", encoding="utf-8") as f:
            entries = json.load(f)
    else:
        entries = {}
    entries[f"itemGroup.{MOD_ID}"] = TAB_DISPLAY_NAME
    for material in ALL_MATERIALS:
        for tier_index in range(len(TIER_PREFIXES)):
            key   = f"block.{MOD_ID}.{registry_name(material, tier_index)}"
            value = f"{TIER_LABELS[tier_index]} {to_title_case(material)}"
            entries[key] = value
    for entry in COMPRESSED_ITEMS:
        key   = f"item.{MOD_ID}.{entry['name']}"
        value = to_title_case(entry["name"])
        entries[key] = value
    entries[f"item.{MOD_ID}.compression_catalyst"] = "Compression Catalyst"
    # Add equipment lang entries
    for mat, label in EQUIPMENT_MATERIALS_TOOLS:
        for tool, tool_label in TOOL_TYPES:
            entries[f"item.{MOD_ID}.compressed_{mat}_{tool}"] = f"Compressed {label} {tool_label}"
    for mat, label in EQUIPMENT_MATERIALS_ARMOR:
        for piece, piece_label in ARMOR_TYPES:
            entries[f"item.{MOD_ID}.compressed_{mat}_{piece}"] = f"Compressed {label} {piece_label}"
    write_json(out_path, entries)
    return len(entries)

# =============================================================================
# 7. BLOCK TAGS — additive, never removes manually added entries
# =============================================================================

def generate_block_tags(resource_path: Path) -> int:
    out_base  = resource_path / "data" / "minecraft" / "tags" / "block"
    tool_mats = [m for m in ALL_MATERIALS if m not in NO_TOOL_MATS]

    # mineable/pickaxe — all tool-required blocks
    pickaxe_ids = [
        f"{MOD_ID}:{registry_name(mat, t)}"
        for mat in tool_mats
        for t in range(len(TIER_PREFIXES))
    ]
    write_tag_merged(out_base / "mineable" / "pickaxe.json", pickaxe_ids)

    # needs_diamond_tool
    diamond_ids = [
        f"{MOD_ID}:{registry_name(mat, t)}"
        for mat in tool_mats if mat in NEEDS_DIAMOND
        for t in range(len(TIER_PREFIXES))
    ]
    write_tag_merged(out_base / "needs_diamond_tool.json", diamond_ids)

    # needs_iron_tool
    iron_ids = [
        f"{MOD_ID}:{registry_name(mat, t)}"
        for mat in tool_mats if mat in NEEDS_IRON
        for t in range(len(TIER_PREFIXES))
    ]
    write_tag_merged(out_base / "needs_iron_tool.json", iron_ids)

    # needs_stone_tool — everything else that needs a tool
    stone_ids = [
        f"{MOD_ID}:{registry_name(mat, t)}"
        for mat in tool_mats
        if mat not in NEEDS_DIAMOND and mat not in NEEDS_IRON
        for t in range(len(TIER_PREFIXES))
    ]
    write_tag_merged(out_base / "needs_stone_tool.json", stone_ids)

    return 4


# =============================================================================
# EQUIPMENT CONFIG
# =============================================================================

EQUIPMENT_MATERIALS_TOOLS = [
    ("wood",      "Wood"),
    ("stone",     "Stone"),
    ("iron",      "Iron"),
    ("gold",      "Gold"),
    ("diamond",   "Diamond"),
    ("netherite", "Netherite"),
]

EQUIPMENT_MATERIALS_ARMOR = [
    ("iron",      "Iron"),
    ("gold",      "Gold"),
    ("diamond",   "Diamond"),
    ("netherite", "Netherite"),
]

TOOL_TYPES = [
    ("sword",   "Sword"),
    ("pickaxe", "Pickaxe"),
    ("axe",     "Axe"),
    ("shovel",  "Shovel"),
    ("hoe",     "Hoe"),
]

ARMOR_TYPES = [
    ("helmet",     "Helmet"),
    ("chestplate", "Chestplate"),
    ("leggings",   "Leggings"),
    ("boots",      "Boots"),
]

# Crafting ingredient for each tool material
TOOL_INGREDIENTS = {
    "wood":      "uc:compressed_oak_planks",
    "stone":     "uc:compressed_cobblestone",
    "iron":      "uc:compressed_iron_ingot",
    "gold":      "uc:compressed_gold_ingot",
    "diamond":   "uc:compressed_diamond",
    "netherite": "uc:compressed_netherite_ingot",
}

ARMOR_INGREDIENTS = {
    "iron":      "uc:compressed_iron_ingot",
    "gold":      "uc:compressed_gold_ingot",
    "diamond":   "uc:compressed_diamond",
    "netherite": "uc:compressed_netherite_ingot",
}

if MC >= (1, 21, 9):
    EQUIPMENT_MATERIALS_TOOLS.append(("copper", "Copper"))
    EQUIPMENT_MATERIALS_ARMOR.append(("copper", "Copper"))
    TOOL_INGREDIENTS["copper"]  = "uc:compressed_copper_ingot"
    ARMOR_INGREDIENTS["copper"] = "uc:compressed_copper_ingot"

# Vanilla shaped patterns for each tool type
TOOL_PATTERNS = {
    "sword":   ["#", "#", "S"],   # S = stick
    "pickaxe": ["###", " S ", " S "],
    "axe":     ["## ", "#S ", " S "],
    "shovel":  ["#", "S", "S"],
    "hoe":     ["##", " S", " S"],
}

ARMOR_PATTERNS = {
    "helmet":     ["###", "# #", "   "],
    "chestplate": ["# #", "###", "###"],
    "leggings":   ["###", "# #", "# #"],
    "boots":      ["   ", "# #", "# #"],
}


def generate_equipment_recipes(resource_path: Path) -> int:
    out_base = resource_path / "data" / MOD_ID / "recipe"
    count = 0
    stick_id = f"{MOD_ID}:compressed_stick"

    for mat, _ in EQUIPMENT_MATERIALS_TOOLS:
        mat_id = TOOL_INGREDIENTS[mat]
        for tool, _ in TOOL_TYPES:
            name    = f"compressed_{mat}_{tool}"
            pattern = TOOL_PATTERNS[tool]
            # Build key — tools use # for material and S for stick
            key = {"#": ingredient(mat_id)}
            if any("S" in row for row in pattern):
                key["S"] = ingredient(stick_id)
            write_json(out_base / f"{name}.json", {
                "type": "minecraft:crafting_shaped",
                "pattern": pattern,
                "key": key,
                "result": {"id": f"{MOD_ID}:{name}", "count": 1}
            })
            count += 1

    for mat, _ in EQUIPMENT_MATERIALS_ARMOR:
        mat_id = ARMOR_INGREDIENTS[mat]
        for piece, _ in ARMOR_TYPES:
            name    = f"compressed_{mat}_{piece}"
            pattern = ARMOR_PATTERNS[piece]
            write_json(out_base / f"{name}.json", {
                "type": "minecraft:crafting_shaped",
                "pattern": pattern,
                "key": {"#": ingredient(mat_id)},
                "result": {"id": f"{MOD_ID}:{name}", "count": 1}
            })
            count += 1

    return count


def generate_equipment_item_models(resource_path: Path) -> int:
    out_base = resource_path / "assets" / MOD_ID / "models" / "item"
    count = 0
    for mat, _ in EQUIPMENT_MATERIALS_TOOLS:
        for tool, _ in TOOL_TYPES:
            name = f"compressed_{mat}_{tool}"
            write_json(out_base / f"{name}.json", {
                "parent": "minecraft:item/handheld",
                "textures": {"layer0": f"{MOD_ID}:item/{name}"}
            })
            write_client_item(resource_path, name, f"{MOD_ID}:item/{name}")
            count += 1
    for mat, _ in EQUIPMENT_MATERIALS_ARMOR:
        for piece, _ in ARMOR_TYPES:
            name = f"compressed_{mat}_{piece}"
            write_json(out_base / f"{name}.json", {
                "parent": "minecraft:item/generated",
                "textures": {"layer0": f"{MOD_ID}:item/{name}"}
            })
            write_client_item(resource_path, name, f"{MOD_ID}:item/{name}")
            count += 1
    return count

# =============================================================================
# SUMMARY & MAIN
# =============================================================================

def print_summary(resource_path: Path):
    total_blocks   = len(ALL_MATERIALS) * len(TIER_PREFIXES)
    total_items    = len(COMPRESSED_ITEMS)
    conflict_count = sum(1 for e in COMPRESSED_ITEMS if e["base"] in VANILLA_CONFLICTS)
    print(f"""
  What will be generated
  ─────────────────────────────────────────
  Blockstate JSONs         : {total_blocks}
  Block model JSONs        : {total_blocks}
  Block item model JSONs   : {total_blocks}
  Standalone item models   : {total_items + 1}  (+1 catalyst)
  Block recipe JSONs       : {total_blocks * 2}
  Item recipe JSONs        : {total_items * 2 + 1}  (+1 catalyst craft)
    of which use catalyst  : {conflict_count}
  Loot table JSONs         : {total_blocks}
  Language entries         : {total_blocks + total_items + 2}
  Block tag files          : 4 (additive merge)
  ─────────────────────────────────────────
  Output root: {resource_path}
    """)


def main():
    print("=" * 60)
    print(f"  Ultimate Compression -- Data Generator  (Minecraft {MC_VERSION})")
    print("=" * 60)

    print("\n[1/3] Locating mod resource path...")
    resource_path = find_resource_path()
    print(f"  Found: {resource_path}")

    print("\n[2/3] Generation summary:")
    print_summary(resource_path)

    answer = input("  Write all files now? [y/N]: ").strip().lower()
    if answer != "y":
        print("\n  Aborted — no files written.")
        return

    print("\n[3/3] Generating...")
    equip_rec = generate_equipment_recipes(resource_path)
    equip_im  = generate_equipment_item_models(resource_path)
    tags = generate_block_tags(resource_path)
    bs   = generate_blockstates(resource_path)
    bm   = generate_block_models(resource_path)
    im   = generate_item_models_blocks(resource_path)
    im2  = generate_item_models_standalone(resource_path)
    rec  = generate_block_recipes(resource_path)
    irec = generate_item_recipes(resource_path)
    smlt = generate_smelting_recipes(resource_path)
    loot = generate_loot_tables(resource_path)
    lang = generate_lang(resource_path)

    print(f"""
  Done!
  ─────────────────────────────────────────
  Equipment recipes        : {equip_rec}
  Equipment item models    : {equip_im}
  Block tag files          : {tags} (additive)
  Blockstate JSONs         : {bs}
  Block model JSONs        : {bm}
  Block item model JSONs   : {im}
  Standalone item models   : {im2}
  Block recipe JSONs       : {rec}
  Item recipe JSONs        : {irec}
  Smelting/blasting JSONs  : {smlt}
  Loot table JSONs         : {loot}
  Language entries         : {lang}
    """)
    print("=" * 60)


if __name__ == "__main__":
    main()