package com.coolerpromc.webslinger;

import com.coolerpromc.webslinger.network.HandledCustomPacketPayload;
import com.coolerpromc.webslinger.platform.NeoForgeRegistryHelper;
import com.coolerpromc.webslinger.platform.Services;
import com.coolerpromc.webslinger.platform.util.NeoForgePayloadContext;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@Mod(Constants.MODID)
@EventBusSubscriber(modid = Constants.MODID)
public class NeoForgeWebSlinger {
    public NeoForgeWebSlinger(IEventBus eventBus) {
        WebSlinger.init();
        NeoForgeRegistryHelper.register(eventBus);
    }

    @SubscribeEvent
    public static void onRegisterPayloadHandlers(RegisterPayloadHandlersEvent event) {
        WebSlinger.initPayloadType();
        PayloadRegistrar registrar = event.registrar("1");
        Services.REGISTRY.applyClientboundPayloadRegistrations(registrar::playToClient);
        Services.REGISTRY.applyServerboundPayloadRegistrations(new NeoForgeServerboundRegistrar(registrar)::register);
    }

    @SubscribeEvent
    public static void onServerTick(ServerTickEvent.Post event) {
        WebSlinger.onServerTick(event.getServer());
    }

    private record NeoForgeServerboundRegistrar(PayloadRegistrar registrar) {
        private <T extends HandledCustomPacketPayload> void register(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec) {
            registrar.playToServer(type, streamCodec, (payload, context) -> payload.handle(new NeoForgePayloadContext(context)));
        }
    }
}
