package com.misterd.wpn.client;

import com.misterd.wpn.WirelessPowerNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

@EventBusSubscriber(modid = WirelessPowerNetwork.MODID, value = Dist.CLIENT)
public class MastArc {
    private static final int LIFETIME = 3;
    private static final int MAX_ARCS = 64;
    private static final double TIP_HEIGHT = 1.9;
    private static final double STEP = 0.8;
    private static final double JITTER = 0.2;
    private static final double FORK_CHANCE = 0.12;
    private static final double FORK_LENGTH = 0.9;
    private static final int CRACKLE_CHANCE = 7;
    private static final int IMPACT_SPARKS = 10;
    private static final float CORE_SCALE = 0.55F;
    private static final float FORK_SCALE = 0.35F;
    private static final List<Arc> ARCS = new ArrayList<>();

    public static void start(BlockPos mast, BlockPos target, int color) {
        Level level = Minecraft.getInstance().level;
        if (level == null || ARCS.size() >= MAX_ARCS) {
            return;
        }
        Vec3 from = new Vec3(mast.getX() + 0.5, mast.getY() + TIP_HEIGHT, mast.getZ() + 0.5);
        Vec3 to = Vec3.atCenterOf(target);
        ARCS.add(new Arc(from, to, color));
        RandomSource random = level.getRandom();
        for (int i = 0; i < IMPACT_SPARKS; i++) {
            level.addParticle(ParticleTypes.ELECTRIC_SPARK, to.x, to.y, to.z, (random.nextDouble() - 0.5) * 0.5, random.nextDouble() * 0.35, (random.nextDouble() - 0.5) * 0.5);
        }
        for (int i = 0; i < 3; i++) {
            level.addParticle(ParticleTypes.ELECTRIC_SPARK, from.x, from.y, from.z, (random.nextDouble() - 0.5) * 0.2, random.nextDouble() * 0.15, (random.nextDouble() - 0.5) * 0.2);
        }
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (ARCS.isEmpty()) {
            return;
        }
        Level level = Minecraft.getInstance().level;
        if (level == null) {
            ARCS.clear();
            return;
        }
        Iterator<Arc> iterator = ARCS.iterator();
        while (iterator.hasNext()) {
            Arc arc = iterator.next();
            bolt(level, arc.from, arc.to, new DustParticleOptions(arc.color, CORE_SCALE), arc.color, true);
            if (--arc.ticks <= 0) {
                iterator.remove();
            }
        }
    }

    private static void bolt(Level level, Vec3 from, Vec3 to, DustParticleOptions dust, int color, boolean forks) {
        RandomSource random = level.getRandom();
        Vec3 delta = to.subtract(from);
        double length = delta.length();
        int segments = Math.max(3, (int) (length * 1.5));
        Vec3 previous = from;
        for (int i = 1; i <= segments; i++) {
            double progress = (double) i / segments;
            Vec3 point = i == segments ? to : from.add(delta.scale(progress)).add(offset(random, JITTER * Math.sin(Math.PI * progress) + 0.05));
            line(level, random, previous, point, dust);
            if (forks && i < segments && random.nextDouble() < FORK_CHANCE) {
                Vec3 end = point.add(delta.normalize().scale(FORK_LENGTH * 0.5)).add(offset(random, FORK_LENGTH));
                bolt(level, point, end, new DustParticleOptions(color, FORK_SCALE), color, false);
            }
            previous = point;
        }
    }

    private static void line(Level level, RandomSource random, Vec3 from, Vec3 to, DustParticleOptions dust) {
        Vec3 delta = to.subtract(from);
        int steps = Math.max(1, (int) (delta.length() / STEP));
        for (int i = 0; i < steps; i++) {
            Vec3 point = from.add(delta.scale((double) i / steps));
            level.addParticle(dust, point.x, point.y, point.z, 0, 0, 0);
            if (random.nextInt(CRACKLE_CHANCE) == 0) {
                level.addParticle(ParticleTypes.ELECTRIC_SPARK, point.x, point.y, point.z, (random.nextDouble() - 0.5) * 0.1, (random.nextDouble() - 0.5) * 0.1, (random.nextDouble() - 0.5) * 0.1);
            }
        }
    }

    private static Vec3 offset(RandomSource random, double amount) {
        return new Vec3((random.nextDouble() - 0.5) * 2 * amount, (random.nextDouble() - 0.5) * 2 * amount, (random.nextDouble() - 0.5) * 2 * amount);
    }

    private static final class Arc {
        private final Vec3 from;
        private final Vec3 to;
        private final int color;
        private int ticks = LIFETIME;

        private Arc(Vec3 from, Vec3 to, int color) {
            this.from = from;
            this.to = to;
            this.color = color;
        }
    }
}