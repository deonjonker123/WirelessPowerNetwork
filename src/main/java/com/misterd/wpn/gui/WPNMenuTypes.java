package com.misterd.wpn.gui;

import com.misterd.wpn.WirelessPowerNetwork;
import com.misterd.wpn.gui.custom.DeviceMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class WPNMenuTypes {
    public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, WirelessPowerNetwork.MODID);

    public static final DeferredHolder<MenuType<?>, MenuType<DeviceMenu>> DEVICE_MENU = MENUS.register("device_menu",
            () -> IMenuTypeExtension.create(DeviceMenu::new));

    public static void register(IEventBus eventBus) {
        MENUS.register(eventBus);
    }
}