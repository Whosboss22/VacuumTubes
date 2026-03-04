package me.whosboss22.vacuumtubes.gui.menu;

import me.whosboss22.vacuumtubes.VacuumTubes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModMenus {
    private static final DeferredRegister<MenuType<?>> MENU_REGISTER = DeferredRegister.create(BuiltInRegistries.MENU, VacuumTubes.MOD_ID);

    public static final Supplier<MenuType<VacuumTubeLauncherMenu>> LAUNCHER_MENU = MENU_REGISTER.register("launcher_menu", () -> new MenuType(VacuumTubeLauncherMenu::new, FeatureFlags.DEFAULT_FLAGS));

    public static void init(IEventBus modEventBus) {
        MENU_REGISTER.register(modEventBus);
    }
}