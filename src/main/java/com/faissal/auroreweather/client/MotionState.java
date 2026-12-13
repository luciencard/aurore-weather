package com.faissal.auroreweather.client;

/** Extra data stored on each living entity's render state (added by a mixin). */
public interface MotionState {
	int aw$id();
	float aw$hurt();
	float aw$landAge();
	float aw$landImpact();
	int aw$kind();
	boolean aw$sprint();
	float aw$swing();
	float aw$death();
	void aw$set(int id, float hurt, float landAge, float landImpact, int kind, boolean sprint, float swing);
	void aw$death(float deathTime);
}
