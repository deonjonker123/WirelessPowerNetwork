package com.misterd.wpn.event;

import com.misterd.wpn.WirelessPowerNetwork;
import com.misterd.wpn.item.WPNItems;
import com.misterd.wpn.packet.CameraShakePayload;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.LightningRodBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityStruckByLightningEvent;

import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;

@EventBusSubscriber(modid = WirelessPowerNetwork.MODID)
public class ChargingHandler {
    private static final Set<LightningBolt> HANDLED = Collections.newSetFromMap(new WeakHashMap<>());

    @SubscribeEvent
    public static void onStruck(EntityStruckByLightningEvent event) {
        if (!(event.getEntity() instanceof ItemEntity item) || !(item.level() instanceof ServerLevel level)) {
            return;
        }
        ItemStack stack = item.getItem();
        if (!stack.is(WPNItems.FERRITE_DUST.get()) && !stack.is(WPNItems.CHARGED_FERRITE_DUST.get())) {
            return;
        }
        if (!level.getBlockState(item.blockPosition()).is(BlockTags.CAULDRONS)) {
            return;
        }
        event.setCanceled(true);
        if (HANDLED.add(event.getLightning())) {
            charge(level, event.getLightning());
        }
    }

    private static void charge(ServerLevel level, LightningBolt bolt) {
        BlockPos rod = BlockPos.containing(bolt.getX(), bolt.getY() - 1.0E-6, bolt.getZ());
        BlockState rodState = level.getBlockState(rod);
        if (!(rodState.getBlock() instanceof LightningRodBlock) || rodState.getValue(BlockStateProperties.FACING) != Direction.UP) {
            return;
        }
        BlockPos cauldron = rod.below();
        BlockState cauldronState = level.getBlockState(cauldron);
        if (!cauldronState.is(Blocks.WATER_CAULDRON) || cauldronState.getValue(LayeredCauldronBlock.LEVEL) < LayeredCauldronBlock.MAX_FILL_LEVEL) {
            return;
        }
        List<ItemEntity> items = level.getEntitiesOfClass(ItemEntity.class, new AABB(cauldron), entity -> entity.getItem().is(WPNItems.FERRITE_DUST.get()));
        if (items.isEmpty()) {
            return;
        }
        for (ItemEntity item : items) {
            item.setItem(new ItemStack(WPNItems.CHARGED_FERRITE_DUST.get(), item.getItem().getCount()));
        }
        level.setBlockAndUpdate(cauldron, Blocks.CAULDRON.defaultBlockState());
        level.sendParticles(ParticleTypes.ELECTRIC_SPARK, cauldron.getX() + 0.5, cauldron.getY() + 0.8, cauldron.getZ() + 0.5, 30, 0.3, 0.2, 0.3, 0.1);
        level.playSound(null, cauldron, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 1.0F, 1.0F);
        CameraShakePayload.sendAround(level, Vec3.atCenterOf(cauldron), 4.0F, 24, 24.0);
    }
}