package com.misterd.wpn.gui.custom;

import com.misterd.wpn.blockentity.custom.BatteryBlockEntity;
import com.misterd.wpn.blockentity.custom.CoreBlockEntity;
import com.misterd.wpn.blockentity.custom.DeviceBlockEntity;
import com.misterd.wpn.gui.WPNMenuTypes;
import com.misterd.wpn.network.BatteryCluster;
import com.misterd.wpn.network.DeviceEntry;
import com.misterd.wpn.network.NetworkData;
import com.misterd.wpn.network.NetworkEntry;
import com.misterd.wpn.network.NetworkManager;
import com.misterd.wpn.network.NetworkStats;
import com.misterd.wpn.network.WPNNetwork;
import com.misterd.wpn.packet.DeviceListPayload;
import com.misterd.wpn.packet.NetworkListPayload;
import com.misterd.wpn.packet.OverviewPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jspecify.annotations.Nullable;

import java.util.List;

public class DeviceMenu extends AbstractContainerMenu {
    public static final int BUTTON_PRIORITY_DOWN = 0;
    public static final int BUTTON_PRIORITY_UP = 1;
    public static final int BUTTON_PRIORITY_DOWN_TEN = 2;
    public static final int BUTTON_PRIORITY_UP_TEN = 3;
    public static final int BUTTON_LIMIT_DOWN = 4;
    public static final int BUTTON_LIMIT_UP = 5;
    public static final int BUTTON_LIMIT_UP_HUNDRED = 9;
    public static final int BUTTON_UNLINK = 10;
    public static final int BUTTON_DELETE = 11;
    public static final int BUTTON_BYPASS = 12;
    public static final int BUTTON_CHUNK = 13;
    public static final int BUTTON_CHARGING = 20;
    public static final int CHARGING_FLAGS = 5;
    public static final int BUTTON_LINK = 100;
    private static final int[] LIMIT_STEPS = {1_000, 10_000, 100_000};
    private static final int REFRESH_TICKS = 20;
    private static final int TRANSFER = 0;
    private static final int ENERGY = 1;
    private static final int CAPACITY = 2;

    private final BlockPos pos;
    private final Player player;
    private final Level level;
    private final long[] values = new long[3];
    private final long[] cached = new long[3];
    private List<NetworkEntry> networks;
    private List<DeviceEntry> devices = List.of();
    private List<Long> inputHistory = List.of();
    private List<Long> outputHistory = List.of();
    private int refreshTimer = REFRESH_TICKS;
    private int overviewTimer = NetworkStats.SAMPLE_TICKS;

