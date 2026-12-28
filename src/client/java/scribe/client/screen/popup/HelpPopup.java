package scribe.client.screen.popup;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import java.util.List;
public class HelpPopup extends Popup {
    public record Line(String key, Component text) { public Line(String key, String value) { this(key, Component.literal(value)); } }
    public HelpPopup(Font font, Component title, List<List<Line>> groups, int sw, int sh) { super(font, 200, 120); }
    @Override public void render(GuiGraphics g, int mx, int my) {}
}
