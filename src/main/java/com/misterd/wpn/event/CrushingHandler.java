package com.misterd.wpn.event;

import com.misterd.wpn.WirelessPowerNetwork;
import com.misterd.wpn.block.WPNBlocks;
import com.misterd.wpn.item.WPNItems;
import com.misterd.wpn.packet.CameraShakePayload;
import com.misterd.wpn.util.WPNTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.item.FallingBlockEntity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import org.jspecify.annotations.Nullable;

import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

@EventBusSubscriber(modid = WirelessPowerNetwork.MODID)
public class CrushingHandler {
    private static final int MAX_DROP = 8;
    private static final float BONUS_PER_BLOCK = 0.25F;
    private static final float MAX_MULTIPLIER = 2.0F;
    private static final float DAMAGE_PER_BLOCK = 2.0F;
    private static final float MAX_DAMAGE = 40.0F;
    private static final double INITIAL_SPEED = 1.0;
    private static final double ACCELERATION = 0.35;
    private static final double MAX_SPEED = 3.5;
    private static final double SHOCKWAVE_RANGE = 4.0;
    private static final Map<FallingBlockEntity, Drop> DROPS = new WeakHashMap<>();

    private record Drop(BlockPos origin, BlockPos base, BlockState state, boolean magnetite) {
        int height() {
            return origin.getY() - base.getY() - 1;
        }
    }

