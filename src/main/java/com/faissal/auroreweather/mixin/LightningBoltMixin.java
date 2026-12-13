package com.faissal.auroreweather.mixin;

import com.faissal.auroreweather.Config;
import com.faissal.auroreweather.client.Thunder;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(LightningBolt.class)
abstract class LightningBoltMixin {
	@WrapOperation(method = "tick", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/Level;playLocalSound(DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FFZ)V"))
	private void auroreWeather$thunder(Level level, double x, double y, double z, SoundEvent sound, SoundSource source,
									   float volume, float pitch, boolean distanceDelay, Operation<Void> original) {
		if (level.isClientSide() && Config.INSTANCE.realisticThunder
				&& (sound == SoundEvents.LIGHTNING_BOLT_THUNDER || sound == SoundEvents.LIGHTNING_BOLT_IMPACT)) {
			Thunder.boltSound(x, y, z, sound == SoundEvents.LIGHTNING_BOLT_THUNDER);
		} else {
			original.call(level, x, y, z, sound, source, volume, pitch, distanceDelay);
		}
	}
}
