package me.whosboss22.vacuumtubes.block.blockentity;

import me.whosboss22.vacuumtubes.utils.VacuumTubePackage;
import me.whosboss22.vacuumtubes.block.BaseVacuumTubeBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

public abstract class BaseVacuumTubeBlockEntity extends BlockEntity {
    public VacuumTubePackage vacuumTubePackage = null;

    public BaseVacuumTubeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
    }


    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        if (tag.contains("VacuumTubePackage"))
            this.vacuumTubePackage = VacuumTubePackage.loadAdditional(tag.getCompound("VacuumTubePackage"), registries);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("VacuumTubePackage", VacuumTubePackage.saveAdditional(vacuumTubePackage, registries));
    }


    @Override
    public @NotNull CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        saveAdditional(tag, registries);
        return tag;
    }

    @Override
    public Packet<ClientGamePacketListener> getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }


    //TODO: rewrite package sending system to make it more encapsulated
    private boolean trySendPackage(Level level, BlockPos pos, float progressOverflow) {
        if (!hasPackage()) return false;

        var dir = vacuumTubePackage.movementDirection;
        var state = level.getBlockState(pos);
        BlockPos recipientPos = pos.offset(dir.getStepX(), dir.getStepY(), dir.getStepZ());
        BlockEntity blockEntity = level.getBlockEntity(recipientPos);

        if (!((BaseVacuumTubeBlock) state.getBlock()).hasConnection(state, dir)) {
            // no connection in movement direction
            vacuumTubePackage.setSpeed(0);
            return false;
        }
        else if (blockEntity instanceof BaseVacuumTubeBlockEntity recipient && !recipient.hasPackage()) {
            vacuumTubePackage.setProgress(progressOverflow);

            recipient.vacuumTubePackage = this.vacuumTubePackage;
            recipient.onPackageReceived(getLevel(), recipientPos, dir.getOpposite());
            recipient.setChanged();

            // see if package can continue propagating
            if (progressOverflow > 1)
                recipient.trySendPackage(getLevel(), recipientPos, progressOverflow - 1);

            // clear package traces
            this.vacuumTubePackage = null;
            this.onPackageSent(getLevel(), pos);
            this.setChanged();

            return true;
        }
        else {
            return false;
        }
    }

    public void deletePackage() {
        vacuumTubePackage = null;
        setChanged();
    }

    protected void onPackageReceived(Level level, BlockPos pos, Direction dirReceivedFrom) { }

    protected void onPackageSent(Level level, BlockPos pos) { }

    public void onNewConnection(Level level, BlockPos pos, Direction dirConnection) { }

    public void onRemovedConnection(Level level, BlockPos pos, Direction dirConnection) { }

    public final boolean hasPackage() {
        return vacuumTubePackage != null;
    }

    protected void update(Level level, BlockPos pos, BlockState blockState) {
        if (!level.isClientSide() && hasPackage()) {
            float progressOverflow = vacuumTubePackage.move();
            if (progressOverflow > 0) {
                // package is allowed to progress to the next vacuum tube
                trySendPackage(level, pos, progressOverflow);
            }
        }
    }

    public static <T extends BlockEntity> void tick(Level level, BlockPos pos, BlockState blockState, T blockEntity) {
        if (blockEntity instanceof BaseVacuumTubeBlockEntity baseVacuumTubeBlockEntity)
            baseVacuumTubeBlockEntity.update(level, pos, blockState);
    }

    public void onRemove(Level level, BlockPos pos) {
        vacuumTubePackage.dropContents(level, pos);
    }
}