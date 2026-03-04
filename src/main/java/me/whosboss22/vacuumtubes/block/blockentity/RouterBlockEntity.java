package me.whosboss22.vacuumtubes.block.blockentity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class RouterBlockEntity extends BaseVacuumTubeBlockEntity {
    public RouterBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.ROUTER.get(), pos, blockState);
    }

    @Override
    protected void onPackageReceived(Level level, BlockPos pos, Direction dirReceivedFrom) {
        super.onPackageReceived(level, pos, dirReceivedFrom);
        char pathInstruction = vacuumTubePackage.dequeuePathInstruction();
        vacuumTubePackage.movementDirection = switch (pathInstruction) {
            case 'r' -> Direction.NORTH;
            case 'g' -> Direction.WEST;
            case 'b' -> Direction.SOUTH;
            case 'y' -> Direction.EAST;
            default -> vacuumTubePackage.movementDirection;
        };
    }
}