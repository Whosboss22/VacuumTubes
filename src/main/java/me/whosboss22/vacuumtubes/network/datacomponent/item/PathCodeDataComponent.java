package me.whosboss22.vacuumtubes.network.datacomponent.item;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public record PathCodeDataComponent(String pathCode) {

    public static final Codec<PathCodeDataComponent> CODEC = RecordCodecBuilder.create(instance ->
            instance.group(
                    Codec.STRING.fieldOf("pathCode").forGetter(PathCodeDataComponent::pathCode)
            ).apply(instance, PathCodeDataComponent::new)
    );

    public static final StreamCodec<ByteBuf, PathCodeDataComponent> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, PathCodeDataComponent::pathCode,
            PathCodeDataComponent::new
    );


    public static DeferredHolder<DataComponentType<?>, DataComponentType<PathCodeDataComponent>> register(DeferredRegister.DataComponents registrar) {
        return registrar.registerComponentType(
                "path_code",
                builder -> builder.persistent(CODEC).networkSynchronized(STREAM_CODEC)
        );
    }

}
