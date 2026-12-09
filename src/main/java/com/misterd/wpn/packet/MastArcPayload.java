package com.misterd.wpn.packet;

import com.misterd.wpn.WirelessPowerNetwork;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;

public record MastArcPayload(BlockPos mast, BlockPos target, int color) implements CustomPacketPayload {
    public static final Type<MastArcPayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(WirelessPowerNetwork.MODID, "mast_arc"));

    public static final StreamCodec<ByteBuf, MastArcPayload> STREAM_CODEC = StreamCodec.composite(
            BlockPos.STREAM_CODEC, MastArcPayload::mast,
            BlockPos.STREAM_CODEC, MastArcPayload::target,
            ByteBufCodecs.INT, MastArcPayload::color,
            MastArcPayload::new);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}