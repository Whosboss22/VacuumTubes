package me.whosboss22.vacuumtubes.block;

import com.mojang.serialization.MapCodec;
import me.whosboss22.vacuumtubes.block.blockentity.BaseVacuumTubeBlockEntity;
import me.whosboss22.vacuumtubes.block.blockentity.VacuumTubeReceptacleBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.material.MapColor;
import org.jetbrains.annotations.NotNull;

public class VacuumTubeReceptacleBlock extends BaseVacuumTubeBlock {
    public static final DirectionProperty FACING = BlockStateProperties.FACING;

    public VacuumTubeReceptacleBlock(Properties properties) {
        super(properties.mapColor(MapColor.COLOR_BLUE));
        this.registerDefaultState(this.defaultBlockState()
                .setValue(FACING, Direction.NORTH)
        );
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(FACING);
    }

    @Override
    protected BaseVacuumTubeBlockEntity createVacuumTubeBlockEntity(BlockPos pos, BlockState state) {
        return new VacuumTubeReceptacleBlockEntity(pos, state);
    }

    @Override
    public int getMaxConnections() {
        return 1;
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
    public boolean canConnectInDirection(Level level, BlockState state, Direction dir) {
        return dir == state.getValue(FACING);
    }

    @Override
    protected @NotNull MapCodec<VacuumTubeReceptacleBlock> codec() {
        return simpleCodec(VacuumTubeReceptacleBlock::new);
    }
}