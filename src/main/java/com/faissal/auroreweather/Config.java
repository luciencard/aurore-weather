package com.faissal.auroreweather;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;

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

	/** Huge rolling waves far out at sea when it rains (needs the Aurore Ultra shader to be seen). */
	public boolean oceanSwell = true;

	/** Livelier walk, run and punch animations for players and mobs. */
	public boolean animations = true;
	/** Zombies (and husks, drowned...) shamble with their arms out and their head tilted. */
	public boolean zombieWalk = true;
	/** Players and mobs fall forward, backward or to the side when they die, and hit the ground. */
	public boolean deathAnimations = true;
	/** Players and mobs flinch back when they are hit. */
	public boolean hurtFlinch = true;
	/** Sand, gravel, snow, dirt... are kicked up under the feet; splashes on wet ground in the rain. */
	public boolean footstepEffects = true;
	/** Dust and squash when landing after a jump or a fall. */
	public boolean landingEffects = true;
	/** More debris and dust when a block breaks. */
	public boolean breakEffects = true;
	/** Small camera shake when landing hard or breaking a block next to you. */
	public boolean cameraShake = true;

	public static void load(Path configDir) {
		Gson gson = new GsonBuilder().setPrettyPrinting().create();
		Path p = configDir.resolve("aurore-weather.json");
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
