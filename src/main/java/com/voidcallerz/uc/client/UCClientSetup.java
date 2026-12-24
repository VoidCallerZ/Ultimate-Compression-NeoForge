package com.voidcallerz.uc.client;

import com.voidcallerz.uc.ModConstants;
import com.voidcallerz.uc.registry.UCBlocks;

import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.world.level.GrassColor;
import net.minecraft.world.level.block.Block;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

import java.util.Set;

/**
 * Biome tints for leaves and grass, grouped the same way as vanilla.
 * Leaves that are in no group (cherry, azalea, pale oak, poplar) already have
 * coloured textures and must not be tinted.
 */
@EventBusSubscriber(modid = ModConstants.MOD_ID, value = Dist.CLIENT,
                    bus = EventBusSubscriber.Bus.MOD)
public class UCClientSetup {

    private static final Set<String> BIOME_TINTED = Set.of(
        "oak_leaves", "jungle_leaves", "acacia_leaves",
        "dark_oak_leaves", "mangrove_leaves"
    );
    private static final Set<String> EVERGREEN    = Set.of("spruce_leaves");
    private static final Set<String> BIRCH        = Set.of("birch_leaves");
    private static final Set<String> GRASS_TINTED = Set.of("grass_block");

    // Vanilla foliage colours. Written out because the FoliageColor names
    // changed between Minecraft versions while the values did not.
    private static final int FOLIAGE_DEFAULT   = -12012264;
    private static final int FOLIAGE_EVERGREEN = -10380959;
    private static final int FOLIAGE_BIRCH     = -8345771;
    private static final int FOLIAGE_MANGROVE  = -7158200;

    @SubscribeEvent
    public static void onRegisterBlockColors(RegisterColorHandlersEvent.Block event) {
        UCBlocks.ALL_BLOCKS.forEach((name, holder) -> {
            Block  block = holder.get();
            String base  = stripTier(name);

            if (BIOME_TINTED.contains(base)) {
                event.register((state, level, pos, tint) ->
                        level != null && pos != null
                            ? BiomeColors.getAverageFoliageColor(level, pos)
                            : FOLIAGE_DEFAULT,
                    block);
            } else if (EVERGREEN.contains(base)) {
                event.register((state, level, pos, tint) -> FOLIAGE_EVERGREEN, block);
            } else if (BIRCH.contains(base)) {
                event.register((state, level, pos, tint) -> FOLIAGE_BIRCH, block);
            } else if (GRASS_TINTED.contains(base)) {
                event.register((state, level, pos, tint) ->
                        level != null && pos != null
                            ? BiomeColors.getAverageGrassColor(level, pos)
                            : GrassColor.getDefaultColor(),
                    block);
            }
        });
    }

    // Inventory colours. From 1.21.4 on these live in assets/uc/items/*.json instead.
    @SubscribeEvent
    public static void onRegisterItemColors(RegisterColorHandlersEvent.Item event) {
        UCBlocks.ALL_BLOCKS.forEach((name, holder) -> {
            Block  block = holder.get();
            String base  = stripTier(name);

            if (base.equals("mangrove_leaves")) {
                event.register((stack, tint) -> FOLIAGE_MANGROVE, block);
            } else if (BIOME_TINTED.contains(base)) {
                event.register((stack, tint) -> FOLIAGE_DEFAULT, block);
            } else if (EVERGREEN.contains(base)) {
                event.register((stack, tint) -> FOLIAGE_EVERGREEN, block);
            } else if (BIRCH.contains(base)) {
                event.register((stack, tint) -> FOLIAGE_BIRCH, block);
            } else if (GRASS_TINTED.contains(base)) {
                event.register((stack, tint) -> GrassColor.getDefaultColor(), block);
            }
        });
    }

    private static String stripTier(String registryName) {
        for (String prefix : ModConstants.TIER_PREFIXES) {
            if (registryName.startsWith(prefix + "_")) {
                return registryName.substring(prefix.length() + 1);
            }
        }
        return registryName;
    }
}
