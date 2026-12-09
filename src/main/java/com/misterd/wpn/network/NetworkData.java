package com.misterd.wpn.network;

import com.misterd.wpn.WirelessPowerNetwork;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.resources.Identifier;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import org.jspecify.annotations.Nullable;

import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class NetworkData extends SavedData {
    public static final Codec<NetworkData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("next_id").forGetter(data -> data.nextId),
            WPNNetwork.CODEC.listOf().fieldOf("networks").forGetter(data -> List.copyOf(data.networks.values())),
            Codec.unboundedMap(UUIDUtil.STRING_CODEC, Codec.INT).fieldOf("selected").forGetter(data -> data.selected)
    ).apply(instance, NetworkData::new));

    public static final SavedDataType<NetworkData> TYPE = new SavedDataType<>(Identifier.fromNamespaceAndPath(WirelessPowerNetwork.MODID, "networks"), NetworkData::new, CODEC);

    private final Map<Integer, WPNNetwork> networks = new HashMap<>();
    private final Map<UUID, Integer> selected = new HashMap<>();
    private int nextId;

    public NetworkData() {
    }

    private NetworkData(int nextId, List<WPNNetwork> networks, Map<UUID, Integer> selected) {
        this.nextId = nextId;
        networks.forEach(network -> this.networks.put(network.getId(), network));
        this.selected.putAll(selected);
    }

    public static NetworkData get(MinecraftServer server) {
        return server.overworld().getDataStorage().computeIfAbsent(TYPE);
    }

    public @Nullable WPNNetwork get(int id) {
        return networks.get(id);
    }

    public @Nullable WPNNetwork getSelected(UUID player) {
        Integer id = selected.get(player);
        return id == null ? null : networks.get(id);
    }

    public void select(UUID player, int id) {
        selected.put(player, id);
        setDirty();
    }

    public WPNNetwork create(Player player) {
        int color = Mth.hsvToRgb(player.getRandom().nextFloat(), 0.75F, 1.0F);
        WPNNetwork network = new WPNNetwork(nextId++, player.getName().getString() + "'s Network", color, player.getUUID());
        networks.put(network.getId(), network);
        setDirty();
        return network;
    }

    public List<NetworkEntry> accessible(UUID player) {
        return networks.values().stream()
                .filter(network -> canAccess(player, network))
                .sorted(Comparator.comparingInt(WPNNetwork::getId))
                .map(network -> new NetworkEntry(network.getId(), network.getName(), network.getColor()))
                .toList();
    }

    public boolean canAccess(UUID player, WPNNetwork network) {
        return network.getOwner().equals(player);
    }
}