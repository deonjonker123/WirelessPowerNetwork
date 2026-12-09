package com.misterd.wpn.entity.custom;

import com.misterd.wpn.entity.WPNEntities;
import com.misterd.wpn.item.WPNItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LightningRodBlock;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class StaticChargeEntity extends ThrowableItemProjectile {
    public StaticChargeEntity(EntityType<? extends StaticChargeEntity> type, Level level) {
        super(type, level);
    }

    public StaticChargeEntity(Level level, LivingEntity owner, ItemStack stack) {
        super(WPNEntities.STATIC_CHARGE.get(), owner, level, stack);
    }

    @Override
    protected Item getDefaultItem() {
        return WPNItems.STATIC_CHARGE.get();
    }

    @Override
    protected void onHitBlock(BlockHitResult result) {
        super.onHitBlock(result);
        if (!(level() instanceof ServerLevel level)) {
            return;
        }
        BlockPos pos = result.getBlockPos();
        if (level.getBlockState(pos).getBlock() instanceof LightningRodBlock) {
            LightningBolt bolt = EntityType.LIGHTNING_BOLT.create(level, EntitySpawnReason.TRIGGERED);
            if (bolt != null) {
                bolt.snapTo(Vec3.atBottomCenterOf(pos.above()));
                if (getOwner() instanceof ServerPlayer player) {
                    bolt.setCause(player);
                }
                level.addFreshEntity(bolt);
            }
        } else {
            level.sendParticles(ParticleTypes.ELECTRIC_SPARK, getX(), getY(), getZ(), 12, 0.1, 0.1, 0.1, 0.1);
        }
    }

    @Override
    protected void onHit(HitResult result) {
        super.onHit(result);
        if (!level().isClientSide()) {
            discard();
        }
    }
}