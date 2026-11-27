package com.vikingcombat.client.mixin;

import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.HumanoidArm;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.vikingcombat.client.Animations;
import com.vikingcombat.client.ComboTracker;
import com.vikingcombat.client.VikingPoseHolder;

/** Works out each player's pose while the game collects what to draw. */
@Mixin(AvatarRenderer.class)
public class AvatarRendererMixin {
	@Inject(
			method = "extractRenderState(Lnet/minecraft/world/entity/Avatar;"
					+ "Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;F)V",
			at = @At("TAIL"))
	private void vikingcombat$extractPose(Avatar avatar, AvatarRenderState state, float partialTick, CallbackInfo ci) {
		ComboTracker.Frame frame = ComboTracker.get(avatar.getId(), avatar.getMainHandItem(), partialTick);
		Animations.BodyPose pose = frame == null ? null
				: Animations.body(frame, avatar.getMainArm() == HumanoidArm.LEFT);
		((VikingPoseHolder) state).vikingcombat$setPose(pose);
	}
}
