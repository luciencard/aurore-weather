package com.faissal.auroreweather.client;

import com.faissal.auroreweather.Config;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Pose;

import java.util.HashMap;
import java.util.Map;

/** Livelier animations for players and mobs, added on top of Minecraft's own. */
public final class Animator {
	private Animator() {}

	public static final int OTHER = 0, ZOMBIE = 1;
	private static final float PI = (float) Math.PI;
	private static final Map<EntityType<?>, Integer> KINDS = new HashMap<>();

	static int kind(EntityType<?> type) {
		return KINDS.computeIfAbsent(type, t -> {
			String n = BuiltInRegistries.ENTITY_TYPE.getKey(t).getPath();
			return n.contains("zombie") || n.equals("husk") || n.equals("drowned") || n.contains("frostbite") ? ZOMBIE : OTHER;
		});
	}

	/** Called while the render state is filled in (once per frame per entity). */
	public static void extract(LivingEntity e, LivingEntityRenderState s, float partial) {
		MotionState m = (MotionState) s;
		float hurt = e.hurtTime > 0 ? Math.max(0f, (e.hurtTime - partial) / Math.max(1, e.hurtDuration)) : 0f;
		Motion.Track t = Motion.track(e.getId());
		float landAge = t == null ? 99f : Motion.now - t.landTick + partial;
		float swing = e.getSwingAnimation(partial);
		m.aw$set(e.getId(), hurt, landAge, t == null ? 0f : t.landImpact, kind(e.getType()), e.isSprinting(), swing);
	}

	private static float clamp01(float v) { return Math.max(0f, Math.min(1f, v)); }

	// ------------------------------------------------------------------ whole-body moves

	/** Called at the start of setupRotations: takes over the death fall. Returns the death time to hide. */
	public static boolean takeOverDeath(LivingEntityRenderState s, float flipDegrees) {
		if (!Config.INSTANCE.deathAnimations || s.deathTime <= 0f || flipDegrees != 90f || s.hasPose(Pose.SLEEPING)) return false;
		((MotionState) s).aw$death(s.deathTime);
		s.deathTime = 0f;
		return true;
	}

	/** Called at the end of setupRotations, after the body has been turned to face its direction. */
	public static void body(LivingEntityRenderState s, PoseStack pose, boolean deathTakenOver) {
		MotionState m = (MotionState) s;
		Config c = Config.INSTANCE;
		if (deathTakenOver) {
			float d = m.aw$death();
			s.deathTime = d; // give it back for the red flash
			deathFall(m.aw$id(), d, s.boundingBoxHeight, pose);
			return;
		}
		if (s.deathTime > 0f || s.hasPose(Pose.SLEEPING) || s.hasPose(Pose.SWIMMING) || s.hasPose(Pose.FALL_FLYING)) return;

		float walk = clamp01(s.walkAnimationSpeed);
		float pos = s.walkAnimationPos;
		boolean zombie = c.zombieWalk && m.aw$kind() == ZOMBIE;
		boolean humanoid = s instanceof HumanoidRenderState;

		if (c.animations && humanoid) {
			HumanoidRenderState h = (HumanoidRenderState) s;
			if (!h.isPassenger && !h.isCrouching) {
				// side-to-side sway of the hips and a small bounce at each step
				float roll = zombie ? (float) Math.sin(pos * 0.3331f) * 5.5f : (float) Math.sin(pos * 0.6662f) * 1.6f;
				pose.translate(0f, Math.abs((float) Math.cos(pos * 0.6662f)) * 0.05f * walk, 0f);
				pose.rotateDegrees(Axis.ZP, roll * walk);
				// leaning into a sprint, and into a punch
				float lean = (m.aw$sprint() ? 9f * walk : 0f) + (float) Math.sin(Math.sqrt(m.aw$swing()) * PI) * 6f;
				if (zombie) lean += 4f;
				pose.rotateDegrees(Axis.XP, -lean);
			}
		}

		// flinch back when hit
		if (c.hurtFlinch && m.aw$hurt() > 0f) {
			float k = m.aw$hurt();
			k = k * k;
			pose.rotateDegrees(Axis.XP, k * 13f);
			pose.rotateDegrees(Axis.ZP, k * ((m.aw$id() & 1) == 0 ? 5f : -5f));
		}

		// squash on landing
		if (c.landingEffects && m.aw$landAge() < 6f) {
			float q = m.aw$landImpact() * (1f - m.aw$landAge() / 6f);
			q = q * q * 0.9f;
			pose.scale(1f + q * 0.1f, 1f - q * 0.18f, 1f + q * 0.1f);
		}
	}

	/** Falls forward, backward or to one side (picked per entity), with a little bounce on the ground. */
	private static void deathFall(int id, float deathTime, float height, PoseStack pose) {
		float p = clamp01(deathTime / 11f);
		// knees buckle first, then the body drops, faster and faster
		float buckle = clamp01(deathTime / 3f);
		float e = p < 0.78f ? (p / 0.78f) * (p / 0.78f) : 1f - 0.07f * (float) Math.sin((p - 0.78f) / 0.22f * PI);
		float angle = 88f * e;
		pose.translate(0f, -0.08f * height * buckle * (1f - e), 0f);
		switch (Math.floorMod(id * 31, 4)) {
			case 0 -> pose.rotateDegrees(Axis.XP, -angle); // face down
			case 1 -> pose.rotateDegrees(Axis.XP, angle);  // on the back
			case 2 -> pose.rotateDegrees(Axis.ZP, angle);
			default -> pose.rotateDegrees(Axis.ZP, -angle);
		}
	}

