package me.whosboss22.vacuumtubes.item;

import me.whosboss22.vacuumtubes.VacuumTubes;
import me.whosboss22.vacuumtubes.block.ModBlocks;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {

    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(VacuumTubes.MOD_ID);

    // adds items to their respective tabs
    public static void addCreative(BuildCreativeModeTabContentsEvent event) {
        if (event.getTabKey() == CreativeModeTabs.FUNCTIONAL_BLOCKS) { }
    }

    // item list
    public static final DeferredItem<BlockItem> VACUUM_TUBE = ITEMS.registerSimpleBlockItem("vacuum_tube", ModBlocks.VACUUM_TUBE);
    public static final DeferredItem<BlockItem> VACUUM_TUBE_LAUNCHER = ITEMS.registerSimpleBlockItem("vacuum_tube_launcher", ModBlocks.VACUUM_TUBE_LAUNCHER);
    public static final DeferredItem<BlockItem> VACUUM_TUBE_RECEPTACLE = ITEMS.registerSimpleBlockItem("vacuum_tube_receptacle", ModBlocks.VACUUM_TUBE_RECEPTACLE);
    public static final DeferredItem<BlockItem> ROUTER = ITEMS.registerSimpleBlockItem("router", ModBlocks.ROUTER);
    public static final DeferredItem<BlockItem> PACKAGE_CANNON = ITEMS.registerSimpleBlockItem("package_cannon", ModBlocks.PACKAGE_CANNON);
    public static final DeferredItem<BlockItem> PACKAGE_ACCELERATOR = ITEMS.registerSimpleBlockItem("package_accelerator", ModBlocks.PACKAGE_ACCELERATOR);

    public static final DeferredItem<Item> PACKAGE_CONTAINER_NORMAL = ITEMS.registerItem("package_container_normal", PackageContainerNormalItem::new, (new Item.Properties()).stacksTo(16));
    public static final DeferredItem<Item> PACKAGE_CONTAINER_CANNON = ITEMS.registerItem("package_container_cannon", PackageContainerCannonItem::new, (new Item.Properties()).stacksTo(64));
    public static final DeferredItem<Item> PATH_PROGRAMMER = ITEMS.registerItem("path_programmer", PathProgrammerItem::new);

    public static void init(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
    }
}