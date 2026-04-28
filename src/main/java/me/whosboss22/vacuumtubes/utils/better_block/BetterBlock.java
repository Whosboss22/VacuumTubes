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

    protected void onPlaced(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {

    }

    @Override
    protected final void onPlace(BlockState state, Level level, BlockPos pos, BlockState oldState, boolean movedByPiston) {
        super.onPlace(state, level, pos, oldState, movedByPiston);
        blockEntity = (BetterBlockEntity) level.getBlockEntity(pos);
        onPlaced(state, level, pos, oldState, movedByPiston);
    }

    public <T> T getSavedData(String name) {
        return blockEntity.getSavedData(name);
    }

    public void setSavedData(String name, Object object) {
        blockEntity.setSavedData(name, object);
    }
}
