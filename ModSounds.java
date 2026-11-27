package com.vikingcombat;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public final class ModSounds {
	public static final SoundEvent SWING_LIGHT = register("swing_light");
	public static final SoundEvent SWING_HEAVY = register("swing_heavy");
	public static final SoundEvent FINISHER = register("finisher");
	public static final SoundEvent WAR_HORN = register("war_horn");

	private static SoundEvent register(String name) {
		Identifier id = VikingCombatMod.id(name);
		return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
	}

	/** Calling this loads the class, which registers the sounds. */
	public static void initialize() {
	}
}
