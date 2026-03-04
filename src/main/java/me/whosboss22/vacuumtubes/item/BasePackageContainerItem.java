package me.whosboss22.vacuumtubes.item;

import net.minecraft.world.item.Item;

public abstract class BasePackageContainerItem extends Item {
    public BasePackageContainerItem(Properties properties) {
        super(properties);
    }

    public int getNumSlots() {
        return 4;
    }

    public int getStackLimit() {
        return 64;
    }
}
