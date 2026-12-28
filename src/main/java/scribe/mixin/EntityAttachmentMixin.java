package scribe.mixin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.common.extensions.IForgeEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import scribe.compat.AttachmentTarget;

/** Gives all entities persistent Scribe attachments via Forge's persistent data. */
@Mixin(Entity.class)
public abstract class EntityAttachmentMixin implements IForgeEntity, AttachmentTarget {
	@Unique
	@Override
	public CompoundTag scribe$attachmentData() {
		CompoundTag root = this.getPersistentData();
		if (!root.contains(SCRIBE_ATTACHMENTS, CompoundTag.TAG_COMPOUND)) {
			root.put(SCRIBE_ATTACHMENTS, new CompoundTag());
		}
		return root.getCompound(SCRIBE_ATTACHMENTS);
	}
}
