package com.faissal.auroreweather;

import net.minecraft.core.BlockPos;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.Vec3;

/** Wind-driven currents, storm waves and wind on things in the air. Runs where the entity is simulated. */
public final class WaterPhysics {
	private WaterPhysics() {}

	public static void tick(Entity e) {
		Config c = Config.INSTANCE;
		if (c.windStrength <= 0.0) return;
		Level level = e.level();
		if (!level.dimensionType().hasSkyLight()) return;
		// only the side that moves this entity: the server for mobs and items, your game for you and your boat
		if (!e.isLocalInstanceAuthoritative() || e.isPassenger() || e.isSpectator()) return;

		BlockPos feet = BlockPos.containing(e.getX(), e.getY() + 0.1, e.getZ());
		// sheltered places (under a roof, in caves) have no wind
		if (level.getHeight(Heightmap.Types.MOTION_BLOCKING, feet.getX(), feet.getZ()) > feet.getY() + 2) return;

		double s = Wind.strength(level, 1.0f) * c.windStrength;
		double dx = Wind.dirX(level), dz = Wind.dirZ(level);
		double g = Wind.gust(level, e.getX(), e.getZ());
		boolean water = e.isInWater()
				|| (e instanceof AbstractBoat && level.getFluidState(BlockPos.containing(e.getX(), e.getY() - 0.2, e.getZ())).is(FluidTags.WATER));

		if (water) {
			boolean surface = e instanceof AbstractBoat || e instanceof ItemEntity || !e.isUnderWater();
			if (!surface) return;
			if (c.waterCurrents) {
				// the wind drags the top of the water along (gentle when calm, strong in storms)
				double a = 0.0028 * s * s * g;
				if (e instanceof Player) a *= 0.6;
				else if (e instanceof AbstractBoat) a *= 1.4;
				e.addDeltaMovement(new Vec3(dx * a, 0.0, dz * a));
			}
			if (c.stormWaves && !(e instanceof AbstractBoat) && !(e instanceof ItemEntity)) {
				double storm = Wind.storm(level, 1.0f);
				if (storm > 0.2) {
					// passing waves lift you up and push you forward, then let you down
					double ph = level.getGameTime() * 0.16 - (e.getX() * dx + e.getZ() * dz) * 0.42;
					double k = storm * Math.min(c.windStrength, 2.0);
					e.addDeltaMovement(new Vec3(dx * Math.cos(ph) * 0.006 * k, Math.sin(ph) * 0.013 * k, dz * Math.cos(ph) * 0.006 * k));
				}
			}
		} else if (c.windPush && !e.onGround()) {
			double a = 0.0;
			if (e instanceof Projectile) a = 0.0018;
			else if (e instanceof ItemEntity) a = 0.0012;
			else if (e instanceof Player p) a = p.isFallFlying() ? 0.0025 : 0.0006;
			if (a > 0.0) {
				a *= s * s * g;
				e.addDeltaMovement(new Vec3(dx * a, 0.0, dz * a));
			}
		}
	}
}
