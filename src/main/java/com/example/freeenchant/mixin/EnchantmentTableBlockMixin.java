package com.example.freeenchant.mixin;

import com.example.freeenchant.FreeEnchantMod;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.EnchantmentTableBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import javax.annotation.Nullable;

/**
 * Instead of letting the vanilla EnchantmentTableBlock open its normal,
 * random/level-costing menu, we open our own free-pick menu.
 */
@Mixin(EnchantmentTableBlock.class)
public class EnchantmentTableBlockMixin {

	@Inject(method = "useWithoutItem", at = @At("HEAD"), cancellable = true)
	private void freeEnchant$openFreeMenu(BlockState state, Level level, BlockPos pos, Player player,
			BlockHitResult hitResult, CallbackInfoReturnable<InteractionResult> cir) {
		if (!level.isClientSide) {
			player.openMenu(new MenuProvider() {
				@Override
				public Component getDisplayName() {
					return Component.translatable("container.enchant");
				}

				@Nullable
				@Override
				public AbstractContainerMenu createMenu(int syncId, Inventory inventory, Player player) {
					return new com.example.freeenchant.FreeEnchantMenu(
							syncId, inventory, ContainerLevelAccess.create(level, pos));
				}
			});
		}
		cir.setReturnValue(InteractionResult.SUCCESS);
	}
}
