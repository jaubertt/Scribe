package scribe.command;

import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.suggestion.SuggestionProvider;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.SharedSuggestionProvider;
import net.minecraft.commands.arguments.ResourceLocationArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import scribe.compat.ForgeEvents;
import scribe.data.ScribeBooks;

public final class BookCommand {
	private static final SuggestionProvider<CommandSourceStack> BOOK_IDS = (ctx, builder) ->
		SharedSuggestionProvider.suggestResource(ScribeBooks.ids(), builder);

	private BookCommand() {
	}

	public static void init() {
		ForgeEvents.onRegisterCommands((dispatcher, context, selection) -> register(dispatcher));
	}

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("scribe")
			.then(Commands.literal("book")
				.then(Commands.literal("list")
					.executes(ctx -> list(ctx.getSource())))
				.then(Commands.literal("give")
					.then(Commands.argument("id", ResourceLocationArgument.id())
						.suggests(BOOK_IDS)
						.executes(ctx -> give(ctx.getSource(), ResourceLocationArgument.getId(ctx, "id")))))
			));
	}

	private static int list(CommandSourceStack source) {
		var ids = ScribeBooks.ids();
		if (ids.isEmpty()) {
			source.sendSuccess(() -> Component.translatable("scribe.command.book.none"), false);
			return 0;
		}
		source.sendSuccess(() -> Component.translatable("scribe.command.book.list", ids.size()), false);
		for (ResourceLocation id : ids) {
			source.sendSuccess(() -> Component.literal("- " + id), false);
		}
		return ids.size();
	}

	private static int give(CommandSourceStack source, ResourceLocation id) {
		ServerPlayer player;
		try {
			player = source.getPlayerOrException();
		} catch (Exception e) {
			source.sendFailure(Component.literal("Only a player can use this."));
			return 0;
		}
		ItemStack book = ScribeBooks.book(id);
		if (book == null) {
			source.sendFailure(Component.translatable("scribe.command.book.unknown", id.toString()));
			return 0;
		}
		if (!player.getInventory().add(book)) {
			player.drop(book, false);
		}
		source.sendSuccess(() -> Component.literal("Gave book " + id), true);
		return 1;
	}
}
