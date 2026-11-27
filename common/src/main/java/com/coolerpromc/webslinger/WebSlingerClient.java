package com.coolerpromc.webslinger;

import com.coolerpromc.webslinger.client.ModKeyMappings;
import com.coolerpromc.webslinger.client.WebLineRenderer;
import com.coolerpromc.webslinger.client.WebShooterModel;
import com.coolerpromc.webslinger.client.WebSwingController;
import com.coolerpromc.webslinger.network.ClientboundSwingRejectPacket;
import com.coolerpromc.webslinger.network.ClientboundWebLinePacket;
import com.coolerpromc.webslinger.network.HandledCustomPacketPayload;
import com.coolerpromc.webslinger.platform.ServicesClient;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

import java.util.List;
import java.util.function.Supplier;

public class WebSlingerClient {
    public static void init(){

    }

    public static void initAll(){
        init();
        initModelLayer();
        initClientPayloadHandler();
    }

    public static void initModelLayer(){
        registerEntityModelLayer(WebShooterModel.LAYER, WebShooterModel::createLayer);
    }

    public static void initClientPayloadHandler(){
        registerClientPayloadReceiver(ClientboundWebLinePacket.TYPE);
        registerClientPayloadReceiver(ClientboundSwingRejectPacket.TYPE);
    }

    public static List<KeyMapping> getKeyMappings(){
        return ModKeyMappings.ALL;
    }

    public static void onClientTick(Minecraft minecraft){
        WebSwingController.clientTick(minecraft);
    }

    public static void onSubmitLevelGeometry(LevelRenderState levelState, PoseStack poseStack, SubmitNodeCollector collector){
        WebLineRenderer.render(levelState, poseStack, collector);
    }

    private static void registerEntityModelLayer(ModelLayerLocation layer, Supplier<LayerDefinition> definition) {
        ServicesClient.REGISTRY.registerEntityModelLayer(layer, definition);
    }

    private static <T extends HandledCustomPacketPayload> void registerClientPayloadReceiver(CustomPacketPayload.Type<T> type){
        ServicesClient.REGISTRY.registerClientPayloadReceiver(type);
    }
}
