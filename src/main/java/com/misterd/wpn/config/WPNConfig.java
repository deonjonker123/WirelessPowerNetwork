package com.misterd.wpn.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class WPNConfig {
    public static final ModConfigSpec SPEC;
    public static final ModConfigSpec.IntValue PLUG_MAX_TRANSFER;
    public static final ModConfigSpec.IntValue POINT_MAX_TRANSFER;
    public static final ModConfigSpec.LongValue BATTERY_CAPACITY;
    public static final ModConfigSpec.IntValue MAST_MAX_TRANSFER;
    public static final ModConfigSpec.IntValue MAST_MAX_RANGE;
    public static final ModConfigSpec.IntValue MAST_MAX_TARGETS;
    public static final ModConfigSpec.IntValue MAST_RESCAN_INTERVAL;
    public static final ModConfigSpec.BooleanValue MAST_SPARKS;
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
        BATTERY_CAPACITY = builder
                .comment("FE stored per Battery block")
                .defineInRange("batteryCapacity", 5_000_000L, 1L, Long.MAX_VALUE / 4096);
        builder.pop();
        builder.push("mast");
        MAST_MAX_TRANSFER = builder
                .comment("Maximum FE per tick a Mast can push into the blocks in its area")
                .defineInRange("mastMaxTransfer", 200_000, 1, Integer.MAX_VALUE);
        MAST_MAX_RANGE = builder
                .comment("Maximum blocks a Mast's area can reach in each direction")
                .defineInRange("mastMaxRange", 16, 1, 64);
        MAST_MAX_TARGETS = builder
                .comment("Maximum blocks a Mast powers at once")
                .defineInRange("mastMaxTargets", 256, 1, 4096);
        MAST_RESCAN_INTERVAL = builder
                .comment("Ticks between scans of a Mast's area for blocks that accept energy")
                .defineInRange("mastRescanInterval", 100, 20, 12_000);
        MAST_SPARKS = builder
                .comment("Whether powered blocks in a Mast's area give off sparks")
                .define("mastSparks", true);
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