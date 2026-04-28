package me.whosboss22.vacuumtubes.utils.better_block;

import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Stores saved data
 */
class SaverCell<T> {
    private final Saver<T> type;
    private T value;

    public SaverCell(Saver<T> type, T value) {
        this.type = type;
        this.value = value;
    }

    void save(CompoundTag tag, HolderLookup.Provider registries, String name) {
        type.save(tag, registries, name, value);
    }

    void load(CompoundTag tag, HolderLookup.Provider registries, String name) {
        this.value = type.load(tag, registries, name);
    }

    void setValue(Object value) {
        try {
            this.value = type.castToType(value);
        } catch (Exception e) {
            throw new IllegalArgumentException("Cannot save value: incorrect type");
        }
    }

    <S> S getValue() {
        try {
            return type.castToOther(value);
        } catch (Exception e) {
            throw new IllegalArgumentException("Cannot get value: incorrect type");
        }
    }
}

/**
 * Stores block data. Should not manipulate its own data.
 */
public abstract class BetterBlockEntity extends BlockEntity {
    private final Map<String, SaverCell<?>> savedData;

    protected abstract Map<String, Saver<?>> getDataTypes();

    public BetterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);

        // Initializing savableMap; setting all values to null
        savedData = getDataTypes().entrySet().stream()
            .collect(Collectors.toMap(
                Map.Entry::getKey,
                p -> new SaverCell<>(p.getValue(), null)
            ));
    }

    @Override
    protected final void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        var entrySet = savedData.entrySet();
        for (var entry : entrySet) {
            entry.getValue().save(tag, registries, entry.getKey());
        }
    }

    @Override
    protected final void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        var entrySet = savedData.entrySet();
        for (var entry : entrySet) {
            entry.getValue().load(tag, registries, entry.getKey());
        }
    }

    public <T> T getSavedData(String name) {
        return savedData.get(name).getValue();
    }

    public void setSavedData(String name, Object data) {
        savedData.get(name).setValue(data);
    }
}
