package scribe.client.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import org.jspecify.annotations.Nullable;
import scribe.BookLimits;
import scribe.client.text.FormatCodes;
import scribe.client.text.PageCodec;
import scribe.compat.DataComponents;
import scribe.compat.ScribeComponents;
import scribe.compat.WrittenBookContent;

import java.util.ArrayList;
import java.util.List;

public class BookReaderScreen extends PagedBookScreen {
	protected final ItemStack book;
	protected final @Nullable InteractionHand hand;
	protected final List<String> pages = new ArrayList<>();
	protected String title = "";
	protected String author = "";
	protected int currentPage;

	public BookReaderScreen(ItemStack book, @Nullable InteractionHand hand) {
		super(CommonComponents.EMPTY);
		this.book = book;
		this.hand = hand;
		loadContent();
		this.cover = BookStyle.cover(book);
		var coverData = scribe.compat.ScribeComponents.get(book, scribe.compat.DataComponents.COVER);
		if (coverData != null) {
			this.material = coverData.material();
			this.corner = coverData.corner();
		}
	}

	protected void loadContent() {
		this.pages.clear();
		WrittenBookContent content = ScribeComponents.get(this.book, DataComponents.WRITTEN_BOOK_CONTENT);
		if (content != null) {
			this.title = content.title().getString();
			this.author = content.author();
			for (var page : content.pages()) {
				this.pages.add(page.getString());
			}
		} else {
			var w = ScribeComponents.get(this.book, DataComponents.WRITABLE_BOOK_CONTENT);
			if (w != null) {
				for (var f : w.pages()) {
					this.pages.add(f.getString());
				}
			}
		}
		// Enchanted book (1.20.1): render enchantments as readable text.
		if (this.pages.isEmpty() && this.book.is(Items.ENCHANTED_BOOK)) {
			this.title = this.book.getHoverName().getString();
			var enchants = EnchantmentHelper.getEnchantments(this.book);
			if (enchants.isEmpty()) {
				this.pages.add("");
			} else {
				StringBuilder sb = new StringBuilder();
				for (var e : enchants.entrySet()) {
					if (sb.length() > 0) sb.append("\n\n");
					sb.append(e.getKey().getFullname(e.getValue()).getString());
				}
				this.pages.add(sb.toString());
			}
		}
		if (this.pages.isEmpty()) this.pages.add("");
	}

	@Override
	protected void initPages() {
		this.updateNavigation();
	}

	@Override
	protected int pageCount() {
		return this.pages.size();
	}

	@Override
	protected int basePage() {
		return this.currentPage;
	}

	@Override
	protected void showPage(int index) {
		this.currentPage = Math.max(0, Math.min(index, Math.max(0, this.pages.size() - 1)));
		this.updateNavigation();
	}

	@Override
	protected boolean turnPages(int delta) {
		int next = this.currentPage + delta;
		if (next < 0 || next >= this.pages.size()) return false;
		this.currentPage = next;
		this.updateNavigation();
		this.playPageTurn();
		return true;
	}

	@Override
	protected List<String> pageTexts() {
		return this.pages;
	}

	@Override
	protected List<List<scribe.client.screen.popup.HelpPopup.Line>> helpGroups() {
		return List.of();
	}

	@Override
	protected void extractPages(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		super.extractPages(graphics, mouseX, mouseY, partialTick);
		if (this.indexOpen) return;
		if (this.currentPage == 0 && !this.title.isEmpty()) {
			BookStyle.centered(graphics, this.font, this.title, this.geo.pageCenterX(0), this.geo.textY() - 2, BookStyle.INK);
			if (!this.author.isEmpty()) {
				BookStyle.centered(graphics, this.font, Component.literal(this.author).withStyle(s -> s.withItalic(true)), this.geo.pageCenterX(0), this.geo.textY() + 10, BookStyle.INK_SOFT);
			}
		}
		for (int slot = 0; slot < this.geo.slots(); slot++) {
			int page = this.currentPage + slot;
			if (page >= this.pages.size()) continue;
			String text = FormatCodes.strip(PageCodec.decodeText(this.pages.get(page)));
			int y = this.geo.textY() + (page == 0 ? 24 : 0);
			for (FormattedCharSequence line : this.font.split(Component.literal(text), BookLimits.PAGE_WIDTH)) {
				graphics.drawString(this.font, line, this.geo.textX(slot), y, BookStyle.INK, false);
				y += 9;
				if (y > this.geo.pageNumberY() - 10) break;
			}
		}
		for (int slot = 0; slot < this.geo.slots(); slot++) {
			int page = this.currentPage + slot;
			if (page >= this.pages.size()) continue;
			BookStyle.centered(graphics, this.font, String.valueOf(page + 1), this.geo.pageCenterX(slot), this.geo.pageNumberY(), BookStyle.PAGE_NUMBER);
		}
	}

	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		if (super.keyPressed(keyCode, scanCode, modifiers)) return true;
		if (keyCode == 266 || keyCode == 263) return this.turnPages(-1); // PageUp / Left
		if (keyCode == 267 || keyCode == 262) return this.turnPages(1);  // PageDown / Right
		return false;
	}
}
