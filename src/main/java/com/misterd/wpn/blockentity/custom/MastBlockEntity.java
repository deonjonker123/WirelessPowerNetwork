package com.misterd.wpn.blockentity.custom;

import com.misterd.wpn.block.custom.MastBlock;
import com.misterd.wpn.blockentity.WPNBlockEntities;
import com.misterd.wpn.config.WPNConfig;
import com.misterd.wpn.packet.MastArcPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import org.jspecify.annotations.Nullable;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

public class MastBlockEntity extends DeviceBlockEntity {
    public static final int DEFAULT_EXTENT = 4;
    public static final int AREA_BITS = 7;
    public static final int AREA_MASK = (1 << AREA_BITS) - 1;
    private static final int ARC_MIN_TICKS = 100;
    private static final int ARC_RANDOM_TICKS = 200;

    private final int[] extents = new int[6];
    private final List<BlockCapabilityCache<EnergyHandler, @Nullable Direction>> targets = new ArrayList<>();
    private int scanTimer;
    private int rotation;
    private int arcCooldown = ARC_MIN_TICKS;

    public MastBlockEntity(BlockPos pos, BlockState state) {
        super(WPNBlockEntities.MAST.get(), pos, state);
        Arrays.fill(extents, DEFAULT_EXTENT);
    }

    @Override
    public int maxLimit() {
        return WPNConfig.MAST_MAX_TRANSFER.get();
    }

    public int getExtent(Direction direction) {
        return Math.min(extents[direction.get3DDataValue()], WPNConfig.MAST_MAX_RANGE.get());
    }

    public void setExtent(Direction direction, int value) {
        int clamped = Mth.clamp(value, 0, WPNConfig.MAST_MAX_RANGE.get());
        int index = direction.get3DDataValue();
        if (extents[index] != clamped) {
            extents[index] = clamped;
            scanTimer = 0;
            setChanged();
            if (level != null) {
                level.sendBlockUpdated(worldPosition, getBlockState(), getBlockState(), Block.UPDATE_CLIENTS);
            }
        }
    }

    public int getTargetCount() {
        return targets.size();
    }

    public long packedArea() {
        long packed = 0;
        for (Direction direction : Direction.values()) {
            packed |= (long) getExtent(direction) << (direction.get3DDataValue() * AREA_BITS);
        }
        return packed;
    }

    public static int unpackArea(long packed, Direction direction) {
        return (int) ((packed >>> (direction.get3DDataValue() * AREA_BITS)) & AREA_MASK);
    }

    public AABB getArea() {
        return new AABB(
                worldPosition.getX() - getExtent(Direction.WEST),
                worldPosition.getY() - getExtent(Direction.DOWN),
                worldPosition.getZ() - getExtent(Direction.NORTH),
                worldPosition.getX() + 1 + getExtent(Direction.EAST),
                worldPosition.getY() + 2 + getExtent(Direction.UP),
                worldPosition.getZ() + 1 + getExtent(Direction.SOUTH));
    }

    public void refresh(boolean online) {
        if (!(level instanceof ServerLevel serverLevel)) {
            return;
        }
        if (online && --scanTimer <= 0) {
            scanTimer = WPNConfig.MAST_RESCAN_INTERVAL.get();
            scan(serverLevel);
        }
        setActive(online && !targets.isEmpty());
    }

    public long push(long budget) {
        if (!(level instanceof ServerLevel serverLevel) || targets.isEmpty()) {
            return 0;
        }
        long limit = Math.min(budget, getLimit());
        long pushed = 0;
        int size = targets.size();
        int start = Math.floorMod(rotation++, size);
        BlockPos arcTarget = null;
        int powered = 0;
        for (int i = 0; i < size && limit > 0; i++) {
            BlockCapabilityCache<EnergyHandler, @Nullable Direction> cache = targets.get((start + i) % size);
            if (!serverLevel.isLoaded(cache.pos())) {
                continue;
            }
            EnergyHandler handler = cache.getCapability();
            if (handler == null) {
                continue;
            }
            try (Transaction transaction = Transaction.openRoot()) {
                int inserted = handler.insert((int) Math.min(limit, Integer.MAX_VALUE), transaction);
                transaction.commit();
                limit -= inserted;
                pushed += inserted;
                if (inserted > 0 && serverLevel.getRandom().nextInt(++powered) == 0) {
                    arcTarget = cache.pos();
                }
            }
        }
        if (arcTarget != null && WPNConfig.MAST_SPARKS.get() && --arcCooldown <= 0) {
            arcCooldown = ARC_MIN_TICKS + serverLevel.getRandom().nextInt(ARC_RANDOM_TICKS + 1);
            ChunkPos chunk = new ChunkPos(SectionPos.blockToSectionCoord(worldPosition.getX()), SectionPos.blockToSectionCoord(worldPosition.getZ()));
            PacketDistributor.sendToPlayersTrackingChunk(serverLevel, chunk, new MastArcPayload(worldPosition, arcTarget, getColor()));
        }
        addTransferred(pushed);
        return pushed;
    }

