package io.github.kyloschmeilo.sellmacro;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

/** Switches to the next hotbar slot with the same item once the held item is almost broken. */
public final class ToolSwap {
	private static final int HOTBAR_SIZE = 9;

	/** Slot that was reported as "no replacement" already, so the warning appears once per slot. */
	private static int warnedSlot = -1;

	private ToolSwap() {
	}

	public static void tick(Minecraft client) {
		SellMacroConfig config = SellMacroConfig.get();
		LocalPlayer player = client.player;

		if (!config.autoToolSwap || player == null || client.gameMode == null) {
			return;
		}

		Inventory inventory = player.getInventory();
		int selected = inventory.getSelectedSlot();
		ItemStack held = inventory.getItem(selected);

		if (!isWorn(held, config.toolSwapDurability)) {
			if (warnedSlot == selected) {
				warnedSlot = -1;
			}

			return;
		}

		// Look through the hotbar starting right of the current slot, so the tools get used in order.
		for (int offset = 1; offset < HOTBAR_SIZE; offset++) {
			int slot = (selected + offset) % HOTBAR_SIZE;
			ItemStack candidate = inventory.getItem(slot);

			if (candidate.getItem() == held.getItem() && !isWorn(candidate, config.toolSwapDurability)) {
				inventory.setSelectedSlot(slot);
				warnedSlot = -1;
				player.sendOverlayMessage(Component.empty()
						.append(held.getHoverName())
						.append(" hat nur noch " + remaining(held) + " Haltbarkeit, gewechselt zu Slot " + (slot + 1))
						.withStyle(ChatFormatting.YELLOW));
				return;
			}
		}

		if (warnedSlot != selected) {
			warnedSlot = selected;
			player.sendSystemMessage(SellMacro.prefixed(Component.empty()
					.append(held.getHoverName())
					.append(" hat nur noch " + remaining(held) + " Haltbarkeit und es gibt keinen Ersatz in der Hotbar!")
					.withStyle(ChatFormatting.RED)));
		}
	}

	private static boolean isWorn(ItemStack stack, int threshold) {
		// Items that never had more durability than the threshold (gold tools) would count as worn when new.
		return !stack.isEmpty() && stack.isDamageableItem() && stack.getMaxDamage() > threshold && remaining(stack) <= threshold;
	}

	private static int remaining(ItemStack stack) {
		return stack.getMaxDamage() - stack.getDamageValue();
	}
}
