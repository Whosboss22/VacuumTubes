package me.whosboss22.vacuumtubes.block;

import com.mojang.serialization.MapCodec;
import me.whosboss22.vacuumtubes.block.blockentity.BaseVacuumTubeBlockEntity;
import me.whosboss22.vacuumtubes.block.blockentity.VacuumTubeLauncherBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Containers;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.BlockHitResult;
import org.jetbrains.annotations.NotNull;

public class VacuumTubeLauncherBlock extends BaseVacuumTubeBlock {
    public static final DirectionProperty FACING = BlockStateProperties.FACING;
    static final BooleanProperty POWERED = BooleanProperty.create("powered");

    public VacuumTubeLauncherBlock(Properties properties) {
        super(properties.mapColor(MapColor.COLOR_ORANGE));
        this.registerDefaultState(this.defaultBlockState()
                        .setValue(FACING, Direction.NORTH)
                        .setValue(POWERED, false)
        );
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING, POWERED);
    }

    @Override
    protected BaseVacuumTubeBlockEntity createVacuumTubeBlockEntity(BlockPos pos, BlockState state) {
        return new VacuumTubeLauncherBlockEntity(pos, state);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Player player = context.getPlayer();
        Direction placementDirection = Direction.NORTH;
        if (player != null)
            placementDirection = player.isCrouching() ? context.getClickedFace() : context.getClickedFace().getOpposite();
        return this.defaultBlockState()
                .setValue(FACING, placementDirection);
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        if (!level.isClientSide) {
            state = level.getBlockState(pos);

            boolean powered_then = state.getValue(POWERED);
            boolean powered = level.hasNeighborSignal(pos);
            if (powered_then != powered) {
                state = state.setValue(POWERED, powered);
                level.setBlock(pos, state, Block.UPDATE_CLIENTS);
                if (!powered_then) {
                    // pulse
                    VacuumTubeLauncherBlockEntity vacuumTubeLauncherBlockEntity = (VacuumTubeLauncherBlockEntity) level.getBlockEntity(pos);
                    if (vacuumTubeLauncherBlockEntity != null)
                        vacuumTubeLauncherBlockEntity.tryCreatePackage();
                }
            }
        }
    }

    @Override
    protected int getMaxConnections() {
        return 1;
    }

    @Override
    public boolean canConnectInDirection(Level level, BlockState state, Direction dir) {
        return dir == state.getValue(FACING);
    }

    @Override
    protected @NotNull InteractionResult useWithoutItem(@NotNull BlockState state, Level level, @NotNull BlockPos pos, @NotNull Player player, @NotNull BlockHitResult hitResult) {
        if (!level.isClientSide) {
            BlockEntity be = level.getBlockEntity(pos);
            if (be instanceof VacuumTubeLauncherBlockEntity launcher) {
                player.openMenu(launcher);
            }
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    @Override
    protected void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean movedByPiston) {
        Containers.dropContentsOnDestroy(state, newState, level, pos);
        super.onRemove(state, level, pos, newState, movedByPiston);
    }

    @Override
    protected @NotNull MapCodec<VacuumTubeLauncherBlock> codec() {
        return simpleCodec(VacuumTubeLauncherBlock::new);
    }
}