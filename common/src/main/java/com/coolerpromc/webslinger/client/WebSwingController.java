package com.coolerpromc.webslinger.client;

import com.coolerpromc.webslinger.item.custom.WebShooterItem;
import com.coolerpromc.webslinger.network.ServerboundSwingPacket;
import com.coolerpromc.webslinger.platform.Services;
import com.coolerpromc.webslinger.sound.ModSounds;
import com.coolerpromc.webslinger.swing.WebSwing;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.SwingAnimation;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

public class WebSwingController {
    private static final double GRAVITY = 0.08;
    private static final int DOUBLE_TAP_WINDOW = 7;
    private static final int TAP_LENGTH = 6;
    private static final int RETAP_HOLD = 4;

    public static @Nullable Vec3 anchor;
    public static boolean zip;
    public static double ropeLength;
    private static double targetLength;
    private static int lineTicks;
    private static boolean momentum;

    private static boolean swingWasDown;
    private static int tick;
    private static int swingPressTick = -100;
    private static int quickReleaseTick = -100;

    public static void reset() {
        anchor = null;
        zip = false;
        momentum = false;
        swingWasDown = false;
        ClientWebLines.clear();
        SwingAnims.clear();
    }

    public static void clientTick(Minecraft minecraft) {
        LocalPlayer player = minecraft.player;
        if (player == null || minecraft.level == null) {
            reset();
            return;
        }

        if (minecraft.isPaused()) {
            return;
        }

        tick++;
        int presses = 0;
        while (ModKeyMappings.SWING.consumeClick()) {
            presses++;
        }
        boolean reloadPressed = false;
        while (ModKeyMappings.RELOAD.consumeClick()) {
            reloadPressed = true;
        }

        ItemStack shooter = player.isAlive() && !player.isSpectator() ? WebShooterItem.getEquipped(player) : ItemStack.EMPTY;
        if (shooter.isEmpty()) {
            if (anchor != null) {
                Services.NETWORK.sendToServer(ServerboundSwingPacket.release(zip));
            }
            anchor = null;
            zip = false;
            swingWasDown = false;
        } else {
            boolean screenOpen = minecraft.gui.screen() != null;
            if (reloadPressed && !screenOpen && !player.getCooldowns().isOnCooldown(shooter)) {
                Services.NETWORK.sendToServer(new ServerboundSwingPacket(ServerboundSwingPacket.RELOAD, Vec3.ZERO));
            }
            boolean swingDown = !screenOpen && ModKeyMappings.SWING.isDown();
            if (!swingWasDown && (swingDown || presses > 0 && !screenOpen)) {
                onSwingPressed(player, shooter);
                if (!swingDown) {
                    onSwingReleased(player);
                }
            } else if (swingWasDown && !swingDown) {
                // Holding R repeats clicks, only a short tap can double tap here
                boolean wasTap = tick - swingPressTick <= RETAP_HOLD;
                onSwingReleased(player);
                if (wasTap && presses > 0 && !screenOpen) {
                    onSwingPressed(player, shooter);
                    onSwingReleased(player);
                }
            }
            swingWasDown = swingDown;
        }

        ClientWebLines.set(player.getId(), anchor, zip);
        ClientWebLines.tick(minecraft);
        SwingAnims.tick(minecraft);
    }

    private static void onSwingPressed(LocalPlayer player, ItemStack shooter) {
        boolean doubleTap = tick - quickReleaseTick <= DOUBLE_TAP_WINDOW;
        swingPressTick = tick;
        HitResult hit = player.pick(WebSwing.WEB_RANGE, 1.0F, false);
        if (hit.getType() != HitResult.Type.BLOCK) {
            return;
        }

        if (!WebShooterItem.hasFluid(player, shooter, doubleTap ? WebSwing.COST_ZIP : WebSwing.COST_SWING)) {
            onEmpty(player);
            return;
        }

        Vec3 point = hit.getLocation();
        double distance = attachPoint(player).distanceTo(point);
        anchor = point;
        zip = doubleTap;
        lineTicks = 0;
        momentum = false;
        ClientWebLines.set(player.getId(), anchor, zip);
        ClientWebLines.Line line = ClientWebLines.get(player.getId());
        HumanoidArm arm = line != null && !line.right ? HumanoidArm.LEFT : HumanoidArm.RIGHT;
        player.swing(arm == player.getMainArm() ? InteractionHand.MAIN_HAND : InteractionHand.OFF_HAND, SwingAnimation.DEFAULT, false);
        if (doubleTap) {
            quickReleaseTick = -100;
            Services.NETWORK.sendToServer(new ServerboundSwingPacket(ServerboundSwingPacket.ZIP_START, point));
        } else {
            ropeLength = Math.max(2.0, distance);
            targetLength = Math.max(2.0, distance * (player.onGround() ? 0.8 : 0.93));
            Services.NETWORK.sendToServer(new ServerboundSwingPacket(ServerboundSwingPacket.SWING_START, point));
        }
    }

    private static void onSwingReleased(LocalPlayer player) {
        if (anchor != null && !zip) {
            releaseSwing(player);
            if (tick - swingPressTick <= TAP_LENGTH) {
                quickReleaseTick = tick;
            }
        }
    }

    private static void releaseSwing(LocalPlayer player) {
        anchor = null;
        Services.NETWORK.sendToServer(ServerboundSwingPacket.release(false));
        if (!player.onGround()) {
            Vec3 v = player.getDeltaMovement();
            player.setDeltaMovement(v.x * 1.08, v.y > -0.3 ? v.y * 1.08 + 0.1 : v.y, v.z * 1.08);
            momentum = true;
        }
    }

