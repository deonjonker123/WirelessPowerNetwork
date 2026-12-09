package com.misterd.wpn.network;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;

import java.util.UUID;

public class WPNNetwork {
    public static final int CHARGE_ENABLED = 1;
    public static final int CHARGE_HOTBAR = 1 << 1;
    public static final int CHARGE_INVENTORY = 1 << 2;
    public static final int CHARGE_ARMOR = 1 << 3;
    public static final int CHARGE_OFFHAND = 1 << 4;
    public static final int DEFAULT_CHARGING = CHARGE_HOTBAR | CHARGE_INVENTORY | CHARGE_ARMOR | CHARGE_OFFHAND;

    public static final Codec<WPNNetwork> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("id").forGetter(WPNNetwork::getId),
            Codec.STRING.fieldOf("name").forGetter(WPNNetwork::getName),
            Codec.INT.fieldOf("color").forGetter(WPNNetwork::getColor),
            UUIDUtil.CODEC.fieldOf("owner").forGetter(WPNNetwork::getOwner),
            Codec.INT.optionalFieldOf("charging", DEFAULT_CHARGING).forGetter(WPNNetwork::getCharging)
    ).apply(instance, WPNNetwork::new));

    private final int id;
    private final UUID owner;
    private String name;
    private int color;
    private int charging;

    public WPNNetwork(int id, String name, int color, UUID owner, int charging) {
        this.id = id;
        this.name = name;
        this.color = color;
        this.owner = owner;
        this.charging = charging;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getColor() {
        return color;
    }

    public void setColor(int color) {
        this.color = color;
    }

    public UUID getOwner() {
        return owner;
    }

    public int getCharging() {
        return charging;
    }

    public void setCharging(int charging) {
        this.charging = charging;
    }

    public boolean charges(int flag) {
        return (charging & flag) != 0;
    }
}