	// ------------------------------------------------------------------ limbs

	/** Called right after Minecraft has posed the model's arms, legs and head. */
	public static void limbs(EntityModel<?> model, LivingEntityRenderState s) {
		Config c = Config.INSTANCE;
		MotionState m = (MotionState) s;
		float walk = clamp01(s.walkAnimationSpeed);
		float pos = s.walkAnimationPos;
		float age = s.ageInTicks;
		float ph = (m.aw$id() % 97) * 1.37f;

		if (s.deathTime > 0f) {
			if (c.deathAnimations && model instanceof HumanoidModel<?> h) {
				// limbs go limp as the body falls
				float k = clamp01(s.deathTime / 8f);
				h.rightArm.xRot += (-0.3f - h.rightArm.xRot) * k;
				h.leftArm.xRot += (-0.15f - h.leftArm.xRot) * k;
				h.rightArm.zRot += (0.45f - h.rightArm.zRot) * k;
				h.leftArm.zRot += (-0.6f - h.leftArm.zRot) * k;
				h.rightLeg.xRot += (0.15f - h.rightLeg.xRot) * k;
				h.leftLeg.xRot += (-0.2f - h.leftLeg.xRot) * k;
				h.head.xRot += (0.4f - h.head.xRot) * k;
			}
			return;
		}
		if (!c.animations) return;

		if (model instanceof HumanoidModel<?> h && s instanceof HumanoidRenderState hs) {
			if (hs.isVisuallySwimming || hs.isFallFlying || hs.isPassenger || hs.isUsingItem) return;
			if (c.zombieWalk && m.aw$kind() == ZOMBIE) zombie(h, walk, pos, age, ph);
			else humanoid(h, hs, walk, pos, age, ph, m);
			return;
		}

		// animals and other mobs: head nods with each step, and looks around when standing still
		ModelPart root = model.root();
		if (root.hasChild("head")) {
			ModelPart head = root.getChild("head");
			head.xRot += (float) Math.sin(pos * 0.6662f * 2f) * 0.09f * walk;
			head.yRot += (float) Math.sin(age * 0.035f + ph) * 0.16f * (1f - walk);
			head.zRot += (float) Math.sin(age * 0.05f + ph * 2f) * 0.05f * (1f - walk);
		}
	}

	private static void humanoid(HumanoidModel<?> h, HumanoidRenderState s, float walk, float pos, float age, float ph, MotionState m) {
		float sway = (float) Math.sin(pos * 0.6662f) * walk;
		// shoulders turn against the hips
		h.body.yRot += sway * 0.13f;
		h.head.yRot -= sway * 0.07f;
		// arms hang a bit away from the body, more when running
		h.rightArm.zRot += 0.035f + 0.06f * walk;
		h.leftArm.zRot -= 0.035f + 0.06f * walk;
		// a stronger punch: shoulders twist with the swing
		float swing = m.aw$swing();
		if (swing > 0f) {
			float k = (float) Math.sin(Math.sqrt(swing) * Math.PI);
			h.body.yRot *= 1.6f;
			h.head.yRot -= h.body.yRot * 0.3f;
			h.rightArm.xRot -= k * 0.25f;
		}
		// breathing
		float breath = (float) Math.sin(age * 0.08f + ph) * 0.02f * (1f - walk);
		h.rightArm.zRot += breath;
		h.leftArm.zRot -= breath;
	}

	private static void zombie(HumanoidModel<?> h, float walk, float pos, float age, float ph) {
		// arms held out in front, drooping and swaying out of step with each other
		float droopR = (float) Math.sin(age * 0.07f + ph) * 0.13f;
		float droopL = (float) Math.sin(age * 0.06f + ph + 2.1f) * 0.13f;
		float step = (float) Math.sin(pos * 0.6662f) * 0.22f * walk;
		h.rightArm.xRot = -1.42f + droopR + step;
		h.leftArm.xRot = -1.30f + droopL - step;
		h.rightArm.yRot = -0.12f + (float) Math.sin(age * 0.045f + ph) * 0.06f;
		h.leftArm.yRot = 0.14f;
		h.rightArm.zRot = 0.05f;
		h.leftArm.zRot = -0.12f + droopL * 0.4f;
		// head tilted to one side, lolling
		h.head.zRot += 0.2f + (float) Math.sin(age * 0.025f + ph) * 0.14f + (float) Math.sin(pos * 0.3331f) * 0.12f * walk;
		h.head.xRot += 0.18f;
		// hunched, swaying body
		h.body.xRot += 0.1f;
		h.body.zRot += (float) Math.sin(pos * 0.3331f) * 0.1f * walk;
		// one stiff leg that drags
		h.rightLeg.xRot *= 0.5f;
		h.rightLeg.zRot += 0.07f;
		h.leftLeg.xRot *= 1.15f;
		h.leftLeg.zRot -= 0.03f;
	}
}
