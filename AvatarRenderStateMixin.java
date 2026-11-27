package com.vikingcombat.client.mixin;

import net.minecraft.client.renderer.entity.state.AvatarRenderState;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

import com.vikingcombat.client.Animations;
import com.vikingcombat.client.VikingPoseHolder;

@Mixin(AvatarRenderState.class)
public class AvatarRenderStateMixin implements VikingPoseHolder {
	@Unique
	private Animations.BodyPose vikingcombat$pose;

	@Override
	public Animations.BodyPose vikingcombat$getPose() {
		return this.vikingcombat$pose;
	}

	@Override
	public void vikingcombat$setPose(Animations.BodyPose pose) {
		this.vikingcombat$pose = pose;
	}
}
