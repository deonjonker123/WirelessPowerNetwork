package com.misterd.wpn.component;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record NetworkLink(int id, int color, String name) {
    public static final Codec<NetworkLink> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("id").forGetter(NetworkLink::id),
            Codec.INT.fieldOf("color").forGetter(NetworkLink::color),
            Codec.STRING.optionalFieldOf("name", "").forGetter(NetworkLink::name)
    ).apply(instance, NetworkLink::new));

    public static final StreamCodec<ByteBuf, NetworkLink> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, NetworkLink::id,
            ByteBufCodecs.INT, NetworkLink::color,
            ByteBufCodecs.STRING_UTF8, NetworkLink::name,
            NetworkLink::new);
}