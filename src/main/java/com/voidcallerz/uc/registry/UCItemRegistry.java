package com.voidcallerz.uc.registry;

import com.voidcallerz.uc.ModConstants;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredHolder;

import java.util.LinkedHashMap;
import java.util.Map;

public class UCItemRegistry {

    public static final DeferredRegister<Item> ITEMS =
        DeferredRegister.create(net.minecraft.core.registries.BuiltInRegistries.ITEM, ModConstants.MOD_ID);

    // All registered compressed items, keyed by registry name
    public static final Map<String, DeferredHolder<Item, Item>> ALL_ITEMS = new LinkedHashMap<>();

    // -------------------------------------------------------------------------
    // The UC Compressor — used as a center ingredient in crafting recipes
    // to avoid conflicts with vanilla 9-in-3x3 recipes (e.g. 9 iron ingots).
    // Registered separately so it can be referenced directly in code if needed.
    // stacksTo(1) so it behaves like a tool rather than a stackable resource.
    // -------------------------------------------------------------------------
    public static final DeferredHolder<Item, Item> UC_COMPRESSOR =
        ITEMS.register("compression_catalyst", () -> new Item(new Item.Properties().stacksTo(1)) {
            @Override
            public net.minecraft.world.item.ItemStack getCraftingRemainingItem(
                    net.minecraft.world.item.ItemStack stack) {
                // Return a copy of itself so it stays in the crafting grid
                // after being used as the center ingredient
                return stack.copy();
            }

            @Override
            public boolean hasCraftingRemainingItem(net.minecraft.world.item.ItemStack stack) {
                return true;
            }
        });

    // -------------------------------------------------------------------------
    // Item definitions
    // Each entry is: registry_name, burnTime (0 = not a fuel)
    //
    // Only single compressed tier — items don't have a double compressed variant.
    // To add a new item in the future, just add one line here.
    // -------------------------------------------------------------------------
    private static final Object[][] ITEMS_LIST = {

        // --- Raw materials ---
        { "compressed_raw_iron",        0 },
        { "compressed_raw_gold",        0 },
        { "compressed_raw_copper",      0 },

        // --- Ingots ---
        { "compressed_iron_ingot",      0 },
        { "compressed_gold_ingot",      0 },
        { "compressed_copper_ingot",    0 },
        { "compressed_netherite_ingot", 0 },

        // --- Gems ---
        { "compressed_diamond",         0 },
        { "compressed_emerald",         0 },
        { "compressed_amethyst_shard",  0 },
        { "compressed_quartz",          0 },

        // --- Dusts & misc ---
        { "compressed_lapis",           0 },
        { "compressed_redstone",        0 },
        { "compressed_flint",           0 },
        { "compressed_stick",           900 },
        { "compressed_leather",         0 },
        { "compressed_bone",            0 },
        { "compressed_string",          0 },
        { "compressed_feather",         0 },

        // --- Nuggets ---
        { "compressed_iron_nugget",     0 },
        { "compressed_gold_nugget",     0 },

        // --- Fuels (burnTime in ticks — vanilla coal = 1600, compressed = 9x = 14400) ---
        { "compressed_coal",            14400 },
        { "compressed_blaze_rod",       11200 },
        { "compressed_charcoal",        14400 },

        // --- Mob Drops ---
        { "compressed_gunpowder",       0 },
        { "compressed_rotten_flesh",    0 },
        { "compressed_arrow",           0 },
        { "compressed_bone_meal",       0 },
        { "compressed_spider_eye",      0 },
        { "compressed_ender_pearl",     0 },
        { "compressed_blaze_powder",    0 },
        { "compressed_slime_ball",      0 },
        { "compressed_phantom_membrane", 0 },
        { "compressed_ghast_tear",      0 },
        { "compressed_echo_shard",      0 },
        { "compressed_shulker_shell",   0 },
        { "compressed_breeze_rod",      0 },
        { "compressed_netherite_scrap", 0 },

        // --- Sugar Cane ---
        { "compressed_paper",           0 },
        { "compressed_sugar",           0 },
        { "compressed_sugar_cane",      0 },

        // --- Crops ---
        { "compressed_wheat",           0 },
        { "compressed_wheat_seeds",     0 },
        { "compressed_carrot",          0 },
        { "compressed_potato",          0 },
        { "compressed_beetroot",        0 },
        { "compressed_melon_slice",     0 },
        { "compressed_kelp",            0 },
        { "compressed_dried_kelp",      0 },
        { "compressed_nether_wart",     0 },
        { "compressed_cocoa_beans",     0 },
        { "compressed_bamboo",          0 },
        { "compressed_sweet_berries",   0 },
        { "compressed_glow_berries",    0 },

        // --- Dyes ---
        { "compressed_white_dye",       0 },
        { "compressed_light_gray_dye",  0 },
        { "compressed_gray_dye",        0 },
        { "compressed_black_dye",       0 },
        { "compressed_brown_dye",       0 },
        { "compressed_red_dye",         0 },
        { "compressed_orange_dye",      0 },
        { "compressed_yellow_dye",      0 },
        { "compressed_lime_dye",        0 },
        { "compressed_green_dye",       0 },
        { "compressed_cyan_dye",        0 },
        { "compressed_light_blue_dye",  0 },
        { "compressed_blue_dye",        0 },
        { "compressed_purple_dye",      0 },
        { "compressed_magenta_dye",     0 },
        { "compressed_pink_dye",        0 },

        // --- Other ---
        { "compressed_clay_ball",       0 },
        { "compressed_brick",           0 },
        { "compressed_nether_brick",    0 },
        { "compressed_snowball",        0 },
        { "compressed_honeycomb",       0 },
        { "compressed_rabbit_hide",     0 },
        { "compressed_ink_sac",         0 },
        { "compressed_glow_ink_sac",    0 },
        { "compressed_egg",             0 },
    };

    // -------------------------------------------------------------------------
    // Auto-registration
    // -------------------------------------------------------------------------
    static {
        for (Object[] entry : ITEMS_LIST) {
            String name     = (String) entry[0];
            int    burnTime = (int)    entry[1];

            DeferredHolder<Item, Item> item;

            if (burnTime > 0) {
                final int finalBurnTime = burnTime;
                item = ITEMS.register(name, () -> new Item(new Item.Properties()) {
                    @Override
                    public int getBurnTime(net.minecraft.world.item.ItemStack stack,
                                          @org.jetbrains.annotations.Nullable net.minecraft.world.item.crafting.RecipeType<?> recipeType) {
                        return finalBurnTime;
                    }
                });
            } else {
                item = ITEMS.register(name, () -> new Item(new Item.Properties()));
            }

            ALL_ITEMS.put(name, item);
        }
    }
}