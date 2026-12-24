package com.voidcallerz.uc.registry;

import com.voidcallerz.uc.ModConstants;
import com.voidcallerz.uc.UCFallingBlock;
import com.voidcallerz.uc.UCGlassBlock;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.sounds.BlockSoundSet;
import net.minecraft.world.level.block.sounds.BlockSoundSets;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

public class UCBlocks {

    public static final DeferredRegister.Blocks BLOCKS =
        DeferredRegister.createBlocks(ModConstants.MOD_ID);

    public static final Map<String, DeferredHolder<Block, Block>> ALL_BLOCKS = new LinkedHashMap<>();

    private static final Set<String> LOG_MATERIALS = Set.of(
        "oak_log", "spruce_log", "birch_log", "jungle_log", "acacia_log",
        "dark_oak_log", "mangrove_log", "cherry_log", "bamboo_block",
        "crimson_stem", "warped_stem", "basalt",
        "polished_basalt", "bone_block", "hay_block",
        "purpur_pillar", "pearlescent_froglight",
        "verdant_froglight", "ochre_froglight",
        // 1.21.4
        "pale_oak_log",
        // 26.3
        "poplar_log",
        // 26.4
        "calcite_pillar"
    );

    private static final Set<String> FALLING_MATERIALS = Set.of(
        "sand", "gravel", "soul_sand", "black_concrete_powder", "blue_concrete_powder", "brown_concrete_powder",
        "cyan_concrete_powder", "gray_concrete_powder", "green_concrete_powder", "light_blue_concrete_powder", 
        "light_gray_concrete_powder", "lime_concrete_powder", "magenta_concrete_powder", "orange_concrete_powder", 
        "pink_concrete_powder", "red_concrete_powder", "white_concrete_powder", "yellow_concrete_powder", "purple_concrete_powder",
        "red_sand"
    );

    private static final Set<String> NO_TOOL_REQUIRED = Set.of(
        "dirt", "grass_block", "sand", "gravel", "soul_sand", "soul_soil",
        "oak_log", "spruce_log", "birch_log", "jungle_log", "acacia_log",
        "dark_oak_log", "mangrove_log", "cherry_log", "bamboo_block",
        "crimson_stem", "warped_stem",
        "oak_planks", "spruce_planks", "birch_planks", "jungle_planks",
        "acacia_planks", "dark_oak_planks", "mangrove_planks", "cherry_planks",
        "crimson_planks", "warped_planks",
        "white_wool", "orange_wool", "magenta_wool", "light_blue_wool", "yellow_wool",
        "lime_wool", "pink_wool", "gray_wool", "light_gray_wool", "cyan_wool",
        "purple_wool", "blue_wool", "brown_wool", "green_wool", "red_wool", "black_wool",
        "black_concrete_powder", "blue_concrete_powder", "brown_concrete_powder",
        "cyan_concrete_powder", "gray_concrete_powder", "green_concrete_powder", "light_blue_concrete_powder", 
        "light_gray_concrete_powder", "lime_concrete_powder", "magenta_concrete_powder", "orange_concrete_powder", 
        "pink_concrete_powder", "red_concrete_powder", "white_concrete_powder", "yellow_concrete_powder", 
        "purple_concrete_powder", "red_sand", "glowstone", "ice", "packed_ice", "blue_ice",
        "clay", "snow_block", "moss_block", "glass", "tinted_glass",
        "white_stained_glass", "orange_stained_glass", "magenta_stained_glass",
        "light_blue_stained_glass", "yellow_stained_glass", "lime_stained_glass",
        "pink_stained_glass", "gray_stained_glass", "light_gray_stained_glass",
        "cyan_stained_glass", "purple_stained_glass", "blue_stained_glass",
        "brown_stained_glass", "green_stained_glass", "red_stained_glass",
        "black_stained_glass", "oak_leaves", "spruce_leaves", "birch_leaves", "jungle_leaves",
        "acacia_leaves", "dark_oak_leaves", "mangrove_leaves", "cherry_leaves",
        "azalea_leaves", "flowering_azalea_leaves", "coarse_dirt", "rooted_dirt", "podzol",
        "mycelium", "mud", "packed_mud", "sculk", "hay_block", "dried_kelp_block", "sponge", 
        "honeycomb_block", "slime_block", "honey_block", "sea_lantern", "bamboo_mosaic",
        "pearlescent_froglight", "verdant_froglight", "ochre_froglight",
        // 1.21.4
        "pale_moss_block", "pale_oak_log", "pale_oak_planks", "pale_oak_leaves", "resin_block",
        // 26.3
        "poplar_log", "poplar_planks", "yellow_poplar_leaves", "red_poplar_leaves", "orange_poplar_leaves",
        // 26.4
        "packed_ice_bricks", "chiseled_packed_ice", "snow_bricks"
    );

    // Glass, slime and honey: see-through and hide the faces between two of the same block.
    private static final Set<String> TRANSPARENT_MATERIALS = Set.of(
        "glass", "tinted_glass",
        "white_stained_glass", "orange_stained_glass", "magenta_stained_glass",
        "light_blue_stained_glass", "yellow_stained_glass", "lime_stained_glass",
        "pink_stained_glass", "gray_stained_glass", "light_gray_stained_glass",
        "cyan_stained_glass", "purple_stained_glass", "blue_stained_glass",
        "brown_stained_glass", "green_stained_glass", "red_stained_glass",
        "black_stained_glass", "slime_block", "honey_block"
    );

