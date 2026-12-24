package com.voidcallerz.uc.command;

import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.voidcallerz.uc.ModConstants;
import com.voidcallerz.uc.registry.UCBlocks;

import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandPermissionLevels;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

import java.util.ArrayList;
import java.util.List;

/**
 * Dev-only commands for checking every block in the mod at once.
 *
 *   /uc blocks   place every registered block in a grid on a stone platform
 *   /uc clear    remove the grid placed by the last /uc blocks
 *   /uc audit    report blocks that require a tool but are in no mineable tag
 *                (those drop nothing when mined, with any tool)
 *
 * Requires permission level 2 (cheats / op).
 */
@EventBusSubscriber(modid = ModConstants.MOD_ID)
public class UCDebugCommand {

    /** Blocks per row in the grid. */
    private static final int COLUMNS = 16;
    /** Distance between blocks — 2 leaves a one-block gap so each is mineable alone. */
    private static final int SPACING = 2;
    /** Air blocks cleared above each placed block. */
    private static final int HEADROOM = 3;

    // Remembered so /uc clear knows what to tear down.
    private static BlockPos lastOrigin = null;
    private static int lastCount = 0;

    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
            Commands.literal("uc")
                .requires(Commands.hasPermission(CommandPermissionLevels.LEVEL_GAMEMASTERS))
                .then(Commands.literal("blocks").executes(ctx -> placeBlocks(ctx.getSource())))
                .then(Commands.literal("clear").executes(ctx -> clearGrid(ctx.getSource())))
                .then(Commands.literal("audit").executes(ctx -> audit(ctx.getSource())))
        );
    }

    // ------------------------------------------------------------------
    // /uc blocks
    // ------------------------------------------------------------------

    private static int placeBlocks(CommandSourceStack src) throws CommandSyntaxException {
        ServerPlayer player = src.getPlayerOrException();
        ServerLevel  level  = src.getLevel();

        // Start two blocks away so the player isn't buried in the grid.
        BlockPos origin = player.blockPosition().offset(2, 0, 2);
        lastOrigin = origin;

        int i = 0;
        for (var holder : UCBlocks.ALL_BLOCKS.values()) {
            BlockPos pos = cellPos(origin, i);

            // Floor first — falling blocks need support or they drop away.
            level.setBlockAndUpdate(pos.below(), Blocks.SMOOTH_STONE.defaultBlockState());
            // Walkway between the blocks, so you can reach them all.
            level.setBlockAndUpdate(pos.below().east(), Blocks.SMOOTH_STONE.defaultBlockState());
            level.setBlockAndUpdate(pos.below().south(), Blocks.SMOOTH_STONE.defaultBlockState());

            for (int y = 0; y < HEADROOM; y++) {
                level.setBlockAndUpdate(pos.above(y + 1), Blocks.AIR.defaultBlockState());
            }

            level.setBlockAndUpdate(pos, holder.get().defaultBlockState());
            i++;
        }

        lastCount = i;
        final int placed = i;
        final int rows = (placed + COLUMNS - 1) / COLUMNS;
        src.sendSuccess(() -> Component.literal(
            "Placed " + placed + " blocks in a " + COLUMNS + " x " + rows + " grid."
        ).withStyle(ChatFormatting.GREEN), true);
        return placed;
    }

    // ------------------------------------------------------------------
    // /uc clear
    // ------------------------------------------------------------------

    private static int clearGrid(CommandSourceStack src) {
        if (lastOrigin == null) {
            src.sendFailure(Component.literal("Nothing to clear — run /uc blocks first."));
            return 0;
        }
        ServerLevel level = src.getLevel();

        for (int i = 0; i < lastCount; i++) {
            BlockPos pos = cellPos(lastOrigin, i);
            level.setBlockAndUpdate(pos, Blocks.AIR.defaultBlockState());
            level.setBlockAndUpdate(pos.below(), Blocks.AIR.defaultBlockState());
            level.setBlockAndUpdate(pos.below().east(), Blocks.AIR.defaultBlockState());
            level.setBlockAndUpdate(pos.below().south(), Blocks.AIR.defaultBlockState());
        }

        final int cleared = lastCount;
        lastOrigin = null;
        lastCount = 0;
        src.sendSuccess(() -> Component.literal("Cleared " + cleared + " blocks.")
            .withStyle(ChatFormatting.GREEN), true);
        return cleared;
    }

    // ------------------------------------------------------------------
    // /uc audit
    // ------------------------------------------------------------------

    private static int audit(CommandSourceStack src) {
        List<String> noDrops = new ArrayList<>();
        List<String> multiTier = new ArrayList<>();

        for (var entry : UCBlocks.ALL_BLOCKS.entrySet()) {
            Block      block = entry.getValue().get();
            BlockState state = block.defaultBlockState();

            boolean mineable =
                   state.is(BlockTags.MINEABLE_WITH_PICKAXE)
                || state.is(BlockTags.MINEABLE_WITH_AXE)
                || state.is(BlockTags.MINEABLE_WITH_SHOVEL)
                || state.is(BlockTags.MINEABLE_WITH_HOE);

            // Requires the correct tool but no tool is declared correct for it
            // -> mining it drops nothing, with any tool, silently.
            if (state.requiresCorrectToolForDrops() && !mineable) {
                noDrops.add(entry.getKey());
            }

            int tiers = 0;
            if (state.is(BlockTags.NEEDS_STONE_TOOL))   tiers++;
            if (state.is(BlockTags.NEEDS_IRON_TOOL))    tiers++;
            if (state.is(BlockTags.NEEDS_DIAMOND_TOOL)) tiers++;
            if (tiers > 1) {
                multiTier.add(entry.getKey());
            }
        }

        report(src, "Requires a tool but is in no mineable tag (drops nothing)", noDrops);
        report(src, "In more than one needs_*_tool tag (highest tier wins)", multiTier);

        if (noDrops.isEmpty() && multiTier.isEmpty()) {
            src.sendSuccess(() -> Component.literal(
                "Audit clean — all " + UCBlocks.ALL_BLOCKS.size() + " blocks look correct."
            ).withStyle(ChatFormatting.GREEN), false);
        }
        return noDrops.size() + multiTier.size();
    }

    private static void report(CommandSourceStack src, String title, List<String> names) {
        if (names.isEmpty()) return;
        src.sendSuccess(() -> Component.literal(title + ": " + names.size())
            .withStyle(ChatFormatting.RED), false);
        for (String n : names) {
            src.sendSuccess(() -> Component.literal("  " + n)
                .withStyle(ChatFormatting.GRAY), false);
        }
    }

    // ------------------------------------------------------------------

    private static BlockPos cellPos(BlockPos origin, int index) {
        int col = index % COLUMNS;
        int row = index / COLUMNS;
        return origin.offset(col * SPACING, 0, row * SPACING);
    }
}
