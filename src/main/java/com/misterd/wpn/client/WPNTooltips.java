package com.misterd.wpn.client;

import com.misterd.wpn.WirelessPowerNetwork;
import com.misterd.wpn.blockentity.custom.BatteryBlockEntity;
import com.misterd.wpn.block.WPNBlocks;
import com.misterd.wpn.component.NetworkLink;
import com.misterd.wpn.component.WPNDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;

import java.util.ArrayList;
import java.util.List;

@EventBusSubscriber(modid = WirelessPowerNetwork.MODID, value = Dist.CLIENT)
public class WPNTooltips {
    @SubscribeEvent
    public static void onTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        NetworkLink link = stack.get(WPNDataComponents.NETWORK.get());
        Long energy = stack.get(WPNDataComponents.ENERGY.get());
        if (link == null && energy == null) {
            return;
        }
        List<Component> lines = new ArrayList<>();
        if (link != null) {
            String name = link.name().isEmpty() ? "#" + link.id() : link.name();
            lines.add(Component.translatable("tooltip.wpn.network", Component.literal(name).withColor(link.color())).withStyle(ChatFormatting.GRAY));
        }
        if (stack.is(WPNBlocks.BATTERY.get().asItem())) {
            long stored = energy == null ? 0 : energy;
            lines.add(Component.translatable("tooltip.wpn.stored", String.format("%,d", stored), String.format("%,d", BatteryBlockEntity.capacity())).withStyle(ChatFormatting.GRAY));
        }
        List<Component> tooltip = event.getToolTip();
        tooltip.addAll(Math.min(1, tooltip.size()), lines);
    }
}