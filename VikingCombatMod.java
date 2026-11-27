package com.vikingcombat;

import net.minecraft.resources.Identifier;

import net.fabricmc.api.ModInitializer;

public class VikingCombatMod implements ModInitializer {
	public static final String MOD_ID = "vikingcombat";

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}

	@Override
	public void onInitialize() {
		ModSounds.initialize();
		ModItems.initialize();
		CombatEvents.initialize();
	}
}
