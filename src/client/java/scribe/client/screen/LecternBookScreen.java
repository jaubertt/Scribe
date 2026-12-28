package scribe.client.screen;

import net.minecraft.client.gui.components.Button;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;

/** 1.20.1 lectern reader screen (incremental port). */
public class LecternBookScreen extends BookReaderScreen {
	private final Object menu;

	public LecternBookScreen(ItemStack book, @Nullable Object menu) {
		super(book, (InteractionHand) null);
		this.menu = menu;
	}

	private void sendPageToServer(int page) {
		if (this.menu instanceof net.minecraft.world.inventory.LecternMenu lecternMenu && this.minecraft != null && this.minecraft.gameMode != null) {
			this.minecraft.gameMode.handleInventoryButtonClick(lecternMenu.containerId, 100 + page);
		}
	}

	@Override
	protected void showPage(int index) {
		super.showPage(index);
		this.sendPageToServer(this.currentPage);
	}

	@Override
	protected boolean turnPages(int delta) {
		boolean ok = super.turnPages(delta);
		if (ok) this.sendPageToServer(this.currentPage);
		return ok;
	}

	@Override
	protected void initBook() {
		super.initBook();
		if (this.menu instanceof net.minecraft.world.inventory.LecternMenu lecternMenu) {
			this.addRenderableWidget(Button.builder(Component.translatable("lectern.take_book"), b -> {
				if (this.minecraft != null && this.minecraft.gameMode != null) {
					this.minecraft.gameMode.handleInventoryButtonClick(lecternMenu.containerId, 3);
				}
				this.onClose();
			}).bounds(this.width / 2 - 50, this.geo.top + BookGeometry.HEIGHT + 4, 100, 20).build());
		}
	}

	@Override
	public void onClose() {
		if (this.minecraft != null && this.minecraft.player != null) {
			this.minecraft.player.closeContainer();
		}
		super.onClose();
	}

	public void setPageFromServer(int page) {
		if (page >= 0 && page < this.pageCount()) {
			this.currentPage = page;
			this.updateNavigation();
		}
	}

	@Override
	public boolean isPauseScreen() {
		return false;
	}
}
