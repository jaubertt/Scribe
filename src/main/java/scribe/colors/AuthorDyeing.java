package scribe.colors;

import scribe.compat.ScribeComponents;
import java.util.Optional;
import scribe.compat.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;
import scribe.RealAuthor;
import scribe.config.ScribeConfig;

public final class AuthorDyeing {
	private AuthorDyeing() {
	}

	public static Component onlyAuthorDyes() {
		return Component.translatableWithFallback("scribe.author.only_dye", "Only the author can dye this book");
	}

	public static Component onlyAuthorWashes() {
		return Component.translatableWithFallback("scribe.author.only_wash", "Only the author can wash this book");
	}

	static boolean dyesWrittenBook(ItemStack result) {
		return RealAuthor.guardsColor(result);
	}

	public static ItemStack craftedBy(Recipe<?> recipe, ItemStack result, Player player) {
		if (!result.isEmpty() && BookDyeing.isBook(result) && !BookDyeing.books(player.level())) {
			return ItemStack.EMPTY;
		}
		if (result.isEmpty() || !dyesWrittenBook(result) || RealAuthor.mayRecolor(result, player)) {
			return result;
		}
		player.sendOverlayMessage(onlyAuthorDyes());
		return ItemStack.EMPTY;
	}

	public static void tweakCrafterRecipe(Optional<Recipe<?>> recipe, Container input) {
		if (recipe.isEmpty()) {
			return;
		}
		for (int i = 0; i < input.getContainerSize(); i++) {
			ItemStack stack = input.getItem(i);
			if (RealAuthor.hasAuthor(stack) || (BookDyeing.isBook(stack) && !ScribeConfig.get().bookDyeingOn())) {
				recipe = Optional.empty();
				return;
			}
		}
	}

	public static @Nullable InteractionResult wash(Level level, Player player, ItemStack item) {
		if (ScribeComponents.has(item, DataComponents.DYED_COLOR) && BookDyeing.isBook(item) && !BookDyeing.books(level)) {
			return InteractionResult.CONSUME;
		}
		if (!ScribeComponents.has(item, DataComponents.DYED_COLOR) || RealAuthor.mayRecolor(item, player)) {
			return null;
		}
		if (!level.isClientSide()) {
			player.sendOverlayMessage(onlyAuthorWashes());
		}
		return InteractionResult.CONSUME;
	}
}