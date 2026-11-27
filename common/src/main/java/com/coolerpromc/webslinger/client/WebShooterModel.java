package com.coolerpromc.webslinger.client;

import com.coolerpromc.webslinger.Constants;
import com.coolerpromc.webslinger.item.custom.WebShooterItem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.PartPose;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.CubeListBuilder;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.model.geom.builders.MeshDefinition;
import net.minecraft.client.model.geom.builders.PartDefinition;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;

public class WebShooterModel {
    public static final ModelLayerLocation LAYER = new ModelLayerLocation(Constants.id("web_shooter"), "main");
    private static final Identifier TEXTURE = Constants.id("textures/entity/web_shooter.png");
    private static final RenderType RENDER_TYPE = RenderTypes.entityCutout(TEXTURE);

    private final ModelPart right;
    private final ModelPart left;

    public WebShooterModel(ModelPart root, boolean slim) {
        this.right = root.getChild(name(HumanoidArm.RIGHT, slim));
        this.left = root.getChild(name(HumanoidArm.LEFT, slim));
    }

    private static String name(HumanoidArm arm, boolean slim) {
        return (arm == HumanoidArm.RIGHT ? "right" : "left") + (slim ? "_slim" : "_wide");
    }

    public static LayerDefinition createLayer() {
        MeshDefinition mesh = new MeshDefinition();
        PartDefinition root = mesh.getRoot();
        for (HumanoidArm arm : HumanoidArm.values()) {
            for (boolean slim : new boolean[]{false, true}) {
                root.addOrReplaceChild(name(arm, slim), shooter(arm == HumanoidArm.RIGHT, slim), PartPose.ZERO);
            }
        }
        return LayerDefinition.create(mesh, 32, 16);
    }

    private static CubeListBuilder shooter(boolean right, boolean slim) {
        float shift = slim ? (right ? 0.5F : -0.5F) : 0.0F;
        float cuffX = (right ? -3.0F : -1.0F) + shift;
        float nozzleX = (right ? -1.5F : 0.5F) + shift;
        return CubeListBuilder.create()
                .texOffs(0, 0).addBox(cuffX, 6.0F, -2.0F, 4.0F, 2.0F, 4.0F, new CubeDeformation(slim ? -0.1F : 0.4F, 0.4F, 0.4F))
                .texOffs(16, 0).addBox(nozzleX, 6.5F, -3.2F, 1.0F, 1.0F, 1.0F, new CubeDeformation(0.05F));
    }

    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int light, ModelPart arm, HumanoidArm side) {
        poseStack.pushPose();
        arm.translateAndRotate(poseStack);
        collector.submitModelPart(side == HumanoidArm.RIGHT ? this.right : this.left, poseStack, RENDER_TYPE, light, OverlayTexture.NO_OVERLAY, null);
        poseStack.popPose();
    }

    public static boolean showsOn(Player player, HumanoidArm side) {
        return WebShooterItem.showsOnWrist(player, side);
    }
}
