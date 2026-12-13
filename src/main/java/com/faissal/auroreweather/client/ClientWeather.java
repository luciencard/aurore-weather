package com.faissal.auroreweather.client;

import com.faissal.auroreweather.Config;
import com.faissal.auroreweather.Wind;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.entity.state.BoatRenderState;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ColorParticleOption;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.FluidTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/** Everything you see and hear: wind sound, spray, leaves, far-away lightning, boats on the waves. */
public final class ClientWeather {
	private ClientWeather() {}

	static float windVolume = 0f, windPitch = 1f;
	private static WindSound windSound;
	private static int nextBoltId = -1_000_000;
	/** How many far-away bolts and cloud flashes were made (shown by the test helper). */
	public static int distantBolts, cloudFlashes;
	private static final RandomSource RANDOM = RandomSource.create();

	public static void tick() {
		Minecraft mc = Minecraft.getInstance();
		ClientLevel level = mc.level;
		LocalPlayer player = mc.player;
		if (level == null || player == null || mc.isPaused()) return;
		Waves.refresh();
		Motion.tick(mc, level);
		Config c = Config.INSTANCE;
		boolean sky = level.dimensionType().hasSkyLight();

		double s = Wind.strength(level, 1.0f) * c.windStrength;
		double storm = Wind.storm(level, 1.0f);
		double dx = Wind.dirX(level), dz = Wind.dirZ(level);
		double gust = Wind.gust(level, player.getX(), player.getZ());

		// ----- wind sound -----
		BlockPos eye = BlockPos.containing(player.getEyePosition());
		float open = sky ? level.getBrightness(LightLayer.SKY, eye) / 15f : 0f;
		open *= open;
		if (player.isUnderWater()) open = 0f;
		windVolume = c.windSound ? (float) Math.clamp(open * (0.05 + 0.8 * Math.pow(storm, 1.2) * gust) * Math.min(c.windStrength, 1.5), 0.0, 1.0) : 0f;
		windPitch = (float) (0.8 + 0.35 * storm + 0.15 * (gust - 1.0));
		if (c.windSound && (windSound == null || windSound.isStopped() || !mc.getSoundManager().isActive(windSound))) {
			windSound = new WindSound();
			mc.getSoundManager().play(windSound);
		}

		if (!sky) return;

		// ----- far-away lightning and flashes in the clouds -----
		float thunder = level.getThunderLevel(1.0f);
		if (c.distantLightning && thunder > 0.3f && RANDOM.nextInt(140) == 0) {
			Vec3 cam = mc.gameRenderer.mainCamera().position();
			double ang = RANDOM.nextDouble() * Math.PI * 2;
			double maxDist = Math.max(96, mc.options.getEffectiveRenderDistance() * 16 - 24);
			if (RANDOM.nextFloat() < 0.55f) {
				double d = 80 + RANDOM.nextDouble() * (Math.min(360, maxDist) - 80);
				int x = Mth.floor(cam.x + Math.cos(ang) * d), z = Mth.floor(cam.z + Math.sin(ang) * d);
				int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING, x, z);
				if (y <= level.getMinY() + 1) y = level.getSeaLevel();
				LightningBolt bolt = new LightningBolt(EntityTypes.LIGHTNING_BOLT, level);
				bolt.setVisualOnly(true);
				bolt.setPos(x + 0.5, y, z + 0.5);
				bolt.setId(nextBoltId--);
				level.addEntity(bolt);
				distantBolts++;
			} else {
				double d = 300 + RANDOM.nextDouble() * 1100;
				level.setSkyFlashTime(2 + RANDOM.nextInt(2));
				cloudFlashes++;
				Thunder.cloudRumble(cam.x + Math.cos(ang) * d, cam.y + 120, cam.z + Math.sin(ang) * d);
			}
		}

