package com.faissal.auroreweather;

import net.fabricmc.api.ModInitializer;

/** Aurore Weather: real wind, waves that follow the weather, and more realistic thunderstorms. */
public final class AuroreWeather implements ModInitializer {
	public static final String ID = "aurore_weather";

	@Override
	public void onInitialize() {
		Config.load();
	}
}
