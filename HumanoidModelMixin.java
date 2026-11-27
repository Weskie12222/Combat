package com.vikingcombat.client.mixin;

import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.renderer.entity.state.HumanoidRenderState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.vikingcombat.client.Animations;
import com.vikingcombat.client.VikingPoseHolder;

/** Applies the pose to the player model and to any armour worn on it. */
@Mixin(HumanoidModel.class)
public class HumanoidModelMixin {
	@Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/HumanoidRenderState;)V", at = @At("TAIL"))
	private void vikingcombat$applyPose(HumanoidRenderState state, CallbackInfo ci) {
		if (state instanceof VikingPoseHolder holder && holder.vikingcombat$getPose() != null) {
			Animations.apply((HumanoidModel<?>) (Object) this, holder.vikingcombat$getPose(),
					state.walkAnimationSpeed < 0.1F && !state.isCrouching);
		}
	}
}
