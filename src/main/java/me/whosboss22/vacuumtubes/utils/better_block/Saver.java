package me.whosboss22.vacuumtubes.utils.better_block;

import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;

public interface Saver<T> {
    void save(CompoundTag tag, HolderLookup.Provider registries, String name, T value);
    T load(CompoundTag tag, HolderLookup.Provider registries, String name);

    /**
     * Attempts to cast an object to type T.
     * Should throw an Exception if the object's type cannot be cast to T.
     */
    T castToType(Object value) throws Exception;

    /**
     * Attempts to export an object of type T to an object of type S.
     * Should throw an Exception if T cannot be cast to S.
     */
    <S> S castToOther(T value) throws Exception;
}