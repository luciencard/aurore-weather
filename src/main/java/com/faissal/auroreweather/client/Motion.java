package com.faissal.auroreweather.client;

import com.faissal.auroreweather.Config;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.HashMap;
import java.util.Map;

/**
 * Follows the players and mobs around you: footsteps that kick up sand, snow and dirt, dust when
 * landing, a thud when a dying mob hits the ground, debris when a block breaks.
 * Also keeps what the animations need (when each one landed, how hard).
 */
public final class Motion {
	private Motion() {}

	/** What we remember about one entity. */
	public static final class Track {
		double stepDist;
		boolean wasOnGround = true;
		double lastVy;
		public int landTick = -100;
		public float landImpact;
		int seen;
	}

	private static final Int2ObjectMap<Track> TRACKS = new Int2ObjectOpenHashMap<>();
	private static final RandomSource R = RandomSource.create();
	private static ClientLevel lastLevel;
	public static int now;

	public static Track track(int id) { return TRACKS.get(id); }

	/** Ground kinds: 0 hard (stone, wood...), 1 soft (dirt, grass...), 2 sand/gravel, 3 snow. */
	private static final Map<Block, Integer> KINDS = new HashMap<>();

	static int kind(BlockState state) {
		return KINDS.computeIfAbsent(state.getBlock(), b -> {
			String n = BuiltInRegistries.BLOCK.getKey(b).getPath();
			if (n.contains("snow")) return 3;
			if (n.contains("sand") || n.contains("gravel") || n.equals("soul_soil")) return 2;
			if (n.contains("dirt") || n.contains("grass_block") || n.contains("mud") || n.contains("podzol")
					|| n.contains("mycelium") || n.equals("clay") || n.contains("farmland") || n.contains("path")
					|| n.contains("moss") || n.contains("nylium")) return 1;
			return 0;
		});
	}

	static void tick(Minecraft mc, ClientLevel level) {
		if (level != lastLevel) { TRACKS.clear(); lastLevel = level; }
		now++;
		Config c = Config.INSTANCE;
		Entity cam = mc.getCameraEntity() != null ? mc.getCameraEntity() : mc.player;
		boolean raining = level.isRaining();

		for (Entity e : level.entitiesForRendering()) {
			if (!(e instanceof LivingEntity le) || e.distanceToSqr(cam) > 48 * 48) continue;
			Track t = TRACKS.computeIfAbsent(e.getId(), k -> new Track());
			t.seen = now;
			double dx = e.getX() - e.xo, dz = e.getZ() - e.zo, vy = e.getY() - e.yo;
			double hs = Math.sqrt(dx * dx + dz * dz);
			boolean ground = e.onGround();

			// landing after a jump or a fall
			if (ground && !t.wasOnGround && t.lastVy < -0.3 && !e.isSpectator()) {
				float impact = (float) Math.clamp((-t.lastVy - 0.3) / 0.9, 0.0, 1.0);
				t.landTick = now;
				t.landImpact = 0.25f + impact * 0.75f;
				if (c.landingEffects) landingDust(level, e, impact);
				if (e == mc.player && c.cameraShake) CameraFx.land(impact);
			}

			// footsteps
			if (c.footstepEffects && ground && hs > 0.02 && !e.isSpectator() && !le.isInWater() && le.deathTime == 0) {
				t.stepDist += hs;
				double stride = Math.max(0.55, e.getBbWidth() * 1.6);
				if (t.stepDist > stride) {
					t.stepDist = 0;
					step(level, e, hs, dx / hs, dz / hs, raining);
				}
			}

			// the body hits the ground when dying
			if (c.deathAnimations && le.deathTime == 9) bodyThud(level, e);

			t.wasOnGround = ground;
			t.lastVy = vy;
		}
		if (now % 100 == 0) TRACKS.int2ObjectEntrySet().removeIf(en -> now - en.getValue().seen > 100);
	}

	private static BlockState under(ClientLevel level, Entity e) {
		BlockState s = level.getBlockState(BlockPos.containing(e.getX(), e.getY() - 0.2, e.getZ()));
		return s;
	}

