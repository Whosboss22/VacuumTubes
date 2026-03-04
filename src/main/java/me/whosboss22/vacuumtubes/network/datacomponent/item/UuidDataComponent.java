package me.whosboss22.vacuumtubes.network.datacomponent.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.UUID;

public record UuidDataComponent(UUID value) {

    // codec used to write data to disk
    public static final Codec<UuidDataComponent> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    UUIDUtil.CODEC.fieldOf("value").forGetter(UuidDataComponent::value)
            ).apply(instance, UuidDataComponent::new)
    );

    // codec used to sync between client and server
    public static final StreamCodec<ByteBuf, UuidDataComponent> STREAM_CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, UuidDataComponent::value,
            UuidDataComponent::new
    );


    public static DeferredHolder<DataComponentType<?>, DataComponentType<UuidDataComponent>> register(DeferredRegister.DataComponents registrar) {
        return registrar.registerComponentType(
                "uuid",
                builder -> builder.persistent(CODEC).networkSynchronized(STREAM_CODEC)
        );
    }

}
