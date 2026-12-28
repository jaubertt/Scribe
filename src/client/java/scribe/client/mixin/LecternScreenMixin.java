package scribe.client.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.inventory.LecternScreen;
import net.minecraft.world.inventory.LecternMenu;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import scribe.client.BookNet;

/**
 * 1.20.1 port: swap vanilla LecternScreen with Scribe's lectern reader.
 */
@Mixin(LecternScreen.class)
public abstract class LecternScreenMixin {
	@Inject(method = "init", at = @At("TAIL"))
	private void scribe$swapLecternScreen(CallbackInfo ci) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null) return;
		if (mc.player.containerMenu instanceof LecternMenu menu) {
			BookNet.attachLecternScreen(menu);
		}
	}
}
