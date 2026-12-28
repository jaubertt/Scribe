package scribe.colors;

import scribe.compat.ScribeComponents;
import scribe.Scribe;
import scribe.compat.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import scribe.compat.DyedItemColor;
import org.jspecify.annotations.Nullable;

public final class DyeCarry {
	public static final TagKey<Item> KEEPS_BOOK_DYE = TagKey.create(Registries.ITEM, Scribe.id("keeps_book_dye"));

	private DyeCarry() {
	}

	public static ItemStack crafted(ItemStack result, Container grid) {
		if (result.isEmpty() || ScribeComponents.has(result, DataComponents.DYED_COLOR) || !result.is(KEEPS_BOOK_DYE) || !DyeOptions.get().craftedBooksKeepDye) {
			return result;
		}
		DyedItemColor dye = firstDye(grid);
		if (dye != null) {
			ScribeComponents.set(result, DataComponents.DYED_COLOR, dye);
		}
		return result;
	}

	public static void traded(ItemStack result, ItemStack paymentA, ItemStack paymentB) {
		if (!result.is(Items.ENCHANTED_BOOK) || !DyeOptions.get().tradedBooksKeepDye) {
			return;
		}
		ItemStack book = paymentA.is(Items.BOOK) ? paymentA : paymentB.is(Items.BOOK) ? paymentB : null;
		if (book != null) {
			ScribeComponents.set(result, DataComponents.DYED_COLOR, ScribeComponents.get(book, DataComponents.DYED_COLOR));
		}
	}

	private static @Nullable DyedItemColor firstDye(Container grid) {
		for (int slot = 0; slot < grid.getContainerSize(); slot++) {
			DyedItemColor dye = ScribeComponents.get(grid.getItem(slot), DataComponents.DYED_COLOR);
			if (dye != null) {
				return dye;
			}
		}
		return null;
	}
}