    public DeviceMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(containerId, inventory, buf.readBlockPos(), NetworkEntry.LIST_STREAM_CODEC.decode(buf));
    }

    public DeviceMenu(int containerId, Inventory inventory, BlockPos pos, List<NetworkEntry> networks) {
        super(WPNMenuTypes.DEVICE_MENU.get(), containerId);
        this.pos = pos;
        this.player = inventory.player;
        this.level = player.level();
        this.networks = networks;
        for (int i = 0; i < values.length; i++) {
            addLong(i);
        }
    }

    public static void open(ServerPlayer player, DeviceBlockEntity device) {
        BlockPos pos = device.getBlockPos();
        List<NetworkEntry> networks = NetworkData.get(player.level().getServer()).accessible(player.getUUID());
        player.openMenu(new SimpleMenuProvider((id, inventory, owner) -> new DeviceMenu(id, inventory, pos, networks), device.getBlockState().getBlock().getName()), buf -> {
            buf.writeBlockPos(pos);
            NetworkEntry.LIST_STREAM_CODEC.encode(buf, networks);
        });
    }

    private void addLong(int index) {
        for (int part = 0; part < 4; part++) {
            int shift = part * 16;
            addDataSlot(new DataSlot() {
                @Override
                public int get() {
                    return (int) ((cached[index] >>> shift) & 0xFFFF);
                }

                @Override
                public void set(int value) {
                    values[index] = (values[index] & ~(0xFFFFL << shift)) | ((long) (value & 0xFFFF) << shift);
                }
            });
        }
    }

    public @Nullable DeviceBlockEntity device() {
        return level.getBlockEntity(pos) instanceof DeviceBlockEntity device ? device : null;
    }

    public List<NetworkEntry> networks() {
        return networks;
    }

    public void setNetworks(List<NetworkEntry> networks) {
        this.networks = networks;
    }

    public List<DeviceEntry> devices() {
        return devices;
    }

    public void setDevices(List<DeviceEntry> devices) {
        this.devices = devices;
    }

    public List<Long> inputHistory() {
        return inputHistory;
    }

    public List<Long> outputHistory() {
        return outputHistory;
    }

    public void setHistory(List<Long> input, List<Long> output) {
        this.inputHistory = input;
        this.outputHistory = output;
    }

    public long transfer() {
        return values[TRANSFER];
    }

    public long energy() {
        return values[ENERGY];
    }

    public long capacity() {
        return values[CAPACITY];
    }

    public void createNetwork(String name, int color) {
        if (level.getServer() != null && device() instanceof CoreBlockEntity core) {
            WPNNetwork network = NetworkData.get(level.getServer()).create(player.getUUID(), name, color);
            core.link(network);
            refreshNetworks();
        }
    }

    public void updateNetwork(String name, int color) {
        WPNNetwork network = ownedNetwork();
        if (network != null && level.getServer() != null) {
            NetworkData.get(level.getServer()).update(network, name, color);
            refreshNetworks();
        }
    }

    public void remoteAction(ResourceKey<Level> dimension, BlockPos target, int action) {
        WPNNetwork network = ownedNetwork();
        if (network == null || level.getServer() == null || action > BUTTON_CHUNK || action == BUTTON_DELETE) {
            return;
        }
        ServerLevel targetLevel = level.getServer().getLevel(dimension);
        if (targetLevel == null || !targetLevel.isLoaded(target) || !(targetLevel.getBlockEntity(target) instanceof DeviceBlockEntity device) || device.getNetworkId() != network.getId()) {
            return;
        }
        applyAction(targetLevel, device, action);
        refreshDevices(true);
        refreshNetworks();
    }

    private static boolean applyAction(Level level, DeviceBlockEntity device, int id) {
        List<? extends DeviceBlockEntity> targets = device instanceof BatteryBlockEntity ? BatteryCluster.members(level, device.getBlockPos()) : List.of(device);
        int priorityStep = switch (id) {
            case BUTTON_PRIORITY_DOWN -> -1;
            case BUTTON_PRIORITY_UP -> 1;
            case BUTTON_PRIORITY_DOWN_TEN -> -10;
            case BUTTON_PRIORITY_UP_TEN -> 10;
            default -> 0;
        };
        if (priorityStep != 0) {
            int priority = device.getPriority() + priorityStep;
            targets.forEach(target -> target.setPriority(priority));
            return true;
        }
        if (id >= BUTTON_LIMIT_DOWN && id <= BUTTON_LIMIT_UP_HUNDRED) {
            if (device.maxLimit() <= 0 || device.isBypassLimit()) {
                return false;
            }
            int step = LIMIT_STEPS[(id - BUTTON_LIMIT_DOWN) / 2];
            device.setLimit(device.getLimit() + ((id - BUTTON_LIMIT_DOWN) % 2 == 0 ? -step : step));
            return true;
        }
        if (id == BUTTON_BYPASS) {
            if (device.maxLimit() <= 0) {
                return false;
            }
            device.setBypassLimit(!device.isBypassLimit());
            return true;
        }
        if (id == BUTTON_CHUNK) {
            boolean loading = !device.isChunkLoading();
            targets.forEach(target -> target.setChunkLoading(loading));
            return true;
        }
        if (id == BUTTON_UNLINK) {
            targets.forEach(target -> target.link(null));
            return true;
        }
        return false;
    }

    private @Nullable WPNNetwork ownedNetwork() {
        if (level.getServer() == null || !(device() instanceof CoreBlockEntity core)) {
            return null;
        }
        WPNNetwork network = NetworkData.get(level.getServer()).get(core.getNetworkId());
        return network != null && network.getOwner().equals(player.getUUID()) ? network : null;
    }

    private void refreshNetworks() {
        if (player instanceof ServerPlayer serverPlayer && level.getServer() != null) {
            List<NetworkEntry> latest = NetworkData.get(level.getServer()).accessible(player.getUUID());
            if (!latest.equals(networks)) {
                networks = latest;
                PacketDistributor.sendToPlayer(serverPlayer, new NetworkListPayload(containerId, latest));
            }
        }
    }

    private void refreshDevices(boolean force) {
        if (!(player instanceof ServerPlayer serverPlayer) || !(device() instanceof CoreBlockEntity core)) {
            return;
        }
        List<DeviceEntry> latest = core.getNetworkId() == -1 ? List.of() : NetworkManager.entries(core.getNetworkId());
        if (force || !latest.equals(devices)) {
            devices = latest;
            PacketDistributor.sendToPlayer(serverPlayer, new DeviceListPayload(containerId, latest));
        }
    }

    private void sendOverview(int networkId) {
        if (player instanceof ServerPlayer serverPlayer) {
            NetworkStats stats = NetworkManager.stats(networkId);
            List<Long> input = stats == null ? List.of() : stats.input();
            List<Long> output = stats == null ? List.of() : stats.output();
            PacketDistributor.sendToPlayer(serverPlayer, new OverviewPayload(containerId, input, output));
        }
    }

    @Override
    public void broadcastChanges() {
        if (++refreshTimer >= REFRESH_TICKS) {
            refreshTimer = 0;
            refreshNetworks();
            refreshDevices(false);
        }
        DeviceBlockEntity device = device();
        if (device instanceof BatteryBlockEntity) {
            long transfer = 0;
            long energy = 0;
            long capacity = 0;
            for (BatteryBlockEntity battery : BatteryCluster.members(level, pos)) {
                transfer += battery.getLastTransfer();
                energy += battery.getEnergy();
                capacity += BatteryBlockEntity.CAPACITY;
            }
            cached[TRANSFER] = transfer;
            cached[ENERGY] = energy;
            cached[CAPACITY] = capacity;
        } else if (device instanceof CoreBlockEntity core) {
            int id = core.getNetworkId();
            cached[TRANSFER] = 0;
            cached[ENERGY] = NetworkManager.stored(id);
            cached[CAPACITY] = NetworkManager.capacity(id);
            if (id != -1 && ++overviewTimer >= NetworkStats.SAMPLE_TICKS) {
                overviewTimer = 0;
                sendOverview(id);
            }
        } else if (device != null) {
            cached[TRANSFER] = device.getLastTransfer();
        }
        super.broadcastChanges();
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        DeviceBlockEntity device = device();
        if (device == null || level.getServer() == null) {
            return false;
        }
        if (id >= BUTTON_LINK) {
            NetworkData data = NetworkData.get(level.getServer());
            WPNNetwork network = data.get(id - BUTTON_LINK);
            if (network != null && data.canAccess(player.getUUID(), network)) {
                List<? extends DeviceBlockEntity> targets = device instanceof BatteryBlockEntity ? BatteryCluster.members(level, pos) : List.of(device);
                targets.forEach(target -> target.link(network));
                refreshNetworks();
                return true;
            }
            return false;
        }
        if (id >= BUTTON_CHARGING && id < BUTTON_CHARGING + CHARGING_FLAGS) {
            WPNNetwork network = ownedNetwork();
            if (network == null) {
                return false;
            }
            NetworkData.get(level.getServer()).toggleCharging(network, 1 << (id - BUTTON_CHARGING));
            refreshNetworks();
            return true;
        }
        if (id == BUTTON_DELETE) {
            WPNNetwork network = ownedNetwork();
            if (network == null) {
                return false;
            }
            NetworkData.get(level.getServer()).delete(network.getId());
            device.link(null);
            refreshNetworks();
            refreshDevices(true);
            return true;
        }
        boolean changed = applyAction(level, device, id);
        if (changed && id == BUTTON_UNLINK) {
            refreshNetworks();
            refreshDevices(true);
        }
        return changed;
    }

    @Override
    public ItemStack quickMoveStack(Player player, int index) {
        return ItemStack.EMPTY;
    }

    @Override
    public boolean stillValid(Player player) {
        return level.getBlockEntity(pos) instanceof DeviceBlockEntity && player.distanceToSqr(Vec3.atCenterOf(pos)) <= 64.0;
    }
}