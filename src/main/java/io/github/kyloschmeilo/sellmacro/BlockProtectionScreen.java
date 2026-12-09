package io.github.kyloschmeilo.sellmacro;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;

/** Blocks that can't be broken: on/off, the list as text, and a button for the block under the crosshair. */
public final class BlockProtectionScreen extends Screen {
	private static final int WIDTH = 310;
	private static final int ROW = 22;

	private final Screen parent;
	/** Read when the screen opens, before the screen itself moves the crosshair target out of view. */
	private final Block targeted;
	private EditBox blocksBox;
	private StringWidget messageWidget;
	private Component message = Component.empty();

	public BlockProtectionScreen(Screen parent) {
		super(Component.literal("Block-Schutz"));
		this.parent = parent;
		this.targeted = BlockProtection.targetedBlock();
	}

	@Override
	protected void init() {
		SellMacroConfig config = SellMacroConfig.get();
		int left = this.width / 2 - WIDTH / 2;
		int y = 8;

		this.addRenderableWidget(new StringWidget(left, y, WIDTH, 12, this.title.copy().withStyle(ChatFormatting.GOLD), this.font));
		y += 14;
		this.addRenderableWidget(new StringWidget(left, y, WIDTH, 12,
				Component.literal("Diese Blöcke kannst du nicht abbauen:").withStyle(ChatFormatting.GRAY), this.font));
		y += 16;

		String blocks = this.blocksBox != null ? this.blocksBox.getValue() : String.join(" ", shortIds(config.protectedBlocks));
		this.blocksBox = this.addRenderableWidget(new EditBox(this.font, left, y, WIDTH, 20, Component.literal("Blöcke")));
		this.blocksBox.setMaxLength(2048);
		this.blocksBox.setValue(blocks);
		this.blocksBox.setHint(Component.literal("Blöcke, z. B. spawner chest diamond_ore").withStyle(ChatFormatting.DARK_GRAY));
		y += ROW;

		this.addRenderableWidget(CycleButton.onOffBuilder(config.blockProtection)
				.create(left, y, 150, 20, Component.literal("Block-Schutz"), (button, value) -> {
					config.blockProtection = value;
					config.save();
				})).setTooltip(Tooltip.create(Component.literal("Aus: alle Blöcke lassen sich wieder abbauen, die Liste bleibt gespeichert")));

		Component targetLabel = this.targeted == null
				? Component.literal("Angeschauter Block")
				: Component.literal("+ ").append(this.targeted.getName());
		Button addTarget = this.addRenderableWidget(Button.builder(targetLabel, button -> this.addTargeted())
				.bounds(left + 160, y, 150, 20)
				.tooltip(Tooltip.create(Component.literal("Den Block hinzufügen, auf den du beim Öffnen geschaut hast")))
				.build());
		addTarget.active = this.targeted != null;
		y += ROW;

		this.addRenderableWidget(Button.builder(Component.literal("Speichern"), button -> this.save())
				.bounds(left, y, 150, 20)
				.build());
		this.addRenderableWidget(Button.builder(Component.literal("Fertig"), button -> this.onClose())
				.bounds(left + 160, y, 150, 20)
				.build());
		y += ROW + 2;

		this.messageWidget = this.addRenderableWidget(new StringWidget(left, y, WIDTH, 12, this.message, this.font));
	}

	@Override
	public void onClose() {
		// Keep what was typed even without pressing Speichern, unless it has an unknown block.
		if (this.save()) {
			this.minecraft.gui.setScreen(this.parent);
		}
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}

	private void addTargeted() {
		if (this.targeted == null) {
			return;
		}

		String id = shortId(BlockProtection.blockId(this.targeted));
		List<String> tokens = tokens(this.blocksBox.getValue());

		if (!tokens.contains(id)) {
			String current = this.blocksBox.getValue().trim();
			this.blocksBox.setValue(current.isEmpty() ? id : current + " " + id);
		}

		this.save();
	}

	/** Writes the text field to the config, false (with an error shown) if a block is unknown. */
	private boolean save() {
		List<String> ids = new ArrayList<>();

		for (String token : tokens(this.blocksBox.getValue())) {
			Block block = BlockProtection.blockById(token);

			if (block == null) {
				this.show(Component.literal("Unbekannter Block: " + token).withStyle(ChatFormatting.RED));
				return false;
			}

			String id = BlockProtection.blockId(block);

			if (!ids.contains(id)) {
				ids.add(id);
			}
		}

		SellMacroConfig config = SellMacroConfig.get();
		config.protectedBlocks = ids;
		config.save();
		this.show(Component.literal(ids.size() + " Blöcke geschützt.").withStyle(ChatFormatting.GREEN));
		return true;
	}

	private void show(Component text) {
		this.message = text;
		this.messageWidget.setMessage(text);
	}

	private static List<String> tokens(String text) {
		List<String> tokens = new ArrayList<>();

		for (String token : text.trim().split("[\\s,]+")) {
			if (!token.isEmpty()) {
				tokens.add(token.toLowerCase(Locale.ROOT));
			}
		}

		return tokens;
	}

	private static List<String> shortIds(List<String> ids) {
		return ids.stream().map(BlockProtectionScreen::shortId).toList();
	}

	private static String shortId(String id) {
		return id.startsWith("minecraft:") ? id.substring("minecraft:".length()) : id;
	}
}
