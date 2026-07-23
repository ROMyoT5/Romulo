package com.example.freeenchant.client;

import com.example.freeenchant.FreeEnchantMenu;
import com.example.freeenchant.FreeEnchantMod;
import com.example.freeenchant.network.ApplyEnchantmentPayload;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.enchantment.Enchantment;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

public class FreeEnchantScreen extends AbstractContainerScreen<FreeEnchantMenu> {

	private static final int LIST_X = 60;
	private static final int LIST_Y = 18;
	private static final int ROW_HEIGHT = 12;
	private static final int VISIBLE_ROWS = 8;

	private List<Holder.Reference<Enchantment>> allEnchantments = new ArrayList<>();
	private int scrollIndex = 0;
	private int selectedIndex = -1;
	private int selectedLevel = 1;

	private Button applyButton;
	private Button levelDownButton;
	private Button levelUpButton;

	public FreeEnchantScreen(FreeEnchantMenu menu, Inventory playerInventory, Component title) {
		super(menu, playerInventory, title);
		this.imageWidth = 236;
		this.imageHeight = 180;
	}

	@Override
	protected void init() {
		super.init();

		if (this.minecraft != null && this.minecraft.level != null) {
			allEnchantments = this.minecraft.level.registryAccess()
					.lookupOrThrow(Registries.ENCHANTMENT)
					.listElements()
					.sorted(Comparator.comparing(h -> h.value().description().getString()))
					.toList();
		}

		int left = (width - imageWidth) / 2;
		int top = (height - imageHeight) / 2;

		levelDownButton = Button.builder(Component.literal("-"), b -> {
			if (selectedLevel > 1) {
				selectedLevel--;
			}
		}).bounds(left + LIST_X + 150, top + LIST_Y, 16, 16).build();

		levelUpButton = Button.builder(Component.literal("+"), b -> {
			if (selectedLevel < FreeEnchantMod.MAX_PICKABLE_LEVEL) {
				selectedLevel++;
			}
		}).bounds(left + LIST_X + 172, top + LIST_Y, 16, 16).build();

		applyButton = Button.builder(Component.literal("Apply"), b -> applySelected())
				.bounds(left + LIST_X, top + LIST_Y + 130, 90, 18).build();

		addRenderableWidget(levelDownButton);
		addRenderableWidget(levelUpButton);
		addRenderableWidget(applyButton);
	}

	private void applySelected() {
		if (selectedIndex < 0 || selectedIndex >= allEnchantments.size()) {
			return;
		}
		Holder.Reference<Enchantment> holder = allEnchantments.get(selectedIndex);
		String id = holder.key().location().toString();
		ClientPlayNetworking.send(new ApplyEnchantmentPayload(id, selectedLevel));
	}

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		int left = (width - imageWidth) / 2;
		int top = (height - imageHeight) / 2;

		for (int row = 0; row < VISIBLE_ROWS; row++) {
			int idx = scrollIndex + row;
			if (idx >= allEnchantments.size()) break;
			int rowY = top + LIST_Y + row * ROW_HEIGHT;
			if (mouseX >= left + LIST_X && mouseX <= left + LIST_X + 130
					&& mouseY >= rowY && mouseY <= rowY + ROW_HEIGHT) {
				selectedIndex = idx;
				return true;
			}
		}

		// scroll wheel is handled in mouseScrolled; simple up/down via shift+click area could be added,
		// keeping this minimal on purpose.
		return super.mouseClicked(mouseX, mouseY, button);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		scrollIndex -= (int) Math.signum(scrollY);
		scrollIndex = Math.max(0, Math.min(scrollIndex, Math.max(0, allEnchantments.size() - VISIBLE_ROWS)));
		return true;
	}

	@Override
	protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
		int left = (width - imageWidth) / 2;
		int top = (height - imageHeight) / 2;
		graphics.fill(left, top, left + imageWidth, top + imageHeight, 0xC0101010);
		graphics.fill(left + LIST_X - 4, top + LIST_Y - 4,
				left + LIST_X + 134, top + LIST_Y + VISIBLE_ROWS * ROW_HEIGHT + 4, 0x80000000);
	}

	@Override
	protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
		graphics.drawString(this.font, this.title, 8, 6, 0xFFFFFF, false);
		graphics.drawString(this.font, "Level: " + selectedLevel, LIST_X + 92, LIST_Y + 4, 0xFFFFFF, false);

		for (int row = 0; row < VISIBLE_ROWS; row++) {
			int idx = scrollIndex + row;
			if (idx >= allEnchantments.size()) break;
			Holder.Reference<Enchantment> holder = allEnchantments.get(idx);
			String name = holder.value().description().getString();
			int color = idx == selectedIndex ? 0xFFFF55 : 0xE0E0E0;
			graphics.drawString(this.font, name, LIST_X, LIST_Y + row * ROW_HEIGHT, color, false);
		}

		if (this.menu.getTargetStack().isEmpty()) {
			graphics.drawString(this.font, Component.literal("Place an item in the slot").withStyle(ChatFormatting.GRAY),
					8, imageHeight - 96, 0xAAAAAA, false);
		}
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		this.renderBackground(graphics, mouseX, mouseY, partialTick);
		super.render(graphics, mouseX, mouseY, partialTick);
		this.renderTooltip(graphics, mouseX, mouseY);
	}
}
