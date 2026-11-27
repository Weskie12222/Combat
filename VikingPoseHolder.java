package com.vikingcombat.client;

/** Extra data added to the player's render state by a mixin. */
public interface VikingPoseHolder {
	/** The pose to apply this frame, or null for the normal one. */
	Animations.BodyPose vikingcombat$getPose();

	void vikingcombat$setPose(Animations.BodyPose pose);
}