		// ----- spray blown off the wave crests -----
		if (c.seaSpray && storm > 0.35) {
			int tries = (int) (storm * 10);
			for (int i = 0; i < tries; i++) {
				double x = player.getX() + (RANDOM.nextDouble() - 0.5) * 40, z = player.getZ() + (RANDOM.nextDouble() - 0.5) * 40;
				int bx = Mth.floor(x), bz = Mth.floor(z);
				int top = level.getHeight(Heightmap.Types.MOTION_BLOCKING, bx, bz) - 1;
				BlockPos p = new BlockPos(bx, top, bz);
				if (!level.getFluidState(p).is(FluidTags.WATER)) continue;
				double y = top + 0.9;
				if (Waves.active()) {
					if (Waves.swell(level, x, z, Waves.time()) < 0.75) continue; // only on the crests
					y += Waves.offset(level, x, y, z, player.getX(), player.getZ());
				} else if (RANDOM.nextFloat() > 0.3f) continue;
				double v = 0.12 + 0.2 * storm * gust;
				level.addParticle(ParticleTypes.SPLASH, x, y, z, dx * v, 0.08 + RANDOM.nextDouble() * 0.1, dz * v);
				if (RANDOM.nextFloat() < 0.25f * storm) level.addParticle(ParticleTypes.CLOUD, x, y + 0.2, z, dx * v * 0.8, 0.02, dz * v * 0.8);
			}
		}

		// ----- leaves torn off the trees -----
		if (c.blowingLeaves && s > 0.6 && open > 0.2f) {
			int tries = (int) ((s - 0.5) * 14);
			for (int i = 0; i < tries; i++) {
				BlockPos p = BlockPos.containing(player.getX() + (RANDOM.nextDouble() - 0.5) * 32, player.getY() + RANDOM.nextInt(16) - 4, player.getZ() + (RANDOM.nextDouble() - 0.5) * 32);
				BlockState state = level.getBlockState(p);
				if (!state.is(BlockTags.LEAVES) || !level.getBlockState(p.below()).isAir()) continue;
				ParticleOptions leaf;
				if (state.is(Blocks.CHERRY_LEAVES)) leaf = ParticleTypes.CHERRY_LEAVES;
				else if (state.is(Blocks.PALE_OAK_LEAVES)) leaf = ParticleTypes.PALE_OAK_LEAVES;
				else {
					var tint = mc.getBlockColors().getTintSource(state, 0);
					int col = tint == null ? 0x5D8A2F : tint.colorAsTerrainParticle(state, level, p);
					leaf = ColorParticleOption.create(ParticleTypes.TINTED_LEAVES, col);
				}
				double v = 0.15 * s * gust;
				level.addParticle(leaf, p.getX() + RANDOM.nextDouble(), p.getY() - 0.05, p.getZ() + RANDOM.nextDouble(), dx * v, -0.02, dz * v);
			}
		}
	}

	/** Boats, floating items and swimmers ride the shader's waves (only what you see changes). */
	public static void rideWaves(Entity entity, EntityRenderState state, float partialTick) {
		if (!Waves.active()) return;
		Entity target = entity.getVehicle() instanceof AbstractBoat boat ? boat : entity;
		ClientLevel level = Minecraft.getInstance().level;
		if (level == null) return;
		double x = target.getX(partialTick), y = target.getY(partialTick), z = target.getZ(partialTick);
		boolean surface;
		if (target instanceof AbstractBoat) {
			surface = level.getFluidState(BlockPos.containing(x, y - 0.3, z)).is(FluidTags.WATER)
					&& !level.getFluidState(BlockPos.containing(x, y + 0.7, z)).is(FluidTags.WATER);
		} else if (target instanceof ItemEntity) {
			surface = target.isInWater() && !level.getFluidState(BlockPos.containing(x, y + 0.6, z)).is(FluidTags.WATER);
		} else {
			surface = target.isInWater() && !target.isUnderWater();
		}
		if (!surface) return;
		Entity me = Minecraft.getInstance().player;
		double cx = me != null ? me.getX() : x, cz = me != null ? me.getZ() : z;
		state.y += Waves.offset(level, x, y, z, cx, cz);
		if (state instanceof BoatRenderState b && b.bubbleAngle == 0f) {
			// the boat tilts with the slope of the wave
			double a = Wind.angle(level);
			double ax = Math.cos(a), az = Math.sin(a);
			double slope = Waves.offset(level, x + ax, y, z + az, cx, cz) - Waves.offset(level, x - ax, y, z - az, cx, cz);
			b.bubbleAngle = (float) Math.clamp(Math.toDegrees(Math.atan(slope / 2.0)) * 0.9, -16.0, 16.0);
		}
	}
}
