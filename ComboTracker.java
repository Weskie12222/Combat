package com.vikingcombat.client;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.HitResult;

import com.vikingcombat.ModSounds;
import com.vikingcombat.WeaponStyle;

/** Watches every player for new swings and decides which combo animation plays. */
public final class ComboTracker {
	/** Swing again within this many ticks to continue the combo. */
	private static final int COMBO_WINDOW = 40;

	/** The animation to draw right now. {@code progress} runs from 0 to 1. */
	public record Frame(WeaponStyle style, int step, float progress) {
	}

	private static final class State {
		float lastAttack;
		WeaponStyle style;
		int step;
		long start;
	}

	private static final Map<Integer, State> STATES = new HashMap<>();
	private static long time;

	public static void tick(Minecraft client) {
		if (client.level == null) {
			STATES.clear();
			return;
		}

		time++;

		for (AbstractClientPlayer player : client.level.players()) {
			State state = STATES.computeIfAbsent(player.getId(), id -> new State());
			float attack = player.getAttackAnim(1.0F);
			boolean newSwing = attack > 0.0F && (state.lastAttack <= 0.0F || attack < state.lastAttack);
			state.lastAttack = attack;

			if (!newSwing) {
				continue;
			}

			// Mining and using blocks keep the normal animation.
			if (player == client.player && client.hitResult != null
					&& client.hitResult.getType() == HitResult.Type.BLOCK) {
				state.style = null;
				continue;
			}

			WeaponStyle style = WeaponStyle.of(player.getMainHandItem());

			if (style == WeaponStyle.NONE) {
				state.style = null;
				continue;
			}

			long since = time - state.start;

			if (state.style == style && since < 4) {
				continue; // spam clicking does not restart the swing
			}

			state.step = state.style == style && since <= COMBO_WINDOW ? (state.step + 1) % 3 : 0;
			state.style = style;
			state.start = time;

			boolean heavy = style == WeaponStyle.AXE || style == WeaponStyle.HEAVY || state.step == 2;
			float pitch = 0.92F + 0.08F * state.step + player.getRandom().nextFloat() * 0.08F;
			client.getSoundManager().play(new SwingSound(player,
					heavy ? ModSounds.SWING_HEAVY : ModSounds.SWING_LIGHT, pitch));
		}
	}

	/** Returns null when this player should be drawn the normal way. */
	public static Frame get(int entityId, ItemStack mainHand, float partialTick) {
		State state = STATES.get(entityId);

		if (state == null || state.style == null || state.style != WeaponStyle.of(mainHand)) {
			return null;
		}

		float progress = (time - state.start + partialTick) / Animations.duration(state.style);

		return progress >= 0.0F && progress < 1.0F ? new Frame(state.style, state.step, progress) : null;
	}
}
