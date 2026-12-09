package com.misterd.wpn.network;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;

import java.util.UUID;

public class WPNNetwork {
    public static final Codec<WPNNetwork> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("id").forGetter(WPNNetwork::getId),
            Codec.STRING.fieldOf("name").forGetter(WPNNetwork::getName),
            Codec.INT.fieldOf("color").forGetter(WPNNetwork::getColor),
            UUIDUtil.CODEC.fieldOf("owner").forGetter(WPNNetwork::getOwner)
    ).apply(instance, WPNNetwork::new));

    private final int id;
    private final String name;
    private final int color;
    private final UUID owner;

    public WPNNetwork(int id, String name, int color, UUID owner) {
        this.id = id;
        this.name = name;
        this.color = color;
        this.owner = owner;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public int getColor() {
        return color;
    }

    public UUID getOwner() {
        return owner;
    }
}