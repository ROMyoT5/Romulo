package com.example.freeenchant.client;

import com.example.freeenchant.ModMenus;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenRegistry;

public class FreeEnchantModClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
		ScreenRegistry.register(ModMenus.FREE_ENCHANT_MENU, FreeEnchantScreen::new);
	}
}
