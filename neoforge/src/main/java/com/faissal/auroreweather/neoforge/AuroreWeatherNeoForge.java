package com.faissal.auroreweather.neoforge;

import com.faissal.auroreweather.AuroreWeather;
import com.faissal.auroreweather.Config;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;

/** NeoForge entry point: everything else is done by the shared mixins. */
@Mod(AuroreWeather.ID)
public final class AuroreWeatherNeoForge {
	public AuroreWeatherNeoForge() {
		Config.load(FMLPaths.CONFIGDIR.get());
	}
}
