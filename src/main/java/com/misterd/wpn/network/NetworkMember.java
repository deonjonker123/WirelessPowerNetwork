package com.misterd.wpn.network;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;

import java.util.UUID;

public record NetworkMember(UUID id, String name, boolean admin) {
    public static final Codec<NetworkMember> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            UUIDUtil.CODEC.fieldOf("id").forGetter(NetworkMember::id),
            Codec.STRING.fieldOf("name").forGetter(NetworkMember::name),
            Codec.BOOL.fieldOf("admin").forGetter(NetworkMember::admin)
    ).apply(instance, NetworkMember::new));
}