package me.whosboss22.vacuumtubes.network.payload.item;

import io.netty.buffer.ByteBuf;
import me.whosboss22.vacuumtubes.item.PathProgrammerItem;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.jetbrains.annotations.NotNull;

import java.util.UUID;

// packet sent to communicate between PathProgrammerScreen and PathProgrammerItem
public record PathProgrammerPayload(int slot, UUID stackUUID, String newPathCode) implements CustomPacketPayload {

    public static final CustomPacketPayload.Type<PathProgrammerPayload> TYPE = new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath("vacuumtubes", "path_programmer_payload"));

    public static final StreamCodec<ByteBuf, PathProgrammerPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT,
            PathProgrammerPayload::slot,
            UUIDUtil.STREAM_CODEC,
            PathProgrammerPayload::stackUUID,
            ByteBufCodecs.STRING_UTF8,
            PathProgrammerPayload::newPathCode,
            PathProgrammerPayload::new
    );

    @Override
    public CustomPacketPayload.@NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void register(PayloadRegistrar registrar) {
        registrar.playToServer(
            PathProgrammerPayload.TYPE,
            PathProgrammerPayload.STREAM_CODEC,
            PathProgrammerPayload::handlePacket
        );
    }

    public static void handlePacket(final PathProgrammerPayload data, final IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            ItemStack itemStack = player.getSlot(data.slot).get();
            if (!itemStack.isEmpty() && data.stackUUID.equals(PathProgrammerItem.getUUID(itemStack))) {
                PathProgrammerItem.setPathCode(itemStack, data.newPathCode);
            }
        });
    }
}