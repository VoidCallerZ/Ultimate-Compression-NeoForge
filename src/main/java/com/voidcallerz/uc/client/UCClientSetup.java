package com.voidcallerz.uc.client;

import com.voidcallerz.uc.ModConstants;
import com.voidcallerz.uc.registry.UCBlocks;

import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.world.level.FoliageColor;
import net.minecraft.world.level.GrassColor;
import net.minecraft.world.level.block.Block;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

import java.util.Set;

@EventBusSubscriber(modid = ModConstants.MOD_ID, value = Dist.CLIENT,
                    bus = EventBusSubscriber.Bus.MOD)
public class UCClientSetup {

    private static final Set<String> BIOME_TINTED = Set.of(
        "oak_leaves", "jungle_leaves", "acacia_leaves",
        "dark_oak_leaves", "mangrove_leaves"
    );
    private static final Set<String> EVERGREEN = Set.of("spruce_leaves");
    private static final Set<String> BIRCH     = Set.of("birch_leaves");
    private static final Set<String> GRASS_TINTED = Set.of("grass_block");

    @SubscribeEvent
    public static void onBlockColors(RegisterColorHandlersEvent.Block event) {
        UCBlocks.ALL_BLOCKS.forEach((name, holder) -> {
            Block  block = holder.get();
            String base  = stripTier(name);

            if (BIOME_TINTED.contains(base)) {
                event.register((state, level, pos, tint) ->
                        level != null && pos != null
                            ? BiomeColors.getAverageFoliageColor(level, pos)
                            : FoliageColor.getDefaultColor(),
                    block);
            } else if (EVERGREEN.contains(base)) {
                event.register((state, level, pos, tint) ->
                    FoliageColor.getEvergreenColor(), block);
            } else if (BIRCH.contains(base)) {
                event.register((state, level, pos, tint) ->
                    FoliageColor.getBirchColor(), block);
            } else if (GRASS_TINTED.contains(base)) {
                event.register((state, level, pos, tint) -> 
                    level != null && pos != null
                        ? BiomeColors.getAverageGrassColor(level, pos)
                        : GrassColor.getDefaultColor(),
                    block);
            }
        });
    }

    @SubscribeEvent
    public static void onItemColors(RegisterColorHandlersEvent.Item event) {
        UCBlocks.ALL_BLOCKS.forEach((name, holder) -> {
            Block  block = holder.get();
            String base  = stripTier(name);

            // No biome context in an inventory — use the fixed fallbacks
            if (BIOME_TINTED.contains(base)) {
                event.register((stack, tint) -> FoliageColor.getDefaultColor(), block);
            } else if (EVERGREEN.contains(base)) {
                event.register((stack, tint) -> FoliageColor.getEvergreenColor(), block);
            } else if (BIRCH.contains(base)) {
                event.register((stack, tint) -> FoliageColor.getBirchColor(), block);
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