package com.misterd.wpn.packet;

import com.misterd.wpn.WirelessPowerNetwork;
import com.misterd.wpn.client.CameraShake;
import com.misterd.wpn.gui.custom.DeviceMenu;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = WirelessPowerNetwork.MODID)
public class WPNPayloads {
    @SubscribeEvent
    public static void register(RegisterPayloadHandlersEvent event) {
        PayloadRegistrar registrar = event.registrar("1");
        registrar.playToClient(CameraShakePayload.TYPE, CameraShakePayload.STREAM_CODEC, (payload, context) ->
                CameraShake.start(payload.strength(), payload.duration()));
        registrar.playToClient(NetworkListPayload.TYPE, NetworkListPayload.STREAM_CODEC, (payload, context) -> {
            if (context.player().containerMenu instanceof DeviceMenu menu && menu.containerId == payload.containerId()) {
                menu.setNetworks(payload.networks());
            }
        });
        registrar.playToClient(OverviewPayload.TYPE, OverviewPayload.STREAM_CODEC, (payload, context) -> {
            if (context.player().containerMenu instanceof DeviceMenu menu && menu.containerId == payload.containerId()) {
                menu.setHistory(payload.input(), payload.output());
            }
        });
        registrar.playToClient(DeviceListPayload.TYPE, DeviceListPayload.STREAM_CODEC, (payload, context) -> {
            if (context.player().containerMenu instanceof DeviceMenu menu && menu.containerId == payload.containerId()) {
                menu.setDevices(payload.devices());
            }
        });
        registrar.playToServer(CreateNetworkPayload.TYPE, CreateNetworkPayload.STREAM_CODEC, (payload, context) -> {
            if (context.player().containerMenu instanceof DeviceMenu menu && menu.containerId == payload.containerId() && menu.stillValid(context.player())) {
                menu.createNetwork(payload.name(), payload.color());
            }
        });
        registrar.playToServer(UpdateNetworkPayload.TYPE, UpdateNetworkPayload.STREAM_CODEC, (payload, context) -> {
            if (context.player().containerMenu instanceof DeviceMenu menu && menu.containerId == payload.containerId() && menu.stillValid(context.player())) {
                menu.updateNetwork(payload.name(), payload.color());
            }
        });
        registrar.playToServer(DeviceActionPayload.TYPE, DeviceActionPayload.STREAM_CODEC, (payload, context) -> {
            if (context.player().containerMenu instanceof DeviceMenu menu && menu.containerId == payload.containerId() && menu.stillValid(context.player())) {
                menu.remoteAction(payload.dimension(), payload.pos(), payload.action());
            }
        });
    }
}