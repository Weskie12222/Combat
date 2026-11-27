package com.vikingcombat.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.vikingcombat.WeaponStyle;
import com.vikingcombat.client.Animations;
import com.vikingcombat.client.ComboTracker;

/** First-person view: draws the combo swings in place of the normal one. */
@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {
	@Unique
	private boolean vikingcombat$pushed;

	@Shadow
	public abstract void renderItem(LivingEntity entity, ItemStack stack, ItemDisplayContext context,
			PoseStack poseStack, SubmitNodeCollector collector, int light);

	// Private in the game, so the body here is only a placeholder and never runs.
	@Shadow
	private void applyItemArmTransform(PoseStack poseStack, HumanoidArm arm, float inverseArmHeight) {
		throw new AssertionError();
	}

	@Inject(
			method = "submitArmWithItem(Lnet/minecraft/client/player/AbstractClientPlayer;FF"
					+ "Lnet/minecraft/world/InteractionHand;FLnet/minecraft/world/item/ItemStack;F"
					+ "Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;I)V",
			at = @At("HEAD"),
			cancellable = true)
	private void vikingcombat$swing(AbstractClientPlayer player, float partialTick, float xRot, InteractionHand hand,
			float attack, ItemStack stack, float inverseArmHeight, PoseStack poseStack,
			SubmitNodeCollector collector, int light, CallbackInfo ci) {
		if (hand != InteractionHand.MAIN_HAND || player.isUsingItem() || player.isScoping() || player.isInvisible()) {
			return;
		}

		ComboTracker.Frame frame = ComboTracker.get(player.getId(), stack, partialTick);

		if (frame == null) {
			return;
		}

		HumanoidArm arm = player.getMainArm();

		if (frame.style() == WeaponStyle.FISTS) {
			// Move the bare arm, then let the game draw it.
			poseStack.pushPose();
			Animations.punch(poseStack, frame, arm);
			this.vikingcombat$pushed = true;
			return;
		}

		poseStack.pushPose();
		// Ignore the "weapon lowers while recharging" dip until the swing is nearly over.
		this.applyItemArmTransform(poseStack, arm, inverseArmHeight * Animations.recovery(frame.progress()));
		Animations.weapon(poseStack, frame, arm);
		this.renderItem(player, stack, arm == HumanoidArm.RIGHT
				? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND
				: ItemDisplayContext.FIRST_PERSON_LEFT_HAND, poseStack, collector, light);
		poseStack.popPose();
		ci.cancel();
	}

	@Inject(
			method = "submitArmWithItem(Lnet/minecraft/client/player/AbstractClientPlayer;FF"
					+ "Lnet/minecraft/world/InteractionHand;FLnet/minecraft/world/item/ItemStack;F"
					+ "Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;I)V",
			at = @At("RETURN"))
	private void vikingcombat$endPunch(AbstractClientPlayer player, float partialTick, float xRot, InteractionHand hand,
			float attack, ItemStack stack, float inverseArmHeight, PoseStack poseStack,
			SubmitNodeCollector collector, int light, CallbackInfo ci) {
		if (this.vikingcombat$pushed) {
			this.vikingcombat$pushed = false;
			poseStack.popPose();
		}
	}
}
