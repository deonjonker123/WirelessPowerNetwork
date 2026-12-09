package com.misterd.wpn.packet;

import com.misterd.wpn.WirelessPowerNetwork;
import com.misterd.wpn.network.NetworkData;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record UnlockPayload(int containerId, int networkId, String password) implements CustomPacketPayload {
    public static final Type<UnlockPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(WirelessPowerNetwork.MODID, "unlock"));

    public static final StreamCodec<ByteBuf, UnlockPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, UnlockPayload::containerId,
            ByteBufCodecs.VAR_INT, UnlockPayload::networkId,
            ByteBufCodecs.stringUtf8(NetworkData.MAX_PASSWORD_LENGTH), UnlockPayload::password,
            UnlockPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}