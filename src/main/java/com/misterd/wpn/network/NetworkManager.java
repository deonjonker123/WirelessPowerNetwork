package com.misterd.wpn.network;

import com.misterd.wpn.WirelessPowerNetwork;
import com.misterd.wpn.blockentity.custom.*;
import com.misterd.wpn.config.WPNConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

@EventBusSubscriber(modid = WirelessPowerNetwork.MODID)
public class NetworkManager {
    private static final int HOTBAR_SIZE = 9;
    private static final Map<Integer, Set<DeviceBlockEntity>> DEVICES = new HashMap<>();
    private static final Map<Integer, NetworkStats> STATS = new HashMap<>();
    private static final Comparator<DeviceBlockEntity> BY_PRIORITY = Comparator.comparingInt(DeviceBlockEntity::getPriority).reversed();
    private static final Comparator<DeviceEntry> ENTRY_ORDER = Comparator.comparingInt(DeviceEntry::type).thenComparingLong(entry -> entry.pos().asLong());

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
                capacity += BatteryBlockEntity.capacity();
            }
        }
        return capacity;
    }

    public static @Nullable NetworkStats stats(int id) {
        return STATS.get(id);
    }

    public static List<DeviceEntry> entries(int id) {
        List<DeviceEntry> entries = new ArrayList<>();
        Map<GlobalPos, List<BatteryBlockEntity>> clusters = new LinkedHashMap<>();
        for (DeviceBlockEntity device : DEVICES.getOrDefault(id, Set.of())) {
            Level level = device.getLevel();
            if (level == null) {
                continue;
            }
            if (device instanceof BatteryBlockEntity battery) {
                BlockPos origin = battery.getClusterOrigin();
                clusters.computeIfAbsent(GlobalPos.of(level.dimension(), origin != null ? origin : battery.getBlockPos()), key -> new ArrayList<>()).add(battery);
            } else {
                long stored = device instanceof PlugBlockEntity plug ? plug.getBuffer() : device instanceof MastBlockEntity mast ? mast.getTargetCount() : 0;
                entries.add(DeviceEntry.of(level.dimension(), device, 1, device.getLastTransfer(), stored));
            }
        }
        for (Map.Entry<GlobalPos, List<BatteryBlockEntity>> cluster : clusters.entrySet()) {
            List<BatteryBlockEntity> members = cluster.getValue();
            BatteryBlockEntity representative = members.getFirst();
            long stored = 0;
            long transfer = 0;
            for (BatteryBlockEntity battery : members) {
                stored += battery.getEnergy();
                transfer += battery.getLastTransfer();
                if (battery.getBlockPos().equals(cluster.getKey().pos())) {
                    representative = battery;
                }
            }
            entries.add(DeviceEntry.of(cluster.getKey().dimension(), representative, members.size(), transfer, stored));
        }
        entries.sort(ENTRY_ORDER);
        return entries;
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
        MinecraftServer server = event.getServer();
        NetworkData data = NetworkData.get(server);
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
            long[] moved = tick(server, network, devices);
            STATS.computeIfAbsent(id, key -> new NetworkStats()).record(moved[0], moved[1]);
        }
    }

    @SubscribeEvent
    public static void onServerStopped(ServerStoppedEvent event) {
        DEVICES.clear();
        STATS.clear();
    }

    private static long[] tick(MinecraftServer server, WPNNetwork network, List<DeviceBlockEntity> devices) {
        List<PlugBlockEntity> plugs = new ArrayList<>();
        List<DeviceBlockEntity> outputs = new ArrayList<>();
        List<MastBlockEntity> masts = new ArrayList<>();
        List<BatteryBlockEntity> batteries = new ArrayList<>();
        List<CoreBlockEntity> cores = new ArrayList<>();
        Level coreLevel = null;
        for (DeviceBlockEntity device : devices) {
            if (device instanceof CoreBlockEntity core) {
                cores.add(core);
                coreLevel = core.getLevel();
            } else if (device instanceof PlugBlockEntity plug) {
                plugs.add(plug);
            } else if (device instanceof PointBlockEntity point) {
                outputs.add(point);
            } else if (device instanceof MastBlockEntity mast) {
                outputs.add(mast);
                masts.add(mast);
            } else if (device instanceof BatteryBlockEntity battery) {
                batteries.add(battery);
            }
        }
        BatteryCluster.balance(batteries);
        boolean online = cores.size() == 1;
        for (DeviceBlockEntity device : devices) {
            device.endTick();
            device.setOnline(online);
        }
        for (MastBlockEntity mast : masts) {
            mast.refresh(online);
        }
        if (!online) {
            display(cores, batteries, false);
            return new long[]{0, 0};
        }
        plugs.sort(BY_PRIORITY);
        outputs.sort(BY_PRIORITY);
        batteries.sort(BY_PRIORITY);
        long available = 0;
        for (PlugBlockEntity plug : plugs) {
            available += plug.getBuffer();
        }
        for (BatteryBlockEntity battery : batteries) {
            available += battery.getExtractable();
        }
        long sent = 0;
        for (DeviceBlockEntity output : outputs) {
            if (sent >= available) {
                break;
            }
            sent += push(output, available - sent);
        }
        sent += charge(server, network, coreLevel, available - sent);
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
        display(cores, batteries, input > 0 || output > 0);
        return new long[]{input, output};
    }

    private static void display(List<CoreBlockEntity> cores, List<BatteryBlockEntity> batteries, boolean moving) {
        long stored = 0;
        for (BatteryBlockEntity battery : batteries) {
            stored += battery.getEnergy();
        }
        long capacity = batteries.size() * BatteryBlockEntity.capacity();
        for (CoreBlockEntity core : cores) {
            core.updateDisplay(stored, capacity, moving);
        }
    }

    private static long push(DeviceBlockEntity device, long budget) {
        if (device instanceof PointBlockEntity point) {
            return point.push(budget);
        }
        if (device instanceof MastBlockEntity mast) {
            return mast.push(budget);
        }
        return 0;
    }

    private static long charge(MinecraftServer server, WPNNetwork network, @Nullable Level coreLevel, long budget) {
        if (budget <= 0 || !network.charges(WPNNetwork.CHARGE_ENABLED)) {
            return 0;
        }
        long charged = 0;
        for (UUID id : network.players()) {
            if (charged >= budget) {
                break;
            }
            ServerPlayer player = server.getPlayerList().getPlayer(id);
            if (player == null || player.isSpectator()) {
                continue;
            }
            if (!WPNConfig.WIRELESS_CROSS_DIMENSION.get() && (coreLevel == null || !player.level().dimension().equals(coreLevel.dimension()))) {
                continue;
            }
            charged += chargePlayer(network, player, Math.min(budget - charged, WPNConfig.WIRELESS_CHARGE_RATE.get()));
        }
        return charged;
    }

    private static long chargePlayer(WPNNetwork network, ServerPlayer player, long budget) {
        long remaining = budget;
        Inventory inventory = player.getInventory();
        for (int slot = 0; slot <= Inventory.SLOT_OFFHAND && remaining > 0; slot++) {
            if (!network.charges(slotFlag(slot))) {
                continue;
            }
            ItemStack stack = inventory.getItem(slot);
            if (stack.isEmpty()) {
                continue;
            }
            EnergyHandler handler = stack.getCapability(Capabilities.Energy.ITEM, ItemAccess.forPlayerSlot(player, slot));
            if (handler == null) {
                continue;
            }
            try (Transaction transaction = Transaction.openRoot()) {
                int inserted = handler.insert((int) Math.min(remaining, Integer.MAX_VALUE), transaction);
                transaction.commit();
                remaining -= inserted;
            }
        }
        return budget - remaining;
    }

    private static int slotFlag(int slot) {
        if (slot < HOTBAR_SIZE) {
            return WPNNetwork.CHARGE_HOTBAR;
        }
        if (slot < Inventory.INVENTORY_SIZE) {
            return WPNNetwork.CHARGE_INVENTORY;
        }
        if (slot < Inventory.SLOT_OFFHAND) {
            return WPNNetwork.CHARGE_ARMOR;
        }
        return WPNNetwork.CHARGE_OFFHAND;
    }
}