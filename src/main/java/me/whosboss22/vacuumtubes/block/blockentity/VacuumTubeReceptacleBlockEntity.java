package me.whosboss22.vacuumtubes.block.blockentity;

import me.whosboss22.vacuumtubes.VacuumTubes;
import me.whosboss22.vacuumtubes.block.VacuumTubeReceptacleBlock;
import me.whosboss22.vacuumtubes.utils.ItemHandlingHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

@EventBusSubscriber(modid = VacuumTubes.MOD_ID, value = Dist.CLIENT)
public class VacuumTubeReceptacleBlockEntity extends BaseVacuumTubeBlockEntity {
    final int STAGE_PUSH_PACKAGE_CONTENTS = 1;
    final int STAGE_PUSH_PACKAGE_CONTAINER = 2;

    ItemStackHandler itemsBuffer = new ItemStackHandler(1);
    ItemStackHandler packageContainerBuffer = new ItemStackHandler(1);
    int stage = STAGE_PUSH_PACKAGE_CONTENTS;

    public VacuumTubeReceptacleBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.VACUUM_TUBE_RECEPTACLE.get(), pos, blockState);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        itemsBuffer.deserializeNBT(registries, tag.getCompound("items"));
        packageContainerBuffer.deserializeNBT(registries, tag.getCompound("packageContainerBuffer"));
        stage = tag.getInt("stage");
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("items", itemsBuffer.serializeNBT(registries));
        tag.put("packageContainerBuffer", packageContainerBuffer.serializeNBT(registries));
        tag.putInt("stage", stage);
    }

    @Override
    public void onRemove(Level level, BlockPos pos) {
        super.onRemove(level, pos);
        ItemHandlingHelper.dropItemStackHandler(level, pos, itemsBuffer);
        ItemHandlingHelper.dropItemStackHandler(level, pos, packageContainerBuffer);
    }

    public Direction getContentsOutputSide(BlockState state) {
        Direction facing = state.getValue(VacuumTubeReceptacleBlock.FACING);
        return switch (facing) {
            case Direction.DOWN, Direction.UP -> Direction.WEST;
            default -> facing.getCounterClockWise();
        };
    }

    public Direction getContainerOutputSide(BlockState state) {
        return state.getValue(VacuumTubeReceptacleBlock.FACING).getOpposite();
    }

    void pushItemsInDirection(BlockPos pos, ItemStackHandler src, Direction direction) {
        Level level = getLevel();
        if (level == null) return;

        IItemHandler targetCapability = getLevel().getCapability(Capabilities.ItemHandler.BLOCK, pos.relative(direction), direction.getOpposite());
        if (targetCapability != null) {
            ItemHandlingHelper.extractToDestination(src, targetCapability);
            setChanged();
        }
    }

    @Override
    protected void onPackageReceived(Level level, BlockPos pos, Direction dirReceivedFrom) {
        super.onPackageReceived(level, pos, dirReceivedFrom);
        itemsBuffer.setSize(vacuumTubePackage.getSlots());
        vacuumTubePackage.extractTo(itemsBuffer);
        stage = STAGE_PUSH_PACKAGE_CONTENTS;
        setChanged();
    }

    boolean isEmpty() {
        for (int slot = 0; slot < itemsBuffer.getSlots(); ++slot)
            if (!itemsBuffer.getStackInSlot(0).isEmpty())
                return false;
        return packageContainerBuffer.getStackInSlot(0).isEmpty();
    }

    @Override
    protected void update(Level level, BlockPos pos, BlockState blockState) {
        super.update(level, pos, blockState);
        if (!level.isClientSide() && hasPackage())
        {
            if (stage == STAGE_PUSH_PACKAGE_CONTENTS) {
                pushItemsInDirection(pos, itemsBuffer, getContentsOutputSide(blockState));
                if (isEmpty()) {
                    packageContainerBuffer.setStackInSlot(0, new ItemStack(vacuumTubePackage.getPackageContainerItem(), 1));
                    vacuumTubePackage.dropItemsOnDeletion = false;
                    stage = STAGE_PUSH_PACKAGE_CONTAINER;
                    setChanged();
                }
            }
            if (stage == STAGE_PUSH_PACKAGE_CONTAINER) {
                pushItemsInDirection(pos, packageContainerBuffer, getContainerOutputSide(blockState));
                if (isEmpty()) {
                    deletePackage();
                }
            }
        }
    }

    static @Nullable IItemHandler getItemHandlerForSide(BlockEntity blockEntity, Direction side) {
        if (blockEntity instanceof VacuumTubeReceptacleBlockEntity be) {
            BlockState state = be.getBlockState();
            if (side == be.getContentsOutputSide(state))
                return new IItemHandler() {
                    @Override public int getSlots() { return be.itemsBuffer.getSlots(); }
                    @Override public @NotNull ItemStack getStackInSlot(int slot) { return be.itemsBuffer.getStackInSlot(slot); }

                    @Override
                    public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
                        return stack;
                    }

                    @Override
                    public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
                        return be.itemsBuffer.extractItem(slot, amount, simulate);
                    }

                    @Override public int getSlotLimit(int slot) { return be.itemsBuffer.getSlotLimit(slot); }
                    @Override public boolean isItemValid(int slot, @NotNull ItemStack stack) { return false; }
                };
            else if (side == be.getContainerOutputSide(state))
                return new IItemHandler() {
                    @Override public int getSlots() { return be.packageContainerBuffer.getSlots(); }
                    @Override public @NotNull ItemStack getStackInSlot(int slot) { return be.packageContainerBuffer.getStackInSlot(slot); }

                    @Override
                    public @NotNull ItemStack insertItem(int slot, @NotNull ItemStack stack, boolean simulate) {
                        return stack;
                    }

                    @Override
                    public @NotNull ItemStack extractItem(int slot, int amount, boolean simulate) {
                        return be.packageContainerBuffer.extractItem(slot, amount, simulate);
                    }

                    @Override public int getSlotLimit(int slot) { return be.packageContainerBuffer.getSlotLimit(slot); }
                    @Override public boolean isItemValid(int slot, @NotNull ItemStack stack) { return false; }
                };
        }
        return null;
    }

    @SubscribeEvent
    public static void registerCapabilities(RegisterCapabilitiesEvent event) {
        event.registerBlockEntity(
                Capabilities.ItemHandler.BLOCK,
                ModBlockEntities.VACUUM_TUBE_RECEPTACLE.get(),
                VacuumTubeReceptacleBlockEntity::getItemHandlerForSide
        );
    }
}