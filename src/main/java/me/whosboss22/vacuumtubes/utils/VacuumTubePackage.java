package me.whosboss22.vacuumtubes.utils;

import me.whosboss22.vacuumtubes.item.BasePackageContainerItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;

public class VacuumTubePackage {
    public static final char INSTRUCTION_RED = 'r';
    public static final char INSTRUCTION_BLUE = 'b';
    public static final char INSTRUCTION_GREEN = 'g';
    public static final char INSTRUCTION_YELLOW = 'y';

    // progress/t
    private float speed = 0;
    // % of progress through the vacuum tube (0: hasn't moved at all; 1: ready to move to next vacuum tube segment)
    private float progress = 0;
    public Direction movementDirection = Direction.NORTH;

    // characters should only consist of "r", "g", "b", "y"
    public String pathCode = "";
    public boolean dropItemsOnDeletion = true;

    private ItemStackHandler items;
    private final ItemStack packageContainer;

    private final int itemsStackLimit;

    public VacuumTubePackage(BasePackageContainerItem packageContainerItem) {
        packageContainer = new ItemStack(packageContainerItem, 1);
        itemsStackLimit = packageContainerItem.getStackLimit();
        items = new ItemStackHandler(packageContainerItem.getNumSlots()) {
            @Override
            protected int getStackLimit(int slot, @NotNull ItemStack stack) {
                return itemsStackLimit;
            }
        };
    }

    private VacuumTubePackage(ItemStack packageContainerStack) {
        packageContainer = packageContainerStack;
        var packageContainerItem = getPackageContainerItem();
        itemsStackLimit = packageContainerItem.getStackLimit();
        items = new ItemStackHandler(packageContainerItem.getNumSlots()) {
            @Override
            protected int getStackLimit(int slot, @NotNull ItemStack stack) {
                return itemsStackLimit;
            }
        };
    }

    static public VacuumTubePackage loadAdditional(CompoundTag packageTag, HolderLookup.Provider registries) {
        if (packageTag.getBoolean("exists")) {
            VacuumTubePackage ret = new VacuumTubePackage(ItemStack.parse(registries, packageTag.getCompound("packageContainer")).get());
            ret.speed = packageTag.getFloat("speed");
            ret.progress = packageTag.getFloat("progress");
            ret.movementDirection = Direction.from3DDataValue(packageTag.getInt("movementDirection"));
            ret.pathCode = packageTag.getString("pathCode");
            ret.dropItemsOnDeletion = packageTag.getBoolean("dropItemsOnDeletion");

            ret.items.deserializeNBT(registries, packageTag.getCompound("items"));
            return ret;
        } else {
            return null;
        }
    }

    static public CompoundTag saveAdditional(VacuumTubePackage p, HolderLookup.Provider registries) {
        CompoundTag ret = new CompoundTag();
        if (p != null) {
            ret.putBoolean("exists", true);
            ret.putFloat("speed", p.speed);
            ret.putFloat("progress", p.progress);
            ret.putInt("movementDirection", p.movementDirection.get3DDataValue());
            ret.putString("pathCode", p.pathCode);
            ret.putBoolean("dropItemsOnDeletion", p.dropItemsOnDeletion);

            ret.put("items", p.items.serializeNBT(registries));
            ret.put("packageContainer", p.packageContainer.save(registries));
        } else {
            ret.putBoolean("exists", false);
        }
        return ret;
    }

    final public void insertFrom(ItemStackHandler source) {
        ItemHandlingHelper.extractToDestination(source, items);
    }

    // the inverse of insertFromSource
    final public void extractTo(ItemStackHandler destination) {
        ItemHandlingHelper.extractToDestination(items, destination);
    }

    final public void dropContents(Level level, BlockPos pos) {
        if (!level.isClientSide && dropItemsOnDeletion) {
            for (int slot = 0; slot < items.getSlots(); ++slot) {
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), items.getStackInSlot(slot));
                items.setStackInSlot(slot, ItemStack.EMPTY);
            }
            Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), this.packageContainer);
        }
    }

    // should be called every tick. Returns the value which overflows past progress. TODO: REWORD
    public float move() {
        float newProgressUnbounded = progress + speed;
        progress = Math.min(newProgressUnbounded, 1);
        return Math.max(newProgressUnbounded - 1, 0);
    }

    // returns 0 if no path instructions are left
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

    public void setProgress(float newProgress) {
        progress = Math.clamp(newProgress, 0, 1);
    }

    public float getSpeed() {
        return speed;
    }

    public void setSpeed(float newSpeed) {
        speed = Math.max(newSpeed, 0);
    }

    public BasePackageContainerItem getPackageContainerItem() {
        return (BasePackageContainerItem) packageContainer.getItem();
    }

    public ItemStack getStackInSlot(int slot) {
        return items.getStackInSlot(slot);
    }

    public int getSlots() {
        return items.getSlots();
    }
}
