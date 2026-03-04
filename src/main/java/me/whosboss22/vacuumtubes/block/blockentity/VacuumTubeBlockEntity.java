package me.whosboss22.vacuumtubes.block.blockentity;

import me.whosboss22.vacuumtubes.block.VacuumTubeBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

import java.util.ArrayList;

public class VacuumTubeBlockEntity extends BaseVacuumTubeBlockEntity {
    public VacuumTubeBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.VACUUM_TUBE.get(), pos, blockState);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
    }

    @Override
    protected void onPackageReceived(Level level, BlockPos pos, Direction dirReceivedFrom) {
        super.onPackageReceived(level, pos, dirReceivedFrom);
        BlockState state = level.getBlockState(pos);
        VacuumTubeBlock block = (VacuumTubeBlock) state.getBlock();
        block.setRenderPackage(level, pos, true);
        ArrayList<Direction> directionsConnected = block.getDirectionsConnected(state);
        if (directionsConnected.size() >= 2)
            vacuumTubePackage.movementDirection = directionsConnected.get(0).equals(dirReceivedFrom) ? directionsConnected.get(1) : directionsConnected.get(0);
        else
            vacuumTubePackage.setSpeed(0);
    }

    @Override
    protected void onPackageSent(Level level, BlockPos pos) {
        super.onPackageSent(level, pos);
        ((VacuumTubeBlock) level.getBlockState(pos).getBlock()).setRenderPackage(level, pos, false);
    }
}