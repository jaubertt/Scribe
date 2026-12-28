package scribe.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.world.InteractionHand;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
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
		event.enqueueWork(BookNet::registerClientHandlers);
		Scribe.LOGGER.info("Scribe client setup (1.20.1 port, incremental)");
	}

	@Mod.EventBusSubscriber(modid = Scribe.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
	public static final class ForgeEvents {
		private ForgeEvents() {}

		@SubscribeEvent
		public static void onRightClickItem(InputEvent.InteractionKeyMappingTriggered event) {
			if (!event.isUseItem()) return;
			Minecraft mc = Minecraft.getInstance();
			if (mc.player == null) return;
			InteractionHand hand = event.getHand();
			net.minecraft.world.item.ItemStack stack = mc.player.getItemInHand(hand);

			boolean writable = scribe.compat.ScribeComponents.get(stack, scribe.compat.DataComponents.WRITABLE_BOOK_CONTENT) != null;
			boolean written = scribe.compat.ScribeComponents.get(stack, scribe.compat.DataComponents.WRITTEN_BOOK_CONTENT) != null;
			boolean enchanted = stack.is(net.minecraft.world.item.Items.ENCHANTED_BOOK);

			if (writable && scribe.config.ScribeConfig.get().editorShown()) {
				mc.setScreen(new scribe.client.screen.BookEditorScreen(mc.player, stack, hand));
				event.setCanceled(true);
				event.setSwingHand(false);
				return;
			}
			if ((written || enchanted || writable) && scribe.config.ScribeConfig.get().readerShown()) {
				mc.setScreen(new scribe.client.screen.BookReaderScreen(stack, hand));
				event.setCanceled(true);
				event.setSwingHand(false);
			}
		}

		@SubscribeEvent
		public static void onRightClickItem(net.minecraftforge.event.entity.player.PlayerInteractEvent.RightClickItem event) {
			if (!event.getLevel().isClientSide()) return;
			Minecraft mc = Minecraft.getInstance();
			if (mc.player == null) return;
			InteractionHand hand = event.getHand();
			net.minecraft.world.item.ItemStack stack = event.getItemStack();

			boolean writable = scribe.compat.ScribeComponents.get(stack, scribe.compat.DataComponents.WRITABLE_BOOK_CONTENT) != null;
			boolean written = scribe.compat.ScribeComponents.get(stack, scribe.compat.DataComponents.WRITTEN_BOOK_CONTENT) != null;
			boolean enchanted = stack.is(net.minecraft.world.item.Items.ENCHANTED_BOOK);

			if (writable && scribe.config.ScribeConfig.get().editorShown()) {
				mc.setScreen(new scribe.client.screen.BookEditorScreen(mc.player, stack, hand));
				event.setCanceled(true);
				return;
			}
			if ((written || enchanted || writable) && scribe.config.ScribeConfig.get().readerShown()) {
				mc.setScreen(new scribe.client.screen.BookReaderScreen(stack, hand));
				event.setCanceled(true);
			}
		}
	}
}
