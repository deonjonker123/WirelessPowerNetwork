package com.misterd.wpn.packet;

import com.misterd.wpn.WirelessPowerNetwork;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

public record CameraShakePayload(float strength, int duration) implements CustomPacketPayload {
    public static final Type<CameraShakePayload> TYPE = new Type<>(Identifier.fromNamespaceAndPath(WirelessPowerNetwork.MODID, "camera_shake"));

    public static final StreamCodec<ByteBuf, CameraShakePayload> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.FLOAT, CameraShakePayload::strength,
            ByteBufCodecs.VAR_INT, CameraShakePayload::duration,
            CameraShakePayload::new);

    public static void sendAround(ServerLevel level, Vec3 center, float strength, int duration, double range) {
        for (ServerPlayer player : level.players()) {
            double distance = Math.sqrt(player.distanceToSqr(center));
            if (distance < range) {
                PacketDistributor.sendToPlayer(player, new CameraShakePayload(strength * (float) (1.0 - distance / range), duration));
            }
        }
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}