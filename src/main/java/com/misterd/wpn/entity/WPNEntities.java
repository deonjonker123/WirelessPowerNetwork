package com.misterd.wpn.entity;

import com.misterd.wpn.WirelessPowerNetwork;
import com.misterd.wpn.entity.custom.StaticChargeEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class WPNEntities {
    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, WirelessPowerNetwork.MODID);

    public static final DeferredHolder<EntityType<?>, EntityType<StaticChargeEntity>> STATIC_CHARGE = ENTITY_TYPES.register("static_charge",
            id -> EntityType.Builder.<StaticChargeEntity>of(StaticChargeEntity::new, MobCategory.MISC)
                    .sized(0.25F, 0.25F)
                    .clientTrackingRange(4)
                    .updateInterval(10)
                    .build(ResourceKey.create(Registries.ENTITY_TYPE, id)));

    public static void register(IEventBus eventBus) {
        ENTITY_TYPES.register(eventBus);
    }
}