package me.whosboss22.vacuumtubes.utils.better_block;

import java.util.Map;
import java.util.stream.Collectors;

import me.whosboss22.vacuumtubes.utils.savers.Saver;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Stores saved data
 */
class SaverCell<T> {
    private final Saver<T> saver;
    private T value;

    public SaverCell(Saver<T> saver, T value) {
        this.saver = saver;
        this.value = value;
    }

    void save(CompoundTag tag, HolderLookup.Provider registries, String name) {
        saver.save(tag, registries, name, value);
    }

    void load(CompoundTag tag, HolderLookup.Provider registries, String name) {
        this.value = saver.load(tag, registries, name);
    }

    <S> S getValue(Class<S> clazz) throws ClassCastException {
        return clazz.cast(value);
    }

    void setValue(Object value) throws ClassCastException {
        this.value = saver.getSavedType().cast(value);
    }
}

/**
 * Stores block data. Should not manipulate its own data.
 */
public abstract class BetterBlockEntity extends BlockEntity {
    private final Map<String, SaverCell<?>> savedData;

    abstract protected Map<String, Saver<?>> defineSavedData();

    public BetterBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);

        // Initializing savableMap; setting all values to null
        savedData = defineSavedData().entrySet().stream()
            .collect(Collectors.toMap(
                Map.Entry::getKey,
                e -> new SaverCell<>(e.getValue(), null)
            ));
    }

    @Override
    protected final void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        var entrySet = savedData.entrySet();
        for (var entry : entrySet) {
            entry.getValue().load(tag, registries, entry.getKey());
        }
    }

    @Override
    protected final void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        var entrySet = savedData.entrySet();
        for (var entry : entrySet) {
            entry.getValue().save(tag, registries, entry.getKey());
        }
    }

    protected final <T> T getSavedData(String name, Class<T> clazz) {
        return savedData.get(name).getValue(clazz);
    }

    protected void sync() {
        if (level != null && !level.isClientSide) {
            level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_ALL);
        }
    }

    protected final void setSavedData(String name, Object data) {
        SaverCell<?> cell = savedData.get(name);

        // Leaving early if no change will be made
        if (cell.getValue(Object.class).equals(data)) return;

        cell.setValue(data);
        setChanged();
        sync();
    }

    // --OTHER STUFF--

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }
}
