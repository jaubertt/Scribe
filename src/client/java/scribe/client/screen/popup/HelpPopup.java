package scribe.client.screen.popup;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import java.util.ArrayList;
import java.util.List;

public class HelpPopup extends Popup {
	public record Line(String key, Component text) {
		public Line(String key, String value) { this(key, Component.literal(value)); }
	}

	private final Component title;
	private final List<Line> lines = new ArrayList<>();

	public HelpPopup(Font font, Component title, List<List<Line>> groups, int sw, int sh) {
		super(font, 220, 140);
		this.title = title;
		for (List<Line> g : groups) {
			for (Line l : g) this.lines.add(l);
			this.lines.add(new Line("", Component.empty()));
		}
		int h = 24 + this.lines.size() * 10;
		this.height = Math.max(60, Math.min(h, sh - 20));
	}

	@Override
	public void render(GuiGraphics g, int mx, int my) {
		g.fill(this.x, this.y, this.x + this.width, this.y + this.height, 0xF0101010);
		g.fill(this.x, this.y, this.x + this.width, this.y + 1, 0xFF8B6A4A);
		g.drawString(this.font, this.title, this.x + 6, this.y + 6, 0xFFFFFF, false);
		int y = this.y + 20;
		for (Line l : this.lines) {
			if (y > this.y + this.height - 12) break;
			if (!l.key().isEmpty()) {
				g.drawString(this.font, l.key(), this.x + 6, y, 0xFFD7C29A, false);
				g.drawString(this.font, l.text(), this.x + 90, y, 0xFFEFEFEF, false);
			}
			y += 10;
		}
	}
}
