package com.vikingcombat;

import java.util.function.Function;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;

import net.fabricmc.fabric.api.creativetab.v1.CreativeModeTabEvents;

public final class ModItems {
	// Numbers are: attack damage bonus, attack speed modifier (more negative = slower).
	public static final Item VIKING_SWORD = register("viking_sword", Item::new,
			new Item.Properties().sword(ToolMaterial.IRON, 3.5F, -2.4F));
	public static final Item BEARDED_AXE = register("bearded_axe",
			properties -> new AxeItem(ToolMaterial.IRON, 6.0F, -3.0F, properties), new Item.Properties());
	public static final Item DANE_AXE = register("dane_axe",
			properties -> new AxeItem(ToolMaterial.DIAMOND, 7.0F, -3.3F, properties), new Item.Properties());

	private static Item register(String name, Function<Item.Properties, Item> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, VikingCombatMod.id(name));
		Item item = factory.apply(properties.setId(key));
		return Registry.register(BuiltInRegistries.ITEM, key, item);
	}

	public static void initialize() {
		CreativeModeTabEvents.modifyOutputEvent(CreativeModeTabs.COMBAT).register(tab -> {
			tab.accept(VIKING_SWORD);
			tab.accept(BEARDED_AXE);
			tab.accept(DANE_AXE);
		});
	}
}
