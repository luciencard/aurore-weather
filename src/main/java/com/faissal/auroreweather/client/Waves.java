package com.faissal.auroreweather.client;

import com.faissal.auroreweather.Config;
import com.faissal.auroreweather.Wind;
import net.minecraft.world.level.Level;

import java.lang.reflect.Method;

/**
 * The big swell drawn by the Aurore Ultra shader (same formula as its lib/water.glsl), so boats and
 * floating things can ride the waves you see. Only used while Aurore Ultra is the active shader pack.
 */
public final class Waves {
	private Waves() {}

	private static boolean looked;
	private static Object timer;
	private static Method frameTime, packName, inUse;
	private static Object irisApi;
	private static final long START = System.nanoTime();
	private static boolean active;

	private static void lookUp() {
		looked = true;
		try {
			Class<?> sys = Class.forName("net.irisshaders.iris.uniforms.SystemTimeUniforms");
			timer = sys.getField("TIMER").get(null);
			frameTime = timer.getClass().getMethod("getFrameTimeCounter");
			packName = Class.forName("net.irisshaders.iris.Iris").getMethod("getCurrentPackName");
			Class<?> api = Class.forName("net.irisshaders.iris.api.v0.IrisApi");
			irisApi = api.getMethod("getInstance").invoke(null);
			inUse = api.getMethod("isShaderPackInUse");
		} catch (Throwable t) {
			timer = null;
		}
	}

	/** Checked once per tick: is Aurore Ultra (with its waves) on screen? */
	static void refresh() {
		if (!looked) lookUp();
		boolean on = false;
		if (Config.INSTANCE.waveRiding && timer != null) {
			try {
				if ((Boolean) inUse.invoke(irisApi)) {
					String name = String.valueOf(packName.invoke(null)).toLowerCase();
					on = name.contains("aurore") && name.contains("ultra");
				}
			} catch (Throwable ignored) {}
		}
		active = on;
	}

	public static boolean active() { return active; }

	/** The shader's clock (frameTimeCounter). */
	static float time() {
		if (timer != null) {
			try { return (Float) frameTime.invoke(timer); } catch (Throwable ignored) {}
		}
		return ((System.nanoTime() - START) / 1e9f) % 3600f;
	}

	private static double e(double x) { return Math.exp(Math.sin(x) - 1.0); }

	/** -0.75..1.25, mirrors swell() in the shader. */
	static double swell(Level level, double x, double z, float t) {
		double a = Wind.angle(level);
		double dx = Math.cos(a), dz = Math.sin(a);
		double d2x = dx * 0.921 - dz * 0.391, d2z = dx * 0.391 + dz * 0.921;
		double d3x = dx * 0.857 + dz * 0.515, d3z = -dx * 0.515 + dz * 0.857;
		double k = 0.8 + Wind.storm(level, 1.0f) * 0.6;
		double h = e((x * dx + z * dz) * 0.42 - t * 1.5 * k) * 0.55
				+ e((x * d2x + z * d2z) * 0.66 - t * 1.9 * k + 1.3) * 0.30
				+ e((x * d3x + z * d3z) * 1.02 - t * 2.4 * k + 4.1) * 0.15;
		return h * 2.0 - 0.75;
	}

	static double amplitude(Level level) {
		double s = Wind.storm(level, 1.0f);
		return 0.035 + (0.42 - 0.035) * Math.pow(s, 1.3);
	}

	/** How far the shader moved the water surface up or down at x, z. */
	public static double offset(Level level, double x, double z) {
		double amp = amplitude(level);
		return swell(level, x, z, time()) * amp - amp * 0.35;
	}
}
