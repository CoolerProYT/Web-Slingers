package com.coolerpromc.webslinger;

import com.coolerpromc.webslinger.network.HandledCustomPacketPayload;
import com.coolerpromc.webslinger.platform.Services;
import com.coolerpromc.webslinger.platform.util.FabricServerPayloadContext;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public class FabricWebSlinger implements ModInitializer {

    @Override
    public void onInitialize() {
        WebSlinger.init();
        WebSlinger.initPayloadType();

        Services.REGISTRY.applyClientboundPayloadRegistrations(PayloadTypeRegistry.clientboundPlay()::register);
        Services.REGISTRY.applyServerboundPayloadRegistrations(FabricWebSlinger::registerServerboundPayload);

        ServerTickEvents.END_SERVER_TICK.register(WebSlinger::onServerTick);
    }

    private static <T extends HandledCustomPacketPayload> void registerServerboundPayload(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec) {
        PayloadTypeRegistry.serverboundPlay().register(type, streamCodec);
        ServerPlayNetworking.registerGlobalReceiver(type, (payload, context) -> payload.handle(new FabricServerPayloadContext(context)));
    }
}
