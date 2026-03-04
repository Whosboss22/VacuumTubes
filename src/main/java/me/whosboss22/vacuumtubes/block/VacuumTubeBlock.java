package me.whosboss22.vacuumtubes.block;

import com.mojang.serialization.MapCodec;
import me.whosboss22.vacuumtubes.block.blockentity.BaseVacuumTubeBlockEntity;
import me.whosboss22.vacuumtubes.block.blockentity.VacuumTubeBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class VacuumTubeBlock extends BaseVacuumTubeBlock {
    static final BooleanProperty RENDER_PACKAGE = BooleanProperty.create("render_package");

    public VacuumTubeBlock(BlockBehaviour.Properties properties) {
        super(properties.mapColor(MapColor.METAL));
        this.registerDefaultState(this.defaultBlockState()
                .setValue(RENDER_PACKAGE, false)
        );
    }

    @Override
    protected MapCodec<VacuumTubeBlock> codec() {
        return simpleCodec(VacuumTubeBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        super.createBlockStateDefinition(builder);
        builder.add(RENDER_PACKAGE);
    }

    public void setRenderPackage(Level level, BlockPos pos, boolean value) {
        BlockState state = level.getBlockState(pos);
        BlockState newState = state.setValue(RENDER_PACKAGE, value);
        if (state != newState)
            level.setBlock(pos, newState, Block.UPDATE_CLIENTS);
    }

    @Override
    protected BaseVacuumTubeBlockEntity createVacuumTubeBlockEntity(BlockPos pos, BlockState state) {
        return new VacuumTubeBlockEntity(pos, state);
    }

    @Override
    protected int getMaxConnections() {
        return 2;
    }

    // TODO: change to match directions
    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Block.box(4.0, 4.0, 4.0, 12.0, 12.0, 12.0);
    }

    @Override
    public boolean propagatesSkylightDown(BlockState state, BlockGetter level, BlockPos pos) {
        return true;
    }

    @Override
    public int getLightBlock(BlockState state, BlockGetter level, BlockPos pos) {
        return 0; // allows light through
    }
}