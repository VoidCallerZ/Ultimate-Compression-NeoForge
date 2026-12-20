package com.voidcallerz.uc;

import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

public class UCGlassBlock extends Block{
    public UCGlassBlock(BlockBehaviour.Properties props) {
        super(props);
    }

    protected boolean skipRendering(BlockState state, BlockState adjacentState, Direction direction) {
        return adjacentState.is(this) || super.skipRendering(state, adjacentState, direction);
    }

    protected float getShaderBrightness(BlockState state, BlockGetter level, BlockPos pos) {
        return 1.0F;
    }
}
