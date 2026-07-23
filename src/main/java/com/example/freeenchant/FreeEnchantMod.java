package com.example.freeenchant;

import com.example.freeenchant.network.ApplyEnchantmentPayload;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;

public class FreeEnchantMod implements ModInitializer {
	public static final String MOD_ID = "free-enchant";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	// Highest level we allow picking from the UI. Vanilla enchantments cap
	// out around 5, but bump this if you want to allow "extended" levels
	// (e.g. Sharpness X, Efficiency X).
	public static final int MAX_PICKABLE_LEVEL = 10;

	@Override
	public void onInitialize() {
		LOGGER.info("[Free Enchant] Initializing - the enchanting table is now free and deterministic.");

		ModMenus.register();

		PayloadTypeRegistry.playC2S().register(ApplyEnchantmentPayload.TYPE, ApplyEnchantmentPayload.CODEC);

		ServerPlayNetworking.registerGlobalReceiver(ApplyEnchantmentPayload.TYPE, (payload, context) -> {
			Player player = context.player();
			context.server().execute(() -> {
				AbstractContainerMenu menu = player.containerMenu;
				if (!(menu instanceof FreeEnchantMenu freeMenu)) {
					return;
				}

				ItemStack target = freeMenu.getTargetStack();
				if (target.isEmpty()) {
					return;
				}

				ResourceLocation id = ResourceLocation.tryParse(payload.enchantmentId());
				if (id == null) {
					return;
				}

				Optional<Holder.Reference<Enchantment>> holder =
						BuiltInRegistries.ENCHANTMENT.get(id);
				if (holder.isEmpty()) {
					return;
				}

				int level = Math.max(1, Math.min(payload.level(), MAX_PICKABLE_LEVEL));

				EnchantmentHelper.updateEnchantments(target, mutable ->
						mutable.set(holder.get(), level));
			});
		});
	}
}
