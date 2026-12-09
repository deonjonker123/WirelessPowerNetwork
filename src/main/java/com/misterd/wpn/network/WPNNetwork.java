package com.misterd.wpn.network;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class WPNNetwork {
    public static final int CHARGE_ENABLED = 1;
    public static final int CHARGE_HOTBAR = 1 << 1;
    public static final int CHARGE_INVENTORY = 1 << 2;
    public static final int CHARGE_ARMOR = 1 << 3;
    public static final int CHARGE_OFFHAND = 1 << 4;
    public static final int DEFAULT_CHARGING = CHARGE_HOTBAR | CHARGE_INVENTORY | CHARGE_ARMOR | CHARGE_OFFHAND;

    public static final int SECURITY_PUBLIC = 0;
    public static final int SECURITY_PRIVATE = 1;
    public static final int SECURITY_ENCRYPTED = 2;
    public static final int SECURITY_MODES = 3;

    public static final int ROLE_OWNER = 0;
    public static final int ROLE_ADMIN = 1;
    public static final int ROLE_USER = 2;
    public static final int ROLE_NONE = 3;

    public static final Codec<WPNNetwork> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("id").forGetter(WPNNetwork::getId),
            Codec.STRING.fieldOf("name").forGetter(WPNNetwork::getName),
            Codec.INT.fieldOf("color").forGetter(WPNNetwork::getColor),
            UUIDUtil.CODEC.fieldOf("owner").forGetter(WPNNetwork::getOwner),
            Codec.STRING.optionalFieldOf("owner_name", "").forGetter(WPNNetwork::getOwnerName),
            Codec.INT.optionalFieldOf("charging", DEFAULT_CHARGING).forGetter(WPNNetwork::getCharging),
            Codec.INT.optionalFieldOf("security", SECURITY_PRIVATE).forGetter(WPNNetwork::getSecurity),
            Codec.STRING.optionalFieldOf("password", "").forGetter(WPNNetwork::getPassword),
            NetworkMember.CODEC.listOf().optionalFieldOf("members", List.of()).forGetter(network -> List.copyOf(network.members.values()))
    ).apply(instance, WPNNetwork::new));

    private final int id;
    private final UUID owner;
    private final Map<UUID, NetworkMember> members = new LinkedHashMap<>();
    private String ownerName;
    private String name;
    private int color;
    private int charging;
    private int security;
    private String password;

    public WPNNetwork(int id, String name, int color, UUID owner, String ownerName, int charging, int security, String password, List<NetworkMember> members) {
        this.id = id;
        this.name = name;
        this.color = color;
        this.owner = owner;
        this.ownerName = ownerName;
        this.charging = charging;
        this.security = security;
        this.password = password;
        members.forEach(member -> this.members.put(member.id(), member));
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

    public String getOwnerName() {
        return ownerName;
    }

    public void setOwnerName(String ownerName) {
        this.ownerName = ownerName;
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

    public int getSecurity() {
        return security;
    }

    public void setSecurity(int security) {
        this.security = Math.floorMod(security, SECURITY_MODES);
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public boolean hasPassword() {
        return !password.isEmpty();
    }

    public boolean unlocks(String attempt) {
        return security == SECURITY_ENCRYPTED && hasPassword() && password.equals(attempt);
    }

    public Collection<NetworkMember> getMembers() {
        return members.values();
    }

    public @Nullable NetworkMember getMember(UUID player) {
        return members.get(player);
    }

    public void putMember(NetworkMember member) {
        members.put(member.id(), member);
    }

    public boolean removeMember(UUID player) {
        return members.remove(player) != null;
    }

    public int role(UUID player) {
        if (owner.equals(player)) {
            return ROLE_OWNER;
        }
        NetworkMember member = members.get(player);
        if (member == null) {
            return ROLE_NONE;
        }
        return member.admin() ? ROLE_ADMIN : ROLE_USER;
    }

    public List<UUID> players() {
        List<UUID> players = new ArrayList<>();
        players.add(owner);
        players.addAll(members.keySet());
        return players;
    }
}