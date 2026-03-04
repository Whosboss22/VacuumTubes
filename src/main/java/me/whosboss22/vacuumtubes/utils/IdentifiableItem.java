package me.whosboss22.vacuumtubes.utils;

import me.whosboss22.vacuumtubes.network.datacomponent.ModDataComponents;
import me.whosboss22.vacuumtubes.network.datacomponent.item.UuidDataComponent;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.UUID;

// used for packet transfer validation

public class IdentifiableItem extends Item {

    public IdentifiableItem(Properties properties) {
        super(properties);
    }


    @Override
    public void inventoryTick(@NotNull ItemStack stack, @NotNull Level level, @NotNull Entity entity, int slotId, boolean isSelected) {
        super.inventoryTick(stack, level, entity, slotId, isSelected);
        tryInitializeUUID(stack);
    }


    @Nullable
    public static UUID getUUID(ItemStack itemStack) {
        var dataComp = itemStack.get(ModDataComponents.UUID.get());
        if (dataComp == null)
            return null;
        else {
            return dataComp.value();
        }
    }

    public static void tryInitializeUUID(ItemStack itemStack) {
        var dataComp = itemStack.get(ModDataComponents.UUID.get());
        if (dataComp == null) {
            itemStack.set(ModDataComponents.UUID, new UuidDataComponent(UUID.randomUUID()));
        }
    }
}
