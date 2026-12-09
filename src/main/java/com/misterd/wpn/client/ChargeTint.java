package com.misterd.wpn.client;

import com.mojang.serialization.MapCodec;
import net.minecraft.client.color.item.ItemTintSource;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

public record ChargeTint() implements ItemTintSource {
    public static final MapCodec<ChargeTint> MAP_CODEC = MapCodec.unit(new ChargeTint());
    private static final int COLOR = 0x3FE0FF;
    private static final int FLASH = 0xE8FBFF;
    private static final double PERIOD = 1400.0;
    private static final float MIN_BRIGHTNESS = 0.35F;
    private static final long FLICKER_STEP = 85;
    private static final int FLICKER_THRESHOLD = 65;

    @Override
    public int calculate(ItemStack stack, @Nullable ClientLevel level, @Nullable LivingEntity owner) {
        long time = System.currentTimeMillis();
        if (Math.floorMod(Mth.murmurHash3Mixer((int) (time / FLICKER_STEP)), 100) >= FLICKER_THRESHOLD) {
            return ARGB.opaque(FLASH);
        }
        float wave = (float) (0.5 + 0.5 * Math.sin(time * Math.PI * 2 / PERIOD));
        return ARGB.opaque(ARGB.scaleRGB(COLOR, MIN_BRIGHTNESS + (1.0F - MIN_BRIGHTNESS) * wave));
    }

    @Override
    public MapCodec<ChargeTint> type() {
        return MAP_CODEC;
    }
}