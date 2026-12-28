package scribe.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import scribe.client.screen.BookEditorScreen;
import scribe.client.screen.BookReaderScreen;
import scribe.compat.DataComponents;
import scribe.compat.ScribeComponents;
import scribe.config.ScribeConfig;

@Mixin(LocalPlayer.class)
public abstract class LocalPlayerMixin {
	@Inject(method = "openItemGui", at = @At("HEAD"), cancellable = true)
	private void scribe$openBookGui(ItemStack itemStack, InteractionHand hand, CallbackInfo ci) {
		Minecraft mc = Minecraft.getInstance();
		boolean writable = ScribeComponents.get(itemStack, DataComponents.WRITABLE_BOOK_CONTENT) != null;
		boolean written = ScribeComponents.get(itemStack, DataComponents.WRITTEN_BOOK_CONTENT) != null;
		boolean enchanted = itemStack.is(net.minecraft.world.item.Items.ENCHANTED_BOOK);

		if (writable && ScribeConfig.get().editorShown()) {
			mc.setScreen(new BookEditorScreen((LocalPlayer) (Object) this, itemStack, hand));
			ci.cancel();
			return;
		}
		if ((written || enchanted || writable) && ScribeConfig.get().readerShown()) {
			mc.setScreen(new BookReaderScreen(itemStack, hand));
			ci.cancel();
		}
	}
}
