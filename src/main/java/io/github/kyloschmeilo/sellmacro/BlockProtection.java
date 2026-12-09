package io.github.kyloschmeilo.sellmacro;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;

/** Keeps the player from breaking blocks on the protected list (config: protectedBlocks). */
public final class BlockProtection {
	/** Milliseconds between two "protected" hints in the action bar, so holding the mouse doesn't spam. */
	private static final long HINT_INTERVAL_MS = 1000;

	private static Set<Block> cache;
	private static List<String> cachedFrom;
	private static long lastHint;

	private BlockProtection() {
	}

	/** True if breaking the block at this position must be blocked. Shows a hint in the action bar. */
	public static boolean shouldCancel(BlockPos pos) {
		SellMacroConfig config = SellMacroConfig.get();

		if (!config.blockProtection || config.protectedBlocks.isEmpty()) {
			return false;
		}

		Minecraft client = Minecraft.getInstance();
		ClientLevel level = client.level;

		if (level == null) {
			return false;
		}

		Block block = level.getBlockState(pos).getBlock();

		if (!protectedBlocks().contains(block)) {
			return false;
		}

		long now = System.currentTimeMillis();

		if (client.player != null && now - lastHint > HINT_INTERVAL_MS) {
			lastHint = now;
			client.player.sendOverlayMessage(Component.empty()
					.append(block.getName())
					.append(" ist geschützt (/sellmacro blocks)")
					.withStyle(ChatFormatting.RED));
		}

		return true;
	}

	public static boolean isProtected(Block block) {
		return protectedBlocks().contains(block);
	}

	private static Set<Block> protectedBlocks() {
		List<String> ids = SellMacroConfig.get().protectedBlocks;

		// The list changes rarely (commands, GUI), so rebuild only when its content differs.
		if (cache == null || !ids.equals(cachedFrom)) {
			Set<Block> blocks = new HashSet<>();

			for (String id : ids) {
				Block block = blockById(id);

				if (block != null) {
					blocks.add(block);
				}
			}

			cache = blocks;
			cachedFrom = List.copyOf(ids);
		}

		return cache;
	}

	public static String blockId(Block block) {
		return BuiltInRegistries.BLOCK.getKey(block).toString();
	}

	/** Resolves a block id like "minecraft:diamond_ore" or "diamond_ore", null if unknown. */
	public static Block blockById(String id) {
		Identifier identifier = Identifier.tryParse(id);

		if (identifier == null) {
			return null;
		}

		Block block = BuiltInRegistries.BLOCK.getValue(identifier);
		return block == Blocks.AIR && !identifier.getPath().equals("air") ? null : block;
	}

	/** The block the crosshair points at, or null. */
	public static Block targetedBlock() {
		Minecraft client = Minecraft.getInstance();

		if (client.level == null || !(client.hitResult instanceof BlockHitResult hit) || hit.getType() != HitResult.Type.BLOCK) {
			return null;
		}

		Block block = client.level.getBlockState(hit.getBlockPos()).getBlock();
		return block == Blocks.AIR ? null : block;
	}

	/** Adds a block, returns false if it was already on the list. */
	public static boolean add(Block block) {
		SellMacroConfig config = SellMacroConfig.get();
		String id = blockId(block);

		if (config.protectedBlocks.contains(id)) {
			return false;
		}

		config.protectedBlocks.add(id);
		config.save();
		return true;
	}

	/** Removes a block, returns false if it wasn't on the list. */
	public static boolean remove(Block block) {
		SellMacroConfig config = SellMacroConfig.get();
		boolean removed = config.protectedBlocks.remove(blockId(block));

		if (removed) {
			config.save();
		}

		return removed;
	}
}
