package me.whosboss22.vacuumtubes.utils.savers;

import me.whosboss22.vacuumtubes.utils.VacuumTubePackage;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;

import java.util.function.BiFunction;

public class VacuumTubePackageSaver extends CompoundSaver<VacuumTubePackage> {
    @Override
    public BiFunction<CompoundTag, HolderLookup.Provider, VacuumTubePackage> getLoadMethod() {
        return VacuumTubePackage::load;
    }

    @Override
    public BiFunction<VacuumTubePackage, HolderLookup.Provider, CompoundTag> getSaveMethod() {
        return VacuumTubePackage::save;
    }

    @Override
    public Class<VacuumTubePackage> getSavedType() {
        return VacuumTubePackage.class;
    }
}
