package com.coolerpromc.webslinger.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public class SwingPose {
    private static final float DEG = (float) (Math.PI / 180.0);
    private static final float TILT_PIVOT = 1.3F;
    private static final float MODEL_SCALE = 0.9375F;
    private static final float ARM_LENGTH = 9.5F / 16.0F * MODEL_SCALE;

    public static void extract(AvatarRenderState state, float partialTicks) {
        SwingAnims.Anim anim = SwingAnims.getIfPresent(state.id);
        if (anim == null) {
            return;
        }

        anim.renderSwing = Mth.lerp(partialTicks, anim.prevSwing, anim.swing);
        anim.tilt = null;
        anim.armX = 0.0F;
        anim.armZ = 0.0F;
        anim.legSwing = 0.0F;
        if (anim.renderSwing <= 0.001F) {
            return;
        }

        state.isCrouching = false;
        if (anim.anchor != null) {
            extractSwing(state, anim);
        }
    }

    private static void extractSwing(AvatarRenderState state, SwingAnims.Anim anim) {
        float scale = state.scale;
        Vec3 base = new Vec3(state.x, state.y, state.z);
        Quaternionf yaw = new Quaternionf().rotationY((180.0F - state.bodyRot) * DEG);
        Quaternionf yawInverse = new Quaternionf(yaw).conjugate();

        Vec3 pivotWorld = base.add(0.0, TILT_PIVOT * scale, 0.0);
        Vec3 toAnchor = anim.anchor.subtract(pivotWorld);
        Quaternionf tilt = new Quaternionf();
        if (toAnchor.lengthSqr() > 1.0E-4) {
            Vector3f ropeLocal = yawInverse.transform(toVector(toAnchor.normalize()));
            Quaternionf full = new Quaternionf().rotationTo(new Vector3f(0.0F, 1.0F, 0.0F), ropeLocal);
            float angle = full.angle();
            if (angle > 1.0E-3F) {
                float amount = Math.min(0.6F * anim.renderSwing, 1.05F / angle);
                tilt.slerp(full, amount);
            }
        }
        anim.tilt = tilt;

        float side = anim.right ? -1.0F : 1.0F;
        Vector3f shoulder = new Vector3f(-MODEL_SCALE * (side * 5.0F / 16.0F), -MODEL_SCALE * (2.0F / 16.0F - 1.501F), 0.0F);
        shoulder.sub(0.0F, TILT_PIVOT, 0.0F);
        tilt.transform(shoulder);
        shoulder.add(0.0F, TILT_PIVOT, 0.0F);
        shoulder.mul(scale);
        yaw.transform(shoulder);
        Vec3 shoulderWorld = base.add(shoulder.x, shoulder.y, shoulder.z);

        Vec3 armDir = anim.anchor.subtract(shoulderWorld);
        if (armDir.lengthSqr() < 1.0E-4) {
            return;
        }

        armDir = armDir.normalize();
        Vector3f local = yawInverse.transform(toVector(armDir));
        new Quaternionf(tilt).conjugate().transform(local);
        float dx = -local.x;
        float dy = -local.y;
        float dz = local.z;
        anim.armX = (float) Math.asin(Mth.clamp(dz, -1.0F, 1.0F));
        anim.armZ = (float) Math.atan2(-dx, dy);

        Vector3f forward = yaw.transform(new Vector3f(0.0F, 0.0F, -1.0F));
        double along = anim.velocity.x * forward.x + anim.velocity.z * forward.z;
        anim.legSwing = (float) Mth.clamp(along * 0.9, -0.8, 0.8);

        anim.renderWrist = shoulderWorld.add(armDir.scale(ARM_LENGTH * scale));
        anim.renderWristFrame = SwingAnims.frame;
    }

    private static Vector3f toVector(Vec3 vec) {
        return new Vector3f((float) vec.x, (float) vec.y, (float) vec.z);
    }

    public static void setupRotations(AvatarRenderState state, PoseStack poseStack) {
        SwingAnims.Anim anim = SwingAnims.getIfPresent(state.id);
        if (anim != null && anim.renderSwing > 0.001F && anim.tilt != null) {
            poseStack.rotateAround(anim.tilt, 0.0F, TILT_PIVOT, 0.0F);
        }
    }

    public static void pose(HumanoidModel<?> model, HumanoidRenderState state) {
        if (!(state instanceof AvatarRenderState avatar)) {
            return;
        }

        SwingAnims.Anim anim = SwingAnims.getIfPresent(avatar.id);
        if (anim == null || anim.renderSwing <= 0.001F) {
            return;
        }

        float w = anim.renderSwing;
        ModelPart hold = anim.right ? model.rightArm : model.leftArm;
        ModelPart off = anim.right ? model.leftArm : model.rightArm;
        set(hold, w, anim.armX, 0.0F, anim.armZ);
        set(off, w, 0.6F, 0.0F, anim.right ? -0.5F : 0.5F);
        set(model.rightLeg, w, 0.55F + anim.legSwing * 0.5F, 0.0F, 0.08F);
        set(model.leftLeg, w, -0.4F + anim.legSwing * 0.5F, 0.0F, -0.08F);
    }

    private static void set(ModelPart part, float weight, float xRot, float yRot, float zRot) {
        part.xRot = Mth.lerp(weight, part.xRot, xRot);
        part.yRot = Mth.lerp(weight, part.yRot, yRot);
        part.zRot = Mth.lerp(weight, part.zRot, zRot);
    }
}
