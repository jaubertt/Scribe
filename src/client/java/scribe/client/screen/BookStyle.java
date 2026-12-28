package scribe.client.screen;

import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FastColor;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import scribe.Scribe;
import scribe.colors.BookColors;
import scribe.config.ScribeConfig;

import java.util.ArrayList;
import java.util.List;

public final class BookStyle {
	public static final ResourceLocation BOOK_TEXTURE = Scribe.id("textures/gui/book.png");
	public static final int TEXTURE_SIZE = 512;
	public static final ResourceLocation VANILLA_BOOK = new ResourceLocation("minecraft", "textures/gui/book.png");
	public static final ResourceLocation SINGLE_PAGE = Scribe.id("textures/gui/single_page.png");

	public static final int INK = 0xFF7B593D;
	public static final int INK_SOFT = 0xFFB49C7A;
	public static final int INK_HOVER = 0xFFB2825A;
	public static final int PAGE_NUMBER = 0xFFC9B48E;
	public static final int INK_RED = 0xFFA0402A;
	public static final int COVER_UNDYED = 0xFF99452E;

	public static final int PAPER_EDGE = 0xFF613C1E;
	public static final int PAPER_FILL = 0xFFFFFAEE;
	public static final int PAPER_LIGHT = 0xFFFBF2DA;
	public static final int PAPER_SHADE = 0xFFB09374;
	public static final int PAPER_HOVER = 0xFFEFE0BE;
	public static final int FIELD_EDGE = 0xFF9C8566;
	public static final int FIELD_FILL = 0xFFFFFDF6;

	private BookStyle() {
	}

	public static int cover(ItemStack stack) {
		if (!ScribeConfig.get().tintShown()) {
			return COVER_UNDYED;
		}
		int cover = BookColors.of(stack);
		if (cover == BookColors.DEFAULT) {
			return COVER_UNDYED;
		}
		return opaque(cover);
	}

	public static int dye(DyeColor color) {
		return opaque(color.getTextColor());
	}

	public static void book(GuiGraphics graphics, int x, int y, int u, int v, int width, int height, int tint) {
		// TODO(1.20.1-port): apply tint (1.20.1 blit has no tint arg).
		graphics.blit(BOOK_TEXTURE, x, y, u, v, width, height, TEXTURE_SIZE, TEXTURE_SIZE);
	}

	public static void singlePage(GuiGraphics graphics, int x, int y, int cover) {
		if (cover == COVER_UNDYED) {
			graphics.blit(VANILLA_BOOK, x, y, 20, 1, BookGeometry.SINGLE_WIDTH, BookGeometry.HEIGHT, 256, 256);
			return;
		}
		int h = BookGeometry.HEIGHT;
		// TODO(1.20.1-port): apply cover tint.
		graphics.blit(SINGLE_PAGE, x, y, 0, 0, BookGeometry.SINGLE_WIDTH, h, BookGeometry.SINGLE_WIDTH, 2 * h);
		graphics.blit(SINGLE_PAGE, x, y, 0, h, BookGeometry.SINGLE_WIDTH, h, BookGeometry.SINGLE_WIDTH, 2 * h);
	}

	public static final int CORNER_SIZE = 16;
	public static final int DESIGN_SIZE = 14;

	public record Piece(ResourceLocation id, int x, int y, int width, int height) {
	}

	public static @Nullable String corner(ItemStack stack) {
		String corner = scribe.binding.CoverDesign.of(stack).corner();
		return scribe.binding.CoverDesign.isCornerChoice(corner) ? corner : null;
	}

	public static void corners(GuiGraphics graphics, int x, int y, int width, boolean spread, String material, @Nullable String corner, int cover) {
		for (Piece square : squares(width, spread, corner, cover)) {
			graphics.blit(square.id(), x + square.x(), y + square.y(), 0, 0, square.width(), square.height(), square.width(), square.height());
		}
		for (Piece metal : cornerPieces(width, spread, material, corner)) {
			// TODO(1.20.1-port): blitSprite not available in 1.20.1; using blit fallback.
			graphics.blit(metal.id(), x + metal.x(), y + metal.y(), 0, 0, metal.width(), metal.height(), metal.width(), metal.height());
		}
	}

	static List<Piece> cornerPieces(int width, boolean spread, String material, @Nullable String corner) {
		if (scribe.binding.CoverDesign.NO_CORNERS.equals(corner)) {
			return List.of();
		}
		int size = corner != null ? DESIGN_SIZE : CORNER_SIZE;
		List<Piece> pieces = new ArrayList<>(4);
		for (String at : outerCorners(spread)) {
			String name = corner != null ? "gui/corner/" + corner + "_open_" + at : "gui/open/corner_" + at;
			pieces.add(placed(Scribe.id(name + "_" + material), at, width, size));
		}
		return pieces;
	}

	static List<Piece> squares(int width, boolean spread, @Nullable String corner, int cover) {
		if (corner == null || scribe.binding.CoverDesign.NO_CORNERS.equals(corner)) {
			return List.of();
		}
		String frame = spread ? "spread" : vanillaPage(spread, cover) ? "vanilla" : "single";
		List<Piece> pieces = new ArrayList<>(4);
		for (String at : outerCorners(spread)) {
			pieces.add(placed(Scribe.id("textures/gui/corner/square/" + frame + "_" + at + ".png"), at, width, DESIGN_SIZE));
		}
		return pieces;
	}

	static boolean vanillaPage(boolean spread, int cover) {
		return !spread && cover == COVER_UNDYED;
	}

	private static List<String> outerCorners(boolean spread) {
		return spread ? List.of("tl", "bl", "tr", "br") : List.of("tr", "br");
	}

	private static Piece placed(ResourceLocation id, String corner, int width, int size) {
		return new Piece(id, corner.charAt(1) == 'l' ? 0 : width - size, corner.charAt(0) == 't' ? 0 : BookGeometry.HEIGHT - size, size, size);
	}

	public static void paper(GuiGraphics graphics, int x, int y, int width, int height) {
		graphics.fill(x, y, x + width, y + height, PAPER_EDGE);
		graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, PAPER_FILL);
		graphics.fill(x + 1, y + 1, x + width - 1, y + 2, PAPER_LIGHT);
		graphics.fill(x + 1, y + height - 3, x + width - 1, y + height - 1, PAPER_SHADE);
	}

	public static void field(GuiGraphics graphics, int x, int y, int width, int height) {
		graphics.fill(x, y, x + width, y + height, FIELD_EDGE);
		graphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, FIELD_FILL);
	}

	public static void text(GuiGraphics graphics, Font font, String text, int x, int y, int color) {
		graphics.drawString(font, text, x, y, color, false);
	}

	public static void centered(GuiGraphics graphics, Font font, String text, int centerX, int y, int color) {
		graphics.drawString(font, text, centerX - font.width(text) / 2, y, color, false);
	}

	public static void centered(GuiGraphics graphics, Font font, Component text, int centerX, int y, int color) {
		graphics.drawString(font, text, centerX - font.width(text) / 2, y, color, false);
	}

	public static int darker(int color) {
		return opaque(FastColor.ARGB32.color(255,
			FastColor.ARGB32.red(color) * 3 / 5,
			FastColor.ARGB32.green(color) * 3 / 5,
			FastColor.ARGB32.blue(color) * 3 / 5));
	}

	public static ResourceLocation sprite(String name) {
		return Scribe.id(name);
	}

	private static int opaque(int color) {
		return 0xFF000000 | (color & 0x00FFFFFF);
	}
}