    private static void endZip(LocalPlayer player, boolean arrived) {
        Vec3 target = anchor;
        anchor = null;
        zip = false;
        momentum = true;
        Services.NETWORK.sendToServer(arrived ? new ServerboundSwingPacket(ServerboundSwingPacket.ZIP_LAND, Vec3.ZERO) : ServerboundSwingPacket.release(true));
        if (arrived && target != null) {
            Vec3 flat = new Vec3(target.x - player.getX(), 0.0, target.z - player.getZ());
            flat = flat.lengthSqr() > 1.0E-4 ? flat.normalize() : Vec3.ZERO;
            player.setDeltaMovement(flat.x * 0.3, 0.5, flat.z * 0.3);
        } else {
            player.setDeltaMovement(player.getDeltaMovement().scale(0.45));
        }
    }

    private static void onEmpty(LocalPlayer player) {
        player.sendOverlayMessage(Component.translatable("message.webslinger.empty", ModKeyMappings.SWING.getTranslatedKeyMessage()));
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(ModSounds.WEB_EMPTY.get(), 1.0F, 0.6F));
    }

    public static void onRejected(boolean empty) {
        anchor = null;
        zip = false;
        LocalPlayer player = Minecraft.getInstance().player;
        if (empty && player != null) {
            onEmpty(player);
        }
    }

    public static Vec3 attachPoint(LocalPlayer player) {
        return player.position().add(0.0, player.getBbHeight() * 0.72, 0.0);
    }

    private static Vec3 inputWorld(LocalPlayer player, Vec3 input) {
        float yaw = player.getYRot() * (float) (Math.PI / 180.0);
        double sin = Mth.sin(yaw);
        double cos = Mth.cos(yaw);
        Vec3 world = new Vec3(input.x * cos - input.z * sin, 0.0, input.z * cos + input.x * sin);
        double length = world.length();
        return length > 1.0 ? world.scale(1.0 / length) : world;
    }

    public static boolean travel(LocalPlayer player, Vec3 input) {
        if (player.getAbilities().flying || player.isPassenger() || player.isFallFlying() || player.isSpectator()) {
            momentum = false;
            return false;
        }

        boolean inFluid = player.isInWater() || player.isInLava();
        if (anchor != null) {
            if (zip) {
                return travelZip(player);
            }
            return !inFluid && travelSwing(player, input);
        }

        if (inFluid) {
            momentum = false;
            return false;
        }

        return momentum && travelMomentum(player, input);
    }

    private static boolean travelSwing(LocalPlayer player, Vec3 input) {
        Vec3 anchorPoint = anchor;
        Vec3 hand = attachPoint(player);
        if (ropeLength > targetLength) {
            ropeLength = Math.max(targetLength, ropeLength - 0.22);
        }

        // Reel in
        if (player.input.keyPresses.jump()) {
            ropeLength = Math.max(2.0, ropeLength - 0.3);
            targetLength = Math.min(targetLength, ropeLength);
        } else if (player.input.keyPresses.shift()) {
            // Let out
            ropeLength = Math.min(WebSwing.WEB_RANGE + 6.0, ropeLength + 0.3);
            targetLength = Math.max(targetLength, ropeLength);
        }

        double current = hand.distanceTo(anchorPoint);
        if (player.onGround() && current < ropeLength - 0.05) {
            return false;
        }

        Vec3 v = player.getDeltaMovement().add(0.0, -GRAVITY, 0.0).add(inputWorld(player, input).scale(0.03));
        Vec3 offset = hand.add(v).subtract(anchorPoint);
        double distance = offset.length();
        if (distance > ropeLength) {
            Vec3 corrected = anchorPoint.add(offset.scale(ropeLength / distance));
            v = corrected.subtract(hand);
        }

        v = v.scale(0.9965);
        double speed = v.length();
        if (speed > 3.0) {
            v = v.scale(3.0 / speed);
        }

        player.setDeltaMovement(v);
        player.move(MoverType.SELF, v);
        player.resetFallDistance();
        return true;
    }

    private static boolean travelZip(LocalPlayer player) {
        lineTicks++;
        Vec3 to = anchor.subtract(attachPoint(player));
        double distance = to.length();
        boolean blocked = lineTicks > 3 && (player.horizontalCollision || player.verticalCollision && !player.onGround());
        if (distance < 1.7 || lineTicks > 70 || blocked) {
            endZip(player, distance < 2.5);
            return false;
        }

        double speed = Math.min(2.3, 0.55 + lineTicks * 0.24);
        Vec3 v = to.scale(Math.min(speed, distance) / distance);
        player.setDeltaMovement(v);
        player.move(MoverType.SELF, v);
        player.resetFallDistance();
        return true;
    }

    private static boolean travelMomentum(LocalPlayer player, Vec3 input) {
        if (player.onGround() || player.onClimbable()) {
            momentum = false;
            return false;
        }

        Vec3 v = player.getDeltaMovement();
        if (v.horizontalDistanceSqr() < 0.012 && Math.abs(v.y) < 0.7) {
            momentum = false;
            return false;
        }

        v = v.add(0.0, -GRAVITY, 0.0).add(inputWorld(player, input).scale(0.02));
        v = new Vec3(v.x * 0.988, v.y * 0.98, v.z * 0.988);
        player.setDeltaMovement(v);
        player.move(MoverType.SELF, v);
        if (player.horizontalCollision || player.onGround()) {
            momentum = false;
        }
        return true;
    }
}
