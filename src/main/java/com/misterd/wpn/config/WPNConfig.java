package com.misterd.wpn.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class WPNConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.IntValue PLUG_MAX_TRANSFER;
    public static final ModConfigSpec.IntValue POINT_MAX_TRANSFER;
    public static final ModConfigSpec.IntValue WIRELESS_CHARGE_RATE;
    public static final ModConfigSpec.BooleanValue WIRELESS_CROSS_DIMENSION;

    static {
        ModConfigSpec.Builder builder = new ModConfigSpec.Builder();
        builder.push("devices");
        PLUG_MAX_TRANSFER = builder
                .comment("Maximum FE per tick a Plug can pull into the network")
                .defineInRange("plugMaxTransfer", 800_000, 1, Integer.MAX_VALUE);
        POINT_MAX_TRANSFER = builder
                .comment("Maximum FE per tick a Point can push out of the network")
                .defineInRange("pointMaxTransfer", 800_000, 1, Integer.MAX_VALUE);
        builder.pop();
        builder.push("wireless");
        WIRELESS_CHARGE_RATE = builder
                .comment("Maximum FE per tick wireless charging sends to a player")
                .defineInRange("chargeRate", 100_000, 1, Integer.MAX_VALUE);
        WIRELESS_CROSS_DIMENSION = builder
                .comment("Whether wireless charging reaches players in another dimension than the Core")
                .define("crossDimension", true);
        builder.pop();
        SPEC = builder.build();
    }

    private WPNConfig() {
    }
}