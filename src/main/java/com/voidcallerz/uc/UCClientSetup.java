package com.voidcallerz.uc;

import com.voidcallerz.uc.registry.UCBlocks;

import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.client.color.block.BlockTintSources;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.GrassColor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

import java.util.List;
import java.util.Set;

/**
 * Biome tints for leaves and grass, grouped the same way as vanilla.
 * Leaves that are in no group (cherry, azalea, pale oak, poplar) already have
 * coloured textures and must not be tinted.
 */
@EventBusSubscriber(modid = ModConstants.MOD_ID, value = Dist.CLIENT)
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

    private static final BlockTintSource FOLIAGE_TINT = new BlockTintSource() {
        @Override
        public int color(BlockState state) {
            return FOLIAGE_DEFAULT;
        }

        @Override
        public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
            return BiomeColors.getAverageFoliageColor(level, pos);
        }
    };

    private static final BlockTintSource GRASS_TINT = new BlockTintSource() {
        @Override
        public int color(BlockState state) {
            return GrassColor.getDefaultColor();
        }

        @Override
        public int colorInWorld(BlockState state, BlockAndTintGetter level, BlockPos pos) {
            return BiomeColors.getAverageGrassColor(level, pos);
        }

        @Override
        public int colorAsTerrainParticle(BlockState state, BlockAndTintGetter level, BlockPos pos) {
            return -1;  // break particles are dirt, so no green
        }
    };

    private static final BlockTintSource EVERGREEN_TINT = BlockTintSources.constant(FOLIAGE_EVERGREEN);
    private static final BlockTintSource BIRCH_TINT     = BlockTintSources.constant(FOLIAGE_BIRCH);

    @SubscribeEvent
    public static void onRegisterBlockColors(RegisterColorHandlersEvent.BlockTintSources event) {
        UCBlocks.ALL_BLOCKS.forEach((name, holder) -> {
            Block  block = holder.get();
            String base  = stripTier(name);

            if (BIOME_TINTED.contains(base)) {
                event.register(List.of(FOLIAGE_TINT), block);
            } else if (EVERGREEN.contains(base)) {
                event.register(List.of(EVERGREEN_TINT), block);
            } else if (BIRCH.contains(base)) {
                event.register(List.of(BIRCH_TINT), block);
            } else if (GRASS_TINTED.contains(base)) {
                event.register(List.of(GRASS_TINT), block);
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
