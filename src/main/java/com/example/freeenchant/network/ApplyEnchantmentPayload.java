package com.example.freeenchant.network;

import com.example.freeenchant.FreeEnchantMod;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Sent client -> server when the player clicks "Apply" in the Free Enchant
 * screen. enchantmentId is the string form of the enchantment's registry id
 * (e.g. "minecraft:sharpness"), level is the level to apply.
 */
public record ApplyEnchantmentPayload(String enchantmentId, int level) implements CustomPacketPayload {

	public static final CustomPacketPayload.Type<ApplyEnchantmentPayload> TYPE =
			new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(FreeEnchantMod.MOD_ID, "apply_enchantment"));

	public static final StreamCodec<net.minecraft.network.FriendlyByteBuf, ApplyEnchantmentPayload> CODEC =
			StreamCodec.composite(
					ByteBufCodecs.STRING_UTF8, ApplyEnchantmentPayload::enchantmentId,
					ByteBufCodecs.VAR_INT, ApplyEnchantmentPayload::level,
					ApplyEnchantmentPayload::new
			);

	@Override
	public Type<? extends CustomPacketPayload> type() {
		return TYPE;
	}
}
