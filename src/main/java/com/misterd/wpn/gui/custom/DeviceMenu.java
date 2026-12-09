package com.misterd.wpn.gui.custom;

import com.misterd.wpn.blockentity.custom.BatteryBlockEntity;
import com.misterd.wpn.blockentity.custom.CoreBlockEntity;
import com.misterd.wpn.blockentity.custom.DeviceBlockEntity;
import com.misterd.wpn.blockentity.custom.MastBlockEntity;
import com.misterd.wpn.gui.WPNMenuTypes;
import com.misterd.wpn.network.BatteryCluster;
import com.misterd.wpn.network.DeviceEntry;
import com.misterd.wpn.network.MemberEntry;
import com.misterd.wpn.network.NetworkData;
import com.misterd.wpn.network.NetworkEntry;
import com.misterd.wpn.network.NetworkManager;
import com.misterd.wpn.network.NetworkStats;
import com.misterd.wpn.network.WPNNetwork;
import com.misterd.wpn.packet.DeviceListPayload;
import com.misterd.wpn.packet.MemberActionPayload;
import com.misterd.wpn.packet.MemberListPayload;
import com.misterd.wpn.packet.NetworkListPayload;
import com.misterd.wpn.packet.OverviewPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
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
import java.util.UUID;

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
    public static final int BUTTON_SECURITY_DOWN = 14;
    public static final int BUTTON_SECURITY_UP = 15;
    public static final int BUTTON_CHARGING = 20;
    public static final int CHARGING_FLAGS = 5;
    public static final int BUTTON_AREA = 30;
    public static final int AREA_BUTTONS = 24;
    public static final int AREA_LARGE_STEP = 4;
    public static final int BUTTON_LINK = 100;
    private static final int[] LIMIT_STEPS = {1_000, 10_000, 100_000};
    private static final int REFRESH_TICKS = 20;
    private static final int TRANSFER = 0;
    private static final int ENERGY = 1;
    private static final int CAPACITY = 2;
    private static final int TARGETS = 3;

    private final BlockPos pos;
    private final Player player;
    private final Level level;
    private final long[] values = new long[4];
    private final long[] cached = new long[4];
    private List<NetworkEntry> networks;
    private List<DeviceEntry> devices = List.of();
    private List<MemberEntry> members = List.of();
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
        NetworkData data = NetworkData.get(player.level().getServer());
        data.refreshName(player.getUUID(), player.getName().getString());
        List<NetworkEntry> networks = data.accessible(player.getUUID());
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

    public List<MemberEntry> members() {
        return members;
    }

    public void setMembers(List<MemberEntry> members) {
        this.members = members;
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

    public long targets() {
        return values[TARGETS];
    }

    public static int areaButton(Direction direction, boolean up, boolean large) {
        return BUTTON_AREA + direction.get3DDataValue() * 4 + (large ? 2 : 0) + (up ? 1 : 0);
    }

    public void createNetwork(String name, int color) {
        if (level.getServer() == null || !(device() instanceof CoreBlockEntity core)) {
            return;
        }
        if (core.getNetworkId() != -1 && networkOf(core) != null && managedNetwork() == null) {
            return;
        }
        WPNNetwork network = NetworkData.get(level.getServer()).create(player.getUUID(), player.getName().getString(), name, color);
        core.link(network);
        refreshNetworks();
        refreshMembers(true);
    }

    public void updateNetwork(String name, int color) {
        WPNNetwork network = managedNetwork();
        if (network != null && level.getServer() != null) {
            NetworkData.get(level.getServer()).update(network, name, color);
            refreshNetworks();
        }
    }

    public void setPassword(String password) {
        WPNNetwork network = managedNetwork();
        if (network != null && level.getServer() != null) {
            NetworkData.get(level.getServer()).setPassword(network, password);
            refreshNetworks();
        }
    }

    public void addMember(String name) {
        WPNNetwork network = managedNetwork();
        if (network == null || level.getServer() == null) {
            return;
        }
        ServerPlayer target = level.getServer().getPlayerList().getPlayerByName(name.strip());
        if (target != null && NetworkData.get(level.getServer()).addMember(network, target.getUUID(), target.getName().getString())) {
            refreshMembers(true);
            refreshNetworks();
        }
    }

    public void memberAction(UUID target, int action) {
        WPNNetwork network = managedNetwork();
        if (network == null || level.getServer() == null) {
            return;
        }
        NetworkData data = NetworkData.get(level.getServer());
        int viewer = network.role(player.getUUID());
        int role = network.role(target);
        if (role == WPNNetwork.ROLE_OWNER || role == WPNNetwork.ROLE_NONE) {
            return;
        }
        if (action == MemberActionPayload.REMOVE && (viewer == WPNNetwork.ROLE_OWNER || role == WPNNetwork.ROLE_USER)) {
            data.removeMember(network, target);
        } else if (action == MemberActionPayload.TOGGLE_ADMIN && viewer == WPNNetwork.ROLE_OWNER) {
            data.toggleAdmin(network, target);
        } else {
            return;
        }
        refreshMembers(true);
    }

    public void unlock(int networkId, String password) {
        DeviceBlockEntity device = device();
        if (device == null || level.getServer() == null || device instanceof CoreBlockEntity || !canUse(device)) {
            return;
        }
        NetworkData data = NetworkData.get(level.getServer());
        WPNNetwork network = data.get(networkId);
        if (network == null || !network.unlocks(password)) {
            return;
        }
        data.addMember(network, player.getUUID(), player.getName().getString());
        link(device, network);
    }

    public void remoteAction(ResourceKey<Level> dimension, BlockPos target, int action) {
        WPNNetwork network = managedNetwork();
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

    private void link(DeviceBlockEntity device, WPNNetwork network) {
        List<? extends DeviceBlockEntity> targets = device instanceof BatteryBlockEntity ? BatteryCluster.members(level, pos) : List.of(device);
        targets.forEach(target -> target.link(network));
        refreshNetworks();
        refreshMembers(true);
    }

    private @Nullable WPNNetwork networkOf(DeviceBlockEntity device) {
        return level.getServer() == null || device.getNetworkId() == -1 ? null : NetworkData.get(level.getServer()).get(device.getNetworkId());
    }

    private boolean canUse(DeviceBlockEntity device) {
        WPNNetwork network = networkOf(device);
        return network == null || NetworkData.get(level.getServer()).canAccess(player.getUUID(), network);
    }

    private @Nullable WPNNetwork managedNetwork() {
        if (level.getServer() == null || !(device() instanceof CoreBlockEntity core)) {
            return null;
        }
        WPNNetwork network = networkOf(core);
        return network != null && NetworkData.get(level.getServer()).canManage(player.getUUID(), network) ? network : null;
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
        List<DeviceEntry> latest = managedNetwork() == null ? List.of() : NetworkManager.entries(core.getNetworkId());
        if (force || !latest.equals(devices)) {
            devices = latest;
            PacketDistributor.sendToPlayer(serverPlayer, new DeviceListPayload(containerId, latest));
        }
    }

    private void refreshMembers(boolean force) {
        if (!(player instanceof ServerPlayer serverPlayer) || !(device() instanceof CoreBlockEntity core)) {
            return;
        }
        WPNNetwork network = networkOf(core);
        List<MemberEntry> latest = network == null || network.role(player.getUUID()) == WPNNetwork.ROLE_NONE ? List.of() : NetworkData.members(network);
        if (force || !latest.equals(members)) {
            members = latest;
            PacketDistributor.sendToPlayer(serverPlayer, new MemberListPayload(containerId, latest));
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
            refreshMembers(false);
        }
        DeviceBlockEntity device = device();
        if (device instanceof BatteryBlockEntity) {
            long transfer = 0;
            long energy = 0;
            long capacity = 0;
            for (BatteryBlockEntity battery : BatteryCluster.members(level, pos)) {
                transfer += battery.getLastTransfer();
                energy += battery.getEnergy();
                capacity += BatteryBlockEntity.capacity();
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
            cached[TARGETS] = device instanceof MastBlockEntity mast ? mast.getTargetCount() : 0;
        }
        super.broadcastChanges();
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        DeviceBlockEntity device = device();
        if (device == null || level.getServer() == null) {
            return false;
        }
        NetworkData data = NetworkData.get(level.getServer());
        if (id >= BUTTON_LINK) {
            WPNNetwork network = data.get(id - BUTTON_LINK);
            if (network == null || !canUse(device)) {
                return false;
            }
            boolean allowed = device instanceof CoreBlockEntity ? data.canManage(player.getUUID(), network) : data.canAccess(player.getUUID(), network);
            if (allowed) {
                link(device, network);
            }
            return allowed;
        }
        if (id >= BUTTON_CHARGING && id < BUTTON_CHARGING + CHARGING_FLAGS) {
            WPNNetwork network = managedNetwork();
            if (network == null) {
                return false;
            }
            data.toggleCharging(network, 1 << (id - BUTTON_CHARGING));
            refreshNetworks();
            return true;
        }
        if (id == BUTTON_SECURITY_DOWN || id == BUTTON_SECURITY_UP) {
            WPNNetwork network = managedNetwork();
            if (network == null) {
                return false;
            }
            data.cycleSecurity(network, id == BUTTON_SECURITY_UP ? 1 : -1);
            refreshNetworks();
            return true;
        }
        if (id == BUTTON_DELETE) {
            WPNNetwork network = managedNetwork();
            if (network == null || network.role(player.getUUID()) != WPNNetwork.ROLE_OWNER) {
                return false;
            }
            data.delete(network.getId());
            device.link(null);
            refreshNetworks();
            refreshDevices(true);
            refreshMembers(true);
            return true;
        }
        if (!canUse(device)) {
            return false;
        }
        if (id == BUTTON_UNLINK && device instanceof CoreBlockEntity && managedNetwork() == null) {
            return false;
        }
        if (id >= BUTTON_AREA && id < BUTTON_AREA + AREA_BUTTONS) {
            if (!(device instanceof MastBlockEntity mast)) {
                return false;
            }
            int index = id - BUTTON_AREA;
            Direction direction = Direction.from3DDataValue(index / 4);
            int step = (index % 4 >= 2 ? AREA_LARGE_STEP : 1) * (index % 2 == 0 ? -1 : 1);
            mast.setExtent(direction, mast.getExtent(direction) + step);
            return true;
        }
        boolean changed = applyAction(level, device, id);
        if (changed && id == BUTTON_UNLINK) {
            refreshNetworks();
            refreshDevices(true);
            refreshMembers(true);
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