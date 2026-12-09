package com.misterd.wpn;

import com.misterd.wpn.block.WPNBlocks;
import com.misterd.wpn.blockentity.WPNBlockEntities;
import com.misterd.wpn.client.ChargeTint;
import com.misterd.wpn.client.NetworkItemTint;
import com.misterd.wpn.client.NetworkTintSource;
import com.misterd.wpn.client.renderer.CoreBlockEntityRenderer;
import com.misterd.wpn.component.WPNDataComponents;
import com.misterd.wpn.config.WPNConfig;
import com.misterd.wpn.entity.WPNEntities;
import com.misterd.wpn.gui.WPNMenuTypes;
import com.misterd.wpn.gui.custom.DeviceScreen;
import com.misterd.wpn.item.WPNCreativeTab;
import com.misterd.wpn.item.WPNItems;
import net.minecraft.client.renderer.entity.ThrownItemRenderer;
import net.minecraft.resources.Identifier;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

import java.util.List;

@Mod(WirelessPowerNetwork.MODID)
public class WirelessPowerNetwork {
    public static final String MODID = "wpn";

    public WirelessPowerNetwork(IEventBus modEventBus, ModContainer modContainer) {
        WPNItems.register(modEventBus);
        WPNBlocks.register(modEventBus);
        WPNEntities.register(modEventBus);
        WPNCreativeTab.register(modEventBus);
        WPNDataComponents.register(modEventBus);
        WPNBlockEntities.register(modEventBus);
        WPNMenuTypes.register(modEventBus);
        modContainer.registerConfig(ModConfig.Type.SERVER, WPNConfig.SPEC);
    }

    @EventBusSubscriber(modid = MODID, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
            event.registerEntityRenderer(WPNEntities.STATIC_CHARGE.get(), ThrownItemRenderer::new);
            event.registerBlockEntityRenderer(WPNBlockEntities.CORE.get(), CoreBlockEntityRenderer::new);
        }

        @SubscribeEvent
        public static void registerBlockTints(RegisterColorHandlersEvent.BlockTintSources event) {
            event.register(List.of(new NetworkTintSource()), WPNBlocks.CORE.get(), WPNBlocks.BATTERY.get(), WPNBlocks.PLUG.get(), WPNBlocks.POINT.get(), WPNBlocks.MAST.get());
        }

        @SubscribeEvent
        public static void registerItemTints(RegisterColorHandlersEvent.ItemTintSources event) {
            event.register(Identifier.fromNamespaceAndPath(MODID, "network"), NetworkItemTint.MAP_CODEC);
            event.register(Identifier.fromNamespaceAndPath(MODID, "charge"), ChargeTint.MAP_CODEC);
        }

        @SubscribeEvent
        public static void registerScreens(RegisterMenuScreensEvent event) {
            event.register(WPNMenuTypes.DEVICE_MENU.get(), DeviceScreen::new);
        }
    }
}