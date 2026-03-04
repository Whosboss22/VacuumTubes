package me.whosboss22.vacuumtubes.block;

import me.whosboss22.vacuumtubes.block.blockentity.BaseVacuumTubeBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;

import java.util.*;


public abstract class BaseVacuumTubeBlock extends Block implements EntityBlock {
    static final BooleanProperty CONNECTED_DOWN = BooleanProperty.create("connected_down");
    static final BooleanProperty CONNECTED_UP = BooleanProperty.create("connected_up");
    static final BooleanProperty CONNECTED_NORTH = BooleanProperty.create("connected_north");
    static final BooleanProperty CONNECTED_SOUTH = BooleanProperty.create("connected_south");
    static final BooleanProperty CONNECTED_EAST = BooleanProperty.create("connected_east");
    static final BooleanProperty CONNECTED_WEST = BooleanProperty.create("connected_west");

    public BaseVacuumTubeBlock(BlockBehaviour.Properties properties) {
        super(properties);
        this.registerDefaultState(this.defaultBlockState()
                .setValue(CONNECTED_DOWN, false)
                .setValue(CONNECTED_UP, false)
                .setValue(CONNECTED_NORTH, false)
                .setValue(CONNECTED_SOUTH, false)
                .setValue(CONNECTED_EAST, false)
                .setValue(CONNECTED_WEST, false)
        );
    }


    abstract protected BaseVacuumTubeBlockEntity createVacuumTubeBlockEntity(BlockPos pos, BlockState state);

    @Override
    public final BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return createVacuumTubeBlockEntity(pos, state);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CONNECTED_DOWN, CONNECTED_UP, CONNECTED_NORTH, CONNECTED_SOUTH, CONNECTED_EAST, CONNECTED_WEST);
    }


    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> type) {
        return BaseVacuumTubeBlockEntity::tick;
    }


    public int getMaxConnections() {
        return 6;
    }

    public boolean canConnectInDirection(Level level, BlockState state, Direction dir) {
        return true;
    }

    public final BooleanProperty getConnectionProperty(Direction dir) {
        return switch (dir) {
            case Direction.DOWN -> CONNECTED_DOWN;
            case Direction.UP -> CONNECTED_UP;
            case Direction.NORTH -> CONNECTED_NORTH;
            case Direction.SOUTH -> CONNECTED_SOUTH;
            case Direction.EAST -> CONNECTED_EAST;
            case Direction.WEST -> CONNECTED_WEST;
        };
    }

    // checks if a connection is present in a direction
    public final boolean hasConnection(BlockState state, Direction dir) {
        return state.getValue(getConnectionProperty(dir));
    }

    public final void tryAddConnection(BlockState state, Level level, BlockPos pos, Direction dir) {
        BlockPos fromPos = pos.offset(dir.getStepX(), dir.getStepY(), dir.getStepZ());
        BlockState fromState = level.getBlockState(fromPos);
        Block fromBlock = fromState.getBlock();
        if (fromBlock instanceof BaseVacuumTubeBlock fromVacuumTubeBlock
                // both don't have their connection slots filled
                && getNumConnections(state) < getMaxConnections()
                && getNumConnections(fromState) < fromVacuumTubeBlock.getMaxConnections()
                // both are allowed to connect
                && (canConnectInDirection(level, state, dir))
                && (fromVacuumTubeBlock.canConnectInDirection(level, fromState, dir.getOpposite()))
            ) {
            state = state.setValue(getConnectionProperty(dir), true);
            level.setBlock(pos, state, Block.UPDATE_ALL);
            level.setBlock(fromPos, fromState.setValue(getConnectionProperty(dir.getOpposite()), true), Block.UPDATE_ALL);

            var blockEntity = (BaseVacuumTubeBlockEntity) level.getBlockEntity(pos);
            if (blockEntity != null) blockEntity.onNewConnection(level, pos, dir);
        }
    }

    public final void tryRemoveConnection(BlockState state, Level level, BlockPos pos, Direction dir) {
        if (state.getValue(getConnectionProperty(dir))) {
            state = state.setValue(getConnectionProperty(dir), false);
            level.setBlock(pos, state, Block.UPDATE_ALL);

            var blockEntity = (BaseVacuumTubeBlockEntity) level.getBlockEntity(pos);
            if (blockEntity != null) blockEntity.onRemovedConnection(level, pos, dir);
        }
    }

    public final int getNumConnections(BlockState state) {
        int ret = 0;
        for (BooleanProperty connectionProperty : new BooleanProperty[] {CONNECTED_DOWN, CONNECTED_UP, CONNECTED_NORTH, CONNECTED_SOUTH, CONNECTED_EAST, CONNECTED_WEST}) {
            if (state.getValue(connectionProperty)) ret++;
        }
        return ret;
    }

    public final ArrayList<Direction> getDirectionsConnected(BlockState state) {
        ArrayList<Direction> ret = new ArrayList<>();
        for (Direction dir : new Direction[] {Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST}) {
            if (state.getValue(getConnectionProperty(dir))) ret.add(dir);
        }
        return ret;
    }


    Direction getDirectionToNeighbor(BlockPos pos, BlockPos fromPos) {
        return Direction.fromDelta(fromPos.getX() - pos.getX(),
                fromPos.getY() - pos.getY(),
                fromPos.getZ() - pos.getZ()
            );
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        if (!level.isClientSide) {
            // Managing Connections
            Direction dir = getDirectionToNeighbor(pos, fromPos);
            BlockState neighborState = level.getBlockState(fromPos);

            if (neighborState.getBlock() instanceof BaseVacuumTubeBlock) {
                if (getNumConnections(state) < getMaxConnections()) {
                    tryAddConnection(state, level, pos, dir);
                }
            } else {
                tryRemoveConnection(state, level, pos, dir);
            }
        }
    }

    //TODO: delegate remove logic to the blockEntity
    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            if (level.getBlockEntity(pos) instanceof BaseVacuumTubeBlockEntity blockEntity && blockEntity.vacuumTubePackage != null ) {
                blockEntity.onRemove(level, pos);
                level.updateNeighbourForOutputSignal(pos, state.getBlock());
            }
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }
}