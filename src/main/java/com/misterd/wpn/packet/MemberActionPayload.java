package com.misterd.wpn.packet;

import com.misterd.wpn.WirelessPowerNetwork;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.UUID;

public record MemberActionPayload(int containerId, UUID player, int action) implements CustomPacketPayload {
    public static final int REMOVE = 0;
    public static final int TOGGLE_ADMIN = 1;

    public static final Type<MemberActionPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(WirelessPowerNetwork.MODID, "member_action"));

    public static final StreamCodec<ByteBuf, MemberActionPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, MemberActionPayload::containerId,
            UUIDUtil.STREAM_CODEC, MemberActionPayload::player,
            ByteBufCodecs.VAR_INT, MemberActionPayload::action,
            MemberActionPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}