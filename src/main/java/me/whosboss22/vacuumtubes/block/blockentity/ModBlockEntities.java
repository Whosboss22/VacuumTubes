package me.whosboss22.vacuumtubes.block.blockentity;

import me.whosboss22.vacuumtubes.VacuumTubes;
import me.whosboss22.vacuumtubes.block.ModBlocks;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModBlockEntities {

    private static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_REGISTER = DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, VacuumTubes.MOD_ID);

    public static final Supplier<BlockEntityType<VacuumTubeBlockEntity>> VACUUM_TUBE = BLOCK_ENTITY_REGISTER.register("vacuum_tube", () ->
            BlockEntityType.Builder.of(VacuumTubeBlockEntity::new, ModBlocks.VACUUM_TUBE.get()).build(null)
    );
    public static final Supplier<BlockEntityType<VacuumTubeLauncherBlockEntity>> VACUUM_TUBE_LAUNCHER = BLOCK_ENTITY_REGISTER.register("vacuum_tube_launcher", () ->
            BlockEntityType.Builder.of(VacuumTubeLauncherBlockEntity::new, ModBlocks.VACUUM_TUBE_LAUNCHER.get()).build(null)
    );
    public static final Supplier<BlockEntityType<VacuumTubeReceptacleBlockEntity>> VACUUM_TUBE_RECEPTACLE = BLOCK_ENTITY_REGISTER.register("vacuum_tube_receptacle", () ->
            BlockEntityType.Builder.of(VacuumTubeReceptacleBlockEntity::new, ModBlocks.VACUUM_TUBE_RECEPTACLE.get()).build(null)
    );
    public static final Supplier<BlockEntityType<RouterBlockEntity>> ROUTER = BLOCK_ENTITY_REGISTER.register("router", () ->
            BlockEntityType.Builder.of(RouterBlockEntity::new, ModBlocks.ROUTER.get()).build(null)
    );
    public static final Supplier<BlockEntityType<PackageCannonBlockEntity>> PACKAGE_CANNON = BLOCK_ENTITY_REGISTER.register("package_cannon", () ->
            BlockEntityType.Builder.of(PackageCannonBlockEntity::new, ModBlocks.PACKAGE_CANNON.get()).build(null)
    );
    public static final Supplier<BlockEntityType<PackageCannonBlockEntity>> PACKAGE_ACCELERATOR = BLOCK_ENTITY_REGISTER.register("package_accelerator", () ->
            BlockEntityType.Builder.of(PackageCannonBlockEntity::new, ModBlocks.PACKAGE_ACCELERATOR.get()).build(null)
    );

    public static void init(IEventBus eventBus) {
        BLOCK_ENTITY_REGISTER.register(eventBus);
    }
}