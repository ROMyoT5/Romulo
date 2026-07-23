package com.example.freeenchant;

import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ContainerLevelAccess;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * A minimal container: slot 0 holds the item being enchanted, slots 1-27 are
 * the player's main inventory, 28-36 are the hotbar. No lapis slot, no XP
 * cost - the actual enchanting happens server-side when the client sends an
 * ApplyEnchantmentPayload.
 */
public class FreeEnchantMenu extends AbstractContainerMenu {
	private final Container targetContainer;
	private final ContainerLevelAccess access;

	// Server-side constructor (opened via a MenuProvider).
	public FreeEnchantMenu(int syncId, Inventory playerInventory, ContainerLevelAccess access) {
		super(ModMenus.FREE_ENCHANT_MENU, syncId);
		this.access = access;
		this.targetContainer = new SimpleContainer(1) {
			@Override
			public boolean canPlaceItem(int slot, ItemStack stack) {
				return true;
			}

			@Override
			public int getMaxStackSize() {
				return 1;
			}
		};

		this.addSlot(new Slot(targetContainer, 0, 33, 33) {
			@Override
			public int getMaxStackSize() {
				return 1;
			}
		});

		addPlayerInventory(playerInventory);
	}

	// Client-side constructor, used by the registered screen factory. No
	// server access needed on the client, so we pass ContainerLevelAccess.NULL.
	public FreeEnchantMenu(int syncId, Inventory playerInventory) {
		this(syncId, playerInventory, ContainerLevelAccess.NULL);
	}

	public ItemStack getTargetStack() {
		return targetContainer.getItem(0);
	}

	private void addPlayerInventory(Inventory playerInventory) {
		for (int row = 0; row < 3; row++) {
			for (int col = 0; col < 9; col++) {
				this.addSlot(new Slot(playerInventory, col + row * 9 + 9, 8 + col * 18, 84 + row * 18));
			}
		}
		for (int col = 0; col < 9; col++) {
			this.addSlot(new Slot(playerInventory, col, 8 + col * 18, 142));
		}
	}

	@Override
	public ItemStack quickMoveStack(Player player, int index) {
		ItemStack result = ItemStack.EMPTY;
		Slot slot = this.slots.get(index);
		if (slot != null && slot.hasItem()) {
			ItemStack stackInSlot = slot.getItem();
			result = stackInSlot.copy();

			if (index == 0) {
				// Moving out of the enchant slot into the player inventory.
				if (!this.moveItemStackTo(stackInSlot, 1, this.slots.size(), true)) {
					return ItemStack.EMPTY;
				}
			} else {
				// Moving from player inventory into the enchant slot (only one item allowed).
				if (!this.moveItemStackTo(stackInSlot, 0, 1, false)) {
					return ItemStack.EMPTY;
				}
			}

			if (stackInSlot.isEmpty()) {
				slot.setByPlayer(ItemStack.EMPTY);
			} else {
				slot.setChanged();
			}
		}
		return result;
	}

	@Override
	public boolean stillValid(Player player) {
		return AbstractContainerMenu.stillValid(this.access, player, net.minecraft.world.level.block.Blocks.ENCHANTING_TABLE);
	}
}
