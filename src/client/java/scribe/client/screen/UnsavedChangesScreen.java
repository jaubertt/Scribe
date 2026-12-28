package scribe.client.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class UnsavedChangesScreen extends Screen {
	public interface Host {
		void saveAndClose();
		void finishWithoutSaving();
		void autosaveFromChild();
		Screen asScreen();
	}

	private final Host host;
	private boolean leavingToEditor;
	private boolean decided;

	public UnsavedChangesScreen(Host host) {
		super(Component.translatable("scribe.unsaved.title"));
		this.host = host;
	}

	@Override
	protected void init() {
		int center = this.width / 2;
		int y = this.height / 2 + 4;
		this.addRenderableWidget(Button.builder(Component.translatable("scribe.unsaved.save"), b -> {
			this.decided = true;
			this.host.saveAndClose();
		}).bounds(center - 154, y, 100, 20).build());
		this.addRenderableWidget(Button.builder(Component.translatable("scribe.unsaved.discard"), b -> {
			this.decided = true;
			this.host.finishWithoutSaving();
		}).bounds(center - 50, y, 100, 20).build());
		this.addRenderableWidget(Button.builder(Component.translatable("scribe.unsaved.keep_writing"), b -> this.onClose())
			.bounds(center + 54, y, 100, 20).build());
	}

	@Override
	public void onClose() {
		this.leavingToEditor = true;
		if (this.minecraft != null) {
			this.minecraft.setScreen(this.host.asScreen());
		}
	}

	@Override
	public void removed() {
		super.removed();
		if (!this.leavingToEditor && !this.decided) {
			this.host.autosaveFromChild();
		}
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		this.renderBackground(graphics);
		super.render(graphics, mouseX, mouseY, partialTick);
		graphics.drawCenteredString(this.font, this.title, this.width / 2, this.height / 2 - 28, 0xFFFFFFFF);
		graphics.drawCenteredString(this.font, Component.translatable("scribe.unsaved.message"), this.width / 2, this.height / 2 - 14, 0xFFA0A0A0);
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
