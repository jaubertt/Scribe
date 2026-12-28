package scribe.command;

import com.mojang.brigadier.CommandDispatcher;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import scribe.compat.ForgeEvents;

public final class BookCommand {
	private BookCommand() {
	}

	public static void init() {
		ForgeEvents.onRegisterCommands((dispatcher, context, selection) -> register(dispatcher));
	}

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("scribe")
			.then(Commands.literal("book")
				.executes(context -> 0)));
	}
}