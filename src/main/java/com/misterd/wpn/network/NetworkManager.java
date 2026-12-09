package com.misterd.wpn.network;

import com.misterd.wpn.WirelessPowerNetwork;
import com.misterd.wpn.blockentity.custom.BatteryBlockEntity;
import com.misterd.wpn.blockentity.custom.CoreBlockEntity;
import com.misterd.wpn.blockentity.custom.DeviceBlockEntity;
import com.misterd.wpn.blockentity.custom.PlugBlockEntity;
import com.misterd.wpn.blockentity.custom.PointBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

@EventBusSubscriber(modid = WirelessPowerNetwork.MODID)
public class NetworkManager {
    private static final Map<Integer, Set<DeviceBlockEntity>> DEVICES = new HashMap<>();
    private static final Comparator<DeviceBlockEntity> BY_PRIORITY = Comparator.comparingInt(DeviceBlockEntity::getPriority).reversed();

    public static void add(DeviceBlockEntity device) {
        DEVICES.computeIfAbsent(device.getNetworkId(), id -> new LinkedHashSet<>()).add(device);
    }

    public static void remove(DeviceBlockEntity device) {
        Set<DeviceBlockEntity> devices = DEVICES.get(device.getNetworkId());
        if (devices != null) {
            devices.remove(device);
            if (devices.isEmpty()) {
                DEVICES.remove(device.getNetworkId());
            }
        }
    }

    public static void placed(Level level, BlockPos pos, @Nullable LivingEntity placer) {
        if (!(level instanceof ServerLevel serverLevel) || !(level.getBlockEntity(pos) instanceof DeviceBlockEntity device)) {
            return;
        }
        NetworkData data = NetworkData.get(serverLevel.getServer());
        WPNNetwork network = data.get(device.getNetworkId());
        if (network == null && device instanceof BatteryBlockEntity) {
            network = data.get(BatteryCluster.neighborNetwork(level, pos));
        }
        if (placer instanceof Player player) {
            if (network == null) {
                network = device instanceof CoreBlockEntity ? data.create(player) : data.getSelected(player.getUUID());
            }
            if (network != null && device instanceof CoreBlockEntity) {
                data.select(player.getUUID(), network.getId());
            }
        }
        device.link(network);
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        for (Set<DeviceBlockEntity> devices : List.copyOf(DEVICES.values())) {
            tick(List.copyOf(devices));
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        DEVICES.clear();
    }

    private static void tick(List<DeviceBlockEntity> devices) {
        List<PlugBlockEntity> plugs = new ArrayList<>();
        List<PointBlockEntity> points = new ArrayList<>();
        List<BatteryBlockEntity> batteries = new ArrayList<>();
        int cores = 0;
        for (DeviceBlockEntity device : devices) {
            if (device instanceof CoreBlockEntity) {
                cores++;
            } else if (device instanceof PlugBlockEntity plug) {
                plugs.add(plug);
            } else if (device instanceof PointBlockEntity point) {
                points.add(point);
            } else if (device instanceof BatteryBlockEntity battery) {
                batteries.add(battery);
            }
        }
        BatteryCluster.balance(batteries);
        boolean online = cores == 1;
        for (DeviceBlockEntity device : devices) {
            device.endTick();
            device.setOnline(online);
        }
        if (!online) {
            return;
        }
        plugs.sort(BY_PRIORITY);
        points.sort(BY_PRIORITY);
        batteries.sort(BY_PRIORITY);
        long available = 0;
        for (PlugBlockEntity plug : plugs) {
            available += plug.getBuffer();
        }
        for (BatteryBlockEntity battery : batteries) {
            available += battery.getExtractable();
        }
        long sent = 0;
        for (PointBlockEntity point : points) {
            if (sent >= available) {
                break;
            }
            sent += point.push(available - sent);
        }
        for (PlugBlockEntity plug : plugs) {
            sent -= plug.drain(sent);
        }
        for (int i = batteries.size() - 1; i >= 0; i--) {
            sent -= batteries.get(i).drain(sent);
        }
        for (BatteryBlockEntity battery : batteries) {
            long room = battery.getReceivable();
            for (PlugBlockEntity plug : plugs) {
                if (room <= 0) {
                    break;
                }
                long moved = plug.drain(room);
                battery.receive(moved);
                room -= moved;
            }
        }
    }
}