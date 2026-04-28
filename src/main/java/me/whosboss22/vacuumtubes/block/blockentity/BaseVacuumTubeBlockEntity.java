package me.whosboss22.vacuumtubes.block.blockentity;

import me.whosboss22.vacuumtubes.utils.VacuumTubePackage;
import me.whosboss22.vacuumtubes.utils.better_block.BetterBlockEntity;
import me.whosboss22.vacuumtubes.utils.savers.Saver;
import me.whosboss22.vacuumtubes.utils.savers.VacuumTubePackageSaver;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

import java.util.Map;

public class BaseVacuumTubeBlockEntity extends BetterBlockEntity {
    final String savedPackageName = "package";

    @Override
    protected Map<String, Saver<?>> defineSavedData() {
        return Map.of(
            savedPackageName, new VacuumTubePackageSaver()
        );
    }

    public BaseVacuumTubeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
    }

    /**
     * Gets the VacuumTubePackage within. Returns null if no such VacuumTubePackage exists.
     */
    public VacuumTubePackage getPackage() {
        return getSavedData(savedPackageName, VacuumTubePackage.class);
    }

    public boolean hasPackage() {
        return getSavedData(savedPackageName, VacuumTubePackage.class) != null;
    }

    public void setPackage(VacuumTubePackage vacuumTubePackage) {
        setSavedData(savedPackageName, vacuumTubePackage);
    }

    public void deletePackage() {
        setPackage(null);
    }

    public void movePackage(BaseVacuumTubeBlockEntity other) {
        other.setPackage(getPackage());
        deletePackage();
    }
}