package scribe.client.compat;

import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.jspecify.annotations.Nullable;
import scribe.client.ScribePack;
import scribe.config.ScribeConfig;

public final class BookIcons {
	private BookIcons() {
	}

	public static @Nullable ResourceLocation model(ItemStack stack, @Nullable ResourceLocation named) {
		return model(stack, named, ScribeConfig.get().iconsShown() && ScribePack.selected());
	}

	public static @Nullable ResourceLocation model(ItemStack stack, @Nullable ResourceLocation named, boolean iconsShown) {
		if (!iconsShown || !isScribeBook(stack)) {
			return named;
		}
		ResourceLocation own = stack.get(DataComponents.ITEM_MODEL);
		return own != null ? own : named;
	}

	public static boolean isScribeBook(ItemStack stack) {
		return !stack.isEmpty() && (stack.is(Items.BOOK) || stack.is(Items.WRITABLE_BOOK) || stack.is(Items.WRITTEN_BOOK) || stack.is(Items.ENCHANTED_BOOK));
	}
}
