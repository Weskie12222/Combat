package com.vikingcombat;

import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** Which fighting style an item uses. Works with other mods' weapons through item tags. */
public enum WeaponStyle {
	SWORD,
	AXE,
	/** Maces, pickaxes, shovels and hoes. */
	HEAVY,
	FISTS,
	/** Everything else keeps the normal Minecraft animation (including spears and bows). */
	NONE;

	public static WeaponStyle of(ItemStack stack) {
		if (stack.isEmpty()) {
			return FISTS;
		}

		if (stack.is(ItemTags.SWORDS)) {
			return SWORD;
		}

		if (stack.is(ItemTags.AXES)) {
			return AXE;
		}

		if (stack.is(Items.MACE) || stack.is(ItemTags.PICKAXES) || stack.is(ItemTags.SHOVELS) || stack.is(ItemTags.HOES)) {
			return HEAVY;
		}

		return NONE;
	}
}
