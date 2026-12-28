package scribe.client;

import net.minecraft.client.Minecraft;
import net.minecraft.world.inventory.LecternMenu;
import scribe.client.screen.LecternBookScreen;

/** Minimal 1.20.1 client net/screen bridge (incremental port). */
public final class BookNet {
	private BookNet() {
	}

	public static void openLectern(int menuId) {
		// TODO(1.20.1-port): real payload; lectern screen is swapped via mixin/screen open.
	}

	public static void attachLecternScreen(LecternMenu menu) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null) return;
		mc.setScreen(new LecternBookScreen(menu.getBook(), menu));
	}
}
