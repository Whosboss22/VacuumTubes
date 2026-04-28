package me.whosboss22.vacuumtubes.utils.savers;

import me.whosboss22.vacuumtubes.utils.VacuumTubePackage;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;

import java.util.function.BiFunction;

/**
 * Allows for the saving of more complex objects.
 * Reserves the keyword "e", so don't use it.
 */
public abstract class CompoundSaver<T> extends Saver<T> {

    abstract public BiFunction<CompoundTag, HolderLookup.Provider, T>  getLoadMethod();
    abstract public BiFunction<T, HolderLookup.Provider, CompoundTag>  getSaveMethod();

    @Override
    public T load(CompoundTag tag, HolderLookup.Provider registries, String name) {
        CompoundTag compoundTag = tag.getCompound(name);
        return getLoadMethod().apply(compoundTag, registries);
    }

    @Override
    public void save(CompoundTag tag, HolderLookup.Provider registries, String name, T value) {
        tag.put(name, getSaveMethod().apply(value, registries));
    }
}