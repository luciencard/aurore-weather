package com.faissal.auroreweather.mixin;

import com.faissal.auroreweather.WaterPhysics;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
abstract class EntityMixin {
	@Inject(method = "baseTick", at = @At("TAIL"))
	private void auroreWeather$wind(CallbackInfo ci) {
		WaterPhysics.tick((Entity) (Object) this);
	}
}