    public static final Set<String> LEAVES_MATERIALS = Set.of(
        "oak_leaves", "spruce_leaves", "birch_leaves", "jungle_leaves",
        "acacia_leaves", "dark_oak_leaves", "mangrove_leaves", "cherry_leaves",
        "azalea_leaves", "flowering_azalea_leaves",
        // 1.21.4
        "pale_oak_leaves",
        // 26.3
        "yellow_poplar_leaves", "red_poplar_leaves", "orange_poplar_leaves"
    );

    private static final Object[][] MATERIALS = {

        // --- Vanilla blocks ---
        { "stone",          MapColor.STONE,         BlockSoundSets.STONE,    1.5f,  6.0f },
        { "cobblestone",    MapColor.STONE,         BlockSoundSets.STONE,    2.0f,  6.0f },
        { "dirt",           MapColor.DIRT,          BlockSoundSets.GRAVEL,   0.5f,  0.5f },
        { "grass_block",    MapColor.GRASS,         BlockSoundSets.GRASS,    0.6f,  0.6f },
        { "sand",           MapColor.SAND,          BlockSoundSets.SAND,     0.5f,  0.5f },
        { "gravel",         MapColor.STONE,         BlockSoundSets.GRAVEL,   0.6f,  0.6f },
        { "netherrack",     MapColor.NETHER,        BlockSoundSets.NETHERRACK, 0.4f, 0.4f },
        { "soul_sand",      MapColor.COLOR_BROWN,   BlockSoundSets.SOUL_SAND, 0.5f, 0.5f },
        { "soul_soil",      MapColor.COLOR_BROWN,   BlockSoundSets.SOUL_SOIL, 1.0f, 1.0f },
        { "blackstone",     MapColor.COLOR_BLACK,   BlockSoundSets.STONE,    1.5f,  6.0f },
        { "deepslate",      MapColor.DEEPSLATE,     BlockSoundSets.DEEPSLATE, 3.0f, 6.0f },
        { "calcite",        MapColor.TERRACOTTA_WHITE, BlockSoundSets.CALCITE, 0.75f, 0.75f },
        { "tuff",           MapColor.TERRACOTTA_GRAY,  BlockSoundSets.TUFF,   1.5f,  6.0f },
        { "obsidian",       MapColor.COLOR_BLACK,   BlockSoundSets.STONE,    50.0f, 1200.0f },
        { "andesite",       MapColor.STONE,         BlockSoundSets.STONE,    1.5f,  6.0f },
        { "diorite",        MapColor.SNOW,          BlockSoundSets.STONE,    1.5f,  6.0f },
        { "granite",        MapColor.COLOR_ORANGE,  BlockSoundSets.STONE,    1.5f,  6.0f },
        { "red_sand",       MapColor.COLOR_ORANGE,  BlockSoundSets.SAND,     0.5f,  0.5f },
        { "cobbled_deepslate", MapColor.DEEPSLATE,     BlockSoundSets.DEEPSLATE, 2.0f, 6.0f },
        { "basalt",         MapColor.COLOR_BLACK,   BlockSoundSets.BASALT,   1.5f,  6.0f },
        { "glowstone",      MapColor.COLOR_YELLOW,  BlockSoundSets.GLASS,    0.3f,  1.0f },
        { "magma_block",    MapColor.COLOR_RED,     BlockSoundSets.STONE,    1.5f,  6.0f },
        { "quartz_block",   MapColor.QUARTZ,       BlockSoundSets.STONE,    0.8f,  4.0f },

        // --- Ore blocks ---
        { "iron_block",     MapColor.METAL,         BlockSoundSets.METAL,    5.0f,  6.0f },
        { "gold_block",     MapColor.GOLD,          BlockSoundSets.METAL,    3.0f,  6.0f },
        { "diamond_block",  MapColor.DIAMOND,       BlockSoundSets.METAL,    5.0f,  6.0f },
        { "emerald_block",  MapColor.EMERALD,       BlockSoundSets.METAL,    5.0f,  6.0f },
        { "lapis_block",    MapColor.LAPIS,         BlockSoundSets.STONE,    3.0f,  3.0f },
        { "redstone_block", MapColor.FIRE,          BlockSoundSets.STONE,    5.0f,  6.0f },
        { "coal_block",     MapColor.COLOR_BLACK,   BlockSoundSets.STONE,    5.0f,  6.0f },
        { "copper_block",   MapColor.COLOR_ORANGE,  BlockSoundSets.COPPER,   3.0f,  6.0f },
        { "netherite_block",MapColor.COLOR_BLACK,   BlockSoundSets.NETHERITE_BLOCK, 50.0f, 1200.0f },
        { "amethyst_block", MapColor.COLOR_PURPLE,  BlockSoundSets.AMETHYST_BLOCK, 1.5f,  1.5f },
        { "raw_iron_block", MapColor.RAW_IRON,      BlockSoundSets.STONE,    5.0f,  6.0f },
        { "raw_gold_block", MapColor.GOLD,          BlockSoundSets.STONE,    5.0f,  6.0f },
        { "raw_copper_block",MapColor.COLOR_ORANGE, BlockSoundSets.STONE,    5.0f,  6.0f },

        // --- Wood / logs ---
        { "oak_log",        MapColor.WOOD,          BlockSoundSets.WOOD,     2.0f,  2.0f },
        { "spruce_log",     MapColor.PODZOL,        BlockSoundSets.WOOD,     2.0f,  2.0f },
        { "birch_log",      MapColor.SAND,          BlockSoundSets.WOOD,     2.0f,  2.0f },
        { "jungle_log",     MapColor.DIRT,          BlockSoundSets.WOOD,     2.0f,  2.0f },
        { "acacia_log",     MapColor.COLOR_ORANGE,  BlockSoundSets.WOOD,     2.0f,  2.0f },
        { "dark_oak_log",   MapColor.COLOR_BROWN,   BlockSoundSets.WOOD,     2.0f,  2.0f },
        { "mangrove_log",   MapColor.COLOR_RED,     BlockSoundSets.WOOD,     2.0f,  2.0f },
        { "cherry_log",     MapColor.TERRACOTTA_WHITE, BlockSoundSets.CHERRY_LEAVES, 2.0f, 2.0f },
        { "bamboo_block",   MapColor.COLOR_YELLOW,  BlockSoundSets.BAMBOO_WOOD, 2.0f, 2.0f },
        { "crimson_stem",   MapColor.COLOR_RED,     BlockSoundSets.WOOD,     2.0f,  2.0f },
        { "warped_stem",    MapColor.COLOR_BLUE,    BlockSoundSets.WOOD,     2.0f,  2.0f },

        // --- Planks ---
        { "oak_planks",     MapColor.WOOD,          BlockSoundSets.WOOD,     2.0f,  3.0f },
        { "spruce_planks",  MapColor.PODZOL,        BlockSoundSets.WOOD,     2.0f,  3.0f },
        { "birch_planks",   MapColor.SAND,          BlockSoundSets.WOOD,     2.0f,  3.0f },
        { "jungle_planks",  MapColor.DIRT,          BlockSoundSets.WOOD,     2.0f,  3.0f },
        { "acacia_planks",  MapColor.COLOR_ORANGE,  BlockSoundSets.WOOD,     2.0f,  3.0f },
        { "dark_oak_planks",MapColor.COLOR_BROWN,   BlockSoundSets.WOOD,     2.0f,  3.0f },
        { "mangrove_planks",MapColor.COLOR_RED,     BlockSoundSets.WOOD,     2.0f,  3.0f },
        { "cherry_planks",  MapColor.TERRACOTTA_WHITE, BlockSoundSets.WOOD,  2.0f,  3.0f },
        { "crimson_planks", MapColor.COLOR_RED,     BlockSoundSets.WOOD,     2.0f,  3.0f },
        { "warped_planks",  MapColor.COLOR_BLUE,    BlockSoundSets.WOOD,     2.0f,  3.0f },

        // --- Wool ---
        { "white_wool",      MapColor.SNOW,             BlockSoundSets.WOOL, 0.8f, 4.0f },
        { "orange_wool",     MapColor.COLOR_ORANGE,     BlockSoundSets.WOOL, 0.8f, 4.0f },
        { "magenta_wool",    MapColor.COLOR_MAGENTA,    BlockSoundSets.WOOL, 0.8f, 4.0f },
        { "light_blue_wool", MapColor.COLOR_LIGHT_BLUE, BlockSoundSets.WOOL, 0.8f, 4.0f },
        { "yellow_wool",     MapColor.COLOR_YELLOW,     BlockSoundSets.WOOL, 0.8f, 4.0f },
        { "lime_wool",       MapColor.COLOR_LIGHT_GREEN,BlockSoundSets.WOOL, 0.8f, 4.0f },
        { "pink_wool",       MapColor.COLOR_PINK,       BlockSoundSets.WOOL, 0.8f, 4.0f },
        { "gray_wool",       MapColor.COLOR_GRAY,       BlockSoundSets.WOOL, 0.8f, 4.0f },
        { "light_gray_wool", MapColor.COLOR_LIGHT_GRAY, BlockSoundSets.WOOL, 0.8f, 4.0f },
        { "cyan_wool",       MapColor.COLOR_CYAN,       BlockSoundSets.WOOL, 0.8f, 4.0f },
        { "purple_wool",     MapColor.COLOR_PURPLE,     BlockSoundSets.WOOL, 0.8f, 4.0f },
        { "blue_wool",       MapColor.COLOR_BLUE,       BlockSoundSets.WOOL, 0.8f, 4.0f },
        { "brown_wool",      MapColor.COLOR_BROWN,      BlockSoundSets.WOOL, 0.8f, 4.0f },
        { "green_wool",      MapColor.COLOR_GREEN,      BlockSoundSets.WOOL, 0.8f, 4.0f },
        { "red_wool",        MapColor.COLOR_RED,        BlockSoundSets.WOOL, 0.8f, 4.0f },
        { "black_wool",      MapColor.COLOR_BLACK,      BlockSoundSets.WOOL, 0.8f, 4.0f },

        // --- Concerte ---
        { "black_concrete",   MapColor.COLOR_BLACK,   BlockSoundSets.STONE, 1.8f, 6.0f },
        { "blue_concrete",    MapColor.COLOR_BLUE,    BlockSoundSets.STONE, 1.8f, 6.0f },
        { "brown_concrete",   MapColor.COLOR_BROWN,   BlockSoundSets.STONE, 1.8f, 6.0f },
        { "cyan_concrete",    MapColor.COLOR_CYAN,    BlockSoundSets.STONE, 1.8f, 6.0f },
        { "gray_concrete",    MapColor.COLOR_GRAY,    BlockSoundSets.STONE, 1.8f, 6.0f },
        { "green_concrete",   MapColor.COLOR_GREEN,   BlockSoundSets.STONE, 1.8f, 6.0f },
        { "light_blue_concrete", MapColor.COLOR_LIGHT_BLUE, BlockSoundSets.STONE, 1.8f, 6.0f },
        { "light_gray_concrete", MapColor.COLOR_LIGHT_GRAY, BlockSoundSets.STONE, 1.8f, 6.0f },
        { "lime_concrete",    MapColor.COLOR_LIGHT_GREEN, BlockSoundSets.STONE, 1.8f, 6.0f },
        { "magenta_concrete", MapColor.COLOR_MAGENTA, BlockSoundSets.STONE, 1.8f, 6.0f },
        { "orange_concrete",  MapColor.COLOR_ORANGE,  BlockSoundSets.STONE, 1.8f, 6.0f },
        { "pink_concrete",    MapColor.COLOR_PINK,    BlockSoundSets.STONE, 1.8f, 6.0f },
        { "red_concrete",     MapColor.COLOR_RED,     BlockSoundSets.STONE, 1.8f, 6.0f },
        { "white_concrete",   MapColor.SNOW,         BlockSoundSets.STONE, 1.8f, 6.0f },
        { "yellow_concrete",  MapColor.COLOR_YELLOW, BlockSoundSets.STONE, 1.8f, 6.0f },
        { "purple_concrete",  MapColor.COLOR_PURPLE, BlockSoundSets.STONE, 1.8f, 6.0f },

        // --- Concrete Powder ---
        { "black_concrete_powder",   MapColor.COLOR_BLACK,   BlockSoundSets.GRAVEL, 0.5f, 0.5f },
        { "blue_concrete_powder",    MapColor.COLOR_BLUE,    BlockSoundSets.GRAVEL, 0.5f, 0.5f },
        { "brown_concrete_powder",   MapColor.COLOR_BROWN,   BlockSoundSets.GRAVEL, 0.5f, 0.5f },
        { "cyan_concrete_powder",    MapColor.COLOR_CYAN,    BlockSoundSets.GRAVEL, 0.5f, 0.5f },
        { "gray_concrete_powder",    MapColor.COLOR_GRAY,    BlockSoundSets.GRAVEL, 0.5f, 0.5f },
        { "green_concrete_powder",   MapColor.COLOR_GREEN,   BlockSoundSets.GRAVEL, 0.5f, 0.5f },
        { "light_blue_concrete_powder", MapColor.COLOR_LIGHT_BLUE, BlockSoundSets.GRAVEL, 0.5f, 0.5f },
        { "light_gray_concrete_powder", MapColor.COLOR_LIGHT_GRAY, BlockSoundSets.GRAVEL, 0.5f, 0.5f },
        { "lime_concrete_powder",    MapColor.COLOR_LIGHT_GREEN, BlockSoundSets.GRAVEL, 0.5f, 0.5f },
        { "magenta_concrete_powder", MapColor.COLOR_MAGENTA, BlockSoundSets.GRAVEL, 0.5f, 0.5f },
        { "orange_concrete_powder",  MapColor.COLOR_ORANGE,  BlockSoundSets.GRAVEL, 0.5f, 0.5f },
        { "pink_concrete_powder",    MapColor.COLOR_PINK,    BlockSoundSets.GRAVEL, 0.5f, 0.5f },
        { "red_concrete_powder",     MapColor.COLOR_RED,     BlockSoundSets.GRAVEL, 0.5f, 0.5f },
        { "white_concrete_powder",   MapColor.SNOW,         BlockSoundSets.GRAVEL, 0.5f, 0.5f },
        { "yellow_concrete_powder",  MapColor.COLOR_YELLOW, BlockSoundSets.GRAVEL, 0.5f, 0.5f },
        { "purple_concrete_powder",  MapColor.COLOR_PURPLE, BlockSoundSets.GRAVEL, 0.5f, 0.5f },

        // --- Terracotta ---
        { "terracotta",         MapColor.COLOR_ORANGE,       BlockSoundSets.STONE, 1.8f, 6.0f },
        { "black_terracotta",   MapColor.TERRACOTTA_BLACK,   BlockSoundSets.STONE, 1.8f, 6.0f },
        { "blue_terracotta",    MapColor.TERRACOTTA_BLUE,    BlockSoundSets.STONE, 1.8f, 6.0f },
        { "brown_terracotta",   MapColor.TERRACOTTA_BROWN,   BlockSoundSets.STONE, 1.8f, 6.0f },
        { "cyan_terracotta",    MapColor.TERRACOTTA_CYAN,    BlockSoundSets.STONE, 1.8f, 6.0f },
        { "gray_terracotta",    MapColor.TERRACOTTA_GRAY,    BlockSoundSets.STONE, 1.8f, 6.0f },
        { "green_terracotta",   MapColor.TERRACOTTA_GREEN,   BlockSoundSets.STONE, 1.8f, 6.0f },
        { "light_blue_terracotta", MapColor.TERRACOTTA_LIGHT_BLUE, BlockSoundSets.STONE, 1.8f, 6.0f },
        { "light_gray_terracotta", MapColor.TERRACOTTA_LIGHT_GRAY, BlockSoundSets.STONE, 1.8f, 6.0f },
        { "lime_terracotta",    MapColor.TERRACOTTA_LIGHT_GREEN,    BlockSoundSets.STONE, 1.8f, 6.0f },
        { "magenta_terracotta", MapColor.TERRACOTTA_MAGENTA, BlockSoundSets.STONE, 1.8f, 6.0f },
        { "orange_terracotta",  MapColor.TERRACOTTA_ORANGE,  BlockSoundSets.STONE, 1.8f, 6.0f },
        { "pink_terracotta",    MapColor.TERRACOTTA_PINK,    BlockSoundSets.STONE, 1.8f, 6.0f },
        { "red_terracotta",     MapColor.TERRACOTTA_RED,     BlockSoundSets.STONE, 1.8f, 6.0f },
        { "white_terracotta",   MapColor.TERRACOTTA_WHITE,   BlockSoundSets.STONE, 1.8f, 6.0f },
        { "yellow_terracotta",  MapColor.TERRACOTTA_YELLOW,  BlockSoundSets.STONE, 1.8f, 6.0f },
        { "purple_terracotta",  MapColor.TERRACOTTA_PURPLE,  BlockSoundSets.STONE, 1.8f, 6.0f },

        // --- Glass ---
        { "glass",                    MapColor.NONE,             BlockSoundSets.GLASS, 0.3f, 0.3f },
        { "tinted_glass",             MapColor.COLOR_GRAY,       BlockSoundSets.GLASS, 0.3f, 0.3f },
        { "white_stained_glass",      MapColor.SNOW,             BlockSoundSets.GLASS, 0.3f, 0.3f },
        { "orange_stained_glass",     MapColor.COLOR_ORANGE,     BlockSoundSets.GLASS, 0.3f, 0.3f },
        { "magenta_stained_glass",    MapColor.COLOR_MAGENTA,    BlockSoundSets.GLASS, 0.3f, 0.3f },
        { "light_blue_stained_glass", MapColor.COLOR_LIGHT_BLUE, BlockSoundSets.GLASS, 0.3f, 0.3f },
        { "yellow_stained_glass",     MapColor.COLOR_YELLOW,     BlockSoundSets.GLASS, 0.3f, 0.3f },
        { "lime_stained_glass",       MapColor.COLOR_LIGHT_GREEN,BlockSoundSets.GLASS, 0.3f, 0.3f },
        { "pink_stained_glass",       MapColor.COLOR_PINK,       BlockSoundSets.GLASS, 0.3f, 0.3f },
        { "gray_stained_glass",       MapColor.COLOR_GRAY,       BlockSoundSets.GLASS, 0.3f, 0.3f },
        { "light_gray_stained_glass", MapColor.COLOR_LIGHT_GRAY, BlockSoundSets.GLASS, 0.3f, 0.3f },
        { "cyan_stained_glass",       MapColor.COLOR_CYAN,       BlockSoundSets.GLASS, 0.3f, 0.3f },
        { "purple_stained_glass",     MapColor.COLOR_PURPLE,     BlockSoundSets.GLASS, 0.3f, 0.3f },
        { "blue_stained_glass",       MapColor.COLOR_BLUE,       BlockSoundSets.GLASS, 0.3f, 0.3f },
        { "brown_stained_glass",      MapColor.COLOR_BROWN,      BlockSoundSets.GLASS, 0.3f, 0.3f },
        { "green_stained_glass",      MapColor.COLOR_GREEN,      BlockSoundSets.GLASS, 0.3f, 0.3f },
        { "red_stained_glass",        MapColor.COLOR_RED,        BlockSoundSets.GLASS, 0.3f, 0.3f },
        { "black_stained_glass",      MapColor.COLOR_BLACK,      BlockSoundSets.GLASS, 0.3f, 0.3f },

        // --- Leaves ---
        { "oak_leaves",      MapColor.PLANT,      BlockSoundSets.GRASS,         0.2f, 0.2f },
        { "spruce_leaves",   MapColor.PLANT,      BlockSoundSets.GRASS,         0.2f, 0.2f },
        { "birch_leaves",    MapColor.PLANT,      BlockSoundSets.GRASS,         0.2f, 0.2f },
        { "jungle_leaves",   MapColor.PLANT,      BlockSoundSets.GRASS,         0.2f, 0.2f },
        { "acacia_leaves",   MapColor.PLANT,      BlockSoundSets.GRASS,         0.2f, 0.2f },
        { "dark_oak_leaves", MapColor.PLANT,      BlockSoundSets.GRASS,         0.2f, 0.2f },
        { "mangrove_leaves", MapColor.PLANT,      BlockSoundSets.GRASS,         0.2f, 0.2f },
        { "cherry_leaves",   MapColor.COLOR_PINK, BlockSoundSets.CHERRY_LEAVES, 0.2f, 0.2f },
        { "azalea_leaves",   MapColor.PLANT,      BlockSoundSets.AZALEA_LEAVES, 0.2f, 0.2f },
        { "flowering_azalea_leaves", MapColor.PLANT, BlockSoundSets.AZALEA_LEAVES, 0.2f, 0.2f },

        // --- Natural Blocks ---
        { "sandstone",      MapColor.SAND,          BlockSoundSets.STONE,    0.8f,  4.0f },
        { "red_sandstone",  MapColor.COLOR_ORANGE,  BlockSoundSets.STONE,    0.8f,  4.0f },
        { "ice",            MapColor.ICE,           BlockSoundSets.GLASS,    0.5f,  2.5f },
        { "packed_ice",     MapColor.ICE,           BlockSoundSets.GLASS,    0.5f,  2.5f },
        { "blue_ice",       MapColor.ICE,           BlockSoundSets.GLASS,    0.5f,  2.5f },
        { "clay",           MapColor.COLOR_ORANGE,  BlockSoundSets.GRAVEL,   0.6f,  0.6f },
        { "snow_block",     MapColor.SNOW,         BlockSoundSets.SNOW,     0.2f,  0.5f },
        { "moss_block",     MapColor.COLOR_GREEN,      BlockSoundSets.GRASS,    0.8f,  4.0f },
        { "end_stone",      MapColor.SAND,          BlockSoundSets.STONE,    3.0f, 9.0f },

        // --- Processed Stone ---
        { "smooth_stone",           MapColor.STONE,         BlockSoundSets.STONE, 2.0f, 6.0f },
        { "stone_bricks",           MapColor.STONE,         BlockSoundSets.STONE, 1.5f, 6.0f },
        { "mossy_stone_bricks",     MapColor.COLOR_GREEN,   BlockSoundSets.STONE, 1.5f, 6.0f },
        { "cracked_stone_bricks",   MapColor.STONE,         BlockSoundSets.STONE, 1.5f, 6.0f },
        { "chiseled_stone_bricks",  MapColor.STONE,         BlockSoundSets.STONE, 1.5f, 6.0f },
        { "mossy_cobblestone",      MapColor.COLOR_GREEN,   BlockSoundSets.STONE, 2.0f, 6.0f },
        { "polished_andesite",      MapColor.STONE,         BlockSoundSets.STONE, 1.5f, 6.0f },
        { "polished_diorite",       MapColor.QUARTZ,        BlockSoundSets.STONE, 1.5f, 6.0f },
        { "polished_granite",       MapColor.DIRT,          BlockSoundSets.STONE, 1.5f, 6.0f },
        { "polished_deepslate",     MapColor.DEEPSLATE,     BlockSoundSets.STONE, 3.5f, 6.0f },
        { "deepslate_bricks",       MapColor.DEEPSLATE,     BlockSoundSets.STONE, 3.5f, 6.0f },
        { "deepslate_tiles",        MapColor.DEEPSLATE,     BlockSoundSets.STONE, 3.5f, 6.0f },
        { "chiseled_deepslate",     MapColor.DEEPSLATE,     BlockSoundSets.STONE, 3.5f, 6.0f },
        { "polished_tuff",          MapColor.TERRACOTTA_GRAY,   BlockSoundSets.STONE, 1.5f, 6.0f },
        { "tuff_bricks",            MapColor.TERRACOTTA_GRAY,   BlockSoundSets.STONE, 1.5f, 6.0f },
        { "chiseled_tuff",          MapColor.TERRACOTTA_GRAY,   BlockSoundSets.STONE, 1.5f, 6.0f },
        { "polished_blackstone",    MapColor.COLOR_BLACK,       BlockSoundSets.STONE, 2.0f, 6.0f },
        { "polished_blackstone_bricks", MapColor.COLOR_BLACK,   BlockSoundSets.STONE, 1.5f, 6.0f },
        { "gilded_blackstone",      MapColor.COLOR_BLACK,       BlockSoundSets.STONE, 1.5f, 6.0f },
        { "smooth_basalt",          MapColor.COLOR_BLACK,       BlockSoundSets.STONE, 1.25f, 4.2f },
        { "polished_basalt",        MapColor.COLOR_BLACK,       BlockSoundSets.STONE, 1.25f, 4.2f },

        // --- Oxidized Copper Blocks ---
        { "exposed_copper",         MapColor.TERRACOTTA_LIGHT_GRAY,  BlockSoundSets.COPPER,   3.0f,  6.0f },
        { "weathered_copper",       MapColor.WARPED_STEM,       BlockSoundSets.COPPER,   3.0f,  6.0f },
        { "oxidized_copper",        MapColor.WARPED_NYLIUM,     BlockSoundSets.COPPER,   3.0f,  6.0f },
        { "cut_copper",             MapColor.COLOR_ORANGE,      BlockSoundSets.COPPER,   3.0f,  6.0f },
        { "exposed_cut_copper",     MapColor.TERRACOTTA_LIGHT_GRAY,  BlockSoundSets.COPPER,   3.0f,  6.0f },
        { "weathered_cut_copper",   MapColor.WARPED_STEM,       BlockSoundSets.COPPER,   3.0f,  6.0f },
        { "oxidized_cut_copper",    MapColor.WARPED_NYLIUM,     BlockSoundSets.COPPER,   3.0f,  6.0f },

        // --- Processed Nether Blocks ---
        { "nether_bricks",      MapColor.NETHER,     BlockSoundSets.NETHER_BRICKS, 2.0f, 6.0f },
        { "red_nether_bricks",  MapColor.NETHER,     BlockSoundSets.NETHER_BRICKS, 2.0f, 6.0f },
        { "nether_wart_block",  MapColor.COLOR_RED,  BlockSoundSets.WART_BLOCK, 1.0f, 1.0f },
        { "warped_wart_block",  MapColor.WARPED_WART_BLOCK, BlockSoundSets.WART_BLOCK, 1.0f, 1.0f },
        { "shroomlight",        MapColor.COLOR_RED,   BlockSoundSets.SHROOMLIGHT, 1.0f, 1.0f },
        { "crying_obsidian",    MapColor.COLOR_BLACK, BlockSoundSets.STONE, 50.0f, 1200.0f },
        { "bone_block",         MapColor.SAND,       BlockSoundSets.BONE_BLOCK, 2.0f, 2.0f },
        { "smooth_quartz",      MapColor.QUARTZ,     BlockSoundSets.STONE, 2.0f, 6.0f },
        { "quartz_bricks",      MapColor.QUARTZ,     BlockSoundSets.STONE, 0.8f, 0.8f },
        { "chiseled_quartz_block", MapColor.QUARTZ,  BlockSoundSets.STONE, 0.8f, 0.8f },

        // --- (Processed) End Blocks ---
        { "purpur_block",       MapColor.COLOR_MAGENTA,     BlockSoundSets.STONE, 1.5f, 6.0f },
        { "purpur_pillar",      MapColor.COLOR_MAGENTA,     BlockSoundSets.STONE, 1.5f, 6.0f },
        { "end_stone_bricks",   MapColor.SAND,              BlockSoundSets.STONE, 3.0f, 9.0f },

        // --- Dirt Family ---
        { "coarse_dirt",    MapColor.DIRT,      BlockSoundSets.GRAVEL, 0.5f, 0.5f },
        { "rooted_dirt",    MapColor.DIRT,      BlockSoundSets.ROOTED_DIRT, 0.5f, 0.5f },
        { "podzol",         MapColor.PODZOL,    BlockSoundSets.GRAVEL, 0.5f, 0.5f },
        { "mycelium",       MapColor.COLOR_PURPLE,      BlockSoundSets.GRASS, 0.6f, 0.6f },
        { "mud",            MapColor.TERRACOTTA_CYAN,   BlockSoundSets.MUD, 0.5f, 0.5f },
        { "packed_mud",     MapColor.DIRT,              BlockSoundSets.MUD, 1.0f, 3.0f },
        { "mud_bricks",     MapColor.TERRACOTTA_LIGHT_GRAY, BlockSoundSets.MUD_BRICKS, 1.5f, 3.0f },
        { "dripstone_block", MapColor.TERRACOTTA_BROWN, BlockSoundSets.DRIPSTONE_BLOCK, 1.5f, 1.0f },
        { "sculk",          MapColor.COLOR_BLACK,       BlockSoundSets.SCULK, 0.2f, 0.2f },

        // --- Misc Blocks ---
        { "hay_block",    MapColor.COLOR_YELLOW,      BlockSoundSets.GRASS, 0.5f, 0.5f },
        { "dried_kelp_block",    MapColor.COLOR_GREEN,      BlockSoundSets.GRASS, 0.5f, 2.5f },
        { "sponge",    MapColor.COLOR_YELLOW,      BlockSoundSets.SPONGE, 0.6f, 0.6f },
        { "honeycomb_block",    MapColor.COLOR_ORANGE,      BlockSoundSets.CORAL_BLOCK, 0.6f, 0.6f },
        { "slime_block",    MapColor.GRASS,      BlockSoundSets.SLIME_BLOCK, 0.0f, 0.0f },
        { "honey_block",    MapColor.COLOR_ORANGE,      BlockSoundSets.HONEY_BLOCK, 0.0f, 0.0f },
        { "prismarine",    MapColor.COLOR_CYAN,      BlockSoundSets.STONE, 1.5f, 6.0f },
        { "prismarine_bricks",    MapColor.DIAMOND,      BlockSoundSets.STONE, 1.5f, 6.0f },
        { "dark_prismarine",    MapColor.DIAMOND,      BlockSoundSets.STONE, 1.5f, 6.0f },
        { "sea_lantern",    MapColor.QUARTZ,      BlockSoundSets.GLASS, 0.3f, 0.3f },
        { "pearlescent_froglight",    MapColor.COLOR_PINK,      BlockSoundSets.GRAVEL, 0.3f, 0.3f },
        { "verdant_froglight",    MapColor.GLOW_LICHEN,      BlockSoundSets.FROGLIGHT, 0.3f, 0.3f },
        { "ochre_froglight",    MapColor.SAND,      BlockSoundSets.FROGLIGHT, 0.3f, 0.3f },
        { "bamboo_mosaic",    MapColor.COLOR_YELLOW,      BlockSoundSets.BAMBOO_WOOD, 2.0f, 3.0f },

        // --- New in 1.21.4 ---
        { "pale_oak_leaves",       MapColor.COLOR_LIGHT_GREEN, BlockSoundSets.GRASS, 0.2f, 0.2f },
        { "pale_moss_block",       MapColor.COLOR_LIGHT_GREEN, BlockSoundSets.GRASS, 0.8f, 4.0f },
        { "pale_oak_log",          MapColor.COLOR_LIGHT_GREEN, BlockSoundSets.WOOD,  2.0f, 2.0f },
        { "pale_oak_planks",       MapColor.COLOR_LIGHT_GREEN, BlockSoundSets.WOOD,  2.0f, 3.0f },
        { "resin_block",           MapColor.COLOR_YELLOW,      BlockSoundSets.STONE, 1.5f, 6.0f },
        { "resin_bricks",          MapColor.TERRACOTTA_ORANGE, BlockSoundSets.RESIN_BRICKS, 1.5f, 6.0f },
        { "chiseled_resin_bricks", MapColor.TERRACOTTA_ORANGE, BlockSoundSets.RESIN_BRICKS, 1.5f, 6.0f },

        // --- New in 26.2 ---
        { "cinnabar",          MapColor.COLOR_RED,    BlockSoundSets.STONE, 1.5f, 6.0f },
        { "polished_cinnabar", MapColor.COLOR_RED,    BlockSoundSets.STONE, 1.5f, 6.0f },
        { "cinnabar_bricks",   MapColor.COLOR_RED,    BlockSoundSets.STONE, 1.5f, 6.0f },
        { "chiseled_cinnabar", MapColor.COLOR_RED,    BlockSoundSets.STONE, 1.5f, 6.0f },
        { "sulfur",            MapColor.COLOR_YELLOW, BlockSoundSets.STONE, 1.5f, 6.0f },
        { "potent_sulfur",     MapColor.GOLD,         BlockSoundSets.STONE, 1.5f, 6.0f },
        { "polished_sulfur",   MapColor.COLOR_YELLOW, BlockSoundSets.STONE, 1.5f, 6.0f },
        { "sulfur_bricks",     MapColor.COLOR_YELLOW, BlockSoundSets.STONE, 1.5f, 6.0f },
        { "chiseled_sulfur",   MapColor.COLOR_YELLOW, BlockSoundSets.STONE, 1.5f, 6.0f },

        // --- New in 26.3 ---
        { "yellow_poplar_leaves", MapColor.COLOR_YELLOW, BlockSoundSets.GRASS, 0.2f, 0.2f },
        { "red_poplar_leaves",    MapColor.COLOR_RED,    BlockSoundSets.GRASS, 0.2f, 0.2f },
        { "orange_poplar_leaves", MapColor.COLOR_ORANGE, BlockSoundSets.GRASS, 0.2f, 0.2f },
        { "poplar_log",           MapColor.COLOR_BROWN,  BlockSoundSets.WOOD,  2.0f, 2.0f },
        { "poplar_planks",        MapColor.COLOR_BROWN,  BlockSoundSets.WOOD,  2.0f, 3.0f },

        // --- New in 26.4 ---
        { "polished_calcite",        MapColor.TERRACOTTA_WHITE, BlockSoundSets.CALCITE, 0.75f, 0.75f },
        { "polished_calcite_bricks", MapColor.TERRACOTTA_WHITE, BlockSoundSets.CALCITE, 0.75f, 0.75f },
        { "calcite_pillar",          MapColor.TERRACOTTA_WHITE, BlockSoundSets.CALCITE, 0.75f, 0.75f },
        { "packed_ice_bricks",       MapColor.ICE,              BlockSoundSets.GLASS,   0.5f,  2.5f },
        { "chiseled_packed_ice",     MapColor.ICE,              BlockSoundSets.GLASS,   0.5f,  2.5f },
        { "snow_bricks",             MapColor.SNOW,             BlockSoundSets.SNOW,    0.2f,  0.5f },
    };

