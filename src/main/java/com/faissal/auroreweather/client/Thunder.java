package com.faissal.auroreweather.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.phys.Vec3;

/** Thunder that travels at the speed of sound: close strikes crack right away, far ones rumble later. */
public final class Thunder {
	private Thunder() {}

	static final SoundEvent DISTANT = SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("aurore_weather", "thunder.distant"));
	private static final RandomSource RANDOM = RandomSource.create();
	/** 343 m/s = 17.15 blocks per game tick. */
	private static final double SOUND_SPEED = 17.15;

	private static Vec3 ear() {
		return Minecraft.getInstance().gameRenderer.mainCamera().position();
	}

	/** Replaces the two sounds of a lightning bolt (thunder roll and impact crack). */
	public static void boltSound(double x, double y, double z, boolean thunder) {
		double dist = ear().distanceTo(new Vec3(x, y, z));
		int delay = (int) Math.round(dist / SOUND_SPEED);
		if (thunder) {
			// far thunder is lower (the air swallows the high sounds) and quieter
			float pitch = (float) Math.clamp(1.05 - dist / 900.0, 0.55, 1.05) * (0.92f + RANDOM.nextFloat() * 0.16f);
			float vol = (float) Math.clamp(1.0 - dist / 800.0, 0.3, 1.0);
			play(SoundEvents.LIGHTNING_BOLT_THUNDER, vol, pitch, delay, x, y, z);
			if (dist > 120) play(DISTANT, vol * 0.9f, 0.85f + RANDOM.nextFloat() * 0.2f, delay + 4, x, y, z);
		} else if (dist < 220) {
			play(SoundEvents.LIGHTNING_BOLT_IMPACT, (float) Math.clamp(1.0 - dist / 220.0, 0.08, 1.0), 0.5f + RANDOM.nextFloat() * 0.2f, delay, x, y, z);
		}
	}

	/** A flash hidden in the clouds, far away: only a deep rumble, a few seconds later. */
	static void cloudRumble(double x, double y, double z) {
		double dist = ear().distanceTo(new Vec3(x, y, z));
		int delay = (int) Math.round(dist / SOUND_SPEED);
		float vol = (float) Math.clamp(0.9 - dist / 2500.0, 0.2, 0.7);
		play(DISTANT, vol, 0.7f + RANDOM.nextFloat() * 0.25f, delay, x, y, z);
	}

	private static void play(SoundEvent ev, float vol, float pitch, int delay, double x, double y, double z) {
		SimpleSoundInstance s = new SimpleSoundInstance(ev.location(), SoundSource.WEATHER, vol, pitch, RandomSource.create(),
				false, 0, SoundInstance.Attenuation.NONE, x, y, z, false);
		if (delay > 0) Minecraft.getInstance().getSoundManager().playDelayed(s, delay);
		else Minecraft.getInstance().getSoundManager().play(s);
	}
}
