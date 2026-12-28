package scribe.client.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.MultiLineEditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import scribe.BookLimits;
import scribe.client.text.FormatCodes;
import scribe.client.text.PageCodec;
import scribe.compat.DataComponents;
import scribe.compat.ScribeComponents;
import scribe.compat.WritableBookContent;
import scribe.compat.WrittenBookContent;
import scribe.network.Payloads;
import scribe.network.ScribeNet;

import java.util.ArrayList;
import java.util.List;

/**
 * 1.20.1 editor (incremental port). Focused on core writing/signing; advanced
 * formatting/cover/index features are TODO for full 1:1 parity.
 */
public class BookEditorScreen extends BookScreen implements UnsavedChangesScreen.Host {
	private final Player owner;
	private final ItemStack book;
	private final InteractionHand hand;
	private final List<String> pages = new ArrayList<>();
	private int currentPage;
	private MultiLineEditBox editor;
	private Button prev;
	private Button next;
	private Button signButton;
	private Button doneButton;
	private boolean dirty;
	private boolean signing;
	private EditBox titleBox;

	public BookEditorScreen(Player owner, ItemStack book, InteractionHand hand) {
		super(CommonComponents.EMPTY);
		this.owner = owner;
		this.book = book;
		this.hand = hand;
		loadContent();
		this.cover = BookStyle.cover(book);
	}

	private void loadContent() {
		this.pages.clear();
		var w = ScribeComponents.get(this.book, DataComponents.WRITABLE_BOOK_CONTENT);
		if (w != null) {
			for (var f : w.pages()) this.pages.add(f.getString());
		}
		if (this.pages.isEmpty()) this.pages.add("");
	}

	@Override
	protected void initBook() {
		int x = this.geo.textX(0);
		int y = this.geo.textY();
		int w = BookLimits.PAGE_WIDTH;
		int h = BookLimits.PAGE_HEIGHT;

		this.editor = new MultiLineEditBox(this.font, x, y, w, h, CommonComponents.EMPTY, CommonComponents.EMPTY);
		this.editor.setValue(this.pages.get(this.currentPage));
		this.editor.setCharacterLimit(BookLimits.PAGE_CHARS);
		this.editor.setValueListener(v -> {
			this.pages.set(this.currentPage, v);
			this.dirty = true;
		});
		this.addRenderableWidget(this.editor);

		int btnY = this.geo.top + BookGeometry.HEIGHT + 4;
		int cx = this.geo.centerX();
		this.prev = this.addRenderableWidget(Button.builder(Component.literal("<"), b -> changePage(-1)).bounds(cx - 100, btnY, 20, 20).build());
		this.next = this.addRenderableWidget(Button.builder(Component.literal(">"), b -> changePage(1)).bounds(cx - 78, btnY, 20, 20).build());
		this.signButton = this.addRenderableWidget(Button.builder(Component.translatable("book.signButton"), b -> toggleSigning()).bounds(cx - 55, btnY, 60, 20).build());
		this.doneButton = this.addRenderableWidget(Button.builder(Component.translatable("gui.done"), b -> saveAndClose()).bounds(cx + 8, btnY, 60, 20).build());
		this.addRenderableWidget(Button.builder(Component.translatable("gui.cancel"), b -> confirmClose()).bounds(cx + 71, btnY, 50, 20).build());

		this.titleBox = new EditBox(this.font, cx - 60, this.geo.top - 22, 120, 18, Component.translatable("book.editTitle"));
		this.titleBox.setMaxLength(BookLimits.TITLE_CHARS);
		this.titleBox.setVisible(false);
		this.addRenderableWidget(this.titleBox);

		updateButtons();
	}

	private void updateButtons() {
		if (this.prev != null) this.prev.active = this.currentPage > 0;
		if (this.next != null) this.next.active = true;
		if (this.titleBox != null) this.titleBox.setVisible(this.signing);
		if (this.signButton != null) this.signButton.setMessage(Component.translatable(this.signing ? "book.finalizeButton" : "book.signButton"));
	}

	private void changePage(int delta) {
		int next = this.currentPage + delta;
		if (next < 0) return;
		// save current
		this.pages.set(this.currentPage, this.editor.getValue());
		while (this.pages.size() <= next) this.pages.add("");
		this.currentPage = next;
		this.rebuildWidgets();
	}

