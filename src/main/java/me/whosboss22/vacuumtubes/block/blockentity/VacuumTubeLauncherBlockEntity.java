package me.whosboss22.vacuumtubes.block.blockentity;

import me.whosboss22.vacuumtubes.item.BasePackageContainerItem;
import me.whosboss22.vacuumtubes.item.PathProgrammerItem;
import me.whosboss22.vacuumtubes.utils.ItemHandlingHelper;
import me.whosboss22.vacuumtubes.utils.VacuumTubePackage;
import me.whosboss22.vacuumtubes.block.VacuumTubeLauncherBlock;
import me.whosboss22.vacuumtubes.gui.menu.VacuumTubeLauncherMenu;
import me.whosboss22.vacuumtubes.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.Containers;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.Nameable;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.items.ItemStackHandler;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class VacuumTubeLauncherBlockEntity extends BaseVacuumTubeBlockEntity implements Container, MenuProvider, Nameable {
    public final int NUM_ITEMS_SLOTS = 8;
    public final float LAUNCH_SPEED = 0.25F;

    public ItemStackHandler items = new ItemStackHandler(NUM_ITEMS_SLOTS);
    public ItemStack packageContainers = ItemStack.EMPTY;
    public ItemStack pathProgrammer = ItemStack.EMPTY;

    public VacuumTubeLauncherBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.VACUUM_TUBE_LAUNCHER.get(), pos, blockState);
    }

    @Override
    public void onRemove(Level level, BlockPos pos) {
        super.onRemove(level, pos);
        ItemHandlingHelper.dropItemStackHandler(level, pos, items);
        Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), packageContainers);
        Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), pathProgrammer);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        items.deserializeNBT(registries, tag.getCompound("items"));
        packageContainers = (tag.contains("packageContainers")) ? ItemStack.parse(registries, tag.getCompound("packageContainers")).get() : ItemStack.EMPTY;
        pathProgrammer = (tag.contains("pathProgrammer")) ? ItemStack.parse(registries, tag.getCompound("pathProgrammer")).get() : ItemStack.EMPTY;
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.put("items", items.serializeNBT(registries));
        if (!packageContainers.isEmpty()) tag.put("packageContainers", packageContainers.save(registries));
        if (!pathProgrammer.isEmpty()) tag.put("pathProgrammer", pathProgrammer.save(registries));
    }

    public final void tryCreatePackage() {
        if (!(packageContainers.getItem() instanceof BasePackageContainerItem item)) return;

        if (!hasPackage() && !packageContainers.isEmpty()) {
            // using available package container
            packageContainers.shrink(1);

            // creating package
            vacuumTubePackage = new VacuumTubePackage(item);
            vacuumTubePackage.insertFrom(items);
            if (!pathProgrammer.isEmpty()) vacuumTubePackage.pathCode = PathProgrammerItem.getPathCode(pathProgrammer);
        }
        if (hasPackage()) {
            vacuumTubePackage.setSpeed(LAUNCH_SPEED);
            vacuumTubePackage.movementDirection = getBlockState().getValue(VacuumTubeLauncherBlock.FACING);
        }
    }

    @Override
    public @NotNull ItemStack getItem(int slot) {
        return switch (slot) {
            case (NUM_ITEMS_SLOTS) -> packageContainers;
            case (NUM_ITEMS_SLOTS + 1) -> pathProgrammer;
            default -> items.getStackInSlot(slot);
        };
    }

    @Override
    public void setItem(int slot, @NotNull ItemStack itemStack) {
        switch (slot) {
            case 8 -> packageContainers = itemStack;
            case 9 -> pathProgrammer = itemStack;
            default -> items.setStackInSlot(slot, itemStack);
        }
        setChanged();
    }

    @Override
    public @NotNull ItemStack removeItem(int slot, int amount) {
        ItemStack ret = switch (slot) {
            case (NUM_ITEMS_SLOTS) -> packageContainers.split(amount);
            case (NUM_ITEMS_SLOTS + 1) -> pathProgrammer.split(amount);
            default -> items.extractItem(slot, amount, false);
        };

        if (!ret.isEmpty()) {
            this.setChanged();
        }

        return ret;
    }

    @Override
    public void clearContent() {
        items = new ItemStackHandler(NUM_ITEMS_SLOTS);
        packageContainers = ItemStack.EMPTY;
        pathProgrammer = ItemStack.EMPTY;
        setChanged();
    }

    @Override
    public @NotNull ItemStack removeItemNoUpdate(int slot) {
        return switch (slot) {
            case (NUM_ITEMS_SLOTS) -> packageContainers.split(packageContainers.getCount());
            case (NUM_ITEMS_SLOTS + 1) -> pathProgrammer.split(pathProgrammer.getCount());
            default -> items.extractItem(slot, items.getStackInSlot(slot).getCount(), false);
        };
    }

    @Override
    public boolean isEmpty() {
        for (int i = 0; i < getContainerSize(); ++i)
            if (getItem(i).isEmpty())
                return false;
        return !(packageContainers.isEmpty() || pathProgrammer.isEmpty());
    }

    @Override
    public boolean canPlaceItem(int slot, @NotNull ItemStack stack) {
        return switch (slot) {
            case (NUM_ITEMS_SLOTS) -> stack.getItem() instanceof BasePackageContainerItem;
            case (NUM_ITEMS_SLOTS + 1) -> stack.is(ModItems.PATH_PROGRAMMER.get());
            default -> !(stack.getItem() instanceof BasePackageContainerItem) && !stack.is(ModItems.PATH_PROGRAMMER.get());
        };
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return Container.stillValidBlockEntity(this, player);
    }

    @Override
    public int getContainerSize() {
        return NUM_ITEMS_SLOTS + 2;
    }

    @Override
    public @NotNull Component getDisplayName() {
        return this.getName();
    }

    @Override
    public @Nullable AbstractContainerMenu createMenu(int containerId, @NotNull Inventory playerInventory, @NotNull Player player) {
        return new VacuumTubeLauncherMenu(containerId, playerInventory, this);
    }

    @Override
    public @NotNull Component getName() {
        return Component.translatable("block.vacuumtubes.vacuum_tube_launcher");
    }
}