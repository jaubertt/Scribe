package scribe.compat;

import com.mojang.serialization.Codec;
import java.util.Optional;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;

/** Helpers replacing 26.3's CompoundTag.store / CompoundTag.read convenience methods. */
public final class NbtCodec {
	private NbtCodec() {
	}

	public static <T> void store(CompoundTag tag, String key, Codec<T> codec, T value) {
		codec.encodeStart(NbtOps.INSTANCE, value).result().ifPresent(encoded -> tag.put(key, encoded));
	}

	public static <T> Optional<T> read(CompoundTag tag, String key, Codec<T> codec) {
		Tag value = tag.get(key);
		return value == null ? Optional.empty() : codec.parse(NbtOps.INSTANCE, value).result();
	}
}
