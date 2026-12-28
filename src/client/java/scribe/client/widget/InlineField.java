package scribe.client.widget;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import java.util.function.Consumer;
import java.util.function.Predicate;

/** Minimal 1.20.1 stub (incremental port). */
public final class InlineField {
	private final int maxLength;
	private String value = "";
	private boolean focused;
	private Consumer<String> responder = v -> {};
	private Predicate<String> filter = v -> true;

	public InlineField(int maxLength) { this.maxLength = maxLength; }
	public String value() { return this.value; }
	public void setValue(String value) {
		if (value == null) value = "";
		this.value = value.length() > this.maxLength ? value.substring(0, this.maxLength) : value;
	}
	public InlineField responder(Consumer<String> responder) { this.responder = responder; return this; }
	public InlineField filter(Predicate<String> filter) { this.filter = filter; return this; }
	public void setFocused(boolean focused) { this.focused = focused; }
	public boolean focused() { return this.focused; }
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) { return false; }
	public boolean charTyped(char codePoint, int modifiers) { return false; }
	public void render(GuiGraphics graphics, Font font, int x, int y, int width, int color) {
		graphics.drawString(font, this.value, x, y, color, false);
	}
}
