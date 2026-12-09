package com.misterd.wpn.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

import java.util.List;

public record NetworkEntry(int id, String name, int color, boolean online, int devices, int charging, int security, int role, boolean hasPassword) {
    public static final StreamCodec<ByteBuf, NetworkEntry> STREAM_CODEC = StreamCodec.of((buf, entry) -> {
        ByteBufCodecs.VAR_INT.encode(buf, entry.id());
        ByteBufCodecs.STRING_UTF8.encode(buf, entry.name());
        ByteBufCodecs.INT.encode(buf, entry.color());
        ByteBufCodecs.BOOL.encode(buf, entry.online());
        ByteBufCodecs.VAR_INT.encode(buf, entry.devices());
        ByteBufCodecs.VAR_INT.encode(buf, entry.charging());
        ByteBufCodecs.VAR_INT.encode(buf, entry.security());
        ByteBufCodecs.VAR_INT.encode(buf, entry.role());
        ByteBufCodecs.BOOL.encode(buf, entry.hasPassword());
    }, buf -> new NetworkEntry(
            ByteBufCodecs.VAR_INT.decode(buf),
            ByteBufCodecs.STRING_UTF8.decode(buf),
            ByteBufCodecs.INT.decode(buf),
            ByteBufCodecs.BOOL.decode(buf),
            ByteBufCodecs.VAR_INT.decode(buf),
            ByteBufCodecs.VAR_INT.decode(buf),
            ByteBufCodecs.VAR_INT.decode(buf),
            ByteBufCodecs.VAR_INT.decode(buf),
            ByteBufCodecs.BOOL.decode(buf)));
    public static final StreamCodec<ByteBuf, List<NetworkEntry>> LIST_STREAM_CODEC = STREAM_CODEC.apply(ByteBufCodecs.list());

    public boolean charges(int flag) {
        return (charging & flag) != 0;
    }

    public boolean isOwner() {
        return role == WPNNetwork.ROLE_OWNER;
    }

    public boolean canManage() {
        return role <= WPNNetwork.ROLE_ADMIN;
    }

    public boolean canAccess() {
        return role != WPNNetwork.ROLE_NONE || security == WPNNetwork.SECURITY_PUBLIC;
    }

    public boolean locked() {
        return role == WPNNetwork.ROLE_NONE && security == WPNNetwork.SECURITY_ENCRYPTED;
    }
}