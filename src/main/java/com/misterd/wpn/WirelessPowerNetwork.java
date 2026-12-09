package com.misterd.wpn;

import com.misterd.wpn.block.WPNBlocks;
import com.misterd.wpn.entity.WPNEntities;
import com.misterd.wpn.item.WPNCreativeTab;
import com.misterd.wpn.item.WPNItems;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@Mod(WirelessPowerNetwork.MODID)
public class WirelessPowerNetwork {
    public static final String MODID = "wpn";

    public WirelessPowerNetwork(IEventBus modEventBus, ModContainer modContainer) {
        WPNItems.register(modEventBus);
        WPNBlocks.register(modEventBus);
        WPNEntities.register(modEventBus);
        WPNCreativeTab.register(modEventBus);
    }

    @EventBusSubscriber(modid = MODID, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(WPNEntities.STATIC_CHARGE.get(), ThrownItemRenderer::new);
        }
    }
}