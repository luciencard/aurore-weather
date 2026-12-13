package com.faissal.auroreweather.mixin;

import com.faissal.auroreweather.Config;
import com.faissal.auroreweather.client.Thunder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(LightningBolt.class)
abstract class LightningBoltMixin {
	@Redirect(method = "tick", at = @At(value = "INVOKE",
			target = "Lnet/minecraft/world/level/Level;playLocalSound(DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FFZ)V"))
	private void auroreWeather$thunder(Level level, double x, double y, double z, SoundEvent sound, SoundSource source,
									   float volume, float pitch, boolean distanceDelay) {
		if (level.isClientSide() && Config.INSTANCE.realisticThunder
				&& (sound == SoundEvents.LIGHTNING_BOLT_THUNDER || sound == SoundEvents.LIGHTNING_BOLT_IMPACT)) {
			Thunder.boltSound(x, y, z, sound == SoundEvents.LIGHTNING_BOLT_THUNDER);
		} else {
			level.playLocalSound(x, y, z, sound, source, volume, pitch, distanceDelay);
		}
	}
}
