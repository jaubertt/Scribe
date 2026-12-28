package scribe;
import scribe.compat.ScribeComponents;
import net.minecraft.util.Mth;

import scribe.compat.DataComponents;
import net.minecraft.world.item.ItemStack;
import scribe.compat.CustomData;

public final class Bookmarks {
	public static final String KEY = Scribe.MOD_ID + ":page";

	private Bookmarks() {
	}

	public static boolean isBook(ItemStack stack) {
		return ScribeComponents.has(stack, DataComponents.WRITTEN_BOOK_CONTENT) || ScribeComponents.has(stack, DataComponents.WRITABLE_BOOK_CONTENT);
	}

	public static int get(ItemStack stack) {
		CustomData data = ScribeComponents.get(stack, DataComponents.CUSTOM_DATA);
		if (data == null || data.isEmpty()) {
			return 0;
		}
		var tag = data.copyTag();
		return Math.max(0, tag.contains(KEY) ? tag.getInt(KEY) : 0);
	}

	public static void set(ItemStack stack, int page) {
		if (stack.isEmpty()) {
			return;
		}
		int clamped = Mth.clamp(page, 0, BookLimits.MAX_PAGES - 1);
		if (get(stack) == clamped) {
			return;
		}
		CustomData.update(DataComponents.CUSTOM_DATA, stack, tag -> {
			if (clamped <= 0) {
				tag.remove(KEY);
			} else {
				tag.putInt(KEY, clamped);
			}
			return tag;
		});
	}
}
