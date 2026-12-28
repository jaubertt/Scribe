package scribe.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.BookEditScreen;
import net.minecraft.client.gui.screens.inventory.BookViewScreen;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import scribe.Scribe;
import scribe.compat.DataComponents;
import scribe.compat.ScribeComponents;
import scribe.config.ScribeConfig;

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
		public static void onScreenOpening(ScreenEvent.Opening event) {
			Minecraft mc = Minecraft.getInstance();
			if (mc.player == null) return;
			// Replace vanilla book screens with Scribe screens.
			if (event.getScreen() instanceof BookEditScreen) {
				// Find which hand holds the writable book
				InteractionHand hand = findHand(mc.player, true);
				if (hand == null) return;
				ItemStack stack = mc.player.getItemInHand(hand);
				if (ScribeConfig.get().editorShown()) {
					event.setNewScreen(new scribe.client.screen.BookEditorScreen(mc.player, stack, hand));
				}
				return;
			}
			if (event.getScreen() instanceof BookViewScreen) {
				InteractionHand hand = findHand(mc.player, false);
				if (hand == null) return;
				ItemStack stack = mc.player.getItemInHand(hand);
				if (ScribeConfig.get().readerShown()) {
					event.setNewScreen(new scribe.client.screen.BookReaderScreen(stack, hand));
				}
			}
		}

		private static InteractionHand findHand(net.minecraft.client.player.LocalPlayer player, boolean writable) {
			for (InteractionHand hand : InteractionHand.values()) {
				ItemStack stack = player.getItemInHand(hand);
				boolean hasWritable = ScribeComponents.get(stack, DataComponents.WRITABLE_BOOK_CONTENT) != null;
				boolean hasWritten = ScribeComponents.get(stack, DataComponents.WRITTEN_BOOK_CONTENT) != null;
				boolean enchanted = stack.is(net.minecraft.world.item.Items.ENCHANTED_BOOK);
				if (writable && hasWritable) return hand;
				if (!writable && (hasWritten || enchanted)) return hand;
			}
			// fallback
			for (InteractionHand hand : InteractionHand.values()) {
				ItemStack stack = player.getItemInHand(hand);
				if (!stack.isEmpty()) return hand;
			}
			return InteractionHand.MAIN_HAND;
		}

		@SubscribeEvent
		public static void onRightClickItem(InputEvent.InteractionKeyMappingTriggered event) {
			if (!event.isUseItem()) return;
			Minecraft mc = Minecraft.getInstance();
			if (mc.player == null) return;
			InteractionHand hand = event.getHand();
			ItemStack stack = mc.player.getItemInHand(hand);

			boolean writable = ScribeComponents.get(stack, DataComponents.WRITABLE_BOOK_CONTENT) != null;
			boolean written = ScribeComponents.get(stack, DataComponents.WRITTEN_BOOK_CONTENT) != null;
			boolean enchanted = stack.is(net.minecraft.world.item.Items.ENCHANTED_BOOK);

			if (writable && ScribeConfig.get().editorShown()) {
				mc.setScreen(new scribe.client.screen.BookEditorScreen(mc.player, stack, hand));
				event.setCanceled(true);
				event.setSwingHand(false);
				return;
			}
			if ((written || enchanted || writable) && ScribeConfig.get().readerShown()) {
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
			ItemStack stack = event.getItemStack();

			boolean writable = ScribeComponents.get(stack, DataComponents.WRITABLE_BOOK_CONTENT) != null;
			boolean written = ScribeComponents.get(stack, DataComponents.WRITTEN_BOOK_CONTENT) != null;
			boolean enchanted = stack.is(net.minecraft.world.item.Items.ENCHANTED_BOOK);

			if (writable && ScribeConfig.get().editorShown()) {
				mc.setScreen(new scribe.client.screen.BookEditorScreen(mc.player, stack, hand));
				event.setCanceled(true);
				return;
			}
			if ((written || enchanted || writable) && ScribeConfig.get().readerShown()) {
				mc.setScreen(new scribe.client.screen.BookReaderScreen(stack, hand));
				event.setCanceled(true);
			}
		}
	}
}
