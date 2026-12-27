package scribe.mixin;

import scribe.Scribe;
import scribe.config.ScribeConfig;
import scribe.placed.PlacedBooks;
import scribe.server.ServerBooks;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CrafterBlock.class)
public abstract class CraftedBookDyeMixin {

	@Inject(method = "mayDye", at = @At("HEAD"))
	private static void scribe$mayDye(CraftingInput input, CallbackInfoReturnable<Boolean> ci) {
		if (input.size() >= 2 && !input.get(1).isEmpty() && ServerBooks.isBook(input.get(1))) {
			ci.setReturnValue(true);
		}
	}

	@Inject(method = "mayDye", at = @At("RETURN"))
	private static void scribe$mayDye2(CraftingInput input, CallbackInfoReturnable<Boolean> ci) {
		if (input.size() >= 2 && !input.get(1).isEmpty() && ServerBooks.isBook(input.get(1))) {
			if (!ci.getReturnValue()) {
				ci.setReturnValue(ServerBooks.noAuthorDyeing(input.get(1), input.get(0)));
			}
		}
	}
}