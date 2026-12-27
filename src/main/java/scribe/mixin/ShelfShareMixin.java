package scribe.mixin;

import scribe.access.BookPreviews;
import scribe.access.ShelfDyes;
import scribe.colors.BookColors;
import scribe.config.ScribeConfig;
import scribe.server.BookPreview;
import scribe.server.ShelfShare;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.ChiseledBookShelfBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ChiseledBookShelfBlockEntity.class)
public abstract class ShelfShareMixin extends BlockEntity implements BookPreviews, ShelfDyes {
	@Unique
	private ShelfShare scribe$heard = ShelfShare.NOTHING;

	protected ShelfShareMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	@Override
	public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
		Packet<ClientGamePacketListener> packet = super.getUpdatePacket();
		return packet != null ? packet : net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag() {
		CompoundTag tag = super.getUpdateTag();
		tag.put(ShelfShare.KEY, ShelfShare.CODEC, ShelfShare.of(this, ScribeConfig.get().bookInfoOn()));
		return tag;
	}

	@Inject(method = "loadAdditional", at = @At("TAIL"))
	private void scribe$loadAdditional(CompoundTag tag, CallbackInfo ci) {
		if (this.level != null && this.level.isClientSide()) {
			this.scribe$heard = ShelfShare.load(tag);
		}
	}

	@Inject(method = "saveAdditional", at = @At("RETURN"))
	private void scribe$saveAdditional(CompoundTag tag, CallbackInfo ci) {
		tag.put(ShelfShare.KEY, ShelfShare.CODEC, ShelfShare.save(this, ScribeConfig.get().bookInfoOn()));
	}
}