package scribe.mixin;

import scribe.compat.ScribeComponents;

import scribe.colors.TableDye;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponentTypes;
import net.minecraft.core.component.IDataComponent;
import scribe.compat.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import scribe.compat.DyedItemColor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.EnchantmentTableBlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(EnchantmentTableBlockEntity.class)
public abstract class TableDyeMixin extends BlockEntity {
	protected TableDyeMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	@Inject(method = "collectImplicitComponents", at = @At("TAIL"))
	private void scribe$dyeToItem(DataComponentMap.Builder components, CallbackInfo ci) {
		ScribeComponents.set(components, DataComponents.DYED_COLOR, TableDye.get(this));
	}

	@Inject(method = "applyImplicitComponents", at = @At("TAIL"))
	private void scribe$dyeFromItem(com.mojang.serialization.Codec<DyedItemColor> codec, CallbackInfo ci) {
		DyedItemColor dye = DyedItemColor.CODEC.parse(codec).resultOrThrow();
		TableDye.set(this, dye);
	}

	@Inject(method = "loadAdditional", at = @At("TAIL"))
	private void scribe$dyeFromOlderSave(CompoundTag tag, CallbackInfo ci) {
		if (tag.contains(TableDye.LEGACY_KEY)) {
			DyedItemColor dye = DyedItemColor.CODEC.decode(tag).orElse(null);
			if (dye != null) {
				TableDye.set(this, dye);
			}
		}
	}

	@Override
	public Packet<ClientGamePacketListener> getUpdatePacket() {
		return null;
	}

	@Override
	public CompoundTag getUpdateTag() {
		return this.saveCustomOnly();
	}

	private CompoundTag saveCustomOnly() {
		CompoundTag tag = super.saveWithoutComponents();
		return tag;
	}
}