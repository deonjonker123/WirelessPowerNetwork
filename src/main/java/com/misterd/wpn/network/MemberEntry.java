package com.misterd.wpn.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.List;
import java.util.UUID;

public record MemberEntry(UUID id, String name, int role) {
    public static final StreamCodec<ByteBuf, MemberEntry> STREAM_CODEC = StreamCodec.composite(
            UUIDUtil.STREAM_CODEC, MemberEntry::id,
            ByteBufCodecs.STRING_UTF8, MemberEntry::name,
            ByteBufCodecs.VAR_INT, MemberEntry::role,
            MemberEntry::new);
    public static final StreamCodec<ByteBuf, List<MemberEntry>> LIST_STREAM_CODEC = STREAM_CODEC.apply(ByteBufCodecs.list());
}