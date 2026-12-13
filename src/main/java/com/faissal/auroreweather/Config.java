package com.faissal.auroreweather;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

/** Settings, saved in config/aurore-weather.json (edit the file, then restart the game). */
public final class Config {
	public static Config INSTANCE = new Config();

	/** Wind pushes boats, swimmers and floating items along the water. */
	public boolean waterCurrents = true;
	/** Strong wind pushes arrows, thrown items and players gliding with an elytra. */
	public boolean windPush = true;
	/** In storms, swimmers are rocked by the waves. */
	public boolean stormWaves = true;
	/** Boats and floating things ride the real waves of the Aurore Ultra shader. */
	public boolean waveRiding = true;
	/** Wind sound that gets louder with the weather (quieter indoors and underground). */
	public boolean windSound = true;
	/** Thunder arrives after the flash, later the farther the lightning is (speed of sound). */
	public boolean realisticThunder = true;
	/** Far-away lightning bolts and flashes inside the clouds during thunderstorms. */
	public boolean distantLightning = true;
	/** Spray blown off the wave crests in strong wind. */
	public boolean seaSpray = true;
	/** Leaves torn off the trees in strong wind. */
	public boolean blowingLeaves = true;
	/** How strong the wind's effects are (0 = none, 1 = normal, 3 = very strong). */
	public double windStrength = 1.0;

	private static Path path() {
		return FabricLoader.getInstance().getConfigDir().resolve("aurore-weather.json");
	}

	public static void load() {
		Gson gson = new GsonBuilder().setPrettyPrinting().create();
		Path p = path();
		try {
			if (Files.exists(p)) {
				Config c = gson.fromJson(Files.readString(p), Config.class);
				if (c != null) INSTANCE = c;
			}
			INSTANCE.windStrength = Math.max(0.0, Math.min(3.0, INSTANCE.windStrength));
			Files.writeString(p, gson.toJson(INSTANCE)); // also adds new options to old files
		} catch (Exception e) {
			System.err.println("[Aurore Weather] could not read " + p + ": " + e);
		}
	}
}
