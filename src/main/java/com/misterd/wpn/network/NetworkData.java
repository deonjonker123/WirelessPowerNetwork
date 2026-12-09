package com.misterd.wpn.network;

import com.misterd.wpn.WirelessPowerNetwork;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import org.jspecify.annotations.Nullable;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class NetworkData extends SavedData {
    public static final int MAX_NAME_LENGTH = 24;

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

    public WPNNetwork create(UUID owner, String name, int color) {
        int id = nextId++;
        WPNNetwork network = new WPNNetwork(id, sanitize(name, id), color & 0xFFFFFF, owner, WPNNetwork.DEFAULT_CHARGING);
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
                .filter(network -> canAccess(player, network))
                .sorted(Comparator.comparingInt(WPNNetwork::getId))
                .map(network -> new NetworkEntry(network.getId(), network.getName(), network.getColor(), NetworkManager.isOnline(network.getId()), NetworkManager.deviceCount(network.getId()), network.getCharging()))
                .toList();
    }

    public boolean canAccess(UUID player, WPNNetwork network) {
        return network.getOwner().equals(player);
    }
}