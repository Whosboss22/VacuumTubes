package me.whosboss22.vacuumtubes.utils;

import me.whosboss22.vacuumtubes.item.BasePackageContainerItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Containers;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;

public class VacuumTubePackage {
    public static final char INSTRUCTION_RED = 'r';
    public static final char INSTRUCTION_BLUE = 'b';
    public static final char INSTRUCTION_GREEN = 'g';
    public static final char INSTRUCTION_YELLOW = 'y';

    /**
     * Measured in pipes/tick
     */
    private float speed = 0;

    /**
     * Percentage of a pipe the package has currently passed through
     */
    private float progress = 0;

    /**
     * Direction of next movement
     */
    private Direction movementDirection;

    /**
     * Characters should only consist of "r", "g", "b", and "y"
     */
    private String pathCode = "";

    /**
     * Items the package is holding
     */
    private ItemStackHandler items;

    /**
     * Singleton item stack for holding the package container
     */
    private final BasePackageContainerItem packageContainerItem;

    /**
     * Total stacks this can hold
     */
    private final int itemsStackLimit;

    /**
     * Initializes a new VacuumTubePackage
     */
    public VacuumTubePackage(BasePackageContainerItem packageContainerItem) {
        this.packageContainerItem = packageContainerItem;
        itemsStackLimit = packageContainerItem.getStackLimit();

        items = new ItemStackHandler(packageContainerItem.getNumSlots()) {
            @Override
            protected int getStackLimit(int slot, @NotNull ItemStack stack) {
                return itemsStackLimit;
            }
        };
    }

    static public VacuumTubePackage load(CompoundTag compoundTag, HolderLookup.Provider registries) {
        if (compoundTag.getBoolean("exists")) {
            VacuumTubePackage ret = new VacuumTubePackage((BasePackageContainerItem)
                ItemStack.parse(registries, compoundTag.getCompound("packageContainer"))
                    .get()
                    .getItem()
            );
            ret.speed = compoundTag.getFloat("speed");
            ret.progress = compoundTag.getFloat("progress");
            ret.movementDirection = Direction.from3DDataValue(compoundTag.getInt("movementDirection"));
            ret.pathCode = compoundTag.getString("pathCode");

            ret.items.deserializeNBT(registries, compoundTag.getCompound("items"));
            return ret;
        } else {
            return null;
        }
    }

    static public CompoundTag save(VacuumTubePackage p, HolderLookup.Provider registries) {
        CompoundTag ret = new CompoundTag();
        if (p != null) {
            ret.putBoolean("exists", true);
            ret.putFloat("speed", p.speed);
            ret.putFloat("progress", p.progress);
            ret.putInt("movementDirection", p.movementDirection.get3DDataValue());
            ret.putString("pathCode", p.pathCode);

            ret.put("items", p.items.serializeNBT(registries));
            ret.put("packageContainer", new ItemStack(p.packageContainerItem).save(registries));
        } else {
            ret.putBoolean("exists", false);
        }
        return ret;
    }


    final public void takeFrom(ItemStackHandler source) {
        ItemHandlingHelper.extractToDestination(source, items);
    }

    final public void sendTo(ItemStackHandler destination) {
        ItemHandlingHelper.extractToDestination(items, destination);
    }

    final public void dropContents(Level level, BlockPos pos) {
        if (!level.isClientSide) {
            for (int slot = 0; slot < items.getSlots(); ++slot) {
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), items.getStackInSlot(slot));
                items.setStackInSlot(slot, ItemStack.EMPTY);
            }
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), new ItemStack(packageContainerItem));
        }
    }


    public float getSpeed() {
        return speed;
    }

    public void setSpeed(float speed) {
        this.speed = Math.max(0, speed);
    }


    /**
     * Increases progress by speed
     * @return True if the package can move to the next pipe, false otherwise
     */
    public boolean move() {
        progress += speed;
        return true;
    }

    public float getProgress() {
        return progress;
    }

    public void setProgress(float progress) {
        this.progress = Math.max(0, progress);
    }

    public void addProgress(float dProgress) {
        progress = Math.max(0, progress + dProgress);
    }


    public boolean canMoveBetweenBlocks() {
        return progress >= 1.0;
    }


    public Direction getMovementDirection() {
        return movementDirection;
    }

    public void setMovementDirection(Direction movementDirection) {
        this.movementDirection = movementDirection;
    }


    /**
     * Dequeues an instruction.
     * @return the character dequeued; 0 if no character could be dequeued
     */
    public char dequeuePathInstruction() {
        if (pathCode.isEmpty()) {
            return 0;
        }
        else {
            char ret = pathCode.charAt(0);
            pathCode = pathCode.substring(1);
            return ret;
        }
    }

    public BasePackageContainerItem getPackageContainerItem() {
        return packageContainerItem;
    }
}
