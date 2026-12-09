package com.misterd.wpn.packet;

import com.misterd.wpn.WirelessPowerNetwork;
import com.misterd.wpn.network.NetworkData;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record PasswordPayload(int containerId, String password) implements CustomPacketPayload {
    public static final Type<PasswordPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(WirelessPowerNetwork.MODID, "password"));

    public static final StreamCodec<ByteBuf, PasswordPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, PasswordPayload::containerId,
            ByteBufCodecs.stringUtf8(NetworkData.MAX_PASSWORD_LENGTH), PasswordPayload::password,
            PasswordPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}