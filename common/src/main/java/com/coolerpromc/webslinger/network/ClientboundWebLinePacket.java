package com.coolerpromc.webslinger.network;

import com.coolerpromc.webslinger.Constants;
import com.coolerpromc.webslinger.client.ClientWebLines;
import com.coolerpromc.webslinger.platform.util.PayloadContext;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

public record ClientboundWebLinePacket(int entityId, Optional<Vec3> anchor, boolean zip) implements HandledCustomPacketPayload {
    public static final Type<ClientboundWebLinePacket> TYPE = new Type<>(Constants.id("web_line"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ClientboundWebLinePacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, ClientboundWebLinePacket::entityId,
            ByteBufCodecs.optional(Vec3.STREAM_CODEC), ClientboundWebLinePacket::anchor,
            ByteBufCodecs.BOOL, ClientboundWebLinePacket::zip,
            ClientboundWebLinePacket::new
    );

    @Override
    public void handle(PayloadContext context) {
        context.execute(() -> ClientWebLines.onServerLine(this.entityId, this.anchor.orElse(null), this.zip));
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
