package com.misterd.wpn.network;

import com.misterd.wpn.WirelessPowerNetwork;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class NetworkData extends SavedData {
    public static final int MAX_NAME_LENGTH = 24;
    public static final int MAX_PASSWORD_LENGTH = 24;
    public static final int MAX_PLAYER_NAME_LENGTH = 16;

    public static final Codec<NetworkData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("next_id").forGetter(data -> data.nextId),
            WPNNetwork.CODEC.listOf().fieldOf("networks").forGetter(data -> List.copyOf(data.networks.values()))
    ).apply(instance, NetworkData::new));

    public static final SavedDataType<NetworkData> TYPE = new SavedDataType<>(Identifier.fromNamespaceAndPath(WirelessPowerNetwork.MODID, "networks"), NetworkData::new, CODEC);

    private final Map<Integer, WPNNetwork> networks = new HashMap<>();
    private int nextId;

    public NetworkData() {
    }

    private NetworkData(int nextId, List<WPNNetwork> networks) {
        this.nextId = nextId;
        networks.forEach(network -> this.networks.put(network.getId(), network));
    }

    public static NetworkData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    public @Nullable WPNNetwork get(int id) {
        return networks.get(id);
    }

    public WPNNetwork create(UUID owner, String ownerName, String name, int color) {
        int id = nextId++;
        WPNNetwork network = new WPNNetwork(id, sanitize(name, id), color & 0xFFFFFF, owner, ownerName, WPNNetwork.DEFAULT_CHARGING, WPNNetwork.SECURITY_PRIVATE, "", List.of());
        networks.put(id, network);
        setDirty();
        return network;
    }

    public void update(WPNNetwork network, String name, int color) {
        network.setName(sanitize(name, network.getId()));
        network.setColor(color & 0xFFFFFF);
        setDirty();
    }

    public void toggleCharging(WPNNetwork network, int flag) {
        network.setCharging(network.getCharging() ^ flag);
        setDirty();
    }

    public void cycleSecurity(WPNNetwork network, int step) {
        network.setSecurity(network.getSecurity() + step);
        setDirty();
    }

    public void setPassword(WPNNetwork network, String password) {
        String trimmed = password.strip();
        network.setPassword(trimmed.length() > MAX_PASSWORD_LENGTH ? trimmed.substring(0, MAX_PASSWORD_LENGTH) : trimmed);
        setDirty();
    }

    public boolean addMember(WPNNetwork network, UUID player, String name) {
        if (network.role(player) != WPNNetwork.ROLE_NONE) {
            return false;
        }
        network.putMember(new NetworkMember(player, name, false));
        setDirty();
        return true;
    }

    public void removeMember(WPNNetwork network, UUID player) {
        if (network.removeMember(player)) {
            setDirty();
        }
    }

    public void toggleAdmin(WPNNetwork network, UUID player) {
        NetworkMember member = network.getMember(player);
        if (member != null) {
            network.putMember(new NetworkMember(member.id(), member.name(), !member.admin()));
            setDirty();
        }
    }

    public void refreshName(UUID player, String name) {
        boolean changed = false;
        for (WPNNetwork network : networks.values()) {
            if (network.getOwner().equals(player) && !network.getOwnerName().equals(name)) {
                network.setOwnerName(name);
                changed = true;
            }
            NetworkMember member = network.getMember(player);
            if (member != null && !member.name().equals(name)) {
                network.putMember(new NetworkMember(player, name, member.admin()));
                changed = true;
            }
        }
        if (changed) {
            setDirty();
        }
    }

    public void delete(int id) {
        if (networks.remove(id) != null) {
            setDirty();
        }
    }

    private static String sanitize(String name, int id) {
        String trimmed = name.strip();
        if (trimmed.isEmpty()) {
            trimmed = "Network " + (id + 1);
        }
        return trimmed.length() > MAX_NAME_LENGTH ? trimmed.substring(0, MAX_NAME_LENGTH) : trimmed;
    }

    public List<NetworkEntry> accessible(UUID player) {
        return networks.values().stream()
                .filter(network -> canSee(player, network))
                .sorted(Comparator.comparingInt(WPNNetwork::getId))
                .map(network -> entry(player, network))
                .toList();
    }

    private static NetworkEntry entry(UUID player, WPNNetwork network) {
        int role = network.role(player);
        boolean hasPassword = role <= WPNNetwork.ROLE_ADMIN && network.hasPassword();
        return new NetworkEntry(network.getId(), network.getName(), network.getColor(), NetworkManager.isOnline(network.getId()), NetworkManager.deviceCount(network.getId()), network.getCharging(), network.getSecurity(), role, hasPassword);
    }

    public static List<MemberEntry> members(WPNNetwork network) {
        List<MemberEntry> members = new ArrayList<>();
        members.add(new MemberEntry(network.getOwner(), network.getOwnerName(), WPNNetwork.ROLE_OWNER));
        for (NetworkMember member : network.getMembers()) {
            members.add(new MemberEntry(member.id(), member.name(), member.admin() ? WPNNetwork.ROLE_ADMIN : WPNNetwork.ROLE_USER));
        }
        return members;
    }

    public boolean canSee(UUID player, WPNNetwork network) {
        return network.role(player) != WPNNetwork.ROLE_NONE || network.getSecurity() != WPNNetwork.SECURITY_PRIVATE;
    }

    public boolean canAccess(UUID player, WPNNetwork network) {
        return network.role(player) != WPNNetwork.ROLE_NONE || network.getSecurity() == WPNNetwork.SECURITY_PUBLIC;
    }

    public boolean canManage(UUID player, WPNNetwork network) {
        return network.role(player) <= WPNNetwork.ROLE_ADMIN;
    }
}