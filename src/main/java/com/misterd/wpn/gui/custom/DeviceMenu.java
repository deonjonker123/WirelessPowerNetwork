package com.misterd.wpn.gui.custom;

import com.misterd.wpn.blockentity.custom.BatteryBlockEntity;
import com.misterd.wpn.blockentity.custom.DeviceBlockEntity;
import com.misterd.wpn.gui.WPNMenuTypes;
import com.misterd.wpn.network.BatteryCluster;
import com.misterd.wpn.network.NetworkData;
import com.misterd.wpn.network.NetworkEntry;
import com.misterd.wpn.network.WPNNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.DataSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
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
    public static final int BUTTON_LINK = 100;
    private static final int[] LIMIT_STEPS = {1_000, 10_000, 100_000};
    private static final int TRANSFER = 0;
    private static final int ENERGY = 1;
    private static final int CAPACITY = 2;

    private final BlockPos pos;
    private final Level level;
    private final List<NetworkEntry> networks;
    private final long[] values = new long[3];
    private final long[] cached = new long[3];

    public DeviceMenu(int containerId, Inventory inventory, RegistryFriendlyByteBuf buf) {
        this(containerId, inventory, buf.readBlockPos(), NetworkEntry.LIST_STREAM_CODEC.decode(buf));
    }

    public DeviceMenu(int containerId, Inventory inventory, BlockPos pos, List<NetworkEntry> networks) {
        super(WPNMenuTypes.DEVICE_MENU.get(), containerId);
        this.pos = pos;
        this.level = inventory.player.level();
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

    public long transfer() {
        return values[TRANSFER];
    }

    public long energy() {
        return values[ENERGY];
    }

    public long capacity() {
        return values[CAPACITY];
    }

    @Override
    public void broadcastChanges() {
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
        } else if (device != null) {
            cached[TRANSFER] = device.getLastTransfer();
        }
        super.broadcastChanges();
    }

    @Override
    public boolean clickMenuButton(Player player, int id) {
        DeviceBlockEntity device = device();
        if (device == null) {
            return false;
        }
        List<? extends DeviceBlockEntity> targets = device instanceof BatteryBlockEntity ? BatteryCluster.members(level, pos) : List.of(device);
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
            int step = LIMIT_STEPS[(id - BUTTON_LIMIT_DOWN) / 2];
            device.setLimit(device.getLimit() + ((id - BUTTON_LIMIT_DOWN) % 2 == 0 ? -step : step));
            return true;
        }
        if (id == BUTTON_UNLINK) {
            targets.forEach(target -> target.link(null));
            return true;
        }
        int index = id - BUTTON_LINK;
        if (index >= 0 && index < networks.size() && level.getServer() != null) {
            NetworkData data = NetworkData.get(level.getServer());
            WPNNetwork network = data.get(networks.get(index).id());
            if (network != null && data.canAccess(player.getUUID(), network)) {
                targets.forEach(target -> target.link(network));
                return true;
            }
        }
        return false;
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