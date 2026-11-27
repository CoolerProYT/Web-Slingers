package com.coolerpromc.webslinger.swing;

import com.coolerpromc.webslinger.component.ModDataComponents;
import com.coolerpromc.webslinger.item.custom.WebShooterItem;
import com.coolerpromc.webslinger.network.ClientboundSwingRejectPacket;
import com.coolerpromc.webslinger.network.ClientboundWebLinePacket;
import com.coolerpromc.webslinger.network.ServerboundSwingPacket;
import com.coolerpromc.webslinger.platform.Services;
import com.coolerpromc.webslinger.sound.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class WebSwing {
    public static final double WEB_RANGE = 40.0;
    public static final int COST_SWING = 2;
    public static final int COST_ZIP = 2;
    private static final int ZIP_TIMEOUT = 80;
    private static final int RESYNC_INTERVAL = 40;
    private static final int ZIP_LAND_GRACE = 40;
    private static final double ZIP_LAND_DROP = 3.0;

    private static final Map<UUID, SwingState> STATES = new HashMap<>();

    public static SwingState state(ServerPlayer player) {
        return STATES.computeIfAbsent(player.getUUID(), uuid -> new SwingState());
    }

    public static void handleSwing(ServerPlayer player, ServerboundSwingPacket packet) {
        SwingState state = state(player);
        ServerLevel level = player.level();
        switch (packet.action()) {
            case ServerboundSwingPacket.SWING_START, ServerboundSwingPacket.ZIP_START -> {
                boolean zip = packet.action() == ServerboundSwingPacket.ZIP_START;
                ItemStack shooter = WebShooterItem.getEquipped(player);
                if (shooter.isEmpty() || player.isSpectator() || !player.isAlive()) {
                    reject(player, state, false);
                    return;
                }

                Vec3 anchor = packet.anchor();
                Vec3 eye = player.getEyePosition();
                if (!Double.isFinite(anchor.x + anchor.y + anchor.z) || eye.distanceTo(anchor) > WEB_RANGE + 6.0 || !isSolidNear(level, eye, anchor)) {
                    reject(player, state, false);
                    return;
                }

                if (!consumeFluid(player, shooter, zip ? COST_ZIP : COST_SWING)) {
                    reject(player, state, true);
                    return;
                }

                state.anchor = anchor;
                state.zip = zip;
                state.lineStartTick = level.getGameTime();
                state.dirty = true;
                playSound(player, ModSounds.WEB_SHOOT.get(), 1.0F, zip ? 1.25F : 0.95F + player.getRandom().nextFloat() * 0.15F);
            }
            case ServerboundSwingPacket.ZIP_LAND -> {
                if (state.anchor != null && state.zip) {
                    state.clear();
                    state.zipLandY = player.getY();
                    state.zipLandUntil = level.getGameTime() + ZIP_LAND_GRACE;
                }
            }
            case ServerboundSwingPacket.RELOAD -> {
                ItemStack shooter = WebShooterItem.getEquipped(player);
                if (!shooter.isEmpty() && !player.isSpectator() && player.isAlive()) {
                    WebShooterItem.refill(level, player, shooter);
                }
            }
            case ServerboundSwingPacket.SWING_RELEASE, ServerboundSwingPacket.ZIP_END -> {
                if (state.anchor != null) {
                    boolean wasSwing = !state.zip;
                    state.clear();
                    if (wasSwing) {
                        playSound(player, ModSounds.WEB_SWING.get(), 0.8F, 0.9F + player.getRandom().nextFloat() * 0.25F);
                    }
                }
            }
            default -> {
            }
        }
    }

    private static boolean isSolidNear(ServerLevel level, Vec3 eye, Vec3 anchor) {
        Vec3 dir = anchor.subtract(eye);
        if (dir.lengthSqr() < 1.0E-6) {
            return false;
        }

        dir = dir.normalize();
        for (double offset : new double[] {0.05, 0.3, -0.05}) {
            BlockPos pos = BlockPos.containing(anchor.add(dir.scale(offset)));
            if (level.isLoaded(pos) && !level.getBlockState(pos).getCollisionShape(level, pos).isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private static boolean consumeFluid(ServerPlayer player, ItemStack shooter, int cost) {
        if (player.hasInfiniteMaterials()) {
            return true;
        }

        int fluid = ModDataComponents.getFluid(shooter);
        if (fluid < cost) {
            playSound(player, ModSounds.WEB_EMPTY.get(), 0.8F, 1.0F);
            return false;
        }

        ModDataComponents.setFluid(shooter, fluid - cost);
        return true;
    }

    public static void onServerTick(MinecraftServer server) {
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            tickPlayer(player);
        }

        if (server.getTickCount() % 100 == 0) {
            STATES.keySet().removeIf(uuid -> server.getPlayerList().getPlayer(uuid) == null);
        }
    }

    private static void tickPlayer(ServerPlayer player) {
        SwingState state = STATES.get(player.getUUID());
        if (state == null) {
            return;
        }

        long now = player.level().getGameTime();
        if (state.anchor != null) {
            boolean lost = !player.isAlive() || player.isSpectator() || WebShooterItem.getEquipped(player).isEmpty();
            boolean stale = state.zip && now - state.lineStartTick > ZIP_TIMEOUT;
            if (lost || stale || player.getEyePosition().distanceTo(state.anchor) > WEB_RANGE * 2.5) {
                state.clear();
            } else {
                player.resetFallDistance();
                if ((now - state.lineStartTick) % RESYNC_INTERVAL == RESYNC_INTERVAL - 1) {
                    state.dirty = true;
                }
            }
        }

        if (state.dirty) {
            state.dirty = false;
            Services.NETWORK.sendToTrackingAndSelf(player, new ClientboundWebLinePacket(player.getId(), Optional.ofNullable(state.anchor), state.zip));
        }
    }

    private static void reject(ServerPlayer player, SwingState state, boolean empty) {
        state.clear();
        Services.NETWORK.sendToPlayer(player, new ClientboundSwingRejectPacket(empty));
    }

    private static void playSound(ServerPlayer player, SoundEvent sound, float volume, float pitch) {
        player.level().playSound(null, player.getX(), player.getY() + 1.0, player.getZ(), sound, SoundSource.PLAYERS, volume, pitch);
    }

    public static boolean isFallSafe(ServerPlayer player) {
        SwingState state = STATES.get(player.getUUID());
        if (state == null) {
            return false;
        }
        if (state.anchor != null) {
            return true;
        }
        return player.level().getGameTime() <= state.zipLandUntil && player.getY() >= state.zipLandY - ZIP_LAND_DROP;
    }

    public static boolean isAttached(ServerPlayer player) {
        SwingState state = STATES.get(player.getUUID());
        return state != null && state.anchor != null;
    }
}