    private static BlockBehaviour.Properties buildProps(
            MapColor color, ResourceKey<BlockSoundSet> sound,
            float hardness, float resistance, boolean needsTool) {
        BlockBehaviour.Properties props = BlockBehaviour.Properties.of()
            .mapColor(color).sound(sound).strength(hardness, resistance);
        return needsTool ? props.requiresCorrectToolForDrops() : props;
    }

    /** Glass and leaves: never hide neighbouring faces, suffocate or block the camera. */
    private static BlockBehaviour.Properties seeThrough(BlockBehaviour.Properties props) {
        return props
            .noOcclusion()
            .isSuffocating((state, level, pos) -> false)
            .isViewBlocking((state, level, pos, box) -> false)
            .isRedstoneConductor((state, level, pos) -> false);
    }

    static {
        for (Object[] mat : MATERIALS) {
            String baseName  = (String)    mat[0];
            MapColor color   = (MapColor)  mat[1];
            ResourceKey<BlockSoundSet> sound  = (ResourceKey<BlockSoundSet>) mat[2];
            float hardness   = (float)     mat[3];
            float resistance = (float)     mat[4];

            boolean isLog     = LOG_MATERIALS.contains(baseName);
            boolean isFalling = FALLING_MATERIALS.contains(baseName);
            boolean needsTool = !NO_TOOL_REQUIRED.contains(baseName);
            boolean isLeaves  = LEAVES_MATERIALS.contains(baseName);
            boolean isGlass   = TRANSPARENT_MATERIALS.contains(baseName);

            for (int tier = 0; tier < ModConstants.TIER_COUNT; tier++) {
                String registryName  = ModConstants.TIER_PREFIXES[tier] + "_" + baseName;
                float tierMultiplier = (float) Math.pow(2, tier);

                // In 1.21.2, registerBlock() automatically calls setId() on properties
                final float      fMult       = tierMultiplier;
                final boolean    fNeedsTool  = needsTool;
                final boolean    fIsLog      = isLog;
                final boolean    fIsFalling  = isFalling;
                final boolean    fIsLeaves   = isLeaves;
                final boolean    fIsGlass    = isGlass;
                final MapColor   fColor      = color;
                final ResourceKey<BlockSoundSet>  fSound      = sound;
                final float      fHardness   = hardness;
                final float      fResistance = resistance;

                DeferredHolder<Block, Block> block;

                if (fIsLog) {
                    block = BLOCKS.registerBlock(registryName,
                        RotatedPillarBlock::new,
                        () -> buildProps(fColor, fSound, fHardness * fMult, fResistance * fMult, fNeedsTool));
                } else if (fIsFalling) {
                    block = BLOCKS.registerBlock(registryName,
                        UCFallingBlock::new,
                        () -> buildProps(fColor, fSound, fHardness * fMult, fResistance * fMult, fNeedsTool));
                } else if (fIsGlass) {
                    block = BLOCKS.registerBlock(registryName,
                        UCGlassBlock::new,
                        () -> seeThrough(buildProps(fColor, fSound, fHardness * fMult, fResistance * fMult, fNeedsTool))
                            .isValidSpawn((state, level, pos, type) -> false));
                } else if (fIsLeaves) {
                    block = BLOCKS.registerBlock(registryName,
                        Block::new,
                        () -> seeThrough(buildProps(fColor, fSound, fHardness * fMult, fResistance * fMult, fNeedsTool))
                            .ignitedByLava());
                } else {
                    block = BLOCKS.registerBlock(registryName,
                        Block::new,
                        () -> buildProps(fColor, fSound, fHardness * fMult, fResistance * fMult, fNeedsTool));
                }

                ALL_BLOCKS.put(registryName, block);
            }
        }
    }
}