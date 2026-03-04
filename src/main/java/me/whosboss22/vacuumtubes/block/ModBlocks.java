package me.whosboss22.vacuumtubes.block;

import me.whosboss22.vacuumtubes.VacuumTubes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(VacuumTubes.MOD_ID);

    // block list
    public static final DeferredBlock<Block> VACUUM_TUBE = BLOCKS.registerBlock("vacuum_tube", VacuumTubeBlock::new, BlockBehaviour.Properties.of().noOcclusion());
    public static final DeferredBlock<Block> VACUUM_TUBE_LAUNCHER = BLOCKS.registerBlock("vacuum_tube_launcher", VacuumTubeLauncherBlock::new, BlockBehaviour.Properties.of());
    public static final DeferredBlock<Block> VACUUM_TUBE_RECEPTACLE = BLOCKS.registerBlock("vacuum_tube_receptacle", VacuumTubeReceptacleBlock::new, BlockBehaviour.Properties.of());
    public static final DeferredBlock<Block> ROUTER = BLOCKS.registerBlock("router", RouterBlock::new, BlockBehaviour.Properties.of());
    public static final DeferredBlock<Block> PACKAGE_CANNON = BLOCKS.registerBlock("package_cannon", PackageCannonBlock::new, BlockBehaviour.Properties.of().noOcclusion());
    public static final DeferredBlock<Block> PACKAGE_ACCELERATOR = BLOCKS.registerBlock("package_accelerator", PackageAcceleratorBlock::new);

    public static void init(IEventBus modEventBus) {
        BLOCKS.register(modEventBus);
    }
}