package me.whosboss22.vacuumtubes.utils.better_block;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Block that utilizes block entities to store state data
 */
public abstract class BetterBlock extends Block implements EntityBlock {
    private BetterBlockEntity blockEntity;

    public BetterBlock(Properties properties) {
        super(properties);
    }

    protected abstract BetterBlockEntity createBlockEntity(BlockPos pos, BlockState state);

    @Override
    public final BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return createBlockEntity(pos, state);
    }

    @Override
    protected void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        blockEntity = (BetterBlockEntity) level.getBlockEntity(pos);
    }

    public BetterBlockEntity getBlockEntity() {
        return blockEntity;
    }
}
