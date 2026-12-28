package scribe.command;

import com.mojang.brigadier.CommandDispatcher;
import scribe.compat.ForgeEvents;
import com.mojang.brigadier.context.CommandContext;
import net.minecraft.ChatFormatting;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import scribe.config.ScribeConfig;
import scribe.server.LiveSettings;
import scribe.server.ServerBooks;

public final class ReloadCommand {
	public static final String FILE = "config/scribe/config.json";

	private ReloadCommand() {
	}

	public static void init() {
		ForgeEvents.onRegisterCommands((dispatcher, context, selection) -> register(dispatcher));
	}

	public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
		dispatcher.register(Commands.literal("scribe")
			.requires(source -> source.hasPermission(2))
			.then(Commands.literal("reload")
				.requires(source -> source.hasPermission(2))
				.executes(ReloadCommand::reload)));
	}

	private static int reload(CommandContext<CommandSourceStack> context) {
		CommandSourceStack source = context.getSource();
		int before = ServerBooks.features();
		String error = ScribeConfig.reload();
		if (error != null) {
			source.sendFailure(failed(error));
			return 0;
		}
		int told = LiveSettings.changed(source.getServer(), before);
		source.sendSuccess(() -> reloaded(told), true);
		return 1;
	}

	public static Component reloaded(int players) {
		return Component.translatable("scribe.command.reload.done", FILE, players).withStyle(ChatFormatting.GREEN);
	}

	public static Component failed(String error) {
		return Component.translatable("scribe.command.reload.failed", FILE, error);
	}
}
