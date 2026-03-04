package me.whosboss22.vacuumtubes.gui.screen;

import me.whosboss22.vacuumtubes.VacuumTubes;
import me.whosboss22.vacuumtubes.item.PathProgrammerItem;
import me.whosboss22.vacuumtubes.network.payload.item.PathProgrammerPayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

@OnlyIn(Dist.CLIENT)
public class PathProgrammerScreen extends Screen {
    private static final int WIDTH = 131;
    private static final int HEIGHT = 68;
    private int TOP_LEFT_X;
    private int TOP_LEFT_Y;
    private static final ResourceLocation BACKGROUND = ResourceLocation.fromNamespaceAndPath(VacuumTubes.MOD_ID, "textures/gui/item/path_programmer.png");

    public static final int INSTRUCTION_ADD_RED = 'r';
    public static final int INSTRUCTION_ADD_GREEN = 'g';
    public static final int INSTRUCTION_ADD_BLUE = 'b';
    public static final int INSTRUCTION_ADD_YELLOW = 'y';
    public static final int INSTRUCTION_DELETE = -1;

    int slot;
    String pathCode;
    UUID stackUUID;

    public PathProgrammerScreen(Component title, Player player, InteractionHand hand) {
        super(title);
        ItemStack itemStack = player.getItemInHand(hand);
        if (!itemStack.isEmpty() && itemStack.getItem() instanceof PathProgrammerItem) {
            pathCode = PathProgrammerItem.getPathCode(itemStack);
            stackUUID = PathProgrammerItem.getUUID(itemStack);
            if (hand == InteractionHand.MAIN_HAND) {
                slot = player.getInventory().selected;
            } else {
                slot = Inventory.SLOT_OFFHAND;
            }
        }
    }

    protected PathProgrammerScreen(Component title) {
        super(title);
    }

    @Override
    protected void init() {
        super.init();
        TOP_LEFT_X = (this.getRectangle().width() - WIDTH) / 2;
        TOP_LEFT_Y = (this.getRectangle().height() - HEIGHT) / 2;

        addRenderableWidget(Button.builder(
                Component.literal("R"),
                btn -> handleInstruction(INSTRUCTION_ADD_RED)
        ).bounds(TOP_LEFT_X + 8, TOP_LEFT_Y + 8, 20, 20).build());

        addRenderableWidget(Button.builder(
                Component.literal("G"),
                btn -> handleInstruction(INSTRUCTION_ADD_GREEN)
        ).bounds(TOP_LEFT_X + 32, TOP_LEFT_Y + 8, 20, 20).build());

        addRenderableWidget(Button.builder(
                Component.literal("B"),
                btn -> handleInstruction(INSTRUCTION_ADD_BLUE)
        ).bounds(TOP_LEFT_X + 56, TOP_LEFT_Y + 8, 20, 20).build());

        addRenderableWidget(Button.builder(
                Component.literal("Y"),
                btn -> handleInstruction(INSTRUCTION_ADD_YELLOW)
        ).bounds(TOP_LEFT_X + 80, TOP_LEFT_Y + 8, 20, 20).build());

        addRenderableWidget(Button.builder(
                Component.literal("del"),
                btn -> handleInstruction(INSTRUCTION_DELETE)
        ).bounds(TOP_LEFT_X + 104, TOP_LEFT_Y + 8, 20, 20).build());
    }

    public void handleInstruction(int instruction) {
        if (instruction >= 0) {
            char colorChar = (char) instruction;
            pathCode += colorChar;
        }
        else {
            switch (instruction) {
                case INSTRUCTION_DELETE -> {
                    if (!pathCode.isEmpty())
                        pathCode =  pathCode.substring(0, pathCode.length() - 1);
                }
            }
        }
        // syncing with item
        PacketDistributor.sendToServer(new PathProgrammerPayload(slot, stackUUID, pathCode));
    }

    @Override
    public void render(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        guiGraphics.drawString(this.font, pathCode, TOP_LEFT_X + 8, TOP_LEFT_Y + 35, 0xFFFFFF);
    }

    @Override
    public void renderBackground(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        guiGraphics.blit(BACKGROUND,
                TOP_LEFT_X,
                TOP_LEFT_Y,
                0,
                0,
                WIDTH,
                HEIGHT
        );
    }
}
