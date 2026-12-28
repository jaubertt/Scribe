package scribe.client.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import scribe.config.ScribeConfig;

/** Minimal 1.20.1 settings screen (incremental port). */
public class SettingsScreen extends Screen {
	private final Screen parent;

	public SettingsScreen(Screen parent) {
		super(Component.translatable("scribe.settings.title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		ScribeConfig c = ScribeConfig.get();
		int cx = this.width / 2 - 100;
		int y = this.height / 4;
		this.addRenderableWidget(Button.builder(toggle("scribe.settings.editor", c.editorOn()), b -> {
			c.editor = !c.editorOn(); c.save(); this.rebuildWidgets();
		}).bounds(cx, y, 200, 20).build());
		y += 24;
		this.addRenderableWidget(Button.builder(toggle("scribe.settings.reader", c.readerShown()), b -> {
			c.reader = !c.readerShown(); c.save(); this.rebuildWidgets();
		}).bounds(cx, y, 200, 20).build());
		y += 24;
		this.addRenderableWidget(Button.builder(toggle("scribe.settings.covers", c.coversOn()), b -> {
			c.covers = !c.coversOn(); c.save(); this.rebuildWidgets();
		}).bounds(cx, y, 200, 20).build());
		y += 24;
		this.addRenderableWidget(Button.builder(toggle("scribe.settings.tint", c.tintShown()), b -> {
			c.tint = !c.tintShown(); c.save(); this.rebuildWidgets();
		}).bounds(cx, y, 200, 20).build());
		y += 32;
		this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> onClose()).bounds(cx, y, 200, 20).build());
	}

	private static Component toggle(String key, boolean on) {
		return Component.translatable(key).append(": ").append(Component.translatable(on ? "options.on" : "options.off"));
	}

	@Override
	public void onClose() {
		if (this.minecraft != null) this.minecraft.setScreen(this.parent);
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		this.renderBackground(graphics);
		graphics.drawCenteredString(this.font, this.title, this.width / 2, 20, 0xFFFFFF);
		super.render(graphics, mouseX, mouseY, partialTick);
	}
}
