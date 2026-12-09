package com.misterd.wpn.network;

import com.misterd.wpn.block.custom.BatteryBlock;
import com.misterd.wpn.blockentity.custom.BatteryBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.GlobalPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.BoundingBox;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class BatteryCluster {
    public static final int MAX_SIZE = 16;

    public static void schedule(Level level, BlockPos pos) {
        BlockState state = level.getBlockState(pos);
        if (state.getBlock() instanceof BatteryBlock) {
            level.scheduleTick(pos, state.getBlock(), 1);
        }
    }

    public static void rebuild(Level level, BlockPos start) {
        if (level.isClientSide() || !(level.getBlockState(start).getBlock() instanceof BatteryBlock)) {
            return;
        }
        Set<BlockPos> members = new HashSet<>();
        Deque<BlockPos> queue = new ArrayDeque<>();
        members.add(start.immutable());
        queue.add(start.immutable());
        boolean overflow = false;
        while (!queue.isEmpty() && !overflow) {
            BlockPos pos = queue.poll();
            for (Direction direction : Direction.values()) {
                BlockPos next = pos.relative(direction);
                if (!members.contains(next) && level.isLoaded(next) && level.getBlockState(next).getBlock() instanceof BatteryBlock) {
                    members.add(next);
                    queue.add(next);
                    if (members.size() > MAX_SIZE * MAX_SIZE * MAX_SIZE) {
                        overflow = true;
                        break;
                    }
                }
            }
        }
        BoundingBox box = BoundingBox.encapsulatingPositions(members).orElseThrow();
        boolean formed = !overflow && members.size() > 1
                && box.getXSpan() <= MAX_SIZE && box.getYSpan() <= MAX_SIZE && box.getZSpan() <= MAX_SIZE
                && members.size() == box.getXSpan() * box.getYSpan() * box.getZSpan()
                && sameNetwork(level, members);
        BlockPos origin = formed ? new BlockPos(box.minX(), box.minY(), box.minZ()) : null;
        for (BlockPos pos : members) {
            if (level.getBlockEntity(pos) instanceof BatteryBlockEntity battery) {
                battery.setClusterOrigin(origin);
            }
            BlockState state = level.getBlockState(pos);
            BlockState updated = state;
            for (Direction direction : Direction.values()) {
                updated = updated.setValue(BatteryBlock.CONNECTIONS.get(direction), formed && members.contains(pos.relative(direction)));
            }
            if (updated != state) {
                level.setBlock(pos, updated, Block.UPDATE_CLIENTS);
            }
        }
    }

    public static List<BatteryBlockEntity> members(Level level, BlockPos start) {
        List<BatteryBlockEntity> result = new ArrayList<>();
        if (!(level.getBlockEntity(start) instanceof BatteryBlockEntity first)) {
            return result;
        }
        BlockPos origin = first.getClusterOrigin();
        if (origin == null) {
            result.add(first);
            return result;
        }
        Set<BlockPos> seen = new HashSet<>();
        Deque<BlockPos> queue = new ArrayDeque<>();
        seen.add(start.immutable());
        queue.add(start.immutable());
        while (!queue.isEmpty()) {
            BlockPos pos = queue.poll();
            if (level.getBlockEntity(pos) instanceof BatteryBlockEntity battery && origin.equals(battery.getClusterOrigin())) {
                result.add(battery);
                for (Direction direction : Direction.values()) {
                    BlockPos next = pos.relative(direction);
                    if (level.isLoaded(next) && seen.add(next)) {
                        queue.add(next);
                    }
                }
            }
        }
        return result;
    }

    public static int neighborNetwork(Level level, BlockPos pos) {
        for (Direction direction : Direction.values()) {
            if (level.getBlockEntity(pos.relative(direction)) instanceof BatteryBlockEntity battery && battery.getNetworkId() != -1) {
                return battery.getNetworkId();
            }
        }
        return -1;
    }

    public static void balance(List<BatteryBlockEntity> batteries) {
        Map<GlobalPos, List<BatteryBlockEntity>> clusters = new HashMap<>();
        for (BatteryBlockEntity battery : batteries) {
            BlockPos origin = battery.getClusterOrigin();
            if (origin != null && battery.getLevel() != null) {
                clusters.computeIfAbsent(GlobalPos.of(battery.getLevel().dimension(), origin), key -> new ArrayList<>()).add(battery);
            }
        }
        for (List<BatteryBlockEntity> cluster : clusters.values()) {
            long total = 0;
            for (BatteryBlockEntity battery : cluster) {
                total += battery.getEnergy();
            }
            long share = total / cluster.size();
            long rest = total % cluster.size();
            for (int i = 0; i < cluster.size(); i++) {
                cluster.get(i).setEnergy(share + (i < rest ? 1 : 0));
            }
        }
    }

    private static boolean sameNetwork(Level level, Set<BlockPos> members) {
        Integer id = null;
        for (BlockPos pos : members) {
            if (!(level.getBlockEntity(pos) instanceof BatteryBlockEntity battery)) {
                return false;
            }
            if (id == null) {
                id = battery.getNetworkId();
            } else if (id != battery.getNetworkId()) {
                return false;
            }
        }
        return true;
    }
}