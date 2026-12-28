package scribe.client.widget;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import scribe.Scribe;

public class SpriteButton extends AbstractButton {
	private final ResourceLocation normal;
	private final ResourceLocation highlighted;
	private final ResourceLocation disabled;
	private Runnable action;
	private boolean selected;
	private int tint = -1;
	private boolean pageSound;
	private boolean keepsFocus = true;

	public SpriteButton(int x, int y, int width, int height, String sprite, Component tooltip, Runnable action) {
		super(x, y, width, height, tooltip);
		this.normal = Scribe.id(sprite);
		this.highlighted = Scribe.id(sprite + "_highlighted");
		this.disabled = Scribe.id(sprite + "_disabled");
		this.action = action;
		this.setTooltip(Tooltip.create(tooltip));
	}

	public void setSelected(boolean selected) { this.selected = selected; }
	public SpriteButton tint(int argb) { this.tint = argb; return this; }
	public SpriteButton pageSound() { this.pageSound = true; return this; }
	public SpriteButton noFocus() { this.keepsFocus = false; return this; }
	public void setTooltipText(Component tooltip) { this.setMessage(tooltip); this.setTooltip(Tooltip.create(tooltip)); }

	@Override
	public void onPress() { this.action.run(); }

	@Override
	protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		ResourceLocation sprite = !this.active ? this.disabled : this.isHoveredOrFocused() || this.selected ? this.highlighted : this.normal;
		// TODO(1.20.1-port): restore tinted sprite blit (1.21 blitSprite).
		graphics.blit(sprite, this.getX(), this.getY(), 0, 0, this.getWidth(), this.getHeight(), this.getWidth(), this.getHeight());
	}

	@Override
	public boolean shouldTakeFocusAfterInteraction() { return this.keepsFocus; }

	@Override
	public void playDownSound(SoundManager soundManager) {
		soundManager.play(SimpleSoundInstance.forUI(this.pageSound ? SoundEvents.BOOK_PAGE_TURN : SoundEvents.UI_BUTTON_CLICK, 1.0F));
	}

	@Override
	protected void updateWidgetNarration(NarrationElementOutput output) { this.defaultButtonNarrationText(output); }
}
