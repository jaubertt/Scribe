package scribe.compat;

import com.mojang.serialization.DataResult;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import org.jspecify.annotations.Nullable;

/** Implemented on Entity and BlockEntity via mixins to provide NBT-backed attachments. */
public interface AttachmentTarget {
	String SCRIBE_ATTACHMENTS = "scribe:attachments";

	CompoundTag scribe$attachmentData();

	default <T> @Nullable T getAttached(AttachmentType<T> type) {
		CompoundTag root = scribe$attachmentData();
		String key = type.identifier().toString();
		if (!root.contains(key)) {
			return null;
		}
		if (type.codec() == null) {
			return null;
		}
		DataResult<T> result = type.codec().parse(NbtOps.INSTANCE, root.get(key));
		return result.result().orElse(null);
	}

	default <T> void setAttached(AttachmentType<T> type, @Nullable T value) {
		CompoundTag root = scribe$attachmentData();
		String key = type.identifier().toString();
		if (value == null) {
			root.remove(key);
			return;
		}
		if (type.codec() == null) {
			return;
		}
		DataResult<Tag> encoded = type.codec().encodeStart(NbtOps.INSTANCE, value);
		encoded.result().ifPresent(tag -> root.put(key, tag));
	}
}
