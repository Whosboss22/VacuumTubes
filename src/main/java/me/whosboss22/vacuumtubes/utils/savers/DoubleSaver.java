package me.whosboss22.vacuumtubes.utils.savers;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;

public class DoubleSaver extends Saver<Double> {
    @Override
    public Double load(CompoundTag tag, HolderLookup.Provider registries, String name) {
        return tag.getDouble(name);
    }

    @Override
    public void save(CompoundTag tag, HolderLookup.Provider registries, String name, Double value) {
        tag.putDouble(name, value);
    }

    @Override
    public Class<Double> getSavedType() {
        return Double.class;
    }
}
