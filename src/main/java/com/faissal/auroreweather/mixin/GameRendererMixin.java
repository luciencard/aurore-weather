package com.faissal.auroreweather.mixin;

import com.faissal.auroreweather.client.CameraFx;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
abstract class GameRendererMixin {
	@Inject(method = "bobHurt", at = @At("TAIL"))
	private void auroreWeather$camera(CameraRenderState camera, PoseStack pose, CallbackInfo ci) {
		CameraFx.apply(pose);
	}
}
