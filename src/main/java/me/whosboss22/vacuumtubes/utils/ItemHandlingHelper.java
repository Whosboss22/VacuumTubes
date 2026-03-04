package me.whosboss22.vacuumtubes.utils;

import net.minecraft.core.BlockPos;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.items.IItemHandler;
import net.neoforged.neoforge.items.ItemStackHandler;

public class ItemHandlingHelper {
    static public void extractToDestination(ItemStackHandler source, ItemStackHandler destination) {
        for (int srcSlot = 0; srcSlot < source.getSlots(); ++srcSlot) {
            ItemStack srcItemStack = source.getStackInSlot(srcSlot);
            if (srcItemStack.isEmpty()) continue;

            ItemStack remaining = srcItemStack.copy();

            for (int dstSlot = 0; dstSlot < destination.getSlots(); ++dstSlot) {
                remaining = destination.insertItem(dstSlot, remaining, false);
                if (remaining.isEmpty()) break;
            }

            int numInserted = srcItemStack.getCount() - remaining.getCount();

            if (numInserted > 0)
                source.extractItem(srcSlot, numInserted, false);
        }
    }

    static public void extractToDestination(ItemStackHandler source, IItemHandler destination) {
        for (int srcSlot = 0; srcSlot < source.getSlots(); ++srcSlot) {
            ItemStack srcItemStack = source.getStackInSlot(srcSlot);
            if (srcItemStack.isEmpty()) continue;

            ItemStack remaining = srcItemStack.copy();

            for (int dstSlot = 0; dstSlot < destination.getSlots(); ++dstSlot) {
                remaining = destination.insertItem(dstSlot, remaining, false);
                if (remaining.isEmpty()) break;
            }

            int numInserted = srcItemStack.getCount() - remaining.getCount();

            if (numInserted > 0)
                source.extractItem(srcSlot, numInserted, false);
        }
    }

    static public void dropItemStackHandler(Level level, BlockPos pos, ItemStackHandler itemStackHandler) {
        for (int slot = 0; slot < itemStackHandler.getSlots(); ++slot) {
            ItemStack stack = itemStackHandler.getStackInSlot(slot);
            if (!stack.isEmpty())
                Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), stack);
        }
    }
}
