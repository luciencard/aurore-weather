package com.faissal.auroreweather.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;

/** Endless wind sound; its volume follows the weather and how open the place is. */
final class WindSound extends AbstractTickableSoundInstance {
	static final SoundEvent WIND = SoundEvent.createVariableRangeEvent(Identifier.fromNamespaceAndPath("aurore_weather", "wind"));

	WindSound() {
		super(WIND, SoundSource.AMBIENT, RandomSource.create());
		this.looping = true;
		this.delay = 0;
		this.volume = 0.001f;
		this.relative = true;
		this.attenuation = SoundInstance.Attenuation.NONE;
	}

	@Override
	public boolean canStartSilent() { return true; }

	@Override
	public void tick() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null || mc.player == null) { stop(); return; }
		volume += (ClientWeather.windVolume - volume) * 0.04f;
		pitch += (ClientWeather.windPitch - pitch) * 0.04f;
	}
}
