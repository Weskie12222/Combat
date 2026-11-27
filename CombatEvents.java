package com.vikingcombat;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.phys.Vec3;

import net.fabricmc.fabric.api.entity.event.v1.ServerEntityCombatEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;

/**
 * Server-side rules: every third charged hit in a row is a finisher, and killing
 * a monster sends you into a short berserker rage.
 */
public final class CombatEvents {
	/** Hits must land within this many ticks of each other (20 ticks = 1 second). */
	private static final int COMBO_WINDOW = 50;
	/** How charged the attack bar must be for a hit to count. */
	private static final float MIN_CHARGE = 0.8F;

	private record Combo(int hits, long time) {
	}

	/** Player -> id of the entity they just swung at with a charged attack. */
	private static final Map<UUID, Integer> CHARGED = new HashMap<>();
	private static final Map<UUID, Combo> COMBOS = new HashMap<>();

	public static void initialize() {
		AttackEntityCallback.EVENT.register((player, level, hand, entity, hit) -> {
			if (player instanceof ServerPlayer && hand == InteractionHand.MAIN_HAND) {
				if (player.getAttackStrengthScale(0.5F) >= MIN_CHARGE) {
					CHARGED.put(player.getUUID(), entity.getId());
				} else {
					CHARGED.remove(player.getUUID());
				}
			}

			return InteractionResult.PASS; // let the normal attack happen
		});

		ServerLivingEntityEvents.AFTER_DAMAGE.register((target, source, baseDamage, damage, blocked) -> {
			if (!(source.getDirectEntity() instanceof ServerPlayer player)
					|| !(target.level() instanceof ServerLevel level)) {
				return;
			}

			Integer swungAt = CHARGED.get(player.getUUID());

			if (swungAt == null || swungAt != target.getId()) {
				return;
			}

			CHARGED.remove(player.getUUID());
			WeaponStyle style = WeaponStyle.of(player.getMainHandItem());

			if (blocked || style == WeaponStyle.NONE) {
				return;
			}

			long now = level.getGameTime();
			Combo last = COMBOS.get(player.getUUID());
			int hits = last != null && now - last.time() <= COMBO_WINDOW ? last.hits() + 1 : 1;

			if (hits < 3) {
				COMBOS.put(player.getUUID(), new Combo(hits, now));
			} else {
				COMBOS.remove(player.getUUID());
				finisher(level, player, target, style);
			}
		});

		ServerEntityCombatEvents.AFTER_KILLED_OTHER_ENTITY.register((level, killer, killed, source) -> {
			if (killer instanceof ServerPlayer player && killed instanceof Enemy) {
				// Berserker rage: 5 seconds of strength and speed.
				if (!player.hasEffect(MobEffects.STRENGTH)) {
					level.playSound(null, player.getX(), player.getY(), player.getZ(),
							ModSounds.WAR_HORN, SoundSource.PLAYERS, 0.7F, 1.0F);
				}

				player.addEffect(new MobEffectInstance(MobEffects.STRENGTH, 100, 0));
				player.addEffect(new MobEffectInstance(MobEffects.SPEED, 100, 0));
			}
		});
	}

	private static void finisher(ServerLevel level, ServerPlayer player, LivingEntity target, WeaponStyle style) {
		Vec3 away = new Vec3(target.getX() - player.getX(), 0.0, target.getZ() - player.getZ()).normalize();

		switch (style) {
			case SWORD -> {
				// Cleave: monsters standing next to the target are cut too.
				for (LivingEntity other : level.getEntitiesOfClass(LivingEntity.class,
						target.getBoundingBox().inflate(2.5, 0.5, 2.5),
						e -> e != target && e != player && e instanceof Enemy && e.isAlive())) {
					other.hurtServer(level, level.damageSources().playerAttack(player), 4.0F);
				}

				push(target, away, 0.5, 0.2);
				level.sendParticles(ParticleTypes.SWEEP_ATTACK, target.getX(), target.getY() + 1.0, target.getZ(),
						5, 1.0, 0.2, 1.0, 0.0);
			}
			case AXE -> {
				// Skull splitter: staggers the target.
				target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 40, 2));
				target.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 60, 0));
				push(target, away, 0.8, 0.25);
			}
			case HEAVY -> push(target, away, 0.9, 0.55); // launches the target
			case FISTS -> {
				target.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 30, 1));
				push(target, away, 0.6, 0.2);
			}
			default -> {
			}
		}

		level.sendParticles(ParticleTypes.CRIT, target.getX(), target.getY() + 1.0, target.getZ(),
				25, 0.3, 0.4, 0.3, 0.4);
		level.playSound(null, target.getX(), target.getY(), target.getZ(),
				ModSounds.FINISHER, SoundSource.PLAYERS, 1.0F, 1.0F);
	}

	private static void push(LivingEntity target, Vec3 away, double strength, double lift) {
		target.push(away.x * strength, lift, away.z * strength);
		target.hurtMarked = true; // send the new velocity to clients
	}
}
