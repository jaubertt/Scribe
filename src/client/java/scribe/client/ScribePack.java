package scribe.client;

import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import scribe.Scribe;
import scribe.colors.ColorSetup;

/** Client pack state (1.20.1 port, minimal). */
@Mod.EventBusSubscriber(modid = Scribe.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ScribePack {
	public static final String ID = ColorSetup.BOOKS_PACK.toString();
	private static volatile boolean selected = true;

	private ScribePack() {
	}

	@SubscribeEvent
	public static void onRegisterReloadListeners(RegisterClientReloadListenersEvent event) {
		event.registerReloadListener((ResourceManagerReloadListener) ScribePack::reloaded);
	}

	public static boolean selected() {
		return selected;
	}

	public static boolean in(ResourceManager resources) {
		return resources.listPacks().anyMatch(pack -> pack.packId().equals(ID));
	}

	public static void reloaded(ResourceManager resources) {
		selected = in(resources);
	}
}
