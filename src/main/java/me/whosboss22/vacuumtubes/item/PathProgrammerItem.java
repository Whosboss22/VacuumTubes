package me.whosboss22.vacuumtubes.item;

import me.whosboss22.vacuumtubes.network.datacomponent.ModDataComponents;
import me.whosboss22.vacuumtubes.network.datacomponent.item.PathCodeDataComponent;
import me.whosboss22.vacuumtubes.utils.IdentifiableItem;
import me.whosboss22.vacuumtubes.gui.screen.PathProgrammerScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.NotNull;

public class PathProgrammerItem extends IdentifiableItem {
    static final int MAX_CODES = 19;

    public PathProgrammerItem(Item.Properties properties) {
        super(properties.stacksTo(1));
    }

    public static void setPathCode(ItemStack itemStack, String pathCode) {
        itemStack.set(ModDataComponents.PATH_CODE.get(), new PathCodeDataComponent(pathCode));
    }

    @NotNull
    public static String getPathCode(ItemStack itemStack) {
        var data = itemStack.get(ModDataComponents.PATH_CODE.get());
        return data != null ? data.pathCode() : "";
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(Level level, Player player, @NotNull InteractionHand hand) {
        ItemStack itemStack = player.getItemInHand(hand);

        if (level.isClientSide) {
            // creating menu
            Minecraft.getInstance().setScreen(new PathProgrammerScreen(itemStack.getHoverName(), player, hand));
        }

        return InteractionResultHolder.sidedSuccess(itemStack, level.isClientSide);
    }
}
