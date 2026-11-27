package com.coolerpromc.webslinger.network;

import com.coolerpromc.webslinger.Constants;
import com.coolerpromc.webslinger.platform.util.PayloadContext;
import com.coolerpromc.webslinger.swing.WebSwing;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

public record ServerboundSwingPacket(byte action, Vec3 anchor) implements HandledCustomPacketPayload {
    public static final byte SWING_START = 0;
    public static final byte SWING_RELEASE = 1;
    public static final byte ZIP_START = 2;
    public static final byte ZIP_END = 3;
    public static final byte ZIP_LAND = 4;
    public static final byte RELOAD = 5;

    public static final Type<ServerboundSwingPacket> TYPE = new Type<>(Constants.id("swing"));

    public static final StreamCodec<RegistryFriendlyByteBuf, ServerboundSwingPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BYTE, ServerboundSwingPacket::action,
            Vec3.STREAM_CODEC, ServerboundSwingPacket::anchor,
            ServerboundSwingPacket::new
    );

    public static ServerboundSwingPacket release(boolean zip) {
        return new ServerboundSwingPacket(zip ? ZIP_END : SWING_RELEASE, Vec3.ZERO);
    }

    @Override
    public void handle(PayloadContext context) {
        context.execute(() -> {
            if (context.player() instanceof ServerPlayer player) {
                WebSwing.handleSwing(player, this);
            }
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
