package me.whosboss22.vacuumtubes.block;

import com.mojang.serialization.MapCodec;
import me.whosboss22.vacuumtubes.block.blockentity.*;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.material.MapColor;
import org.jetbrains.annotations.NotNull;

public class RouterBlock extends BaseVacuumTubeBlock {

    public RouterBlock(Properties properties) {
        super(properties.mapColor(MapColor.COLOR_LIGHT_GRAY));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
    }

    @Override
    protected BaseVacuumTubeBlockEntity createVacuumTubeBlockEntity(BlockPos pos, BlockState state) {
        return new RouterBlockEntity(pos, state);
    }

    @Override
    protected int getMaxConnections() {
        return 4;
    }

    @Override
    public boolean canConnectInDirection(Level level, BlockState state, Direction dir) {
        return dir == Direction.NORTH || dir == Direction.SOUTH || dir == Direction.EAST || dir == Direction.WEST;
    }

    @Override
    protected @NotNull MapCodec<RouterBlock> codec() {
        return simpleCodec(RouterBlock::new);
    }
}