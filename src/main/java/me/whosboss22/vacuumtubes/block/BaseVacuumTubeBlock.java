package me.whosboss22.vacuumtubes.block;

import me.whosboss22.vacuumtubes.block.blockentity.BaseVacuumTubeBlockEntity;
import me.whosboss22.vacuumtubes.utils.better_block.BetterBlock;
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
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;


public abstract class BaseVacuumTubeBlock extends BetterBlock implements EntityBlock {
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

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CONNECTED_DOWN, CONNECTED_UP, CONNECTED_NORTH, CONNECTED_SOUTH, CONNECTED_EAST, CONNECTED_WEST);
    }

    // --CONNECTION FUNCTIONALITY--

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

    public int getMaxConnections() {
        return 6;
    }

    public boolean canConnectInDirection(Level level, BlockState state, Direction dir) {
        return true;
    }

    public final boolean isConnected(BlockState state, Direction dir) {
        return state.getValue(getConnectionProperty(dir));
    }

    public final int getNumConnections(BlockState state) {
        int ret = 0;
        for (BooleanProperty connectionProperty : new BooleanProperty[] {CONNECTED_DOWN, CONNECTED_UP, CONNECTED_NORTH, CONNECTED_SOUTH, CONNECTED_EAST, CONNECTED_WEST}) {
            if (state.getValue(connectionProperty)) ret++;
        }
        return ret;
    }

    public final List<Direction> getDirectionsConnected(BlockState state) {
        ArrayList<Direction> ret = new ArrayList<>();
        for (Direction dir : new Direction[] {Direction.DOWN, Direction.UP, Direction.NORTH, Direction.SOUTH, Direction.EAST, Direction.WEST}) {
            if (state.getValue(getConnectionProperty(dir))) ret.add(dir);
        }
        return ret;
    }

    /**
     * Attempts to add a connection in a given direction
     */
    public final void addConnection(BlockState state, Level level, BlockPos pos, Direction dir) {
        BlockPos fromPos = pos.offset(dir.getStepX(), dir.getStepY(), dir.getStepZ());
        BlockState fromState = level.getBlockState(fromPos);
        Block fromBlock = fromState.getBlock();

        if (fromBlock instanceof BaseVacuumTubeBlock fromVacuumTubeBlock
            // Checks if neither blocks have their connection slots filled
            && getNumConnections(state) < getMaxConnections()
            && getNumConnections(fromState) < fromVacuumTubeBlock.getMaxConnections()
            // Checks if blocks are allowed to connect
            && (canConnectInDirection(level, state, dir))
            && (fromVacuumTubeBlock.canConnectInDirection(level, fromState, dir.getOpposite()))
        ) {
            state = state.setValue(getConnectionProperty(dir), true);
            level.setBlock(pos, state, Block.UPDATE_ALL);
            level.setBlock(fromPos, fromState.setValue(getConnectionProperty(dir.getOpposite()), true), Block.UPDATE_ALL);
        }
    }

    /**
     * Attempts to delete a connection in a given direction
     */
    public final void deleteConnection(BlockState state, Level level, BlockPos pos, Direction dir) {
        if (state.getValue(getConnectionProperty(dir))) {
            state = state.setValue(getConnectionProperty(dir), false);
            level.setBlock(pos, state, Block.UPDATE_ALL);
        }
    }

    private Direction getDirectionToNeighbor(BlockPos pos, BlockPos fromPos) {
        return Direction.fromDelta(fromPos.getX() - pos.getX(),
            fromPos.getY() - pos.getY(),
            fromPos.getZ() - pos.getZ()
        );
    }

    /**
     * Tries to make a new connection to new neighbors, or remove a connection to gone neighbors
     */
    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        if (!level.isClientSide && !isMoving) {
            // Managing Connections
            Direction dir = getDirectionToNeighbor(pos, fromPos);
            BlockState neighborState = level.getBlockState(fromPos);

            if (neighborState.getBlock() instanceof BaseVacuumTubeBlock) {
                // New friend!
                if (getNumConnections(state) < getMaxConnections()) {
                    addConnection(state, level, pos, dir);
                }
            } else {
                // Friend left :(
                deleteConnection(state, level, pos, dir);
            }
        }
    }

    // --PACKAGE FUNCTIONALITY--

    protected void onPackageReceived(Level level, BlockPos pos, Direction dirReceivedFrom) { }

    private static void propagatePackage(BlockPos posPackageHolder, BaseVacuumTubeBlockEntity blockEntity) {
        var vacuumTubePackage = blockEntity.getPackage();
        var level = blockEntity.getLevel();

        // Package may have been stopped/deleted between propagations or lack the ability to continue
        if (level == null || vacuumTubePackage == null || !vacuumTubePackage.canMoveBetweenBlocks())
            return;

        var dir = vacuumTubePackage.getMovementDirection();
        BlockPos posDest = posPackageHolder.offset(dir.getStepX(), dir.getStepY(), dir.getStepZ());
        var stateDest = level.getBlockState(posDest);
        var blockDest = stateDest.getBlock();

        if (blockDest instanceof BaseVacuumTubeBlock blockDestGood) {
            var blockEntityDest = (BaseVacuumTubeBlockEntity) blockDestGood.getBlockEntity();
            if (blockEntityDest.hasPackage())
                return;

            // Moving!
            Level newLevel = blockEntityDest.getLevel();
            if (newLevel != null) {
                vacuumTubePackage.addProgress(-1);
                blockEntity.movePackage(blockEntityDest);
                blockDestGood.onPackageReceived(newLevel, posDest, dir.getOpposite());

                propagatePackage(posDest, blockEntity);
            }
        }
    }

    private void sendPackage(BlockPos senderPos, BaseVacuumTubeBlockEntity blockEntity) {
        propagatePackage(senderPos, blockEntity);
    }

    private void updatePackage(Level level, BlockPos pos, BaseVacuumTubeBlockEntity blockEntity) {
        var vacuumTubePackage = blockEntity.getPackage();
        if (level != null && !level.isClientSide() && vacuumTubePackage != null && vacuumTubePackage.move()) {
            sendPackage(pos, blockEntity);
        }
    }

    // --GENERAL FUNCTIONALITY--

    /**
     * Drop package inventory
     */
    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        if (!state.is(newState.getBlock())) {
            ((BaseVacuumTubeBlockEntity) getBlockEntity())
                .getPackage().dropContents(level, pos);
            level.updateNeighbourForOutputSignal(pos, state.getBlock());
        }
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    public final @Nullable <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        return BaseVacuumTubeBlock::ticker;
    }

    private static <T extends BlockEntity> void ticker(Level level, BlockPos blockPos, BlockState blockState, T t) {
        var block = (BaseVacuumTubeBlock) blockState.getBlock();
        var blockEntity = (BaseVacuumTubeBlockEntity) block.getBlockEntity();
        block.updatePackage(level, blockPos, blockEntity);
        block.update(blockEntity.getLevel(), blockPos, blockState, block);
    }

    protected void update(Level level, BlockPos blockPos, BlockState blockState, BaseVacuumTubeBlock block) {

    }
}