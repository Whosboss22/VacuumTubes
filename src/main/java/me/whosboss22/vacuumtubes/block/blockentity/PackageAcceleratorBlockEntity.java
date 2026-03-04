package me.whosboss22.vacuumtubes.block.blockentity;

import me.whosboss22.vacuumtubes.block.PackageAcceleratorBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class PackageAcceleratorBlockEntity extends BaseVacuumTubeBlockEntity {
    static final float accelAmount = 0.05F;

    public PackageAcceleratorBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.PACKAGE_ACCELERATOR.get(), pos, blockState);
    }

    @Override
    protected void onPackageReceived(Level level, BlockPos pos, Direction dirReceivedFrom) {
        super.onPackageReceived(level, pos, dirReceivedFrom);
        var state = getBlockState();
        Direction facing = state.getValue(PackageAcceleratorBlock.FACING);
        float dSpeed = facing == vacuumTubePackage.movementDirection ? accelAmount : -accelAmount;
        vacuumTubePackage.setSpeed(vacuumTubePackage.getSpeed() + dSpeed);
    }
}