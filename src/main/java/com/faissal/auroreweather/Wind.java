package com.faissal.auroreweather;

import net.minecraft.world.level.Level;

/**
 * The shared wind. The Aurore Ultra shader uses the exact same formula, so the waves, the rain,
 * the trees and the things pushed by this mod all agree. It only depends on synced values
 * (time of day, rain and thunder), so it is the same on the server and on every client.
 */
public final class Wind {
	private Wind() {}

	/** Direction angle (radians): turns slowly during the day. */
	public static double angle(Level level) {
		long t = Math.floorMod(level.getDefaultClockTime(), 24000L);
		return 0.6 + 1.1 * Math.sin(t / 24000.0 * 12.5663706);
	}

	public static double dirX(Level level) { return Math.cos(angle(level)); }
	public static double dirZ(Level level) { return Math.sin(angle(level)); }

	/** 0.3 calm, about 0.85 in rain, 1.5 in a thunderstorm. */
	public static double strength(Level level, float partialTick) {
		return 0.3 + level.getRainLevel(partialTick) * 0.55 + level.getThunderLevel(partialTick) * 0.65;
	}

	/** 0 = calm, 1 = full storm. */
	public static double storm(Level level, float partialTick) {
		return clamp((strength(level, partialTick) - 0.3) / 1.2, 0.0, 1.0);
	}

	/** Gusts rolling across the land: about 0.6 to 1.4, same everywhere for everyone. */
	public static double gust(Level level, double x, double z) {
		double t = level.getGameTime() / 30.0;
		double a = angle(level);
		return 0.6 + 0.8 * noise(x * 0.02 - Math.cos(a) * t, z * 0.02 - Math.sin(a) * t);
	}

	public static double clamp(double v, double lo, double hi) { return v < lo ? lo : (v > hi ? hi : v); }

	private static double hash(long x, long z) {
		long h = x * 374761393L + z * 668265263L;
		h = (h ^ (h >>> 13)) * 1274126177L;
		return ((h ^ (h >>> 16)) & 0xFFFFFF) / (double) 0xFFFFFF;
	}

	/** Smooth value noise, 0..1. */
	public static double noise(double x, double z) {
		long ix = (long) Math.floor(x), iz = (long) Math.floor(z);
		double fx = x - ix, fz = z - iz;
		fx = fx * fx * (3 - 2 * fx);
		fz = fz * fz * (3 - 2 * fz);
		double a = hash(ix, iz), b = hash(ix + 1, iz), c = hash(ix, iz + 1), d = hash(ix + 1, iz + 1);
		return (a + (b - a) * fx) + ((c + (d - c) * fx) - (a + (b - a) * fx)) * fz;
	}
}
