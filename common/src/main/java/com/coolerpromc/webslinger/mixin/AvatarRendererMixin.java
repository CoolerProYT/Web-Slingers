package com.coolerpromc.webslinger.mixin;

import com.coolerpromc.webslinger.client.SwingPose;
import com.coolerpromc.webslinger.client.WebShooterLayer;
import com.coolerpromc.webslinger.client.WebShooterModel;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.HumanoidArm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AvatarRenderer.class)
public abstract class AvatarRendererMixin extends LivingEntityRenderer<Avatar, AvatarRenderState, PlayerModel> {
    @Unique
    private WebShooterModel webslinger$shooter;

    protected AvatarRendererMixin(EntityRendererProvider.Context context, PlayerModel model, float shadow) {
        super(context, model, shadow);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void webslinger$addShooterLayer(EntityRendererProvider.Context context, boolean slim, CallbackInfo ci) {
        this.webslinger$shooter = new WebShooterModel(context.bakeLayer(WebShooterModel.LAYER), slim);
        this.addLayer(new WebShooterLayer(this, this.webslinger$shooter));
    }

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V", at = @At("TAIL"))
    private void webslinger$extractSwing(Avatar entity, AvatarRenderState state, float partialTicks, CallbackInfo ci) {
        SwingPose.extract(state, partialTicks);
    }

    @Inject(method = "setupRotations(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;FF)V", at = @At("TAIL"))
    private void webslinger$leanAlongRope(AvatarRenderState state, PoseStack poseStack, float bodyRot, float entityScale, CallbackInfo ci) {
        SwingPose.setupRotations(state, poseStack);
    }

    @Inject(method = "renderHand", at = @At("TAIL"))
    private void webslinger$shooterOnFirstPersonArm(PoseStack poseStack, SubmitNodeCollector collector, int light, Identifier skin, ModelPart arm, boolean sleeve, CallbackInfo ci) {
        LocalPlayer player = Minecraft.getInstance().player;
        HumanoidArm side = arm == this.getModel().rightArm ? HumanoidArm.RIGHT : HumanoidArm.LEFT;
        if (player != null && this.webslinger$shooter != null && WebShooterModel.showsOn(player, side)) {
            this.webslinger$shooter.submit(poseStack, collector, light, arm, side);
        }
    }
}
