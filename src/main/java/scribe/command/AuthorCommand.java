package scribe.command;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import scribe.compat.DataComponents;
import scribe.compat.ForgeEvents;
import scribe.compat.ScribeComponents;
import scribe.compat.WrittenBookContent;

public final class AuthorCommand {
	private AuthorCommand() {
	}

	public static void init() {
		ForgeEvents.onRegisterCommands((dispatcher, context, selection) -> register(dispatcher));
	}

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("scribe")
			.then(Commands.literal("author")
				.executes(ctx -> show(ctx.getSource()))));
	}

	private static int show(CommandSourceStack source) {
		ServerPlayer player;
		try {
			player = source.getPlayerOrException();
		} catch (Exception e) {
			source.sendFailure(Component.literal("Only a player can use this."));
			return 0;
		}
		ItemStack stack = player.getMainHandItem();
		WrittenBookContent content = ScribeComponents.get(stack, DataComponents.WRITTEN_BOOK_CONTENT);
		if (content == null) {
			source.sendFailure(Component.translatable("scribe.command.hold_any_book"));
			return 0;
		}
		source.sendSuccess(() -> Component.literal("Author: " + content.author()), false);
		return 1;
	}
}
