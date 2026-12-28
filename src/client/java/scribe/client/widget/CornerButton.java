package scribe.client.widget;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jspecify.annotations.Nullable;
import scribe.Scribe;

public class CornerButton extends AbstractButton {
	private final @Nullable ResourceLocation sprite;
	private final Runnable action;

	public CornerButton(int x, int y, @Nullable String sprite, Component tooltip, Runnable action) {
		super(x - 1, y - 1, 15, 14, tooltip);
		this.sprite = sprite == null ? null : Scribe.id(sprite);
		this.action = action;
		this.setTooltip(Tooltip.create(tooltip));
	}

	@Override
	public void onPress() {
		this.action.run();
	}

	@Override
	protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		boolean hot = this.isHoveredOrFocused();
		int x = this.getX();
		int y = this.getY();
		if (hot) {
			graphics.fill(x, y, x + this.getWidth(), y + this.getHeight(), 0x60FFFFFF);
		}
		int color = hot ? 0xFFFFFFFF : 0xFFE0E0E0;
		if (this.sprite == null) {
			graphics.drawString(Minecraft.getInstance().font, "?", x + 4, y + 2, color, true);
		} else {
			// TODO(1.20.1-port): restore sprite rendering (1.21 blitSprite atlas not available in 1.20.1).
			graphics.drawString(Minecraft.getInstance().font, "*", x + 4, y + 2, color, false);
		}
	}

	@Override
	protected void updateWidgetNarration(NarrationElementOutput output) {
		this.defaultButtonNarrationText(output);
	}
}
