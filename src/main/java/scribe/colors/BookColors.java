package scribe.colors;

import scribe.compat.ScribeComponents;
import scribe.compat.DataComponents;
import net.minecraft.world.item.ItemStack;
import scribe.compat.DyedItemColor;

public final class BookColors {
	public static final int DEFAULT = 0xFFA06540;

	private BookColors() {
	}

	public static int of(ItemStack stack) {
		return DyedItemColor.getOrDefault(stack, DEFAULT);
	}

	public static int dyedOrZero(ItemStack stack) {
		return ScribeComponents.has(stack, DataComponents.DYED_COLOR) ? DyedItemColor.getOrDefault(stack, 0) : 0;
	}
}
