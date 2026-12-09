package com.misterd.wpn.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.List;

public record NetworkEntry(int id, String name, int color) {
    public static final StreamCodec<ByteBuf, NetworkEntry> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, NetworkEntry::id,
            ByteBufCodecs.STRING_UTF8, NetworkEntry::name,
            ByteBufCodecs.INT, NetworkEntry::color,
            NetworkEntry::new);
    public static final StreamCodec<ByteBuf, List<NetworkEntry>> LIST_STREAM_CODEC = STREAM_CODEC.apply(ByteBufCodecs.list());
}