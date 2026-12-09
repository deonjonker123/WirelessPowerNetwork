package com.misterd.wpn.client;

import com.misterd.wpn.blockentity.custom.DeviceBlockEntity;
import com.misterd.wpn.component.NetworkLink;
import com.misterd.wpn.component.WPNDataComponents;
import com.mojang.serialization.MapCodec;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public record NetworkItemTint() implements ItemTintSource {
    public static final MapCodec<NetworkItemTint> MAP_CODEC = MapCodec.unit(new NetworkItemTint());

    @Override
    public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner) {
        NetworkLink link = stack.get(WPNDataComponents.NETWORK.get());
        return ARGB.opaque(link == null ? DeviceBlockEntity.UNLINKED_COLOR : link.color());
    }

    @Override
    public MapCodec<NetworkItemTint> type() {
        return MAP_CODEC;
    }
}