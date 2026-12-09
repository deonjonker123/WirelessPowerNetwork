package com.misterd.wpn.packet;

import com.misterd.wpn.WirelessPowerNetwork;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

import java.util.List;

public record OverviewPayload(int containerId, List<Long> input, List<Long> output) implements CustomPacketPayload {
    public static final Type<OverviewPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(WirelessPowerNetwork.MODID, "overview"));

    private static final StreamCodec<ByteBuf, List<Long>> HISTORY = ByteBufCodecs.VAR_LONG.apply(ByteBufCodecs.list());

    public static final StreamCodec<ByteBuf, OverviewPayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, OverviewPayload::containerId,
            HISTORY, OverviewPayload::input,
            HISTORY, OverviewPayload::output,
            OverviewPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}