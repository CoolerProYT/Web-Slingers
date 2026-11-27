package com.coolerpromc.webslinger.client;

import com.coolerpromc.webslinger.Constants;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.Identifier;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.phys.Vec3;

import java.util.Map;

public class WebLineRenderer {
    private static final Identifier TEXTURE = Constants.id("textures/entity/web_line.png");
    private static final RenderType RENDER_TYPE = RenderTypes.entityCutout(TEXTURE);
    private static final int SEGMENTS = 10;

    public static void render(LevelRenderState levelState, PoseStack poseStack, SubmitNodeCollector collector) {
        Minecraft minecraft = Minecraft.getInstance();
        ClientLevel level = minecraft.level;
        if (level == null || ClientWebLines.all().isEmpty()) {
            return;
        }

        float partial = minecraft.getDeltaTracker().getGameTimeDeltaPartialTick(false);
        Vec3 camera = levelState.cameraRenderState.pos;
        for (Map.Entry<Integer, ClientWebLines.Line> entry : ClientWebLines.all().entrySet()) {
            if (!(level.getEntity(entry.getKey()) instanceof AbstractClientPlayer player)) {
                continue;
            }

            ClientWebLines.Line line = entry.getValue();
            Vec3 start = wrist(minecraft, player, line.right, partial);
            float extend = Mth.clamp((line.age - 1 + partial) / 2.5F, 0.0F, 1.0F);
            Vec3 end = start.lerp(line.anchor, extend);
            double sag = 0.0;
            if (player == minecraft.player && !line.zip) {
                sag = Mth.clamp(WebSwingController.ropeLength - start.distanceTo(line.anchor), 0.0, 4.0) * 0.4;
            }

            submit(poseStack, collector, level, camera, start, end, sag, 0.05F);
        }

        SwingAnims.frame++;
    }

    private static Vec3 wrist(Minecraft minecraft, AbstractClientPlayer player, boolean right, float partial) {
        if (player == minecraft.player && minecraft.options.getCameraType().isFirstPerson()) {
            float fov = minecraft.options.fov().get().intValue();
            Vec3 view = minecraft.gameRenderer.getMainCamera().getNearPlane(fov).getPointOnPlane(right ? 0.52F : -0.52F, -0.2F).scale(960.0 / fov);
            return player.getEyePosition(partial).add(view);
        }

        SwingAnims.Anim anim = SwingAnims.getIfPresent(player.getId());
        if (anim != null && anim.renderWrist != null && anim.renderWristFrame == SwingAnims.frame && anim.right == right) {
            return anim.renderWrist;
        }

        Vec3 base = player.getPosition(partial);
        float bodyYaw = Mth.rotLerp(partial, player.yBodyRotO, player.yBodyRot) * (float) (Math.PI / 180.0);
        double side = right ? 0.33 : -0.33;
        return base.add(-Mth.cos(bodyYaw) * side, player.getBbHeight() * 0.74, -Mth.sin(bodyYaw) * side);
    }

    private static void submit(PoseStack poseStack, SubmitNodeCollector collector, ClientLevel level, Vec3 camera, Vec3 start, Vec3 end, double sag, float halfWidth) {
        Vec3 delta = end.subtract(start);
        double length = delta.length();
        if (length < 0.05) {
            return;
        }

        int lightStart = light(level, start);
        int lightEnd = light(level, end);
        Vec3 dir = delta.scale(1.0 / length);
        Vec3 toCamera = camera.subtract(start.add(end).scale(0.5));
        Vec3 sideA = dir.cross(toCamera);
        if (sideA.lengthSqr() < 1.0E-6) {
            sideA = dir.cross(new Vec3(0.0, 1.0, 0.0));
        }
        if (sideA.lengthSqr() < 1.0E-6) {
            sideA = new Vec3(1.0, 0.0, 0.0);
        }

        Vec3 a = sideA.normalize().scale(halfWidth);
        Vec3 b = dir.cross(a).normalize().scale(halfWidth);
        collector.submitCustomGeometry(poseStack, RENDER_TYPE, (pose, buffer) -> {
            for (int i = 0; i < SEGMENTS; i++) {
                float t0 = (float) i / SEGMENTS;
                float t1 = (float) (i + 1) / SEGMENTS;
                Vec3 p0 = point(start, delta, sag, t0).subtract(camera);
                Vec3 p1 = point(start, delta, sag, t1).subtract(camera);
                int l0 = lerpLight(lightStart, lightEnd, t0);
                int l1 = lerpLight(lightStart, lightEnd, t1);
                float u0 = (float) (t0 * length * 1.5);
                float u1 = (float) (t1 * length * 1.5);
                float wrap = (float) Math.floor(u0);
                u0 -= wrap;
                u1 = Math.min(1.0F, u1 - wrap);
                quad(pose, buffer, p0, p1, a, u0, u1, l0, l1);
                quad(pose, buffer, p0, p1, b, u0, u1, l0, l1);
            }
        });
    }

    private static Vec3 point(Vec3 start, Vec3 delta, double sag, float t) {
        return start.add(delta.x * t, delta.y * t - sag * 4.0 * t * (1.0F - t), delta.z * t);
    }

    private static void quad(PoseStack.Pose pose, VertexConsumer buffer, Vec3 p0, Vec3 p1, Vec3 side, float u0, float u1, int light0, int light1) {
        vertex(pose, buffer, p0.subtract(side), u0, 0.0F, light0);
        vertex(pose, buffer, p0.add(side), u0, 1.0F, light0);
        vertex(pose, buffer, p1.add(side), u1, 1.0F, light1);
        vertex(pose, buffer, p1.subtract(side), u1, 0.0F, light1);
    }

    private static void vertex(PoseStack.Pose pose, VertexConsumer buffer, Vec3 pos, float u, float v, int light) {
        buffer.addVertex(pose, (float) pos.x, (float) pos.y, (float) pos.z)
                .setColor(-1)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(light)
                .setNormal(pose, 0.0F, 1.0F, 0.0F);
    }

    private static int light(ClientLevel level, Vec3 pos) {
        BlockPos blockPos = BlockPos.containing(pos);
        int block = Math.max(9, level.getBrightness(LightLayer.BLOCK, blockPos));
        return LightCoordsUtil.pack(block, level.getBrightness(LightLayer.SKY, blockPos));
    }

    private static int lerpLight(int a, int b, float t) {
        int block = Math.round(Mth.lerp(t, LightCoordsUtil.block(a), LightCoordsUtil.block(b)));
        int sky = Math.round(Mth.lerp(t, LightCoordsUtil.sky(a), LightCoordsUtil.sky(b)));
        return LightCoordsUtil.pack(block, sky);
    }
}
