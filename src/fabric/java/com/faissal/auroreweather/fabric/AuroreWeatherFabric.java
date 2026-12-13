package com.faissal.auroreweather.fabric;

import com.faissal.auroreweather.Config;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.loader.api.FabricLoader;

/** Fabric / Quilt entry point. */
public final class AuroreWeatherFabric implements ModInitializer {
	@Override
	public void onInitialize() {
		Config.load(FabricLoader.getInstance().getConfigDir());
	}
}
