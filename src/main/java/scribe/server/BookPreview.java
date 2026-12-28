package scribe.server;

import scribe.compat.ScribeComponents;

import java.util.List;
import scribe.BookSize;
import scribe.RealAuthor;
import scribe.compat.DataComponentType;
import scribe.compat.DataComponents;
import net.minecraft.world.item.ItemStack;
import scribe.compat.WritableBookContent;
import scribe.compat.WrittenBookContent;

public final class BookPreview {
	private static final List<DataComponentType<?>> KEPT = List.of(
		DataComponents.CUSTOM_NAME, DataComponents.ITEM_NAME, DataComponents.DYED_COLOR,
		DataComponents.STORED_ENCHANTMENTS, DataComponents.LORE, DataComponents.RARITY, DataComponents.CUSTOM_MODEL_DATA,
		DataComponents.TOOLTIP_DISPLAY);

	private BookPreview() {
	}

	public static ItemStack of(ItemStack stack) {
		if (stack.isEmpty()) {
			return ItemStack.EMPTY;
		}
		ItemStack preview = new ItemStack(stack.getItem());
		copyKept(stack, preview);
		WrittenBookContent written = ScribeComponents.get(stack, DataComponents.WRITTEN_BOOK_CONTENT);
		if (written != null) {
			ScribeComponents.set(preview, DataComponents.WRITTEN_BOOK_CONTENT,
				new WrittenBookContent(written.title(), written.author(), written.generation(), List.of(), written.resolved()));
			RealAuthor.copyPenName(stack, preview);
		}
		BookSize.share(stack, preview);
		return preview;
	}

	@SuppressWarnings({"unchecked", "rawtypes"})
	private static void copyKept(ItemStack from, ItemStack to) {
		for (DataComponentType type : KEPT) {
			Object value = ScribeComponents.get(from, type);
			if (value != null) {
				ScribeComponents.set(to, type, value);
			}
		}
	}

	public static int pageCount(ItemStack stack) {
		WrittenBookContent written = ScribeComponents.get(stack, DataComponents.WRITTEN_BOOK_CONTENT);
		if (written != null) {
			return written.pages().size();
		}
		WritableBookContent writable = ScribeComponents.get(stack, DataComponents.WRITABLE_BOOK_CONTENT);
		return writable != null ? writable.pages().size() : 0;
	}
}