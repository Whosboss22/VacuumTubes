package me.whosboss22.vacuumtubes;

import me.whosboss22.vacuumtubes.block.ModBlocks;
import me.whosboss22.vacuumtubes.block.blockentity.ModBlockEntities;
import me.whosboss22.vacuumtubes.gui.menu.ModMenus;
import me.whosboss22.vacuumtubes.item.ModItems;
import me.whosboss22.vacuumtubes.network.datacomponent.ModDataComponents;
import me.whosboss22.vacuumtubes.network.payload.ModPayloads;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.slf4j.Logger;

import com.mojang.logging.LogUtils;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(VacuumTubes.MOD_ID)
@EventBusSubscriber(modid = VacuumTubes.MOD_ID)
public class VacuumTubes {
    // Define mod id in a common place for everything to reference
    public static final String MOD_ID = "vacuumtubes";
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();
    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);

    // Creates a creative tab with the id "vacuumtubes:example_tab" for the example item, that is placed after the combat tab
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> VACUUM_TUBES_TAB = CREATIVE_MODE_TABS.register("vacuum_tubes", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.vacuumtubes")) //The language key for the title of your CreativeModeTab
            .withTabsBefore(CreativeModeTabs.FUNCTIONAL_BLOCKS) // the tab will be placed after the FUNCTIONAL_BLOCKS tab
            .icon(() -> ModItems.VACUUM_TUBE.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                output.accept(ModItems.VACUUM_TUBE.get()); // Add the example item to the tab. For your own tabs, this method is preferred over the event
                output.accept(ModItems.VACUUM_TUBE_LAUNCHER.get());
                output.accept(ModItems.VACUUM_TUBE_RECEPTACLE.get());
                output.accept(ModItems.ROUTER.get());
                output.accept(ModItems.PACKAGE_CONTAINER_NORMAL.get());
                output.accept(ModItems.PACKAGE_CONTAINER_CANNON.get());
                output.accept(ModItems.PATH_PROGRAMMER.get());
                output.accept(ModItems.PACKAGE_CANNON.get());
                output.accept(ModItems.PACKAGE_ACCELERATOR.get());
            }).build());

    // The constructor for the mod class is the first code that is run when your mod is loaded.
    // FML will recognize some parameter types like IEventBus or ModContainer and pass them in automatically.
    public VacuumTubes(IEventBus modEventBus, ModContainer modContainer) {
        // Register the commonSetup method for modloading

        // initializing registries
        ModBlocks.init(modEventBus);
        ModBlockEntities.init(modEventBus);
        ModItems.init(modEventBus);
        ModMenus.init(modEventBus);
        ModDataComponents.init(modEventBus);

        // Register the Deferred Register to the mod event bus so tabs get registered
        CREATIVE_MODE_TABS.register(modEventBus);

        // Register our mod's ModConfigSpec so that FML can create and load the config file for us
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    @SubscribeEvent
    static void commonSetup(FMLCommonSetupEvent event) {
        // Some common setup code
        LOGGER.info("HELLO FROM COMMON SETUP");

        if (Config.LOG_DIRT_BLOCK.getAsBoolean()) {
            LOGGER.info("DIRT BLOCK >> {}", BuiltInRegistries.BLOCK.getKey(Blocks.DIRT));
        }

        LOGGER.info("{}{}", Config.MAGIC_NUMBER_INTRODUCTION.get(), Config.MAGIC_NUMBER.getAsInt());

        Config.ITEM_STRINGS.get().forEach((item) -> LOGGER.info("ITEM >> {}", item));
    }

    @SubscribeEvent
    static void addCreative(BuildCreativeModeTabContentsEvent event) {
        ModItems.addCreative(event);
    }

    @SubscribeEvent
    static void onRegisterPayloadHandler(RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar(MOD_ID).versioned("1");
        ModPayloads.register(registrar);
    }
}
