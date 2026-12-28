package scribe.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.inventory.LecternMenu;
import scribe.client.screen.LecternBookScreen;
import scribe.network.Payloads;
import scribe.network.ScribeNet;

/** Minimal 1.20.1 client net/screen bridge (incremental port). */
public final class BookNet {
	private static Payloads.ServerFeatures features = Payloads.ServerFeatures.NONE;

	private BookNet() {
	}

	public static void registerClientHandlers() {
		ScribeNet.registerClient(Payloads.ServerFeatures.TYPE, msg -> features = msg);
		ScribeNet.registerClient(Payloads.LecternState.TYPE, msg -> { /* TODO(1.20.1-port): sync lectern state */ });
		ScribeNet.registerClient(Payloads.LecternWriter.TYPE, msg -> { /* TODO(1.20.1-port) */ });
		ScribeNet.registerClient(Payloads.PageTurned.TYPE, msg -> {
			Minecraft mc = Minecraft.getInstance();
			if (mc.screen instanceof LecternBookScreen screen) {
				screen.setPageFromServer(msg.page());
			}
		});
		ScribeNet.registerClient(Payloads.ReadingState.TYPE, msg -> { /* TODO(1.20.1-port) */ });
		ScribeNet.registerClient(Payloads.LecternLeaves.TYPE, msg -> { /* TODO(1.20.1-port) */ });
	}

	public static void openLectern(int menuId) {
		// Server tells client to open lectern book; capture menu when screen opens.
	}

	public static boolean canSend(net.minecraft.resources.ResourceLocation type) {
		return ScribeNet.canSend(type);
	}

	public static void attachLecternScreen(LecternMenu menu) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null) return;
		mc.setScreen(new LecternBookScreen(menu.getBook(), menu));
	}
}
