package com.misterd.wpn.network;

import com.misterd.wpn.WirelessPowerNetwork;
import com.misterd.wpn.blockentity.custom.BatteryBlockEntity;
import com.misterd.wpn.blockentity.custom.CoreBlockEntity;
import com.misterd.wpn.blockentity.custom.DeviceBlockEntity;
import com.misterd.wpn.blockentity.custom.PlugBlockEntity;
import com.misterd.wpn.blockentity.custom.PointBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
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
    private static final Map<Integer, NetworkStats> STATS = new HashMap<>();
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

    public static boolean isOnline(int id) {
        int cores = 0;
        for (DeviceBlockEntity device : DEVICES.getOrDefault(id, Set.of())) {
            if (device instanceof CoreBlockEntity) {
                cores++;
            }
        }
        return cores == 1;
    }

    public static int deviceCount(int id) {
        return DEVICES.getOrDefault(id, Set.of()).size();
    }

    public static long stored(int id) {
        long stored = 0;
        for (DeviceBlockEntity device : DEVICES.getOrDefault(id, Set.of())) {
            if (device instanceof BatteryBlockEntity battery) {
                stored += battery.getEnergy();
            }
        }
        return stored;
    }

    public static long capacity(int id) {
        long capacity = 0;
        for (DeviceBlockEntity device : DEVICES.getOrDefault(id, Set.of())) {
            if (device instanceof BatteryBlockEntity) {
                capacity += BatteryBlockEntity.CAPACITY;
            }
        }
        return capacity;
    }

    public static @Nullable NetworkStats stats(int id) {
        return STATS.get(id);
    }

    public static void placed(Level level, BlockPos pos) {
        if (!(level instanceof ServerLevel serverLevel) || !(level.getBlockEntity(pos) instanceof DeviceBlockEntity device)) {
            return;
        }
        NetworkData data = NetworkData.get(serverLevel.getServer());
        WPNNetwork network = data.get(device.getNetworkId());
        if (network == null && device instanceof BatteryBlockEntity) {
            network = data.get(BatteryCluster.neighborNetwork(level, pos));
        }
        device.link(network);
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        NetworkData data = NetworkData.get(event.getServer());
        for (int id : List.copyOf(DEVICES.keySet())) {
            Set<DeviceBlockEntity> group = DEVICES.get(id);
            if (group == null) {
                continue;
            }
            List<DeviceBlockEntity> devices = List.copyOf(group);
            WPNNetwork network = data.get(id);
            if (network == null) {
                devices.forEach(device -> device.link(null));
                STATS.remove(id);
                continue;
            }
            for (DeviceBlockEntity device : devices) {
                device.setColor(network.getColor());
            }
            long[] moved = tick(devices);
            STATS.computeIfAbsent(id, key -> new NetworkStats()).record(moved[0], moved[1]);
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        DEVICES.clear();
        STATS.clear();
    }

    private static long[] tick(List<DeviceBlockEntity> devices) {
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
            return new long[]{0, 0};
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
        long output = sent;
        long input = 0;
        for (PlugBlockEntity plug : plugs) {
            long drained = plug.drain(sent);
            input += drained;
            sent -= drained;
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
                input += moved;
                room -= moved;
            }
        }
        return new long[]{input, output};
    }
}