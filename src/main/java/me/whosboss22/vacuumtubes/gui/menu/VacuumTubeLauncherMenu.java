package me.whosboss22.vacuumtubes.gui.menu;

import me.whosboss22.vacuumtubes.item.BasePackageContainerItem;
import me.whosboss22.vacuumtubes.utils.FilteredSlot;
import me.whosboss22.vacuumtubes.item.ModItems;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class VacuumTubeLauncherMenu extends AbstractContainerMenu {
    private static final int ITEMS_SLOT_END = 8;
    private static final int EXTRA_SLOTS_BEGIN = ITEMS_SLOT_END;
    private static final int EXTRA_SLOTS_END = EXTRA_SLOTS_BEGIN + 2;

    private static final int NUM_BLOCK_INV_SLOTS = EXTRA_SLOTS_END;

    private static final int INV_SLOT_START = NUM_BLOCK_INV_SLOTS;
    private static final int INV_SLOT_END = INV_SLOT_START + 9*3;
    private static final int USE_ROW_SLOT_START = INV_SLOT_END;
    private static final int USE_ROW_SLOT_END = USE_ROW_SLOT_START + 9;

    private final Container launcher;

    public VacuumTubeLauncherMenu(int containerId, Inventory playerInventory) {
        this(containerId, playerInventory, new SimpleContainer(NUM_BLOCK_INV_SLOTS));
    }

    public VacuumTubeLauncherMenu(int containerId, Inventory playerInventory, Container container) {
        super(ModMenus.LAUNCHER_MENU.get(), containerId);
        checkContainerSize(container, NUM_BLOCK_INV_SLOTS);
        this.launcher = container;
        container.startOpen(playerInventory.player);

        // machine gui
        for (int i = 0; i < 2; i++) {
            for (int j = 0; j < 4; j++) {
                this.addSlot(new FilteredSlot(container, j + i * 4, 8 + j * 18, 23 + i * 18, stack -> !(stack.getItem() instanceof BasePackageContainerItem) && !stack.is(ModItems.PATH_PROGRAMMER.get())));
            }
        }

        this.addSlot(new FilteredSlot(container, EXTRA_SLOTS_BEGIN, 134, 41, stack -> stack.getItem() instanceof BasePackageContainerItem));
        this.addSlot(new FilteredSlot(container, EXTRA_SLOTS_BEGIN + 1, 152, 41, stack -> stack.is(ModItems.PATH_PROGRAMMER.get())));

        // inventory gui
        for (int k = 0; k < 3; k++) {
            for (int i1 = 0; i1 < 9; i1++) {
                this.addSlot(new Slot(playerInventory, i1 + k * 9 + 9, 8 + i1 * 18, 84 + k * 18));
            }
        }

        for (int l = 0; l < 9; l++) {
            this.addSlot(new Slot(playerInventory, l, 8 + l * 18, 142));
        }
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        return this.launcher.stillValid(player);
    }

    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        ItemStack itemstack = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot.hasItem()) {
            ItemStack itemStack1 = slot.getItem();
            itemstack = itemStack1.copy();
            if (index < NUM_BLOCK_INV_SLOTS) {
                if (!this.moveItemStackTo(itemStack1, INV_SLOT_START, USE_ROW_SLOT_END, true)) {
                    return ItemStack.EMPTY;
                }
            } else if (!this.moveItemStackTo(itemStack1, 0, INV_SLOT_START, false)) {
                return ItemStack.EMPTY;
            }

            if (itemStack1.isEmpty()) {
                slot.setByPlayer(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }

            if (itemStack1.getCount() == itemstack.getCount()) {
                return ItemStack.EMPTY;
            }

            slot.onTake(player, itemStack1);
        }

        return itemstack;
    }

    /**
     * Called when the container is closed.
     */
    @Override
    public void removed(@NotNull Player player) {
        super.removed(player);
        this.launcher.stopOpen(player);
    }
}
