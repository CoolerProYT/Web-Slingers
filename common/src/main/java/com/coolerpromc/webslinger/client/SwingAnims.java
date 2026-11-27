package com.coolerpromc.webslinger.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.jspecify.annotations.Nullable;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class SwingAnims {
    private static final Map<Integer, Anim> ANIMS = new HashMap<>();
    public static long frame;

    public static class Anim {
        public @Nullable Vec3 anchor;
        public boolean right = true;
        public float swing;
        public float prevSwing;
        public Vec3 velocity = Vec3.ZERO;
        private @Nullable Vec3 lastPos;

        public float renderSwing;
        public @Nullable Quaternionf tilt;
        public float armX;
        public float armZ;
        public float legSwing;
        public @Nullable Vec3 renderWrist;
        public long renderWristFrame = -1;

        private void tick(AbstractClientPlayer player) {
            this.prevSwing = this.swing;
            ClientWebLines.Line line = player.isAlive() ? ClientWebLines.get(player.getId()) : null;
            this.anchor = line == null ? null : line.anchor;
            if (line != null) {
                this.right = line.right;
            }

            this.swing = approach(this.swing, this.anchor != null ? 1.0F : 0.0F, 0.25F);
            Vec3 pos = player.position();
            this.velocity = this.lastPos == null ? Vec3.ZERO : pos.subtract(this.lastPos);
            this.lastPos = pos;
        }
    }

    public static Anim get(int entityId) {
        return ANIMS.computeIfAbsent(entityId, id -> new Anim());
    }

    public static @Nullable Anim getIfPresent(int entityId) {
        return ANIMS.get(entityId);
    }

    public static void tick(Minecraft minecraft) {
        if (minecraft.level == null) {
            clear();
            return;
        }

        Set<Integer> alive = new HashSet<>();
        for (AbstractClientPlayer player : minecraft.level.players()) {
            alive.add(player.getId());
            get(player.getId()).tick(player);
        }
        ANIMS.keySet().removeIf(id -> !alive.contains(id));
    }

    public static void clear() {
        ANIMS.clear();
    }

    private static float approach(float value, float target, float step) {
        if (value < target) {
            return Math.min(target, value + step);
        }
        return Math.max(target, value - step);
    }
}
