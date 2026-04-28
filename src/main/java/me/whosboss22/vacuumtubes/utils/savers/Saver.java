package me.whosboss22.vacuumtubes.utils.savers;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;

public abstract class Saver<T> {
    public abstract T load(CompoundTag tag, HolderLookup.Provider registries, String name);
    public abstract void save(CompoundTag tag, HolderLookup.Provider registries, String name, T value);
    public abstract Class<T> getSavedType();
}