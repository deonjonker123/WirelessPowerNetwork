package com.misterd.wpn.client;

import com.misterd.wpn.WirelessPowerNetwork;
import com.misterd.wpn.blockentity.custom.MastBlockEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;

import java.util.HashSet;
import java.util.Set;

@EventBusSubscriber(modid = WirelessPowerNetwork.MODID, value = Dist.CLIENT)
public class MastWireframeRenderer {
    private static final int ALPHA = 204;
    private static final Set<BlockPos> ACTIVE = new HashSet<>();

    public static void toggle(BlockPos pos) {
        if (!ACTIVE.remove(pos)) {
            ACTIVE.add(pos.immutable());
        }
    }

    public static boolean isActive(BlockPos pos) {
        return ACTIVE.contains(pos);
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (ACTIVE.isEmpty()) {
            return;
        }
        Level level = Minecraft.getInstance().level;
        if (level == null) {
            ACTIVE.clear();
            return;
        }
        ACTIVE.removeIf(pos -> !(level.getBlockEntity(pos) instanceof MastBlockEntity));
        for (BlockPos pos : ACTIVE) {
            if (level.getBlockEntity(pos) instanceof MastBlockEntity mast) {
                Gizmos.cuboid(mast.getArea(), GizmoStyle.stroke(ARGB.color(ALPHA, mast.getTintColor())));
            }
        }
    }
}