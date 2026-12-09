package com.misterd.wpn.compat.jade;

import com.misterd.wpn.block.custom.CoreBlock;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import snownee.jade.api.BlockAccessor;
import snownee.jade.api.IBlockComponentProvider;
import snownee.jade.api.ITooltip;
import snownee.jade.api.config.IPluginConfig;

public enum DeviceTooltipProvider implements IBlockComponentProvider {
    INSTANCE;

    private static final int ONLINE = 0x55FF55;
    private static final int OFFLINE = 0xFFAA00;
    private static final int CONFLICT = 0xFF5555;

    @Override
    public Identifier getUid() {
        return DeviceProvider.UID;
    }

    @Override
    public void appendTooltip(ITooltip tooltip, BlockAccessor accessor, IPluginConfig config) {
        CompoundTag data = accessor.getServerData();
        if (!data.contains("online")) {
            return;
        }
        if (!data.getBooleanOr("linked", false)) {
            tooltip.add(Component.translatable("jade.wpn.unlinked").withStyle(ChatFormatting.GRAY));
        } else {
            String name = data.getStringOr("name", "");
            Component network = name.isEmpty()
                    ? Component.translatable("jade.wpn.private").withStyle(ChatFormatting.ITALIC)
                    : Component.literal(name).withColor(data.getIntOr("color", 0xFFFFFF));
            tooltip.add(Component.translatable("jade.wpn.network", network).withStyle(ChatFormatting.GRAY));
            tooltip.add(status(data.getBooleanOr("online", false), accessor.getBlock() instanceof CoreBlock));
        }
        if (data.contains("capacity")) {
            tooltip.add(line("jade.wpn.stored", format(data.getLongOr("stored", 0)), format(data.getLongOr("capacity", 0))));
            tooltip.add(line("jade.wpn.cluster", data.getIntOr("size_x", 1), data.getIntOr("size_y", 1), data.getIntOr("size_z", 1), data.getIntOr("blocks", 1)));
            tooltip.add(line("jade.wpn.rate", format(data.getLongOr("transfer", 0))));
        } else if (data.contains("stored")) {
            tooltip.add(line("jade.wpn.network_stored", format(data.getLongOr("stored", 0))));
            tooltip.add(line("jade.wpn.in_out", format(data.getLongOr("in", 0)), format(data.getLongOr("out", 0))));
        } else if (data.contains("transfer")) {
            tooltip.add(line("jade.wpn.rate", format(data.getLongOr("transfer", 0))));
            Component limit = data.getBooleanOr("bypass", false)
                    ? Component.translatable("jade.wpn.bypassed")
                    : Component.literal(format(data.getIntOr("limit", 0)));
            tooltip.add(line("jade.wpn.priority_limit", data.getIntOr("priority", 0), limit));
            if (data.contains("targets")) {
                tooltip.add(line("jade.wpn.targets", data.getIntOr("targets", 0)));
                tooltip.add(line("jade.wpn.area", data.getIntOr("area_x", 1), data.getIntOr("area_y", 1), data.getIntOr("area_z", 1)));
            }
        }
    }

    private static Component status(boolean online, boolean core) {
        if (online) {
            return Component.translatable("jade.wpn.online").withColor(ONLINE);
        }
        return core ? Component.translatable("jade.wpn.conflict").withColor(CONFLICT) : Component.translatable("jade.wpn.offline").withColor(OFFLINE);
    }

    private static Component line(String key, Object... args) {
        return Component.translatable(key, args).withStyle(ChatFormatting.GRAY);
    }

    private static String format(long value) {
        return String.format("%,d", value);
    }
}