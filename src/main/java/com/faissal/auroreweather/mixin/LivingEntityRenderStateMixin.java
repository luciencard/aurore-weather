package com.faissal.auroreweather.mixin;

import com.faissal.auroreweather.client.MotionState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(LivingEntityRenderState.class)
abstract class LivingEntityRenderStateMixin implements MotionState {
	@Unique private int aw$id;
	@Unique private float aw$hurt, aw$landAge = 99f, aw$landImpact, aw$swing, aw$death;
	@Unique private int aw$kind;
	@Unique private boolean aw$sprint;

	@Override public int aw$id() { return aw$id; }
	@Override public float aw$hurt() { return aw$hurt; }
	@Override public float aw$landAge() { return aw$landAge; }
	@Override public float aw$landImpact() { return aw$landImpact; }
	@Override public int aw$kind() { return aw$kind; }
	@Override public boolean aw$sprint() { return aw$sprint; }
	@Override public float aw$swing() { return aw$swing; }
	@Override public float aw$death() { return aw$death; }
	@Override public void aw$death(float d) { aw$death = d; }

	@Override
	public void aw$set(int id, float hurt, float landAge, float landImpact, int kind, boolean sprint, float swing) {
		aw$id = id; aw$hurt = hurt; aw$landAge = landAge; aw$landImpact = landImpact; aw$kind = kind; aw$sprint = sprint; aw$swing = swing;
	}
}
