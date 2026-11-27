package com.coolerpromc.webslinger.network;

import com.coolerpromc.webslinger.Constants;
import com.coolerpromc.webslinger.client.WebSwingController;
import com.coolerpromc.webslinger.platform.util.PayloadContext;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record ClientboundSwingRejectPacket(boolean empty) implements HandledCustomPacketPayload {
    public static final Type<ClientboundSwingRejectPacket> TYPE = new Type<>(Constants.id("swing_reject"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundSwingRejectPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, ClientboundSwingRejectPacket::empty,
            ClientboundSwingRejectPacket::new
    );

    @Override
    public void handle(PayloadContext context) {
        context.execute(() -> WebSwingController.onRejected(this.empty));
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
