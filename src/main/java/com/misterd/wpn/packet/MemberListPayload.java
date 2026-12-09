package com.misterd.wpn.packet;

import com.misterd.wpn.WirelessPowerNetwork;
import com.misterd.wpn.network.MemberEntry;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.List;

public record MemberListPayload(int containerId, List<MemberEntry> members) implements CustomPacketPayload {
    public static final Type<MemberListPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(WirelessPowerNetwork.MODID, "member_list"));

    public static final StreamCodec<ByteBuf, MemberListPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, MemberListPayload::containerId,
            MemberEntry.LIST_STREAM_CODEC, MemberListPayload::members,
            MemberListPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}