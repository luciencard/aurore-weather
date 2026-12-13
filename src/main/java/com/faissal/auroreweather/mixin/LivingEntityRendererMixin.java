package com.faissal.auroreweather.mixin;

import com.faissal.auroreweather.client.Animator;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LivingEntityRenderer.class)
abstract class LivingEntityRendererMixin {
	@Shadow protected EntityModel<?> model;
	@Shadow protected abstract float getFlipDegrees();
	@Unique private boolean aw$deathTaken;

	@Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V",
			at = @At("TAIL"))
	private void auroreWeather$extract(LivingEntity entity, LivingEntityRenderState state, float partial, CallbackInfo ci) {
		Animator.extract(entity, state, partial);
	}

	@Inject(method = "setupRotations", at = @At("HEAD"))
	private void auroreWeather$rotationsStart(LivingEntityRenderState state, PoseStack pose, float bodyRot, float scale, CallbackInfo ci) {
		aw$deathTaken = Animator.takeOverDeath(state, getFlipDegrees());
	}

	@Inject(method = "setupRotations", at = @At("TAIL"))
	private void auroreWeather$rotationsEnd(LivingEntityRenderState state, PoseStack pose, float bodyRot, float scale, CallbackInfo ci) {
		Animator.body(state, pose, aw$deathTaken);
		aw$deathTaken = false;
	}

	@Inject(method = "submit(Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;Lnet/minecraft/client/renderer/state/level/CameraRenderState;)V",
			at = @At(value = "INVOKE", target = "Lnet/minecraft/client/model/EntityModel;setupAnim(Ljava/lang/Object;)V", shift = At.Shift.AFTER))
	private void auroreWeather$limbs(LivingEntityRenderState state, PoseStack pose, SubmitNodeCollector nodes, CameraRenderState camera, CallbackInfo ci) {
		Animator.limbs(model, state);
	}
}
