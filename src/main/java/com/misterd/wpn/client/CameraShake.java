package com.misterd.wpn.client;

import com.misterd.wpn.WirelessPowerNetwork;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

@EventBusSubscriber(modid = WirelessPowerNetwork.MODID, value = Dist.CLIENT)
public final class CameraShake {
    private static float strength;
    private static int duration;
    private static int remaining;

    private CameraShake() {
    }

    public static void start(float newStrength, int newDuration) {
        if (newStrength >= current()) {
            strength = newStrength;
            duration = Math.max(newDuration, 1);
            remaining = duration;
        }
    }

    private static float current() {
        if (remaining <= 0) {
            return 0.0F;
        }
        float fade = (float) remaining / duration;
        return strength * fade * fade;
    }

    @SubscribeEvent
    public static void onClientTick(ClientTickEvent.Post event) {
        if (remaining > 0) {
            remaining--;
        }
    }

    @SubscribeEvent
    public static void onCameraAngles(ViewportEvent.ComputeCameraAngles event) {
        if (remaining <= 0) {
            return;
        }
        float partial = (float) event.getPartialTick();
        float fade = Math.max((remaining - partial) / duration, 0.0F);
        float amount = strength * fade * fade * Minecraft.getInstance().options.screenEffectScale().get().floatValue();
        if (amount <= 0.0F) {
            return;
        }
        float time = duration - remaining + partial;
        event.setPitch(event.getPitch() + amount * Mth.sin(time * 3.1F));
        event.setYaw(event.getYaw() + amount * 0.6F * Mth.sin(time * 2.3F + 1.0F));
        event.setRoll(event.getRoll() + amount * 0.8F * Mth.sin(time * 2.9F + 2.0F));
    }
}