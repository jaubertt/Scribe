package scribe.mixin;

import scribe.ClosedLecterns;
import scribe.EnchantedBooks;
import scribe.config.ScribeConfig;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.LecternBlock;
import net.minecraft.world.level.block.entity.LecternBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LecternBlock.class)
public abstract class LecternBlockMixin {
	@Inject(method = "use", at = @At("HEAD"), cancellable = true)
	private void scribe$use(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit, CallbackInfoReturnable<InteractionResult> cir) {
		ItemStack stack = player.getItemInHand(hand);
		// Place enchanted book on empty lectern (1.20.1 port of 1.21 useItemOn hook)
		if (state.hasProperty(LecternBlock.HAS_BOOK) && !state.getValue(LecternBlock.HAS_BOOK) && EnchantedBooks.is(stack)) {
			boolean allowed = level.isClientSide() ? EnchantedBooks.clientAllows() : ScribeConfig.get().enchantedLecternsOn();
			if (allowed) {
				if (!level.isClientSide()) {
					LecternBlock.tryPlaceBook(player, level, pos, state, stack);
				}
				cir.setReturnValue(InteractionResult.sidedSuccess(level.isClientSide()));
				return;
			}
		}

		// Sneak-use to close/open (1.20.1 port of useWithoutItem hook)
		if (!level.isClientSide() && player.isSecondaryUseActive() && level.getBlockEntity(pos) instanceof LecternBlockEntity lectern
			&& ClosedLecterns.toggle(level, pos, lectern, player)) {
			cir.setReturnValue(InteractionResult.SUCCESS);
		}
	}
}
