package me.whosboss22.vacuumtubes.network.datacomponent;

import me.whosboss22.vacuumtubes.VacuumTubes;
import me.whosboss22.vacuumtubes.network.datacomponent.item.PathCodeDataComponent;
import me.whosboss22.vacuumtubes.network.datacomponent.item.UuidDataComponent;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

// used to store information on an ItemStack, nothing else can
public class ModDataComponents {
    public static final DeferredRegister.DataComponents REGISTRAR = DeferredRegister.createDataComponents(Registries.DATA_COMPONENT_TYPE, VacuumTubes.MOD_ID);

    public static final DeferredHolder<DataComponentType<?>, DataComponentType<UuidDataComponent>> UUID = UuidDataComponent.register(REGISTRAR);
    public static final DeferredHolder<DataComponentType<?>, DataComponentType<PathCodeDataComponent>> PATH_CODE = PathCodeDataComponent.register(REGISTRAR);

    public static void init(IEventBus modEventBus) {
        REGISTRAR.register(modEventBus);
    }
}
