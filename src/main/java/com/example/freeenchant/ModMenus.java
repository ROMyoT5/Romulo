package com.example.freeenchant;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.MenuType;

public class ModMenus {
	public static MenuType<FreeEnchantMenu> FREE_ENCHANT_MENU;

	public static void register() {
		FREE_ENCHANT_MENU = Registry.register(
				BuiltInRegistries.MENU,
				ResourceLocation.fromNamespaceAndPath(FreeEnchantMod.MOD_ID, "free_enchant"),
				new MenuType<>(FreeEnchantMenu::new, FeatureFlags.VANILLA_SET)
		);
	}
}
