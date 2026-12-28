package scribe.mixin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import scribe.compat.AttachmentTarget;

/** Gives all block entities persistent Scribe attachments via Forge's ForgeData NBT. */
@Mixin(BlockEntity.class)
public abstract class BlockEntityAttachmentMixin implements AttachmentTarget {
	@Unique
	@Override
	public CompoundTag scribe$attachmentData() {
		CompoundTag root = ((BlockEntity) (Object) this).getPersistentData();
		if (!root.contains(SCRIBE_ATTACHMENTS, CompoundTag.TAG_COMPOUND)) {
			root.put(SCRIBE_ATTACHMENTS, new CompoundTag());
		}
		return root.getCompound(SCRIBE_ATTACHMENTS);
	}
}
