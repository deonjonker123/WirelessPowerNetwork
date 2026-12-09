package com.misterd.wpn.network;

import com.misterd.wpn.WirelessPowerNetwork;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.world.chunk.RegisterTicketControllersEvent;
import net.neoforged.neoforge.common.world.chunk.TicketController;
import org.jspecify.annotations.Nullable;

@EventBusSubscriber(modid = WirelessPowerNetwork.MODID)
public class WPNChunkLoading {
    public static final TicketController CONTROLLER = new TicketController(Identifier.fromNamespaceAndPath(WirelessPowerNetwork.MODID, "devices"));

    @SubscribeEvent
    public static void register(RegisterTicketControllersEvent event) {
        event.register(CONTROLLER);
    }

    public static void force(@Nullable Level level, BlockPos pos, boolean add) {
        if (level instanceof ServerLevel serverLevel) {
            CONTROLLER.forceChunk(serverLevel, pos, SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()), add, false);
        }
    }
}