	private void toggleSigning() {
		if (!this.signing) {
			this.signing = true;
			this.titleBox.setValue("");
			this.titleBox.setFocused(true);
			this.setFocused(this.titleBox);
			updateButtons();
			return;
		}
		// finalize
		String title = this.titleBox.getValue().trim();
		if (title.isEmpty()) {
			this.titleBox.setFocused(true);
			return;
		}
		doSign(title);
	}

	private void doSign(String title) {
		this.pages.set(this.currentPage, this.editor.getValue());
		List<String> cleaned = new ArrayList<>();
		for (String p : this.pages) cleaned.add(p == null ? "" : p);
		// trim trailing empty pages
		while (cleaned.size() > 1 && cleaned.get(cleaned.size() - 1).isBlank()) cleaned.remove(cleaned.size() - 1);

		ItemStack signed = new ItemStack(Items.WRITTEN_BOOK);
		// copy cover/custom name-ish? keep simple
		signed.setTag(this.book.getTag() == null ? null : this.book.getTag().copy());
		scribe.compat.ItemComponents.set(signed, DataComponents.WRITTEN_BOOK_CONTENT,
			new WrittenBookContent(title, this.owner.getGameProfile().getName(), 0, cleaned, true));

		replaceBook(signed, title);
		this.dirty = false;
		this.minecraft.setScreen(null);
	}

	private void doSave() {
		this.pages.set(this.currentPage, this.editor.getValue());
		List<String> cleaned = new ArrayList<>();
		for (String p : this.pages) cleaned.add(p == null ? "" : p);
		while (cleaned.size() > 1 && cleaned.get(cleaned.size() - 1).isBlank()) cleaned.remove(cleaned.size() - 1);
		ItemStack copy = this.book.copy();
		scribe.compat.ItemComponents.set(copy, DataComponents.WRITABLE_BOOK_CONTENT, new WritableBookContent(cleaned));
		replaceBook(copy, null);
		this.dirty = false;
	}

	private void replaceBook(ItemStack newStack, @Nullable String signTitle) {
		if (this.minecraft == null || this.minecraft.gameMode == null || this.minecraft.player == null) return;
		int slot = this.hand == InteractionHand.MAIN_HAND ? this.owner.getInventory().selected : 40;
		this.owner.setItemInHand(this.hand, newStack);
		this.minecraft.gameMode.handleCreativeModeItemAdd(newStack, slot);
		// Survival/server sync (1.20.1 vanilla packet).
		try {
			java.util.List<String> raw = new java.util.ArrayList<>();
			var w = ScribeComponents.get(newStack, DataComponents.WRITABLE_BOOK_CONTENT);
			if (w != null) { for (var f : w.pages()) raw.add(f.getString()); }
			else {
				var wb = ScribeComponents.get(newStack, DataComponents.WRITTEN_BOOK_CONTENT);
				if (wb != null) { for (var pg : wb.pages()) raw.add(pg.getString()); }
			}
			java.util.Optional<String> titleOpt = signTitle == null ? java.util.Optional.empty() : java.util.Optional.of(signTitle);
			this.minecraft.player.connection.send(new net.minecraft.network.protocol.game.ServerboundEditBookPacket(slot, raw, titleOpt));
		} catch (RuntimeException ignored) {
			// best-effort; local/creative path already applied
		}
	}

	@Override
	public void saveAndClose() {
		doSave();
		if (this.minecraft != null) this.minecraft.setScreen(null);
	}

	@Override
	public void finishWithoutSaving() {
		this.dirty = false;
		if (this.minecraft != null) this.minecraft.setScreen(null);
	}

	@Override
	public void autosaveFromChild() {
		doSave();
	}

	@Override
	public Screen asScreen() {
		return this;
	}

	private void confirmClose() {
		if (this.dirty) {
			this.minecraft.setScreen(new UnsavedChangesScreen(this));
		} else {
			this.onClose();
		}
	}

	@Override
	public void onClose() {
		if (this.dirty) {
			this.minecraft.setScreen(new UnsavedChangesScreen(this));
			return;
		}
		super.onClose();
	}

	@Override
	protected void extractPages(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
		super.extractPages(graphics, mouseX, mouseY, partialTick);
		String indicator = (this.currentPage + 1) + "/" + this.pages.size();
		BookStyle.centered(graphics, this.font, indicator, this.geo.pageCenterX(0), this.geo.pageNumberY(), BookStyle.PAGE_NUMBER);
		if (this.signing) {
			graphics.drawString(this.font, Component.translatable("book.editTitle"), this.geo.centerX() - 60, this.geo.top - 34, 0xFFFFFFFF, false);
		}
	}
}
