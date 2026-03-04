package me.whosboss22.vacuumtubes.item;

public class PackageContainerCannonItem extends BasePackageContainerItem {
    public PackageContainerCannonItem(Properties properties) {
        super(properties);
    }

    @Override
    public int getNumSlots() {
        return 1;
    }

    @Override
    public int getStackLimit() {
        return 1;
    }
}