    private void scan(ServerLevel serverLevel) {
        int minX = worldPosition.getX() - getExtent(Direction.WEST);
        int maxX = worldPosition.getX() + getExtent(Direction.EAST);
        int minY = worldPosition.getY() - getExtent(Direction.DOWN);
        int maxY = worldPosition.getY() + 1 + getExtent(Direction.UP);
        int minZ = worldPosition.getZ() - getExtent(Direction.NORTH);
        int maxZ = worldPosition.getZ() + getExtent(Direction.SOUTH);
        List<Target> found = new ArrayList<>();
        for (int chunkX = minX >> 4; chunkX <= maxX >> 4; chunkX++) {
            for (int chunkZ = minZ >> 4; chunkZ <= maxZ >> 4; chunkZ++) {
                LevelChunk chunk = serverLevel.getChunkSource().getChunkNow(chunkX, chunkZ);
                if (chunk == null) {
                    continue;
                }
                for (Map.Entry<BlockPos, BlockEntity> entry : chunk.getBlockEntities().entrySet()) {
                    BlockPos pos = entry.getKey();
                    if (entry.getValue() instanceof DeviceBlockEntity || pos.getX() < minX || pos.getX() > maxX || pos.getY() < minY || pos.getY() > maxY || pos.getZ() < minZ || pos.getZ() > maxZ) {
                        continue;
                    }
                    Target target = findTarget(serverLevel, pos.immutable());
                    if (target != null) {
                        found.add(target);
                    }
                }
            }
        }
        found.sort(Comparator.comparingDouble(target -> target.pos().distSqr(worldPosition)));
        targets.clear();
        int max = WPNConfig.MAST_MAX_TARGETS.get();
        for (int i = 0; i < found.size() && i < max; i++) {
            Target target = found.get(i);
            targets.add(BlockCapabilityCache.create(Capabilities.Energy.BLOCK, serverLevel, target.pos(), target.side()));
        }
        rotation = 0;
    }

    private static @Nullable Target findTarget(ServerLevel serverLevel, BlockPos pos) {
        if (serverLevel.getCapability(Capabilities.Energy.BLOCK, pos, null) != null) {
            return new Target(pos, null);
        }
        for (Direction direction : Direction.values()) {
            if (serverLevel.getCapability(Capabilities.Energy.BLOCK, pos, direction) != null) {
                return new Target(pos, direction);
            }
        }
        return null;
    }

    private void setActive(boolean active) {
        if (level == null) {
            return;
        }
        BlockPos top = worldPosition.above();
        BlockState state = level.getBlockState(top);
        if (state.getBlock() instanceof MastBlock && state.getValue(MastBlock.HALF) == DoubleBlockHalf.UPPER && state.getValue(MastBlock.ACTIVE) != active) {
            level.setBlock(top, state.setValue(MastBlock.ACTIVE, active), Block.UPDATE_CLIENTS);
        }
    }

    @Override
    protected void onLinked() {
        targets.clear();
        scanTimer = 0;
        if (getNetworkId() == -1) {
            setActive(false);
        }
    }

    @Override
    protected void saveAdditional(ValueOutput output) {
        super.saveAdditional(output);
        for (Direction direction : Direction.values()) {
            output.putInt("area_" + direction.getSerializedName(), extents[direction.get3DDataValue()]);
        }
    }

    @Override
    protected void loadAdditional(ValueInput input) {
        super.loadAdditional(input);
        for (Direction direction : Direction.values()) {
            extents[direction.get3DDataValue()] = input.getIntOr("area_" + direction.getSerializedName(), DEFAULT_EXTENT);
        }
        if (level != null && level.isClientSide()) {
            level.sendBlockUpdated(worldPosition.above(), getBlockState(), getBlockState(), Block.UPDATE_IMMEDIATE);
        }
    }

    private record Target(BlockPos pos, @Nullable Direction side) {
    }
}