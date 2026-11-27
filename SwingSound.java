package com.vikingcombat.client;

import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;

/** A one-shot weapon whoosh that follows the player. */
public class SwingSound extends AbstractTickableSoundInstance {
	private final Entity source;
	private int age;

	public SwingSound(Entity source, SoundEvent sound, float pitch) {
		super(sound, SoundSource.PLAYERS, SoundInstance.createUnseededRandom());
		this.source = source;
		this.volume = 0.7F;
		this.pitch = pitch;
		this.x = source.getX();
		this.y = source.getY() + 1.0;
		this.z = source.getZ();
	}

	@Override
	public void tick() {
		if (this.source.isRemoved() || ++this.age > 30) {
			this.stop();
			return;
		}

		this.x = this.source.getX();
		this.y = this.source.getY() + 1.0;
		this.z = this.source.getZ();
	}
}
