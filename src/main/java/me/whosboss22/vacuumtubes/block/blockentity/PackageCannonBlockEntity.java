package me.whosboss22.vacuumtubes.block.blockentity;

import me.whosboss22.vacuumtubes.item.PackageContainerCannonItem;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.dispenser.DefaultDispenseItemBehavior;
import net.minecraft.core.dispenser.DispenseItemBehavior;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ProjectileItem;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DispenserBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class PackageCannonBlockEntity extends BaseVacuumTubeBlockEntity {
    private final DefaultDispenseItemBehavior DEFAULT_BEHAVIOR = new DefaultDispenseItemBehavior();

    public PackageCannonBlockEntity(BlockPos pos, BlockState blockState) {
        super(ModBlockEntities.PACKAGE_CANNON.get(), pos, blockState);
    }

    protected DispenseItemBehavior getDispenseMethod(Level level, ItemStack item) {
        return !item.isItemEnabled(level.enabledFeatures()) ? DEFAULT_BEHAVIOR : DispenserBlock.DISPENSER_REGISTRY.get(item.getItem());
    }

    @Override
    protected void onPackageReceived(Level level, BlockPos pos, Direction dirReceivedFrom) {
        super.onPackageReceived(level, pos, dirReceivedFrom);

        // only accepts cannon package container; others will be stuck in the firing piece
        if (!(vacuumTubePackage.getPackageContainerItem() instanceof PackageContainerCannonItem)) return;

        // shooting item
        Direction direction = dirReceivedFrom.getOpposite();
        ItemStack itemStack = vacuumTubePackage.getStackInSlot(0);
        var dispenseItemBehavior = getDispenseMethod(level, itemStack);

        Vec3 step = new Vec3(direction.getStepX(), direction.getStepY(), direction.getStepZ());
        Vec3 center = new Vec3(pos.getX() + 0.5F, pos.getY() + 0.5F, pos.getZ() + 0.5F);
        Vec3 dispensePos = new Vec3(center.x + step.x * 0.7, center.y + step.y * 0.7, center.z + step.z * 0.7);

        float speed = vacuumTubePackage.getSpeed();

        Entity entity;
        // creating entity
        if (itemStack.getItem() instanceof ProjectileItem projectileItem) {
            entity = projectileItem.asProjectile(level, dispensePos, itemStack, direction);
            // just for setting rotation
            projectileItem.shoot((Projectile) entity, step.x, step.y, step.z, 1, 0);
        } else {
            entity = new ItemEntity(level, dispensePos.x, dispensePos.y, dispensePos.z, itemStack);
        }
        // adding movement
        entity.setDeltaMovement(step.scale(speed));
        level.addFreshEntity(entity);
        vacuumTubePackage = null;
    }
}