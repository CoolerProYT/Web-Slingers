package com.coolerpromc.webslinger;

import com.coolerpromc.webslinger.network.HandledCustomPacketPayload;
import com.coolerpromc.webslinger.platform.ServicesClient;
import com.coolerpromc.webslinger.platform.util.FabricPayloadContext;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public class FabricWebSlingerClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        WebSlingerClient.initAll();
        ServicesClient.REGISTRY.applyEntityModelLayerRegistrations((layer, definition) -> ModelLayerRegistry.registerModelLayer(layer, definition::get));
        ServicesClient.REGISTRY.applyClientPayloadReceiverRegistrations(FabricWebSlingerClient::registerPayloadReceiver);

        WebSlingerClient.getKeyMappings().forEach(KeyMappingHelper::registerKeyMapping);
        ClientTickEvents.START_CLIENT_TICK.register(WebSlingerClient::onClientTick);
        LevelRenderEvents.COLLECT_SUBMITS.register(context -> WebSlingerClient.onSubmitLevelGeometry(context.levelState(), context.poseStack(), context.submitNodeCollector()));
    }

    private static <T extends HandledCustomPacketPayload> void registerPayloadReceiver(CustomPacketPayload.Type<T> type) {
        ClientPlayNetworking.registerGlobalReceiver(type, (payload, context) -> payload.handle(new FabricPayloadContext(context)));
    }
}
