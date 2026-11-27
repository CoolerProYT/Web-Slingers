package com.coolerpromc.webslinger;

import com.coolerpromc.webslinger.component.ModDataComponents;
import com.coolerpromc.webslinger.item.ModCreativeTabs;
import com.coolerpromc.webslinger.item.ModItems;
import com.coolerpromc.webslinger.network.ClientboundSwingRejectPacket;
import com.coolerpromc.webslinger.network.ClientboundWebLinePacket;
import com.coolerpromc.webslinger.network.HandledCustomPacketPayload;
import com.coolerpromc.webslinger.network.ServerboundSwingPacket;
import com.coolerpromc.webslinger.platform.Services;
import com.coolerpromc.webslinger.sound.ModSounds;
import com.coolerpromc.webslinger.swing.WebSwing;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.MinecraftServer;

public class WebSlinger {
    public static void init() {
        ModDataComponents.load();
        ModSounds.load();
        ModItems.load();
        ModCreativeTabs.load();
    }

    public static void initPayloadType(){
        registerClientboundPayload(ClientboundWebLinePacket.TYPE, ClientboundWebLinePacket.STREAM_CODEC);
        registerClientboundPayload(ClientboundSwingRejectPacket.TYPE, ClientboundSwingRejectPacket.STREAM_CODEC);
        registerServerboundPayload(ServerboundSwingPacket.TYPE, ServerboundSwingPacket.STREAM_CODEC);
    }

    public static void onServerTick(MinecraftServer server){
        WebSwing.onServerTick(server);
    }

    private static <T extends HandledCustomPacketPayload> void registerClientboundPayload(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec){
        Services.REGISTRY.registerClientboundPayload(type, streamCodec);
    }

    private static <T extends HandledCustomPacketPayload> void registerServerboundPayload(CustomPacketPayload.Type<T> type, StreamCodec<? super RegistryFriendlyByteBuf, T> streamCodec){
        Services.REGISTRY.registerServerboundPayload(type, streamCodec);
    }
}
