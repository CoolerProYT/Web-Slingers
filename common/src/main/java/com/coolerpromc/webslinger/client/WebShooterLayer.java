package com.coolerpromc.webslinger.client;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;

public class WebShooterLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    private final WebShooterModel model;

    public WebShooterLayer(RenderLayerParent<AvatarRenderState, PlayerModel> renderer, WebShooterModel model) {
        super(renderer);
        this.model = model;
    }

    @Override
    public void submit(PoseStack poseStack, SubmitNodeCollector collector, int lightCoords, AvatarRenderState state, float yRot, float xRot) {
        Minecraft minecraft = Minecraft.getInstance();
        if (state.isInvisible || minecraft.level == null || !(minecraft.level.getEntity(state.id) instanceof Player player)) {
            return;
        }

        PlayerModel parent = this.getParentModel();
        for (HumanoidArm side : HumanoidArm.values()) {
            if (WebShooterModel.showsOn(player, side)) {
                poseStack.pushPose();
                parent.root().translateAndRotate(poseStack);
                this.model.submit(poseStack, collector, lightCoords, side == HumanoidArm.RIGHT ? parent.rightArm : parent.leftArm, side);
                poseStack.popPose();
            }
        }
    }
}
