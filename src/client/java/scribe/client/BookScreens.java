package scribe.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.jspecify.annotations.Nullable;
import scribe.Scribe;
import scribe.compat.ScribeComponents;
import scribe.config.ScribeConfig;

/** Minimal 1.20.1 screen hook (incremental port). */
public final class BookScreens {
	private BookScreens() {
	}

	public static boolean openEditor(LocalPlayer player, ItemStack stack, InteractionHand hand) {
		if (!ScribeConfig.get().editorShown()) return false;
		if (ScribeComponents.get(stack, scribe.compat.DataComponents.WRITABLE_BOOK_CONTENT) == null) return false;
		Minecraft mc = Minecraft.getInstance();
		mc.setScreen(new scribe.client.screen.BookEditorScreen(player, stack, hand));
		return true;
	}

	public static boolean openReader(InteractionHand hand) {
		if (!ScribeConfig.get().readerShown()) return false;
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null) return false;
		ItemStack stack = mc.player.getItemInHand(hand);
		if (stack.isEmpty()) return false;
		boolean written = ScribeComponents.get(stack, scribe.compat.DataComponents.WRITTEN_BOOK_CONTENT) != null;
		boolean writable = ScribeComponents.get(stack, scribe.compat.DataComponents.WRITABLE_BOOK_CONTENT) != null;
		boolean enchanted = stack.is(net.minecraft.world.item.Items.ENCHANTED_BOOK);
		if (!written && !writable && !enchanted) return false;
		try {
			mc.setScreen(new scribe.client.screen.BookReaderScreen(stack, hand));
			return true;
		} catch (RuntimeException e) {
			Scribe.LOGGER.error("Could not open Scribe reader screen", e);
			return false;
		}
	}

	public static void onClientTick() {
		// TODO(1.20.1-port)
	}
}
