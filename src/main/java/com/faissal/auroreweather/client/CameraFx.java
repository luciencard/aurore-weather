package com.faissal.auroreweather.client;

import com.faissal.auroreweather.Config;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;

/** Small camera moves: a dip when you land hard, a short shake when a block breaks next to you. */
public final class CameraFx {
	private CameraFx() {}

	private static float shake, dip;
	private static long shakeStart, dipStart;

	static void shake(float amount) {
		shake = Math.max(shake * decay(shakeStart, 0.25f), amount);
		shakeStart = System.nanoTime();
	}

	static void land(float impact) {
		if (impact < 0.05f) return;
		dip = 0.3f + impact;
		dipStart = System.nanoTime();
	}

	private static float decay(long start, float seconds) {
		float t = (System.nanoTime() - start) / 1e9f;
		return t > seconds ? 0f : 1f - t / seconds;
	}

	/** Applied to the camera each frame. */
	public static void apply(PoseStack pose) {
		if (!Config.INSTANCE.cameraShake) return;
		float t = (System.nanoTime() - shakeStart) / 1e9f;
		float s = shake * decay(shakeStart, 0.25f);
		if (s > 0.001f) {
			pose.rotateDegrees(Axis.XP, (float) Math.sin(t * 61) * s * 0.9f);
			pose.rotateDegrees(Axis.ZP, (float) Math.sin(t * 47 + 1.3) * s * 0.7f);
		}
		float d = (System.nanoTime() - dipStart) / 1e9f;
		if (dip > 0 && d < 0.45f) {
			// quick drop, slower recovery
			float k = d < 0.08f ? d / 0.08f : 1f - (d - 0.08f) / 0.37f;
			k = k * k * (3 - 2 * k);
			pose.rotateDegrees(Axis.XP, k * dip * 2.2f);
			pose.translate(0f, k * dip * 0.07f, 0f);
		}
	}
}
