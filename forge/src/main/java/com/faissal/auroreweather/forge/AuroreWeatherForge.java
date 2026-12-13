package com.faissal.auroreweather.forge;

import com.faissal.auroreweather.AuroreWeather;
import com.faissal.auroreweather.Config;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import net.minecraftforge.fml.loading.FMLPaths;

/** Forge entry point: everything else is done by the shared mixins. */
@Mod(AuroreWeather.ID)
public final class AuroreWeatherForge {
	public AuroreWeatherForge(FMLJavaModLoadingContext context) {
		Config.load(FMLPaths.CONFIGDIR.get());
	}
}
