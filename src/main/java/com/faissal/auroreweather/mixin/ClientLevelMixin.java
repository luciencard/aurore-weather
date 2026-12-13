package com.faissal.auroreweather.mixin;

import com.faissal.auroreweather.client.Motion;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ClientLevel.class)
abstract class ClientLevelMixin {
	@Inject(method = "addDestroyBlockEffect", at = @At("TAIL"))
	private void auroreWeather$debris(BlockPos pos, BlockState state, CallbackInfo ci) {
		Motion.blockBroken((ClientLevel) (Object) this, pos, state);
	}
}