    @SubscribeEvent
    public static void onLeftClick(PlayerInteractEvent.LeftClickBlock event) {
        if (event.getAction() != PlayerInteractEvent.LeftClickBlock.Action.START || !(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        BlockPos origin = event.getPos();
        BlockState state = level.getBlockState(origin);
        if (!state.is(WPNTags.Blocks.CRUSHER_HEADS)) {
            return;
        }
        BlockPos base = findBase(level, origin);
        if (base == null || rawIron(level, base.above()).isEmpty()) {
            return;
        }
        event.setCanceled(true);
        FallingBlockEntity falling = FallingBlockEntity.fall(level, origin, state);
        falling.setDeltaMovement(0.0, -INITIAL_SPEED, 0.0);
        falling.hurtMarked = true;
        DROPS.put(falling, new Drop(origin, base, state, level.getBlockState(base).is(WPNBlocks.MAGNETITE_BLOCK.get())));
        level.playSound(null, origin, SoundEvents.PISTON_CONTRACT, SoundSource.BLOCKS, 1.2F, 0.5F);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, origin.getX() + 0.5, origin.getY() + 0.5, origin.getZ() + 0.5, 20, 0.4, 0.4, 0.4, 0.2);
    }

    @SubscribeEvent
    public static void onEntityTick(EntityTickEvent.Pre event) {
        if (!(event.getEntity() instanceof FallingBlockEntity falling) || !(falling.level() instanceof ServerLevel level)) {
            return;
        }
        Drop drop = DROPS.get(falling);
        if (drop == null) {
            return;
        }
        double speed = Math.max(falling.getDeltaMovement().y - ACCELERATION, -MAX_SPEED);
        falling.setDeltaMovement(0.0, speed, 0.0);
        falling.hurtMarked = true;
        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, drop.state()), falling.getX(), falling.getY() + 0.5, falling.getZ(), 6, 0.3, 0.3, 0.3, 0.05);
        level.sendParticles(ParticleTypes.CRIT, falling.getX(), falling.getY() + 1.0, falling.getZ(), 8, 0.35, 0.5, 0.35, 0.4);
        if (falling.getY() + speed - 0.04 > drop.base().getY() + 1) {
            return;
        }
        DROPS.remove(falling);
        falling.discard();
        event.setCanceled(true);
        impact(level, drop);
    }

    private static @Nullable BlockPos findBase(Level level, BlockPos origin) {
        for (int i = 1; i <= MAX_DROP + 1; i++) {
            BlockPos pos = origin.below(i);
            BlockState state = level.getBlockState(pos);
            if (state.is(WPNTags.Blocks.CRUSHER_BASES)) {
                return i > 1 ? pos : null;
            }
            if (!state.isAir()) {
                return null;
            }
        }
        return null;
    }

    private static List<ItemEntity> rawIron(Level level, BlockPos gap) {
        return level.getEntitiesOfClass(ItemEntity.class, new AABB(gap), item -> item.getItem().is(Tags.Items.RAW_MATERIALS_IRON));
    }

    private static void impact(ServerLevel level, Drop drop) {
        BlockPos gap = drop.base().above();
        Vec3 center = Vec3.atBottomCenterOf(gap);
        int height = drop.height();
        RandomSource random = level.getRandom();

        int raw = 0;
        for (ItemEntity item : rawIron(level, gap)) {
            raw += item.getItem().getCount();
            item.discard();
        }
        float yield = raw * Math.min(1.0F + BONUS_PER_BLOCK * (height - 1), MAX_MULTIPLIER);
        int dust = (int) yield;
        if (random.nextFloat() < yield - dust) {
            dust++;
        }

        float damage = Math.min(DAMAGE_PER_BLOCK * height, MAX_DAMAGE);
        AABB column = new AABB(gap.getX(), gap.getY(), gap.getZ(), gap.getX() + 1, drop.origin().getY(), gap.getZ() + 1);
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, column)) {
            entity.hurtServer(level, level.damageSources().anvil(null), damage);
        }
        for (LivingEntity entity : level.getEntitiesOfClass(LivingEntity.class, new AABB(gap).inflate(SHOCKWAVE_RANGE))) {
            double distance = entity.position().distanceTo(center);
            if (distance >= SHOCKWAVE_RANGE) {
                continue;
            }
            double force = 1.0 - distance / SHOCKWAVE_RANGE;
            entity.knockback(1.5 * force, center.x - entity.getX(), center.z - entity.getZ());
            entity.setDeltaMovement(entity.getDeltaMovement().add(0.0, 0.4 * force, 0.0));
            entity.hurtMarked = true;
        }

        level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, drop.state()), center.x, center.y + 0.2, center.z, 80, 0.5, 0.1, 0.5, 0.4);
        level.sendParticles(ParticleTypes.CLOUD, center.x, center.y + 0.1, center.z, 30, 0.8, 0.05, 0.8, 0.15);
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, center.x, center.y + 0.3, center.z, 40, 0.6, 0.2, 0.6, 0.5);
        level.sendParticles(ParticleTypes.EXPLOSION, center.x, center.y + 0.3, center.z, 1, 0.0, 0.0, 0.0, 0.0);
        level.playSound(null, gap, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 1.5F, 0.5F);
        level.playSound(null, gap, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 0.6F, 1.4F);
        CameraShakePayload.sendAround(level, center, Math.min(2.0F + height * 0.75F, 7.0F), 12 + height * 3, 16.0);

        BlockPos output;
        if (drop.magnetite()) {
            output = gap;
            if (level.getBlockState(drop.origin()).canBeReplaced()) {
                level.setBlockAndUpdate(drop.origin(), drop.state());
            } else {
                Block.popResource(level, drop.origin(), new ItemStack(drop.state().getBlock()));
            }
            for (int y = gap.getY(); y < drop.origin().getY(); y++) {
                level.sendParticles(ParticleTypes.ELECTRIC_SPARK, center.x, y + 0.5, center.z, 4, 0.15, 0.3, 0.15, 0.05);
            }
            level.playSound(null, drop.origin(), SoundEvents.PISTON_EXTEND, SoundSource.BLOCKS, 0.8F, 1.2F);
        } else {
            output = gap.above();
            level.setBlockAndUpdate(gap, drop.state());
        }

        while (dust > 0) {
            int count = Math.min(dust, 64);
            dust -= count;
            double vx = (random.nextDouble() - 0.5) * 0.5;
            double vy = 0.3 + random.nextDouble() * 0.25;
            double vz = (random.nextDouble() - 0.5) * 0.5;
            level.addFreshEntity(new ItemEntity(level, output.getX() + 0.5, output.getY() + 0.1, output.getZ() + 0.5, new ItemStack(WPNItems.FERRITE_DUST.get(), count), vx, vy, vz));
        }
    }
}