	private static void step(ClientLevel level, Entity e, double speed, double fx, double fz, boolean raining) {
		BlockState s = under(level, e);
		if (s.isAir()) return;
		int k = kind(s);
		double x = e.getX(), y = e.getY() + 0.05, z = e.getZ();
		double size = Math.max(0.5, e.getBbWidth());
		BlockParticleOption bits = new BlockParticleOption(ParticleTypes.BLOCK, s);
		int n = switch (k) { case 3 -> 6; case 2 -> 5; case 1 -> 3; default -> speed > 0.2 ? 1 : 0; };
		n = (int) Math.round(n * (0.6 + speed * 2.5) * size);
		for (int i = 0; i < n; i++) {
			// kicked backwards and up, like real sand or snow behind a foot
			level.addParticle(bits, x + (R.nextDouble() - 0.5) * size * 0.6, y, z + (R.nextDouble() - 0.5) * size * 0.6,
					-fx * speed * 0.8 + (R.nextDouble() - 0.5) * 0.06, 0.06 + R.nextDouble() * 0.1 * (k >= 2 ? 1.6 : 1.0),
					-fz * speed * 0.8 + (R.nextDouble() - 0.5) * 0.06);
		}
		if (k == 2 && speed > 0.12) {
			int col = s.getMapColor(level, BlockPos.containing(x, y - 0.3, z)).col;
			for (int i = 0; i < 2; i++)
				level.addParticle(new DustParticleOptions(col, 1.4f), x + (R.nextDouble() - 0.5) * 0.4, y + 0.1, z + (R.nextDouble() - 0.5) * 0.4,
						-fx * 0.05, 0.02, -fz * 0.05);
		}
		if (k == 3) {
			for (int i = 0; i < 3; i++)
				level.addParticle(ParticleTypes.SNOWFLAKE, x + (R.nextDouble() - 0.5) * 0.5, y + 0.1, z + (R.nextDouble() - 0.5) * 0.5,
						-fx * 0.05, 0.05 + R.nextDouble() * 0.05, -fz * 0.05);
		}
		// splashing through puddles on wet ground in the rain
		if (raining && k <= 1 && level.getHeight(Heightmap.Types.MOTION_BLOCKING, (int) Math.floor(x), (int) Math.floor(z)) <= y + 0.5
				&& level.getBiome(BlockPos.containing(x, y, z)).value().hasPrecipitation()) {
			for (int i = 0; i < 4; i++)
				level.addParticle(ParticleTypes.SPLASH, x + (R.nextDouble() - 0.5) * 0.5, y + 0.02, z + (R.nextDouble() - 0.5) * 0.5,
						(R.nextDouble() - 0.5) * 0.1, 0.15, (R.nextDouble() - 0.5) * 0.1);
		}
	}

	private static void ring(ClientLevel level, Entity e, BlockState s, int n, double speed, double up) {
		BlockParticleOption bits = new BlockParticleOption(ParticleTypes.BLOCK, s);
		double r = Math.max(0.3, e.getBbWidth() * 0.6);
		for (int i = 0; i < n; i++) {
			double a = i * (Math.PI * 2 / n) + R.nextDouble() * 0.4;
			double cx = Math.cos(a), cz = Math.sin(a);
			level.addParticle(bits, e.getX() + cx * r, e.getY() + 0.05, e.getZ() + cz * r,
					cx * speed * (0.7 + R.nextDouble() * 0.6), up * (0.5 + R.nextDouble()), cz * speed * (0.7 + R.nextDouble() * 0.6));
		}
	}

	private static void landingDust(ClientLevel level, Entity e, float impact) {
		BlockState s = under(level, e);
		if (s.isAir()) return;
		int k = kind(s);
		int n = (int) ((k > 0 ? 8 : 4) + impact * 22 * Math.max(0.6, e.getBbWidth()));
		ring(level, e, s, n, 0.08 + impact * 0.2, 0.05 + impact * 0.12);
		if (impact > 0.35) {
			for (int i = 0; i < 3 + impact * 5; i++)
				level.addParticle(ParticleTypes.POOF, e.getX() + (R.nextDouble() - 0.5), e.getY() + 0.1, e.getZ() + (R.nextDouble() - 0.5),
						(R.nextDouble() - 0.5) * 0.08, 0.01, (R.nextDouble() - 0.5) * 0.08);
		}
	}

	private static void bodyThud(ClientLevel level, Entity e) {
		BlockState s = under(level, e);
		if (s.isAir()) return;
		ring(level, e, s, (int) (8 + 10 * Math.min(2.0, e.getBbHeight())), 0.12, 0.08);
	}

	/** Called when a block breaks: chunks fly out, a puff of dust, and a small shake if it was close. */
	public static void blockBroken(ClientLevel level, BlockPos pos, BlockState state) {
		if (!Config.INSTANCE.breakEffects || state.isAir()) return;
		BlockParticleOption bits = new BlockParticleOption(ParticleTypes.BLOCK, state);
		double x = pos.getX() + 0.5, y = pos.getY() + 0.5, z = pos.getZ() + 0.5;
		for (int i = 0; i < 14; i++) {
			double vx = (R.nextDouble() - 0.5), vz = (R.nextDouble() - 0.5);
			level.addParticle(bits, x + vx * 0.6, y + (R.nextDouble() - 0.3) * 0.6, z + vz * 0.6,
					vx * 0.35, 0.12 + R.nextDouble() * 0.25, vz * 0.35);
		}
		int col = state.getMapColor(level, pos).col;
		if (col != 0) {
			for (int i = 0; i < 6; i++)
				level.addParticle(new DustParticleOptions(col, 2.2f), x + (R.nextDouble() - 0.5) * 0.9, y + (R.nextDouble() - 0.5) * 0.9,
						z + (R.nextDouble() - 0.5) * 0.9, (R.nextDouble() - 0.5) * 0.05, 0.03, (R.nextDouble() - 0.5) * 0.05);
		}
		Minecraft mc = Minecraft.getInstance();
		if (mc.player != null && Config.INSTANCE.cameraShake && mc.player.distanceToSqr(x, y, z) < 5 * 5) CameraFx.shake(0.35f);
	}
}
