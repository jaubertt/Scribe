package scribe.client;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import scribe.Scribe;

/**
 * Forge 1.20.1 client entrypoint (incremental port).
 * Full client feature wiring is restored as each client subsystem is ported.
 */
@Mod.EventBusSubscriber(modid = Scribe.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class ScribeClient {
	private ScribeClient() {
	}

	@SubscribeEvent
	public static void onClientSetup(FMLClientSetupEvent event) {
		// TODO(1.20.1-port): wire ported client subsystems here (screens, tooltips, keybinds, renderers).
		Scribe.LOGGER.info("Scribe client setup (1.20.1 port, incremental)");
	}
}
